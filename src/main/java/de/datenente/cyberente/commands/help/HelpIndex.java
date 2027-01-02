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
package de.datenente.cyberente.commands.help;

import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.RootPart;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jspecify.annotations.Nullable;

/** Sorts the commands and topics into the {@link HelpGroup}s and leaves out what a sender may not use. */
public final class HelpIndex {

    /** A command in the help. */
    public record Line(String command, String description, String usage, List<String> aliases) {}

    private record Listed(HelpPlugin plugin, Command command) {}

    private final HelpTopics topics;
    private final Predicate<String> forTeam;

    /** By name, replaced as a whole by {@link #add}. */
    private volatile List<Listed> commands = List.of();

    /** The main commands, their subcommands are listed. */
    private final Map<HelpPlugin, RootCommand> roots = new ConcurrentHashMap<>();

    /** @param forTeam whether only operators have this permission */
    public HelpIndex(HelpTopics topics, Predicate<String> forTeam) {
        this.topics = topics;
        this.forTeam = forTeam;
    }

    public synchronized void add(HelpPlugin plugin, List<Command> added) {
        this.commands = Stream.concat(
                        this.commands.stream(), added.stream().map(command -> new Listed(plugin, command)))
                .sorted(Comparator.comparing(listed -> listed.command().getName()))
                .toList();
    }

    /** Lists the subcommands of the main command of a plugin. */
    public void addRoot(HelpPlugin plugin, RootCommand root) {
        this.roots.put(plugin, root);
    }

    /** The groups with something for the sender. */
    public List<HelpGroup> groups(CommandSender sender) {
        return Arrays.stream(HelpGroup.values())
                .filter(group -> !guides(group, sender).isEmpty()
                        || !lines(group, sender).isEmpty())
                .toList();
    }

    /** The commands of a group the sender may use. */
    public List<Line> lines(HelpGroup group, CommandSender sender) {
        Stream<Line> own = commandsFor(sender)
                .map(Listed::command)
                .filter(command -> groupOf(command.getName(), command.getPermission()) == group)
                .map(HelpIndex::line);
        Stream<Line> parts = Arrays.stream(HelpPlugin.values())
                .flatMap(plugin -> entriesFor(plugin, sender))
                .filter(entry -> groupOf(entry.name(), entry.permission()) == group)
                .map(HelpIndex::line);
        return Stream.concat(own, parts).toList();
    }

    /** The commands of a plugin the sender may use. */
    public List<Line> lines(HelpPlugin plugin, CommandSender sender) {
        Stream<Line> own =
                commandsFor(sender).filter(listed -> listed.plugin() == plugin).map(listed -> line(listed.command()));
        Stream<Line> parts = entriesFor(plugin, sender).map(HelpIndex::line);
        return Stream.concat(own, parts)
                .sorted(Comparator.comparing(Line::command))
                .toList();
    }

    private Stream<Listed> commandsFor(CommandSender sender) {
        return this.commands.stream().filter(listed -> listed.command().testPermissionSilent(sender));
    }

    private Stream<RootPart.Entry> entriesFor(HelpPlugin plugin, CommandSender sender) {
        RootCommand root = this.roots.get(plugin);
        if (root == null) return Stream.empty();
        return root.entries().stream().filter(entry -> sender.hasPermission(entry.permission()));
    }

    private static Line line(Command command) {
        return new Line(command.getName(), command.getDescription(), command.getUsage(), command.getAliases());
    }

    private static Line line(RootPart.Entry entry) {
        return new Line(entry.name(), entry.description(), entry.usage(), List.of());
    }

    /** The topics of a group the sender may read, the most important one first. */
    public List<HelpTopics.Topic> guides(HelpGroup group, CommandSender sender) {
        return this.topics.visible(sender::hasPermission).stream()
                .filter(topic -> topic.group() == group)
                .sorted(Comparator.comparingInt(HelpTopics.Topic::order))
                .toList();
    }

    /** The group of the topic that names the command; without one those of operators belong to the team. */
    private HelpGroup groupOf(String command, @Nullable String permission) {
        return this.topics
                .groupOf(command)
                .orElseGet(
                        () -> permission != null && this.forTeam.test(permission) ? HelpGroup.TEAM : HelpGroup.GENERAL);
    }
}
