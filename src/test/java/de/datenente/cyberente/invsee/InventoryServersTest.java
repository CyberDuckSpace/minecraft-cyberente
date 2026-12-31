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
package de.datenente.cyberente.invsee;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.serverdata.DataScopes;
import de.datenente.cyberente.serverdata.KnownServer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InventoryServersTest {

    static final String OWN_ID = "3f2a9c1e-0000-4000-8000-000000000001";
    static final String SPACE_ID = "b71d04aa-0000-4000-8000-000000000002";
    static final String LOBBY_ID = "c0ffee00-0000-4000-8000-000000000003";
    static final Set<String> ACTIONS = Set.of("inventory", "ender", "log", "clear");

    final List<KnownServer> others = new ArrayList<>(List.of(
            new KnownServer("space", SPACE_ID, DataScopes.of(SPACE_ID, Map.of())),
            new KnownServer("lobby", LOBBY_ID, DataScopes.of(LOBBY_ID, Map.of("main", List.of("inventories"))))));

    /** Shares its inventories with the lobby. */
    final InventoryServers servers = new InventoryServers("cyberente", "group:main", () -> this.others);

    @Test
    void withoutServerItIsThisOne() {
        var chosen = this.servers.choose(new String[] {"Lea", "ender"}, ACTIONS).orElseThrow();
        assertEquals(new InventoryServers.Choice("cyberente", "group:main", true), chosen.server());
        assertArrayEquals(new String[] {"Lea", "ender"}, chosen.args());
        assertTrue(this.servers
                .choose(new String[] {"Lea"}, ACTIONS)
                .orElseThrow()
                .server()
                .own());
        assertTrue(this.servers
                .choose(new String[] {"Lea", "LOG", "2"}, ACTIONS)
                .orElseThrow()
                .server()
                .own());
    }

    @Test
    void takesTheServerOutOfTheArguments() {
        var chosen = this.servers
                .choose(new String[] {"Lea", "Space", "log", "2"}, ACTIONS)
                .orElseThrow();
        assertEquals(new InventoryServers.Choice("space", SPACE_ID, false), chosen.server());
        assertArrayEquals(new String[] {"Lea", "log", "2"}, chosen.args());
        assertArrayEquals(
                new String[] {"Lea"},
                this.servers
                        .choose(new String[] {"Lea", "space"}, ACTIONS)
                        .orElseThrow()
                        .args());
    }

    @Test
    void theSameKeyIsThisServer() {
        assertTrue(this.servers.find("lobby").orElseThrow().own());
        assertTrue(this.servers.find("cyberente").orElseThrow().own());
        assertFalse(this.servers.find("space").orElseThrow().own());
    }

    @Test
    void anUnknownServerIsNoChoice() {
        assertTrue(this.servers.choose(new String[] {"Lea", "moon"}, ACTIONS).isEmpty());
    }

    @Test
    void suggestsThisOneFirstAndLearnsNewOnes() {
        assertEquals(List.of("cyberente", "space", "lobby"), this.servers.names());
        this.others.add(new KnownServer("moon", OWN_ID, DataScopes.of(OWN_ID, Map.of())));
        assertTrue(this.servers.find("moon").isPresent());
    }
}
