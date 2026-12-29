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
package de.datenente.cyberente.invsee;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.inventories.GroupInventories;
import de.datenente.cyberente.invsee.InvseeWindow.Target;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.PlayerLookup;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

/**
 * {@code /invclear <all|spieler> [confirm]}: empties inventory, ender chest and XP in all world groups, of everybody or of
 * one player, online or offline. Nothing brings them back, so it takes a second word.
 */
public final class InvclearCommand extends Command implements TreeCommand {

    private static final String ALL = "all";
    private static final String CONFIRM = "confirm";

    private final PlayerDatabase players;
    private final GroupInventories inventories;
    private final Messages messages;
    private final Logger logger;

    public InvclearCommand(PlayerDatabase players, GroupInventories inventories, Messages messages, Logger logger) {
        super(
                "invclear",
                messages.raw("command.invclear.description"),
                messages.raw("command.invclear.usage"),
                List.of());
        this.setPermission("cyberente.invclear");
        this.players = players;
        this.inventories = inventories;
        this.messages = messages;
        this.logger = logger;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        boolean isSure = args.length == 2 && args[1].equalsIgnoreCase(CONFIRM);
        if (args.length != 1 && !isSure) {
            this.messages.send(sender, "common.usage", this.getUsage());
            return true;
        }
        if (args[0].equalsIgnoreCase(ALL)) {
            if (isSure) this.empty(sender, null);
            else this.ask(sender, "invclear.confirm.all", ALL);
            return true;
        }
        this.find(sender, args[0], target -> {
            if (isSure) this.empty(sender, target);
            else this.ask(sender, "invclear.confirm.player", target.name());
        });
        return true;
    }

    private void ask(CommandSender sender, String key, String who) {
        String command = "/invclear " + who + " " + CONFIRM;
        sender.sendMessage(this.messages.text(key, who, command).clickEvent(ClickEvent.suggestCommand(command)));
    }

    /** @param target null for everybody */
    private void empty(CommandSender sender, @Nullable Target target) {
        try {
            this.inventories.empty(target == null ? null : target.uuid(), sender.getName());
        } catch (IOException ex) {
            this.logger.log(Level.SEVERE, "Could not empty the inventories", ex);
            this.messages.send(sender, "invclear.failed");
            return;
        }
        if (target == null) this.messages.send(sender, "invclear.done.all");
        else this.messages.send(sender, "invclear.done.player", target.name());
    }

    /** Online players are found without the database. */
    private void find(CommandSender sender, String name, Consumer<Target> then) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            then.accept(new Target(online.getUniqueId(), online.getName()));
            return;
        }
        PlayerLookup.find(this.players, name).whenComplete((found, error) -> {
            if (error != null) {
                this.messages.send(sender, "common.database-unavailable");
            } else if (found.isEmpty()) {
                this.messages.send(sender, "stats.never-joined", name);
            } else {
                then.accept(new Target(
                        UUID.fromString(found.get().getUuid()), found.get().getName()));
            }
        });
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {
        root.then(nodes.literal(ALL).then(nodes.literal(CONFIRM)))
                .then(nodes.player("spieler").then(nodes.literal(CONFIRM)));
    }
}
