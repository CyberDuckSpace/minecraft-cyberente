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
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.RootPart;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * {@code /cyberente [help|hilfe] [topic]}: lists the plugin commands and help topics the sender may use, or
 * shows a short guide for a feature without a command of its own ({@link HelpTopics}).
 *
 * <p>Bedrock players get the help as dialogs ({@link HelpMenu}): the chat help relies on click and
 * hover events, which Bedrock does not have.
 */
public final class HelpSubcommand implements RootPart {

    static final List<String> HELP = List.of("help", "hilfe");
    /** Tokens in messages.json for fixed names inside click arguments (placeholders do not work there). */
    static final String COMMAND_TOKEN = "%command%";

    static final String TOPIC_TOKEN = "%topic%";
    static final String LINE_TOKEN = "%line%";

    /** All plugin commands by name, replaced as a whole by {@link #addCommands}. */
    private volatile List<Command> commands;

    private final HelpTopics topics;

    final HelpMenu helpMenu;
    final BedrockPlayers bedrockPlayers;
    final Messages messages;
    private final RootCommand root;

    /** @param root also lists the other subcommands */
    public HelpSubcommand(
            HelpTopics topics, HelpMenu helpMenu, BedrockPlayers bedrockPlayers, RootCommand root, Messages messages) {
        this.commands = List.of();
        this.topics = topics;
        this.helpMenu = helpMenu;
        this.bedrockPlayers = bedrockPlayers;
        this.root = root;
        this.messages = messages;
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

    /** Lists the commands of another plugin in the help; that plugin registers them itself. */
    public final synchronized void addCommands(List<Command> added) {
        this.commands = Stream.concat(this.commands.stream(), added.stream())
                .sorted(Comparator.comparing(Command::getName))
                .toList();
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length > 2) {
            this.messages.send(sender, "common.usage", this.root.getUsage());
            return;
        }
        Player bedrockPlayer = sender instanceof Player player && this.bedrockPlayers.isBedrock(player) ? player : null;
        if (args.length == 2) topic(sender, args[1], bedrockPlayer);
        else if (bedrockPlayer != null) this.helpMenu.open(bedrockPlayer, this.commands);
        else sendOverview(sender);
    }

    private void topic(CommandSender sender, String name, @Nullable Player bedrockPlayer) {
        Optional<HelpTopics.Topic> topic =
                this.topics.find(name).filter(t -> this.topics.isShown(t) && t.visibleFor(sender::hasPermission));
        if (topic.isEmpty()) {
            this.messages.send(sender, "help.unknown-topic", name);
            sender.sendMessage(topicList(sender));
        } else if (bedrockPlayer != null) {
            this.helpMenu.topic(bedrockPlayer, topic.get(), this.commands);
        } else {
            sendTopic(sender, topic.get());
        }
    }

    void sendOverview(CommandSender sender) {
        this.messages.send(sender, "help.header");
        for (Command command : this.commands) {
            if (!command.testPermissionSilent(sender)) continue;
            // The name is a fixed command name, so it may go into the raw click argument
            String template = this.messages.raw("help.command").replace(COMMAND_TOKEN, command.getName());
            sender.sendMessage(Message.text(template, command.getDescription(), hover(command)));
        }
        for (Entry entry : this.root.entries()) {
            if (!sender.hasPermission(entry.permission())) continue;
            // Fixed words, so they may go into the raw click argument
            String template = this.messages.raw("help.command").replace(COMMAND_TOKEN, entry.name());
            Component hover = this.messages
                    .text("help.hover.usage", entry.usage())
                    .appendNewline()
                    .append(this.messages.text("help.hover.click"));
            sender.sendMessage(Message.text(template, entry.description(), hover));
        }
        sender.sendMessage(topicList(sender));
    }

    void sendTopic(CommandSender sender, HelpTopics.Topic topic) {
        this.messages.send(sender, "help.topic-title", topic.title());
        // Help lines are fixed texts from help.json, no player input
        String template = this.messages.raw("help.topic-line");
        for (String line : this.topics.lines(topic)) {
            sender.sendMessage(Message.text(template.replace(LINE_TOKEN, line)));
        }
    }

    Component hover(Command command) {
        Component hover = this.messages.text("help.hover.usage", command.getUsage());
        if (!command.getAliases().isEmpty()) {
            hover = hover.appendNewline()
                    .append(this.messages.text("help.hover.aliases", "/" + String.join(", /", command.getAliases())));
        }
        return hover.appendNewline().append(this.messages.text("help.hover.click"));
    }

    /** Clickable list of the help topics the sender may see. */
    Component topicList(CommandSender sender) {
        Component line = this.messages.text("help.topics");
        String template = this.messages.raw("help.topic-link");
        for (HelpTopics.Topic topic : this.topics.visible(sender::hasPermission)) {
            // Topic names are fixed lower-case words, so they may go into the raw click argument
            line = line.append(Component.space())
                    .append(Message.text(template.replace(TOPIC_TOKEN, topic.name()), topic.title()));
        }
        return line;
    }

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
            all.add(literal);
        }
        return all;
    }
}
