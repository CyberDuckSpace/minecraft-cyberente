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
package de.datenente.cyberente.quickmenu;

import de.datenente.cyberente.commands.help.HelpGroup;
import de.datenente.cyberente.commands.help.HelpIndex;
import de.datenente.cyberente.commands.help.HelpPlugin;
import de.datenente.cyberente.commands.help.HelpText;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Message;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** The help to click on: groups or plugins, their guides and commands. On the player's thread. */
public final class HelpMenu {

    /** Token in messages.json for the name inside a click argument (placeholders do not work there). */
    private static final String COMMAND_TOKEN = "%command%";

    /** So many fit on one page, and into a hint, at a glance. */
    private static final int MAX_SECTIONS = 3;

    private final Menus menus;
    private final Messages messages;
    private final HelpTopics topics;
    private final HelpIndex index;
    private final HelpText text;

    public HelpMenu(Menus menus, Messages messages, HelpTopics topics, HelpIndex index) {
        this.menus = menus;
        this.messages = messages;
        this.topics = topics;
        this.index = index;
        this.text = new HelpText(messages);
    }

    // region Groups
    /** The overview: a button per group. The search looks into all of them. */
    public void open(Player player) {
        List<MenuEntry> everything = new ArrayList<>();
        Menu.Builder menu = Menu.list(this.messages.text("help.title"));
        for (HelpGroup group : this.index.groups(player)) {
            menu.button(
                    MenuEntry.of(this.messages.text(group.titleKey()), Material.BOOK, clicker -> group(clicker, group))
                            .withHint(this.messages.text(group.infoKey())));
            everything.addAll(entries(player, group));
        }
        this.menus.show(player, menu.searchable(everything).build());
    }

    /** The guides of a group, with a button for its commands. Without guides there are the commands at once. */
    public void group(Player player, HelpGroup group) {
        List<MenuEntry> guides = guides(player, group);
        if (guides.isEmpty()) {
            commands(player, group, this::open);
            return;
        }
        Menu.Builder menu =
                Menu.list(this.messages.text(group.titleKey())).buttons(guides).back(this::open);
        int commands = this.index.lines(group, player).size();
        if (commands > 0) {
            menu.button(MenuEntry.of(
                            this.messages.text("help.menu.all-commands"),
                            Material.PAPER,
                            clicker -> commands(clicker, group, back -> group(back, group)))
                    .withHint(this.messages.text("help.menu.all-commands-hint", commands)));
        }
        this.menus.show(player, menu.searchable(entries(player, group)).build());
    }

    private void commands(Player player, HelpGroup group, Consumer<Player> back) {
        list(player, this.messages.text(group.titleKey()), commands(this.index.lines(group, player)), back);
    }

    private List<MenuEntry> entries(Player player, HelpGroup group) {
        List<MenuEntry> entries = new ArrayList<>(guides(player, group));
        entries.addAll(commands(this.index.lines(group, player)));
        return entries;
    }

    private List<MenuEntry> guides(Player player, HelpGroup group) {
        return this.index.guides(group, player).stream()
                .map(topic -> MenuEntry.of(
                                Component.text(topic.title()), Material.WRITTEN_BOOK, clicker -> topic(clicker, topic))
                        .withHint(contents(topic)))
                .toList();
    }

    /** The first headings of a guide. */
    private Component contents(HelpTopics.Topic topic) {
        List<String> titles = this.topics.sections(topic).stream()
                .map(HelpTopics.Section::title)
                .filter(Objects::nonNull)
                .limit(MAX_SECTIONS)
                .toList();
        return titles.isEmpty()
                ? this.messages.text("help.menu.guide")
                : this.messages.text("help.menu.contents", String.join(" \u00B7 ", titles));
    }

    /** One help topic: a short one at once, of a long one the first section and a button for each of the others. */
    public void topic(Player player, HelpTopics.Topic topic) {
        List<HelpTopics.Section> sections = this.topics.sections(topic);
        Component title = this.messages.text("help.topic-title", topic.title());
        Consumer<Player> back = clicker -> group(clicker, topic.group());
        if (sections.size() <= MAX_SECTIONS) {
            List<Component> parts = sections.stream()
                    .map(section -> Component.join(JoinConfiguration.newlines(), this.text.lines(section)))
                    .toList();
            JoinConfiguration gap = JoinConfiguration.separator(Component.text("\n\n"));
            this.menus.show(player, Menu.text(title, Component.join(gap, parts), this.menus.back(back)));
            return;
        }
        Menu.Builder menu = Menu.list(title).back(back);
        this.text.lines(sections.getFirst()).forEach(menu::text);
        for (HelpTopics.Section section : sections.subList(1, sections.size())) {
            menu.button(MenuEntry.of(
                    Component.text(String.valueOf(section.title())),
                    Material.PAPER,
                    clicker -> section(clicker, topic, section)));
        }
        this.menus.show(player, menu.build());
    }

    private void section(Player player, HelpTopics.Topic topic, HelpTopics.Section section) {
        this.menus.show(
                player,
                Menu.text(
                        this.messages.text("help.topic-title", String.valueOf(section.title())),
                        Component.join(JoinConfiguration.newlines(), this.text.content(section)),
                        this.menus.back(clicker -> topic(clicker, topic))));
    }
    // endregion

    // region Plugins
    /** The plugins of {@code /help}: a button each. The search looks into all of them. */
    public void plugins(Player player) {
        List<HelpPlugin> plugins = Arrays.stream(HelpPlugin.values())
                .filter(plugin -> !this.index.lines(plugin, player).isEmpty())
                .toList();
        Menu.Builder menu = Menu.list(this.messages.text("help.plugins-title"));
        for (HelpPlugin plugin : plugins) {
            menu.button(MenuEntry.of(
                    Component.text(plugin.title()), Material.KNOWLEDGE_BOOK, clicker -> plugin(clicker, plugin)));
        }
        List<MenuEntry> everything = plugins.stream()
                .flatMap(plugin -> commands(this.index.lines(plugin, player)).stream())
                .toList();
        this.menus.show(player, menu.searchable(everything).build());
    }

    /** The commands of a plugin. */
    public void plugin(Player player, HelpPlugin plugin) {
        list(player, Component.text(plugin.title()), commands(this.index.lines(plugin, player)), this::plugins);
    }
    // endregion

    private void list(Player player, Component title, List<MenuEntry> entries, Consumer<Player> back) {
        this.menus.show(
                player,
                Menu.list(title).buttons(entries).searchable().back(back).build());
    }

    private List<MenuEntry> commands(List<HelpIndex.Line> lines) {
        return lines.stream()
                .map(line -> MenuEntry.of(
                                this.messages.text("help.menu.command", line.command()),
                                Material.PAPER,
                                clicker -> clicker.sendMessage(usage(line)))
                        .withHint(Component.text(line.description())))
                .toList();
    }

    /** What to type; on Java a click does it. */
    private Component usage(HelpIndex.Line line) {
        // The name is a fixed command name, so it may go into the raw click argument
        String template = this.messages.raw("help.menu.usage").replace(COMMAND_TOKEN, line.command());
        return Message.text(template, line.usage());
    }
}
