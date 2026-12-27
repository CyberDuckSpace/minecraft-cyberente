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

import de.datenente.cyberente.network.NetworkServer;
import java.util.ArrayList;
import java.util.List;

/**
 * A row of the tab list about another server of the network.
 *
 * @param players how many there are, without vanished ones
 * @param names the first ones by name; empty if that server does not tell them
 */
record OtherServer(String name, int players, List<String> names) {

    /** More names only make the tab list wider. */
    static final int MAX_NAMES = 6;

    /** Letters of all names together, for long names. */
    static final int MAX_LETTERS = 48;

    /** The servers that are online, without this one, in the given order. */
    static List<OtherServer> of(List<NetworkServer> servers, String here) {
        return servers.stream()
                .filter(server -> server.online() && !server.name().equals(here))
                .map(OtherServer::of)
                .toList();
    }

    private static OtherServer of(NetworkServer server) {
        List<String> names = new ArrayList<>();
        int letters = 0;
        for (String name : server.players().values().stream()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList()) {
            letters += name.length();
            if (names.size() == MAX_NAMES || letters > MAX_LETTERS) break;
            names.add(name);
        }
        return new OtherServer(server.name(), server.onlinePlayers(), List.copyOf(names));
    }

    /** How many players are not named, 0 if the server names nobody. */
    int more() {
        return this.names.isEmpty() ? 0 : Math.max(0, this.players - this.names.size());
    }
}
