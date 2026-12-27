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
package de.datenente.cyberente.tablist;

import de.datenente.cyberente.messages.Messages;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;

/** The texts above and below the names in the tab list. */
final class TabListTexts {

    /** What the {@code config.json} of the core says until the admin gives the server a name. */
    private static final String NO_NAME = "server";

    private final Messages messages;

    /** With the logo, for Java players. */
    private final Component header;

    private final Component bedrockHeader;

    TabListTexts(Messages messages, String server) {
        this.messages = messages;
        Component name = NO_NAME.equals(server) ? messages.text("tablist.unnamed") : Component.text(server);
        Component title = messages.text("tablist.title");
        this.header = messages.text("tablist.header", messages.text("tablist.logo", title), name);
        this.bedrockHeader = messages.text("tablist.header", title, name);
    }

    /**
     * The name of the network and of this server. Java clients get the logo and a text at once and show the logo only if their
     * resource pack has it.
     */
    Component header(boolean bedrock) {
        return bedrock ? this.bedrockHeader : this.header;
    }

    /** The other servers and who is there; empty without any. */
    Component footer(List<OtherServer> servers) {
        if (servers.isEmpty()) return Component.empty();
        List<Component> lines = new ArrayList<>();
        lines.add(this.messages.text("tablist.others"));
        servers.forEach(server -> lines.add(row(server)));
        return Component.join(JoinConfiguration.newlines(), lines);
    }

    private Component row(OtherServer server) {
        if (server.names().isEmpty()) return this.messages.text("tablist.other", server.name(), server.players());
        String names = String.join(", ", server.names());
        if (server.more() == 0) {
            return this.messages.text("tablist.other-names", server.name(), server.players(), names);
        }
        return this.messages.text("tablist.other-more", server.name(), server.players(), names, server.more());
    }
}
