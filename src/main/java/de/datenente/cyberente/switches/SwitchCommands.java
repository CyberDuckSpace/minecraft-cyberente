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
package de.datenente.cyberente.switches;

import com.mojang.brigadier.builder.ArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Logger;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * The part of a command that lists the {@link Switches} of a plugin and changes them: nothing, {@code enable <feature>} or
 * {@code disable <feature>}. The command itself checks the permission.
 */
public final class SwitchCommands<S extends Enum<S> & Switch<S>> {

    static final String ENABLE = "enable";
    static final String DISABLE = "disable";

    /** Token in the texts for the click argument (placeholders do not work there). */
    static final String FEATURE_TOKEN = "%feature%";

    /** The line of a feature in the list. */
    private static final String ENTRY = "entry.";

    private static final List<String> KEYS =
            List.of("title", ENTRY + "on", ENTRY + "off", "on", "off", "already-on", "already-off", "unknown", "usage");

    /** Only needed if a feature has a parent. */
    private static final List<String> PARENT_KEYS = List.of(ENTRY + "waiting", "needs");

    private final Switches<S> switches;
    private final TaskScheduler scheduler;
    private final Messages messages;
    private final Logger logger;
    private final String prefix;
    private final SwitchLinks links;
    private final SwitchLinks.Link link;

    /**
     * @param section where the texts are in {@code messages.json}, see {@link #messageKeys}
     * @param link how the lists of the other plugins point to this one
     */
    public SwitchCommands(
            Switches<S> switches,
            TaskScheduler scheduler,
            Messages messages,
            Logger logger,
            String section,
            SwitchLinks links,
            SwitchLinks.Link link) {
        this.switches = switches;
        this.scheduler = scheduler;
        this.messages = messages;
        this.logger = logger;
        this.prefix = section + ".";
        this.links = links;
        this.link = link;
        links.add(link);
    }

    /**
     * The texts a plugin needs in its {@code messages.json}.
     *
     * @param features all switches of the plugin
     */
    public static List<String> messageKeys(String section, List<? extends Switch<?>> features) {
        boolean parents = features.stream().anyMatch(feature -> feature.parent().isPresent());
        return Stream.concat(KEYS.stream(), parents ? PARENT_KEYS.stream() : Stream.of())
                .map(key -> section + "." + key)
                .toList();
    }

    /** @param words what was typed after the command */
    public void execute(CommandSender sender, List<String> words) {
        if (words.isEmpty()) {
            if (sender instanceof Player player) open(player, List.of());
            else list(sender);
            return;
        }
        String action = words.getFirst().toLowerCase(Locale.ROOT);
        if (words.size() != 2 || !action.equals(ENABLE) && !action.equals(DISABLE)) {
            send(sender, "usage");
            return;
        }
        String name = words.getLast();
        Optional<S> feature = this.switches.find(name);
        if (feature.isEmpty()) {
            send(sender, "unknown", name, String.join(", ", this.switches.words()));
            return;
        }
        this.scheduler.runGlobal(() -> {
            List<Component> news = set(sender, feature.get(), action.equals(ENABLE));
            // Who clicks through the list keeps it in front of him
            if (sender instanceof Player) list(sender);
            news.forEach(sender::sendMessage);
        });
    }

    /** The window for players. It comes back after each click, on the player's thread. */
    private void open(Player player, List<Component> news) {
        List<SwitchMenu.Item> items = this.switches.all().stream()
                .map(feature -> new SwitchMenu.Item(
                        feature.word(),
                        this.messages.text(feature.messageKey()),
                        stateOf(feature),
                        clicker -> flip(clicker, feature)))
                .toList();
        this.links
                .menu()
                .show(
                        player,
                        this.messages.text(this.prefix + "title"),
                        news,
                        items,
                        this.links.allowed(player, this.link));
    }

    private void flip(Player player, S feature) {
        // The window may be older than his rights
        if (!player.hasPermission(this.link.permission())) {
            player.closeDialog();
            return;
        }
        this.scheduler.runGlobal(() -> {
            List<Component> news = set(player, feature, !this.switches.isSwitchedOn(feature));
            this.scheduler.runOn(player, () -> open(player, news), null);
        });
    }

    private SwitchMenu.State stateOf(S feature) {
        if (this.switches.isOn(feature)) return SwitchMenu.State.ON;
        return this.switches.isSwitchedOn(feature) ? SwitchMenu.State.WAITING : SwitchMenu.State.OFF;
    }

    private void list(CommandSender sender) {
        ChatList look = new ChatList(this.messages);
        sender.sendMessage(look.title(text("title")));
        for (S feature : this.switches.all()) {
            String key = ENTRY + stateOf(feature).name().toLowerCase(Locale.ROOT);
            String template = this.messages.raw(this.prefix + key).replace(FEATURE_TOKEN, feature.word());
            sender.sendMessage(look.row(Message.text(
                    template, feature.word(), this.messages.text(feature.messageKey()), parentOf(feature))));
        }
        this.links.others(sender, this.link).ifPresent(sender::sendMessage);
    }

    private static <S extends Switch<S>> String parentOf(S feature) {
        return feature.parent().map(Switch::word).orElse("");
    }

    /**
     * On the global region.
     *
     * @return what to tell the sender
     */
    private List<Component> set(CommandSender sender, S feature, boolean on) {
        if (!this.switches.set(feature, on)) {
            return List.of(text(on ? "already-on" : "already-off", feature.word()));
        }
        this.logger.info(sender.getName() + " switched " + feature.id() + (on ? " on" : " off"));
        List<Component> news = new ArrayList<>();
        news.add(text(on ? "on" : "off", feature.word()));
        if (on && !this.switches.isOn(feature)) news.add(text("needs", feature.word(), parentOf(feature)));
        // Commands of a feature appear and disappear with it
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.scheduler.runOn(player, player::updateCommands, null);
        }
        return news;
    }

    private Component text(String key, Object... replacements) {
        return this.messages.text(this.prefix + key, replacements);
    }

    private void send(CommandSender sender, String key, Object... replacements) {
        this.messages.send(sender, this.prefix + key, replacements);
    }

    public void arguments(ArgumentBuilder<CommandSourceStack, ?> parent, Nodes nodes) {
        for (String action : List.of(ENABLE, DISABLE)) {
            parent.then(nodes.choices(nodes.literal(action), this.switches.words(), null));
        }
    }
}
