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
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.RootPart;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * {@code /cyberente help}: the {@link HelpGroup}s with something for the sender. {@code help <group> [page]}: its commands
 * and the buttons of its topics. {@code help <topic>}: a guide. Bedrock players get forms ({@link HelpMenu}).
 */
public final class HelpSubcommand implements RootPart {

    /** For {@code /cyberente} and {@code /help}. */
    public static final String PERMISSION = "cyberente.help";

    static final List<String> HELP = List.of("help");
    /** Tokens in messages.json for fixed names inside click arguments (placeholders do not work there). */
    static final String TOPIC_TOKEN = "%topic%";

    static final String LINE_TOKEN = "%line%";

    /** {@code help <group> <page>}. */
    private static final int MAX_WORDS = 3;

    private final HelpTopics topics;
    private final HelpIndex index;
    private final HelpMenu helpMenu;
    private final BedrockPlayers bedrockPlayers;
    private final Messages messages;
    private final CommandList list;

    public HelpSubcommand(
            HelpTopics topics, HelpIndex index, HelpMenu helpMenu, BedrockPlayers bedrockPlayers, Messages messages) {
        this.topics = topics;
        this.index = index;
        this.helpMenu = helpMenu;
        this.bedrockPlayers = bedrockPlayers;
        this.messages = messages;
        this.list = new CommandList(messages, "/cyberente help");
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
        Player bedrockPlayer = sender instanceof Player player && this.bedrockPlayers.isBedrock(player) ? player : null;
        String word = args.length > 1 ? args[1] : null;
        // A number was a page before there were groups
        if (word == null || CommandList.page(word).isPresent()) {
            overview(sender, bedrockPlayer);
            return;
        }
        Optional<HelpGroup> group = HelpGroup.find(word).filter(this.index.groups(sender)::contains);
        if (group.isEmpty()) {
            topic(sender, word, bedrockPlayer);
        } else if (bedrockPlayer != null) {
            this.helpMenu.group(bedrockPlayer, group.get());
        } else {
            sendGroup(
                    sender,
                    group.get(),
                    args.length == MAX_WORDS ? CommandList.page(args[2]).orElse(1) : 1);
        }
    }

    // region Overview
    private void overview(CommandSender sender, @Nullable Player bedrockPlayer) {
        if (bedrockPlayer != null) {
            this.helpMenu.open(bedrockPlayer);
            return;
        }
        ChatList look = new ChatList(this.messages);
        sender.sendMessage(look.title(this.messages.text("help.title")));
        String template = this.messages.raw("help.group-line");
        for (HelpGroup group : this.index.groups(sender)) {
            // Ids are fixed words, so they may go into the raw click argument
            sender.sendMessage(look.row(Message.text(
                    template.replace(TOPIC_TOKEN, group.id()),
                    this.messages.raw(group.titleKey()),
                    this.messages.raw(group.infoKey()))));
        }
    }
    // endregion

    // region Group
    /** @param page from 1; one that does not exist becomes the nearest one */
    private void sendGroup(CommandSender sender, HelpGroup group, int page) {
        List<HelpIndex.Line> lines = this.index.lines(group, sender);
        this.list.send(sender, group.id(), this.messages.raw(group.titleKey()), lines, page);
        List<HelpTopics.Topic> guides = this.index.guides(group, sender);
        if (!guides.isEmpty()) sender.sendMessage(guideList(guides));
        this.messages.send(sender, "help.back");
    }

    private Component guideList(List<HelpTopics.Topic> guides) {
        Component line = this.messages.text("help.guides");
        String template = this.messages.raw("help.topic-button");
        for (HelpTopics.Topic topic : guides) {
            // Topic names are fixed lower-case words, so they may go into the raw click argument
            line = line.append(Component.space())
                    .append(Message.text(template.replace(TOPIC_TOKEN, topic.name()), topic.title()));
        }
        return line;
    }
    // endregion

    // region Topic
    private void topic(CommandSender sender, String name, @Nullable Player bedrockPlayer) {
        Optional<HelpTopics.Topic> topic =
                this.topics.find(name).filter(t -> this.topics.isShown(t) && t.visibleFor(sender::hasPermission));
        if (topic.isEmpty()) {
            this.messages.send(sender, "help.unknown-topic", name);
            overview(sender, null);
        } else if (bedrockPlayer != null) {
            this.helpMenu.topic(bedrockPlayer, topic.get());
        } else {
            sendTopic(sender, topic.get());
        }
    }

    private void sendTopic(CommandSender sender, HelpTopics.Topic topic) {
        sender.sendMessage(new ChatList(this.messages).title(this.messages.text("help.topic-title", topic.title())));
        // Help lines are fixed texts from help.json, no player input
        String template = this.messages.raw("help.topic-line");
        for (String line : this.topics.lines(topic)) {
            sender.sendMessage(Message.text(template.replace(LINE_TOKEN, line)));
        }
        HelpGroup group = topic.group();
        sender.sendMessage(Message.text(
                this.messages.raw("help.back-to-group").replace(TOPIC_TOKEN, group.id()),
                this.messages.raw(group.titleKey())));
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
                                    this.index.groups(source.getSender()).contains(group))
                            .then(nodes.integer("seite", 1, Integer.MAX_VALUE)));
                }
            }
            all.add(literal);
        }
        return all;
    }
}
