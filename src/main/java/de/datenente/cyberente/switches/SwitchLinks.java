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
package de.datenente.cyberente.switches;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Message;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

/** The lists of switches of all plugins, so that each one points to the others. */
public final class SwitchLinks {

    /** Token in the text for the click argument (placeholders do not work there). */
    static final String COMMAND_TOKEN = "%command%";

    /**
     * @param command opens the list, without the slash
     * @param title name of the plugin
     */
    public record Link(String command, String permission, String title) {}

    private final List<Link> links = new CopyOnWriteArrayList<>();
    private final Messages messages;
    private final SwitchMenu menu;

    /** @param menu shows the lists of all plugins to players */
    public SwitchLinks(Messages messages, SwitchMenu menu) {
        this.messages = messages;
        this.menu = menu;
    }

    SwitchMenu menu() {
        return this.menu;
    }

    void add(Link link) {
        this.links.add(link);
    }

    /** The other lists the sender may open. */
    List<Link> allowed(CommandSender sender, Link own) {
        return this.links.stream()
                .filter(link -> !link.equals(own) && sender.hasPermission(link.permission()))
                .toList();
    }

    /** The line below a list: buttons for the other lists the sender may open. */
    Optional<Component> others(CommandSender sender, Link own) {
        List<Link> others = allowed(sender, own);
        if (others.isEmpty()) return Optional.empty();
        Component line = this.messages.text("switches.more");
        // Fixed command names, so they may go into the raw click argument
        String template = this.messages.raw("switches.link");
        for (Link link : others) {
            line = line.append(Component.space())
                    .append(Message.text(template.replace(COMMAND_TOKEN, link.command()), link.title()));
        }
        return Optional.of(line);
    }
}
