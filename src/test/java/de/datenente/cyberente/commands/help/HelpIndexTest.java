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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.RootPart;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

class HelpIndexTest {

    private static final String OP = "cyberente.op";

    private final HelpTopics topics = HelpTopics.bundled(Logger.getLogger(HelpIndexTest.class.getName()));
    private final HelpIndex index = new HelpIndex(this.topics, OP::equals);

    HelpIndexTest() {
        this.index.addRoot(HelpPlugin.CYBERENTE, root("cyberente restart"));
    }

    private static RootCommand root(String entry) {
        RootCommand root = mock(RootCommand.class);
        when(root.entries()).thenReturn(List.of(new RootPart.Entry(entry, OP, "", "/" + entry)));
        return root;
    }

    private static Command command(String name, String permission) {
        Command command = mock(Command.class);
        when(command.getName()).thenReturn(name);
        when(command.getPermission()).thenReturn(permission);
        when(command.getDescription()).thenReturn("");
        when(command.getUsage()).thenReturn("/" + name);
        when(command.getAliases()).thenReturn(List.of());
        when(command.testPermissionSilent(any()))
                .thenAnswer(call -> call.<CommandSender>getArgument(0).hasPermission(permission));
        return command;
    }

    private static CommandSender sender(boolean op) {
        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(anyString())).thenAnswer(call -> op || !OP.equals(call.getArgument(0)));
        return sender;
    }

    private List<String> names(HelpGroup group, CommandSender sender) {
        return this.index.lines(group, sender).stream()
                .map(HelpIndex.Line::command)
                .toList();
    }

    @Test
    void commandsAreInTheGroupOfTheirTopic() {
        this.index.add(HelpPlugin.CYBERENTE, List.of(command("spawn", "a"), command("sign", "b")));
        assertEquals(List.of("spawn"), names(HelpGroup.TRAVEL, sender(false)));
        assertEquals(List.of("sign"), names(HelpGroup.BUILDING, sender(false)));
    }

    @Test
    void withoutATopicThePermissionDecides() {
        this.index.add(HelpPlugin.CYBERENTE, List.of(command("ping", "a"), command("heal", OP)));
        assertEquals(List.of("ping"), names(HelpGroup.GENERAL, sender(true)));
        assertEquals(List.of("heal", "cyberente restart"), names(HelpGroup.TEAM, sender(true)));
    }

    @Test
    void groupsWithoutAnythingAreHidden() {
        this.index.add(HelpPlugin.CYBERENTE, List.of(command("heal", OP)));
        assertFalse(this.index.groups(sender(false)).contains(HelpGroup.ECONOMY), "comes with the core");
        assertTrue(this.index.groups(sender(true)).contains(HelpGroup.TEAM));
        CommandSender nobody = mock(CommandSender.class);
        assertFalse(this.index.groups(nobody).contains(HelpGroup.TEAM));
    }

    @Test
    void commandsAreListedByPlugin() {
        this.index.add(HelpPlugin.SPACE, List.of(command("mission", "a"), command("build", OP)));
        this.index.add(HelpPlugin.CYBERENTE, List.of(command("spawn", "a")));
        assertEquals(List.of("mission"), names(HelpPlugin.SPACE, sender(false)));
        assertEquals(List.of("build", "mission"), names(HelpPlugin.SPACE, sender(true)));
        assertEquals(List.of("cyberente restart", "spawn"), names(HelpPlugin.CYBERENTE, sender(true)));
        assertEquals(List.of(), names(HelpPlugin.CORE, sender(true)));
        this.index.addRoot(HelpPlugin.CORE, root("core features"));
        assertEquals(List.of("core features"), names(HelpPlugin.CORE, sender(true)));
    }

    private List<String> names(HelpPlugin plugin, CommandSender sender) {
        return this.index.lines(plugin, sender).stream()
                .map(HelpIndex.Line::command)
                .toList();
    }

    @Test
    void groupsAndTopicsHaveDifferentNames() {
        Set<String> keys = new HashSet<>();
        for (HelpGroup group : HelpGroup.values()) {
            for (String key : group.keys()) {
                assertTrue(keys.add(key), key);
                assertTrue(this.topics.find(key).isEmpty(), key);
                assertEquals(group, HelpGroup.find(key.toUpperCase()).orElseThrow());
            }
        }
    }
}
