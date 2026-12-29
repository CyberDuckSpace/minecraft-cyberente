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
import de.datenente.cyberente.hibernate.mappings.SQLPlayer;
import de.datenente.cyberente.inventories.GroupInventories;
import de.datenente.cyberente.inventories.InventoryAccess;
import de.datenente.cyberente.inventories.ItemContainer;
import de.datenente.cyberente.inventories.LogEntry;
import de.datenente.cyberente.invsee.InvseeWindow.Target;
import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.utils.PlayerLookup;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

/**
 * {@code /player <spieler> inventory|ender|log|clear}: shows, changes and empties the items of a player, online or offline,
 * and lists who changed what. {@code /player all clear} empties everybody. Nothing brings emptied items back, so it takes a
 * second word.
 */
public final class PlayerCommand extends Command implements TreeCommand {

    static final String MODIFY_PERMISSION = "cyberente.invsee.modify";
    static final String CLEAR_PERMISSION = "cyberente.invsee.clear";
    static final String INVENTORY = "inventory";
    static final String ENDER = "ender";
    static final String LOG = "log";
    private static final String CLEAR = "clear";
    private static final String CONFIRM = "confirm";
    private static final String ALL = "all";
    /** Names of players who are offline. */
    private static final int MAX_SUGGESTIONS = 20;

    private static final int LOG_PAGE_SIZE = 8;
    private static final int MAX_LOG_PAGE = 1000;
    private static final DateTimeFormatter LOG_TIME = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private final PlayerDatabase players;
    private final GroupInventories inventories;
    private final InventoryAccess access;
    private final TaskScheduler scheduler;
    private final Messages messages;
    private final Logger logger;

    public PlayerCommand(
            PlayerDatabase players,
            GroupInventories inventories,
            TaskScheduler scheduler,
            Messages messages,
            Logger logger) {
        super("player", messages.raw("command.player.description"), messages.raw("command.player.usage"), List.of());
        this.setPermission("cyberente.invsee");
        this.players = players;
        this.inventories = inventories;
        this.access = inventories.access();
        this.scheduler = scheduler;
        this.messages = messages;
        this.logger = logger;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        String part = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : INVENTORY;
        if (args.length == 0) {
            usage(sender);
        } else if (part.equals(CLEAR) && sender.hasPermission(CLEAR_PERMISSION)) {
            clear(sender, args);
        } else if (sender instanceof Player viewer) {
            show(viewer, part, args);
        } else {
            this.messages.send(sender, "common.player-only");
        }
        return true;
    }

    /** Only what the sender may do. */
    private void usage(CommandSender sender) {
        String usage = this.getUsage();
        if (sender.hasPermission(CLEAR_PERMISSION)) usage += ", " + this.messages.raw("command.player.usage-clear");
        this.messages.send(sender, "common.usage", usage);
    }

    private void show(Player viewer, String part, String[] args) {
        boolean isLog = part.equals(LOG);
        OptionalInt page = args.length >= 3 ? page(args[2]) : OptionalInt.of(1);
        boolean isKnown = isLog || part.equals(INVENTORY) || part.equals(ENDER);
        if (!isKnown || page.isEmpty() || args.length > (isLog ? 3 : 2)) {
            usage(viewer);
            return;
        }
        find(viewer, args[0], target -> {
            if (isLog) showLog(viewer, target, page.getAsInt());
            else openWindow(viewer, target, part.equals(ENDER) ? ItemContainer.ENDER_CHEST : ItemContainer.INVENTORY);
        });
    }

    private static OptionalInt page(String text) {
        try {
            int page = Integer.parseInt(text);
            return page >= 1 && page <= MAX_LOG_PAGE ? OptionalInt.of(page) : OptionalInt.empty();
        } catch (NumberFormatException ex) {
            return OptionalInt.empty();
        }
    }

