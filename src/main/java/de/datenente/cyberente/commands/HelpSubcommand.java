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
package de.datenente.cyberente.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.help.CommandList;
import de.datenente.cyberente.commands.help.HelpGroup;
import de.datenente.cyberente.commands.help.HelpIndex;
import de.datenente.cyberente.commands.help.HelpPlugin;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.RootPart;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /cyberente help}: the {@link HelpGroup}s with something for the sender. {@code help <group>}: its guides and
 * commands. {@code help <topic>}: a guide. Players get menus ({@link HelpMenu}), the console lines.
 */
public final class HelpSubcommand implements RootPart {

    /** For {@code /cyberente} and {@code /help}. */
    public static final String PERMISSION = "cyberente.help";

    static final List<String> HELP = List.of("help");
    /** Token in messages.json: a help line with its own tags. */
    static final String LINE_TOKEN = "%line%";

    /** {@code help <group>}. */
    private static final int MAX_WORDS = 2;

    private final HelpTopics topics;
    private final HelpIndex index;
    private final HelpMenu helpMenu;
    private final Messages messages;
    private final CommandList list;

    public HelpSubcommand(HelpTopics topics, HelpIndex index, HelpMenu helpMenu, Messages messages) {
        this.topics = topics;
        this.index = index;
        this.helpMenu = helpMenu;
        this.messages = messages;
        this.list = new CommandList(messages);
    }

    @Override
    public List<String> names() {
        return HELP;
    }

    /** It is the list of commands itself. */
    @Override
    public List<Entry> entries() {
        return List.of();
    }

    /** Lists commands in the help; their plugin registers them itself. */
    public void addCommands(HelpPlugin plugin, List<Command> added) {
        this.index.add(plugin, added);
    }

    /** Lists the subcommands of the main command of a plugin, for example {@code /space features}. */
    public void addRoot(HelpPlugin plugin, RootCommand root) {
        this.index.addRoot(plugin, root);
    }

    /** Those of Space: its versions up to 0.2.8 know no other method. */
    public void addCommands(List<Command> added) {
        addCommands(HelpPlugin.SPACE, added);
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length > MAX_WORDS) {
            this.messages.send(sender, "common.usage", this.messages.raw("command.cyberente.help.usage"));
            return;
        }
        String word = args.length > 1 ? args[1] : "";
        Optional<HelpGroup> group = HelpGroup.find(word).filter(this.index.groups(sender)::contains);
        Optional<HelpTopics.Topic> topic = this.topics
                .find(word)
                .filter(found -> this.topics.isShown(found) && found.visibleFor(sender::hasPermission));
        if (!word.isEmpty() && group.isEmpty() && topic.isEmpty()) {
            this.messages.send(sender, "help.unknown-topic", word);
        }
        if (sender instanceof Player player) {
            group.ifPresentOrElse(
                    found -> this.helpMenu.group(player, found),
                    () -> topic.ifPresentOrElse(
                            found -> this.helpMenu.topic(player, found), () -> this.helpMenu.open(player)));
        } else {
            group.ifPresentOrElse(
                    found -> sendGroup(sender, found),
                    () -> topic.ifPresentOrElse(found -> sendTopic(sender, found), () -> sendGroups(sender)));
        }
    }

    // region Console
    private void sendGroups(CommandSender sender) {
        sender.sendMessage(new ChatList(this.messages).title(this.messages.text("help.title")));
        for (HelpGroup group : this.index.groups(sender)) {
            this.messages.send(sender, "help.console.group", group.id(), this.messages.raw(group.infoKey()));
        }
    }

    private void sendGroup(CommandSender sender, HelpGroup group) {
        this.list.send(sender, this.messages.raw(group.titleKey()), this.index.lines(group, sender));
        for (HelpTopics.Topic topic : this.index.guides(group, sender)) {
            this.messages.send(sender, "help.console.guide", topic.name(), topic.title());
        }
    }

    private void sendTopic(CommandSender sender, HelpTopics.Topic topic) {
        sender.sendMessage(new ChatList(this.messages).title(this.messages.text("help.topic-title", topic.title())));
        // Help lines are fixed texts from help.json, no player input
        String template = this.messages.raw("help.topic-line");
        for (String line : this.topics.lines(topic)) {
            sender.sendMessage(Message.text(template.replace(LINE_TOKEN, line)));
        }
    }
    // endregion

    @Override
    public List<LiteralArgumentBuilder<CommandSourceStack>> nodes(Nodes nodes) {
        List<LiteralArgumentBuilder<CommandSourceStack>> all = new ArrayList<>();
        for (String help : HELP) {
            LiteralArgumentBuilder<CommandSourceStack> literal = nodes.literal(help);
            for (HelpTopics.Topic topic : this.topics.all()) {
                for (String key : topic.keys()) {
                    literal.then(nodes.literal(key)
                            .requires(source ->
                                    this.topics.isShown(topic) && topic.visibleFor(source.getSender()::hasPermission)));
                }
            }
            for (HelpGroup group : HelpGroup.values()) {
                for (String key : group.keys()) {
                    literal.then(nodes.literal(key)
                            .requires(source ->
                                    this.index.groups(source.getSender()).contains(group)));
                }
            }
            all.add(literal);
        }
        return all;
    }
}
