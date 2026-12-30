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

import de.datenente.cyberente.serverdata.DataKind;
import de.datenente.cyberente.serverdata.KnownServer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The server whose inventories {@code /player <spieler> [server] …} works on (ADR-074): this one without a name, else one
 * of the network. A server with the same key for {@code inventories} counts as this one.
 */
public final class InventoryServers {

    /**
     * A server to work on.
     *
     * @param key under which its inventories are saved
     * @param own whether these are the inventories of this server
     */
    record Choice(String name, String key, boolean own) {

        /** What to type after the name of the player to get here again: nothing for this server. */
        String argument() {
            return this.own ? "" : " " + this.name;
        }
    }

    /**
     * What was typed, without the server.
     *
     * @param args the name of the player first, then what to do
     */
    record Chosen(Choice server, String[] args) {}

    private final String ownName;
    private final String ownKey;
    private final Supplier<List<KnownServer>> others;

    /** @param others asked each time: the network may learn of new servers */
    public InventoryServers(String ownName, String ownKey, Supplier<List<KnownServer>> others) {
        this.ownName = ownName;
        this.ownKey = ownKey;
        this.others = others;
    }

    Choice own() {
        return new Choice(this.ownName, this.ownKey, true);
    }

    /** This one first, for the suggestions. */
    List<String> names() {
        List<String> names = new ArrayList<>();
        names.add(this.ownName);
        for (KnownServer server : this.others.get()) names.add(server.name());
        return names;
    }

    Optional<Choice> find(String typed) {
        if (typed.equalsIgnoreCase(this.ownName)) return Optional.of(own());
        return this.others.get().stream()
                .filter(server -> server.name().equalsIgnoreCase(typed))
                .findFirst()
                .map(server -> {
                    String key = server.scopes().key(DataKind.INVENTORIES);
                    return new Choice(server.name(), key, key.equals(this.ownKey));
                });
    }

    /**
     * Takes the server out of {@code args}: the word after the player, unless it is one of {@code actions}.
     *
     * @return empty for a server nobody knows
     */
    Optional<Chosen> choose(String[] args, Set<String> actions) {
        if (args.length < 2 || actions.contains(args[1].toLowerCase(Locale.ROOT))) {
            return Optional.of(new Chosen(own(), args));
        }
        return find(args[1]).map(server -> new Chosen(server, without(args, 1)));
    }

    private static String[] without(String[] args, int index) {
        String[] rest = new String[args.length - 1];
        System.arraycopy(args, 0, rest, 0, index);
        System.arraycopy(args, index + 1, rest, index, args.length - index - 1);
        return rest;
    }
}
