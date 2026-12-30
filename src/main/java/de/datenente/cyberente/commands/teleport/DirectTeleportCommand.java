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
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.messages.Messages;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /tpo <spieler>} (to the player) and {@code /tphere <spieler|all>} (they come to you) for the staff: like
 * {@code /tpa} and {@code /tpahere}, but at once and without asking.
 */
public final class DirectTeleportCommand extends Command implements TreeCommand {

    static final String ALL = "all";

    private final TpaBook.Direction direction;
    private final TeleportCommand teleport;
    private final Messages messages;

    private DirectTeleportCommand(
            String name,
            String description,
            String usage,
            TpaBook.Direction direction,
            TeleportCommand teleport,
            Messages messages) {
        super(name, description, usage, List.of());
        this.setPermission("cyberente." + name);
        this.direction = direction;
        this.teleport = teleport;
        this.messages = messages;
    }

    public static DirectTeleportCommand to(TeleportCommand teleport, Messages messages) {
        return new DirectTeleportCommand(
                "tpo",
                messages.raw("command.tpo.description"),
                messages.raw("command.tpo.usage"),
                TpaBook.Direction.TO_TARGET,
                teleport,
                messages);
    }

    public static DirectTeleportCommand here(TeleportCommand teleport, Messages messages) {
        return new DirectTeleportCommand(
                "tphere",
                messages.raw("command.tphere.description"),
                messages.raw("command.tphere.usage"),
                TpaBook.Direction.HERE,
                teleport,
                messages);
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (!(sender instanceof Player player)) {
            this.messages.send(sender, "common.player-only");
        } else if (args.length != 1) {
            this.messages.send(sender, "common.usage", this.getUsage());
        } else if (this.direction == TpaBook.Direction.TO_TARGET) {
            this.teleport.toPlayer(player, player, args[0]);
        } else if (args[0].equalsIgnoreCase(ALL)) {
            bringAll(player);
        } else {
            this.teleport
                    .mover(player, args[0])
                    .ifPresent(mover -> this.teleport.toPlayer(player, mover, player.getName()));
        }
        return true;
    }

    private void bringAll(Player player) {
        List<? extends Player> others = Bukkit.getOnlinePlayers().stream()
                .filter(other -> !other.equals(player))
                .toList();
        if (others.isEmpty()) {
            this.messages.send(player, "teleport.nobody");
            return;
        }
        this.messages.send(player, "tp.bring-all", others.size());
        Location here = player.getLocation();
        for (Player other : others) this.teleport.bring(player, other, here.clone(), player.getName());
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {
        if (this.direction == TpaBook.Direction.HERE) root.then(nodes.literal(ALL));
        root.then(nodes.player("spieler"));
    }
}
