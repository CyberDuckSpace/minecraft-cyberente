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
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Message;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** The help to click on: groups or plugins, their guides and commands. On the player's thread. */
public final class HelpMenu {

    /** Token in messages.json for the name inside a click argument (placeholders do not work there). */
    private static final String COMMAND_TOKEN = "%command%";

    private final Menus menus;
    private final Messages messages;
    private final HelpTopics topics;
    private final HelpIndex index;

    public HelpMenu(Menus menus, Messages messages, HelpTopics topics, HelpIndex index) {
        this.menus = menus;
        this.messages = messages;
        this.topics = topics;
        this.index = index;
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

    /** The guides of a group and its commands. */
    public void group(Player player, HelpGroup group) {
        list(player, this.messages.text(group.titleKey()), entries(player, group), this::open);
    }

    private List<MenuEntry> entries(Player player, HelpGroup group) {
        List<MenuEntry> entries = new ArrayList<>();
        for (HelpTopics.Topic topic : this.index.guides(group, player)) {
            entries.add(
                    MenuEntry.of(Component.text(topic.title()), Material.WRITTEN_BOOK, clicker -> topic(clicker, topic))
                            .withHint(this.messages.text("help.menu.guide")));
        }
        entries.addAll(commands(this.index.lines(group, player)));
        return entries;
    }

    /** One help topic. Its lines are fixed texts from help.json, no player input. */
    public void topic(Player player, HelpTopics.Topic topic) {
        List<Component> lines = this.topics.lines(topic).stream()
                .map(line -> Message.text(line))
                .toList();
        this.menus.show(
                player,
                Menu.text(
                        this.messages.text("help.topic-title", topic.title()),
                        Component.join(JoinConfiguration.newlines(), lines),
                        this.menus.back(clicker -> group(clicker, topic.group()))));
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
