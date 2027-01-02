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

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.hibernate.mappings.SQLPlayer;
import de.datenente.cyberente.inventories.GroupInventories;
import de.datenente.cyberente.inventories.InventoryAccess;
import de.datenente.cyberente.inventories.ItemContainer;
import de.datenente.cyberente.inventories.LogEntry;
import de.datenente.cyberente.invsee.InventoryServers.Choice;
import de.datenente.cyberente.invsee.InventoryServers.Chosen;
import de.datenente.cyberente.invsee.InvseeWindow.Target;
import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.messages.TextClicks;
import de.datenente.cyberente.modes.PlayMode;
import de.datenente.cyberente.modes.PlayModes;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.utils.PlayerLookup;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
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
 * {@code /player <spieler> [server] inventory|ender|log|clear}: shows, changes and empties the items of a player, online or
 * offline, and lists who changed what. {@code /player all clear} empties everybody. Nothing brings emptied items back, so it
 * takes a second word. With a server, the inventories saved under its key (ADR-074): changes wait there like those of an
 * offline player; emptying works only here.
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
    /** Words after the player that are no server. */
    private static final Set<String> ACTIONS = Set.of(INVENTORY, ENDER, LOG, CLEAR);
    /** Names of players who are offline. */
    private static final int MAX_SUGGESTIONS = 20;

    private static final int LOG_PAGE_SIZE = 8;
    private static final int MAX_LOG_PAGE = 1000;
    private static final DateTimeFormatter LOG_TIME = DateTimeFormatter.ofPattern("dd.MM.yy HH:mm");

    private final PlayerDatabase players;
    private final GroupInventories inventories;
    private final PlayModes modes;
    private final InventoryServers servers;
    private final TaskScheduler scheduler;
    private final Messages messages;
    private final Logger logger;

    public PlayerCommand(
            PlayerDatabase players,
            GroupInventories inventories,
            PlayModes modes,
            InventoryServers servers,
            TaskScheduler scheduler,
            Messages messages,
            Logger logger) {
        super("player", messages.raw("command.player.description"), messages.raw("command.player.usage"), List.of());
        this.setPermission("cyberente.invsee");
        this.players = players;
        this.inventories = inventories;
        this.modes = modes;
        this.servers = servers;
        this.scheduler = scheduler;
        this.messages = messages;
        this.logger = logger;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (args.length == 0) {
            usage(sender);
            return true;
        }
        Optional<Chosen> chosen = this.servers.choose(args, ACTIONS);
        if (chosen.isEmpty()) {
            String server = args[1];
            this.messages.send(sender, "invsee.unknown-server", server, String.join(", ", this.servers.names()));
            return true;
        }
        Choice server = chosen.get().server();
        String[] rest = chosen.get().args();
        String part = rest.length >= 2 ? rest[1].toLowerCase(Locale.ROOT) : INVENTORY;
        if (part.equals(CLEAR) && sender.hasPermission(CLEAR_PERMISSION)) {
            if (server.own()) clear(sender, rest);
            else this.messages.send(sender, "invsee.clear.only-here");
        } else if (sender instanceof Player viewer) {
            show(viewer, part, rest, server);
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

    private void show(Player viewer, String part, String[] args, Choice server) {
        boolean isLog = part.equals(LOG);
        OptionalInt page = args.length >= 3 ? page(args[2]) : OptionalInt.of(1);
        boolean isKnown = isLog || part.equals(INVENTORY) || part.equals(ENDER);
        if (!isKnown || page.isEmpty() || args.length > (isLog ? 3 : 2)) {
            usage(viewer);
            return;
        }
        InventoryAccess access = this.inventories.access(server.key());
        find(viewer, args[0], target -> {
            if (isLog) showLog(viewer, target, server, access, page.getAsInt());
            else
                openWindow(
                        viewer,
                        target,
                        server,
                        access,
                        part.equals(ENDER) ? ItemContainer.ENDER_CHEST : ItemContainer.INVENTORY);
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
        sender.sendMessage(TextClicks.whole(this.messages.text(key, who, command), ClickEvent.suggestCommand(command)));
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

    private void openWindow(
            Player viewer, Target target, Choice server, InventoryAccess access, ItemContainer container) {
        boolean mayModify = viewer.hasPermission(MODIFY_PERMISSION);
        new InvseeWindow(
                        viewer,
                        target,
                        server,
                        container,
                        mayModify,
                        access,
                        new WindowButtons(target, server, mayModify, this.modes, this.messages),
                        this.scheduler,
                        this.messages)
                .open();
    }

    // region Log
    private void showLog(Player viewer, Target target, Choice server, InventoryAccess access, int page) {
        // Typed again for the next page
        String who = target.name() + server.argument();
        access.log(viewer, target.uuid(), (page - 1) * LOG_PAGE_SIZE, LOG_PAGE_SIZE + 1)
                .thenAccept(entries -> {
                    if (entries == null) {
                        this.messages.send(viewer, "common.database-unavailable");
                    } else if (entries.isEmpty()) {
                        this.messages.send(viewer, "invsee.log.nothing-changed", target.name());
                    } else {
                        Component title = server.own()
                                ? this.messages.text("invsee.log.header", target.name(), page)
                                : this.messages.text("invsee.log.header-elsewhere", target.name(), page, server.name());
                        viewer.sendMessage(new ChatList(this.messages).title(title));
                        entries.stream().limit(LOG_PAGE_SIZE).forEach(entry -> this.showEntry(viewer, entry));
                        if (entries.size() > LOG_PAGE_SIZE) {
                            viewer.sendMessage(this.messages
                                    .text("invsee.log.next", who, page + 1)
                                    .clickEvent(ClickEvent.runCommand("/player " + who + " log " + (page + 1))));
                        }
                    }
                });
    }

    private void showEntry(Player viewer, LogEntry entry) {
        PlayMode mode = entry.mode();
        Component place;
        if (mode == null) place = Component.text(entry.group());
        else if (mode.isMain()) place = this.messages.text("invsee.log.ender");
        else place = this.messages.text("invsee.log.ender-mode", this.modes.name(mode));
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
        // Emptying works only for this server; another one gets a message that says so
        var server = views(nodes.word("server", sender -> this.servers.names()), nodes)
                .then(nodes.literal(CLEAR, CLEAR_PERMISSION).then(nodes.literal(CONFIRM)));
        var clearAll = nodes.literal(CLEAR).then(nodes.literal(CONFIRM));
        root.then(nodes.literal(ALL, CLEAR_PERMISSION)
                        .then(clearAll)
                        .then(nodes.word("server", sender -> this.servers.names())
                                .then(nodes.literal(CLEAR).then(nodes.literal(CONFIRM)))))
                .then(views(nodes.player("spieler", this::known), nodes)
                        .then(server)
                        .then(nodes.literal(CLEAR, CLEAR_PERMISSION).then(nodes.literal(CONFIRM))));
    }

    private static <T extends ArgumentBuilder<CommandSourceStack, T>> T views(T parent, Nodes nodes) {
        return parent.then(nodes.literal(INVENTORY))
                .then(nodes.literal(ENDER))
                .then(nodes.literal(LOG).then(nodes.integer("seite", 1, MAX_LOG_PAGE)));
    }
}
