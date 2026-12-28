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
import de.datenente.cyberente.menu.MenuDialogs;
import de.datenente.cyberente.menu.TextPage;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** The help as forms, for Bedrock players: groups, their commands and guides, with a way back everywhere. */
public final class HelpMenu {

    private final MenuDialogs dialogs;
    private final Messages messages;
    private final HelpTopics topics;
    private final HelpIndex index;

    public HelpMenu(MenuDialogs dialogs, Messages messages, HelpTopics topics, HelpIndex index) {
        this.dialogs = dialogs;
        this.messages = messages;
        this.topics = topics;
        this.index = index;
    }

    /** The overview: a button per group. */
    public void open(Player player) {
        List<ActionButton> buttons = new ArrayList<>();
        for (HelpGroup group : this.index.groups(player)) {
            buttons.add(this.dialogs.button(
                    this.messages.text(group.titleKey()), Material.BOOK, (clicker, view) -> group(clicker, group)));
        }
        ActionButton close =
                ActionButton.builder(this.messages.text("menu.close")).build();
        Component title = this.messages.text("help.title");
        this.dialogs.show(player, title, List.of(), List.of(), buttons, MenuDialogs.COLUMNS, close);
    }

    /** The plugins of {@code /help}: a button each. */
    public void plugins(Player player) {
        List<ActionButton> buttons = Arrays.stream(HelpPlugin.values())
                .filter(plugin -> !this.index.lines(plugin, player).isEmpty())
                .map(plugin -> this.dialogs.button(
                        Component.text(plugin.title()),
                        Material.KNOWLEDGE_BOOK,
                        (clicker, view) -> plugin(clicker, plugin)))
                .toList();
        ActionButton close =
                ActionButton.builder(this.messages.text("menu.close")).build();
        Component title = this.messages.text("help.plugins-title");
        this.dialogs.show(player, title, List.of(), List.of(), buttons, MenuDialogs.COLUMNS, close);
    }

    /** The commands of a plugin as text. */
    public void plugin(Player player, HelpPlugin plugin) {
        ActionButton back = this.dialogs.button(
                this.messages.text("menu.back"), Material.ARROW, (clicker, view) -> plugins(clicker));
        page(player, Component.text(plugin.title()), text(this.index.lines(plugin, player)), back);
    }

    private List<Component> text(List<HelpIndex.Line> lines) {
        return lines.stream()
                .map(line -> this.messages.text("help.dialog.command", line.command(), line.description()))
                .toList();
    }

    /** The commands of a group as text and a button per guide. */
    public void group(Player player, HelpGroup group) {
        List<Component> lines = text(this.index.lines(group, player));
        List<ActionButton> buttons = this.index.guides(group, player).stream()
                .map(topic -> this.dialogs.button(
                        Component.text(topic.title()), Material.BOOK, (clicker, view) -> topic(clicker, topic)))
                .toList();
        ActionButton back =
                this.dialogs.button(this.messages.text("menu.back"), Material.ARROW, (clicker, view) -> open(clicker));
        Component title = this.messages.text(group.titleKey());
        if (buttons.isEmpty()) {
            page(player, title, lines, back);
            return;
        }
        List<DialogBody> body = lines.isEmpty() ? List.of() : List.of(body(lines));
        this.dialogs.show(player, title, body, List.of(), buttons, MenuDialogs.COLUMNS, back);
    }

    /** One help topic. Its lines are fixed texts from help.json, no player input. */
    public void topic(Player player, HelpTopics.Topic topic) {
        List<Component> lines = this.topics.lines(topic).stream()
                .map(line -> Message.text(line))
                .toList();
        ActionButton back = this.dialogs.button(
                this.messages.text("menu.back"), Material.ARROW, (clicker, view) -> group(clicker, topic.group()));
        page(player, this.messages.text("help.topic-title", topic.title()), lines, back);
    }

    /** A text page with a single button (on Bedrock a form with one button). */
    private void page(Player player, Component title, List<Component> lines, ActionButton back) {
        DialogBase base = DialogBase.builder(title).body(List.of(body(lines))).build();
        this.dialogs.showDialog(player, base, DialogType.notice(back));
    }

    private static DialogBody body(List<Component> lines) {
        return DialogBody.plainMessage(Component.join(JoinConfiguration.newlines(), lines), TextPage.TEXT_WIDTH);
    }
}
