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

import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Message;
import java.util.List;
import java.util.OptionalInt;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Commands in the chat: a click suggests one, longer lists have pages. */
public final class CommandList {

    /** Tokens in messages.json for fixed names inside click arguments (placeholders do not work there). */
    static final String COMMAND_TOKEN = "%command%";

    static final String PART_TOKEN = "%topic%";

    /** Commands on one page, so that the buttons below stay in sight. */
    static final int PAGE_SIZE = 8;

    private final Messages messages;
    private final ChatList look;
    private final String command;

    /** @param command opens a page, followed by the part and the number */
    public CommandList(Messages messages, String command) {
        this.messages = messages;
        this.look = new ChatList(messages);
        this.command = command;
    }

    /**
     * @param part the fixed word of this list in the command
     * @param page from 1; one that does not exist becomes the nearest one
     */
    public void send(CommandSender sender, String part, String title, List<HelpIndex.Line> lines, int page) {
        // The console has no buttons and enough room
        boolean paged = sender instanceof Player;
        int pages = paged ? pages(lines.size()) : 1;
        int shown = Math.clamp(page, 1, pages);
        int first = paged ? (shown - 1) * PAGE_SIZE : 0;
        int end = paged ? Math.min(lines.size(), first + PAGE_SIZE) : lines.size();
        sender.sendMessage(this.look.title(this.messages.text("help.group-title", title)));
        lines.subList(first, end).forEach(line -> sender.sendMessage(this.look.row(line(line))));
        if (pages > 1) {
            sender.sendMessage(this.look.pages(shown, pages, target -> this.command + " " + part + " " + target));
        }
    }

    /** Empty if the word is no number. */
    public static OptionalInt page(String word) {
        try {
            return OptionalInt.of(Integer.parseInt(word));
        } catch (NumberFormatException exception) {
            return OptionalInt.empty();
        }
    }

    /** How many pages the lines need. */
    public static int pages(int lines) {
        return Math.max(1, (lines + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    private Component line(HelpIndex.Line line) {
        Component hover = this.messages.text("help.hover.usage", line.usage());
        if (!line.aliases().isEmpty()) {
            hover = hover.appendNewline()
                    .append(this.messages.text("help.hover.aliases", "/" + String.join(", /", line.aliases())));
        }
        hover = hover.appendNewline().append(this.messages.text("help.hover.click"));
        // The name is a fixed command name, so it may go into the raw click argument
        String template = this.messages.raw("help.command").replace(COMMAND_TOKEN, line.command());
        return Message.text(template, line.description(), hover);
    }
}
