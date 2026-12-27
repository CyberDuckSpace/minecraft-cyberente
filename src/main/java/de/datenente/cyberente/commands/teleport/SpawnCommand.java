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

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.utils.Message;
import java.util.List;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /spawn [world]}: teleports to the spawn of the own or the named world (its world spawn, set with
 * {@code /setspawn} or vanilla {@code /setworldspawn}) after a countdown ({@link TeleportWarmup},
 * {@code teleport.spawnWarmupSeconds}); players with {@link #NO_WARMUP_PERMISSION} go at once.
 */
public class SpawnCommand extends Command {

    public static final String PERMISSION = "cyberente.spawn";
    /** For the spawns of the other worlds. */
    public static final String WORLDS_PERMISSION = "cyberente.spawn.worlds";

    public static final String NO_WARMUP_PERMISSION = "cyberente.spawn.nowarmup";

    static final double BLOCK_CENTER = 0.5;

    final TaskScheduler scheduler;
    final Messages messages;
    final TeleportWarmup warmup;
    final int warmupSeconds;

    public SpawnCommand(TaskScheduler scheduler, Messages messages, TeleportWarmup warmup, int warmupSeconds) {
        super("spawn", messages.raw("command.spawn.description"), messages.raw("command.spawn.syntax"), List.of());
        this.setPermission(PERMISSION);
        this.scheduler = scheduler;
        this.messages = messages;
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
        if (args.length > 1) {
            this.messages.send(sender, "common.usage", this.getUsage());
            return true;
        }
        World world = args.length == 0 ? player.getWorld() : find(args[0]).orElse(null);
        if (world == null) {
            this.messages.send(sender, "spawn.unknown-world", args[0], String.join(", ", worlds()));
            return true;
        }
        if (!world.equals(player.getWorld()) && !player.hasPermission(WORLDS_PERMISSION)) {
            this.messages.send(sender, "common.no-permission");
            return true;
        }
        String name = world.getName();
        int seconds = player.hasPermission(NO_WARMUP_PERMISSION) ? 0 : this.warmupSeconds;
        this.warmup.start(player, seconds, null, mover -> teleport(mover, name));
        return true;
    }

    @Override
    public @NotNull List<String> tabComplete(
            @NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length != 1 || !sender.hasPermission(WORLDS_PERMISSION)) return List.of();
        return Message.filter(worlds(), args[0]);
    }

    private static List<String> worlds() {
        return Bukkit.getWorlds().stream().map(World::getName).toList();
    }

    private static Optional<World> find(String name) {
        return Bukkit.getWorlds().stream()
                .filter(world -> world.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /** Teleports to the spawn of this world; on the player's thread. */
    void teleport(Player player, String worldName) {
        // Folia: the world spawn is world data, read it on the global region
        this.scheduler.runGlobal(() -> {
            World world = Bukkit.getWorld(worldName);
            // Unloaded during the countdown
            if (world == null) {
                this.scheduler.runOn(
                        player,
                        () -> this.messages.send(player, "spawn.unknown-world", worldName, String.join(", ", worlds())),
                        null);
                return;
            }
            Location spawn = world.getSpawnLocation();
            // Middle of the spawn block, view direction as set
            spawn.set(spawn.getBlockX() + BLOCK_CENTER, spawn.getY(), spawn.getBlockZ() + BLOCK_CENTER);
            this.scheduler.runOn(
                    player,
                    () -> player.teleportAsync(spawn, PlayerTeleportEvent.TeleportCause.PLUGIN)
                            .thenAccept(success -> {
                                if (success) {
                                    this.scheduler.runOn(
                                            player, () -> this.messages.send(player, "spawn.arrived", worldName), null);
                                }
                            }),
                    null);
        });
    }
}
