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

import de.datenente.cyberente.messages.Messages;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;

/** How the lines of {@code help.json} look. They are fixed texts without player input. */
public final class HelpText {

    /** Token in messages.json: a help line with its own tags. */
    private static final String LINE_TOKEN = "%line%";

    private final Messages messages;

    public HelpText(Messages messages) {
        this.messages = messages;
    }

    /** The heading and a point for each line; without a heading just the lines. */
    public List<Component> lines(HelpTopics.Section section) {
        String title = section.title();
        List<Component> lines = new ArrayList<>();
        if (title != null) lines.add(this.messages.text("help.section-title", title));
        lines.addAll(content(section));
        return lines;
    }

    /** Without the heading. */
    public List<Component> content(HelpTopics.Section section) {
        String template = this.messages.raw(section.title() == null ? "help.topic-line" : "help.section-line");
        return section.lines().stream()
                .map(line -> this.messages.format(template.replace(LINE_TOKEN, line)))
                .toList();
    }
}
