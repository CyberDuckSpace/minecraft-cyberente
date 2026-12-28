/*
 * MIT License
 *
 * Copyright (c) 2025 - 2026 KeksGauner, CyberEnte
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package de.datenente.cyberente.commands.teleport;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.back.Teleports;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.MainSpawn;
import de.datenente.cyberente.scheduler.TaskScheduler;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /spawn}: from every world to the one {@link MainSpawn} of the server, after a countdown ({@link TeleportWarmup},
 * {@code teleport.spawnWarmupSeconds}).
 */
public class SpawnCommand extends Command implements TreeCommand {

    public static final String PERMISSION = "cyberente.spawn";

    private final TaskScheduler scheduler;
    private final Messages messages;
    private final MainSpawn spawn;
    private final Teleports teleports;
    private final TeleportWarmup warmup;
    private final int warmupSeconds;

    public SpawnCommand(
            TaskScheduler scheduler,
            Messages messages,
            MainSpawn spawn,
            Teleports teleports,
            TeleportWarmup warmup,
            int warmupSeconds) {
        super("spawn", messages.raw("command.spawn.about"), messages.raw("command.spawn.usage"), List.of());
        this.setPermission(PERMISSION);
        this.scheduler = scheduler;
        this.messages = messages;
        this.spawn = spawn;
        this.teleports = teleports;
        this.warmup = warmup;
        this.warmupSeconds = warmupSeconds;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (!(sender instanceof Player player)) {
            this.messages.send(sender, "common.player-only");
            return true;
        }
        this.warmup.start(player, TeleportWarmup.secondsFor(player, this.warmupSeconds), null, this::teleport);
        return true;
    }

    /** No arguments: there is only one spawn. */
    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {}

    /** On the player's thread. */
    private void teleport(Player player) {
        // Folia: the world spawn is world data, read it on the global region
        this.scheduler.runGlobal(() -> {
            Location place = this.spawn.location();
            this.scheduler.runOn(
                    player,
                    () -> this.teleports.start(player, place).thenAccept(success -> {
                        if (success) {
                            this.scheduler.runOn(player, () -> this.messages.send(player, "spawn.arrived-main"), null);
                        }
                    }),
                    null);
        });
    }
}
