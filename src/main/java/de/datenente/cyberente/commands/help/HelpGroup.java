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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** The groups of {@code /cyberente help}, in display order. Topics name theirs in {@code help.json}. */
public enum HelpGroup {
    GENERAL("general", "allgemein", "help.group.general", "help.group.general-about"),
    TRAVEL("travel", "reisen", "help.group.travel", "help.group.travel-about"),
    SPACE("space", "weltraum", "help.group.missions", "help.group.missions-info"),
    PLANETS("planets", "planeten", "help.group.planets", "help.group.planets-info"),
    VEHICLES("vehicles", "fahrzeuge", "help.group.vehicles", "help.group.vehicles-info"),
    ECONOMY("economy", "wirtschaft", "help.group.trade", "help.group.trade-info"),
    GAMES("games", "spiele", "help.group.games", "help.group.games-info"),
    NETWORK("network", "mitspieler", "help.group.players", "help.group.players-info"),
    BUILDING("building", "bauen", "help.group.building", "help.group.building-about"),
    TEAM("team", "verwaltung", "help.group.team", "help.group.team-info");

    private final String id;
    private final String alias;
    private final String titleKey;
    private final String infoKey;

    HelpGroup(String id, String alias, String titleKey, String infoKey) {
        this.id = id;
        this.alias = alias;
        this.titleKey = titleKey;
        this.infoKey = infoKey;
    }

    public String id() {
        return this.id;
    }

    /** Message key of the title. */
    public String titleKey() {
        return this.titleKey;
    }

    /** Message key of what is in it. */
    public String infoKey() {
        return this.infoKey;
    }

    /** Everything {@code /cyberente help <group>} accepts. */
    public List<String> keys() {
        return List.of(this.id, this.alias);
    }

    /** The group with this id or alias, ignoring case. */
    public static Optional<HelpGroup> find(String word) {
        String key = word.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(group -> group.keys().contains(key))
                .findFirst();
    }
}