    /** Online players are found without the database. */
    private void find(CommandSender sender, String name, Consumer<Target> then) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            then.accept(new Target(online.getUniqueId(), online.getName()));
            return;
        }
        PlayerLookup.find(this.players, name).whenComplete((found, error) -> {
            Runnable answer = () -> {
                if (error != null) {
                    this.messages.send(sender, "common.database-unavailable");
                } else if (found.isEmpty()) {
                    this.messages.send(sender, "stats.never-joined", name);
                } else {
                    then.accept(new Target(
                            UUID.fromString(found.get().getUuid()), found.get().getName()));
                }
            };
            if (sender instanceof Player player) this.scheduler.runOn(player, answer, null);
            else this.scheduler.runGlobal(answer);
        });
    }

    // region Emptying
    private void clear(CommandSender sender, String[] args) {
        boolean isSure = args.length == 3 && args[2].equalsIgnoreCase(CONFIRM);
        if (args.length != 2 && !isSure) {
            usage(sender);
        } else if (!args[0].equalsIgnoreCase(ALL)) {
            find(sender, args[0], target -> {
                if (isSure) empty(sender, target);
                else ask(sender, "invsee.clear.ask-player", target.name());
            });
        } else if (isSure) {
            empty(sender, null);
        } else {
            ask(sender, "invsee.clear.ask-all", ALL);
        }
    }

    private void ask(CommandSender sender, String key, String who) {
        String command = "/" + this.getName() + " " + who + " " + CLEAR + " " + CONFIRM;
        sender.sendMessage(this.messages.text(key, who, command).clickEvent(ClickEvent.suggestCommand(command)));
    }

    /** @param target null for everybody */
    private void empty(CommandSender sender, @Nullable Target target) {
        try {
            this.inventories.empty(target == null ? null : target.uuid(), sender.getName());
        } catch (IOException ex) {
            this.logger.log(Level.SEVERE, "Could not empty the inventories", ex);
            this.messages.send(sender, "invsee.clear.failed");
            return;
        }
        if (target == null) this.messages.send(sender, "invsee.clear.done-all");
        else this.messages.send(sender, "invsee.clear.done-player", target.name());
    }
    // endregion

    private void openWindow(Player viewer, Target target, ItemContainer container) {
        new InvseeWindow(
                        viewer,
                        target,
                        container,
                        viewer.hasPermission(MODIFY_PERMISSION),
                        this.access,
                        this.scheduler,
                        this.messages)
                .open();
    }

    // region Log
    private void showLog(Player viewer, Target target, int page) {
        this.access
                .log(viewer, target.uuid(), (page - 1) * LOG_PAGE_SIZE, LOG_PAGE_SIZE + 1)
                .thenAccept(entries -> {
                    if (entries == null) {
                        this.messages.send(viewer, "common.database-unavailable");
                    } else if (entries.isEmpty()) {
                        this.messages.send(viewer, "invsee.log.nothing-changed", target.name());
                    } else {
                        viewer.sendMessage(new ChatList(this.messages)
                                .title(this.messages.text("invsee.log.header", target.name(), page)));
                        entries.stream().limit(LOG_PAGE_SIZE).forEach(entry -> this.showEntry(viewer, entry));
                        if (entries.size() > LOG_PAGE_SIZE) {
                            viewer.sendMessage(this.messages
                                    .text("invsee.log.next", target.name(), page + 1)
                                    .clickEvent(
                                            ClickEvent.runCommand("/player " + target.name() + " log " + (page + 1))));
                        }
                    }
                });
    }

    private void showEntry(Player viewer, LogEntry entry) {
        Component place = entry.container() == ItemContainer.ENDER_CHEST
                ? this.messages.text("invsee.log.ender")
                : Component.text(entry.group());
        this.messages.send(
                viewer,
                switch (entry.state()) {
                    case APPLIED -> "invsee.log.applied";
                    case PENDING -> "invsee.log.pending";
                    case SKIPPED -> "invsee.log.skipped";
                },
                LOG_TIME.format(entry.time()),
                entry.editor(),
                place,
                this.describe(entry.before()),
                this.describe(entry.after()));
    }

    private Component describe(@Nullable ItemStack item) {
        if (item == null) return this.messages.text("invsee.log.nothing");
        return this.messages
                .text("invsee.log.item", item.getAmount(), item.effectiveName())
                .hoverEvent(item.asHoverEvent());
    }
    // endregion

    /** Also of players who are offline. */
    private CompletableFuture<List<String>> known(String typed) {
        return this.players
                .searchPlayer(typed, 0, MAX_SUGGESTIONS)
                .thenApply(found -> found.stream().map(SQLPlayer::getName).toList());
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {
        root.then(nodes.literal(ALL, CLEAR_PERMISSION).then(nodes.literal(CLEAR).then(nodes.literal(CONFIRM))))
                .then(nodes.player("spieler", this::known)
                        .then(nodes.literal(INVENTORY))
                        .then(nodes.literal(ENDER))
                        .then(nodes.literal(LOG).then(nodes.integer("seite", 1, MAX_LOG_PAGE)))
                        .then(nodes.literal(CLEAR, CLEAR_PERMISSION).then(nodes.literal(CONFIRM))));
    }
}
