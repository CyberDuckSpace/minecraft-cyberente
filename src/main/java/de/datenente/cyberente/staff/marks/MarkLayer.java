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
package de.datenente.cyberente.staff.marks;

import de.datenente.cyberente.scoreboard.TeamCopy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/**
 * The marks on the scoreboard of one viewer. A marked player gets a team of his own there that looks like the one he is in
 * on the main scoreboard, with the mark behind the name: above the head and, for plain names, in the tab list. Names with a
 * style of their own hide the team in the tab list, for them there is {@link MarkColumn}. On the main thread.
 */
final class MarkLayer {

    /** Between the name of the real team, which the client sorts the tab list by, and that of the player. */
    private static final String MARKED = "_cyberente_mark_";

    private final Scoreboard board;
    private final MarkColumn column;

    /** What the teams of this class look like, by name. */
    private final Map<String, TeamCopy.Look> shown = new HashMap<>();

    /** @param withColumn false for Bedrock, where the column only shows numbers */
    MarkLayer(Scoreboard board, boolean withColumn) {
        this.board = board;
        this.column = new MarkColumn(board, withColumn);
    }

    boolean isOn(Scoreboard other) {
        return this.board.equals(other);
    }

    /**
     * Shows exactly these marks.
     *
     * @param main the teams of the main scoreboard
     */
    void show(Map<Player, Component> marks, TeamCopy main) {
        Set<String> current = new HashSet<>();
        Map<String, Component> hidden = new HashMap<>();
        marks.forEach((player, mark) -> {
            String name = player.getName();
            if (!isFree(name, main)) return;
            current.add(join(name, mark, main));
            if (hasOwnListName(player)) hidden.put(name, mark);
        });
        for (String team : Set.copyOf(this.shown.keySet())) {
            if (!current.contains(team)) remove(team, main);
        }
        this.column.show(hidden);
    }

    void clear(TeamCopy main) {
        show(Map.of(), main);
    }

    /** False in a team that only this scoreboard has: another plugin wants the player to look like that. */
    private boolean isFree(String player, TeamCopy main) {
        Team team = this.board.getEntryTeam(player);
        return team == null
                || this.shown.containsKey(team.getName())
                || main.teams().containsKey(team.getName());
    }

    private static boolean hasOwnListName(Player player) {
        return !player.playerListName().equals(Component.text(player.getName()));
    }

    private String join(String player, Component mark, TeamCopy main) {
        Optional<String> real = main.teamOf(player);
        String name = real.orElse("") + MARKED + player;
        TeamCopy.Look look = real.map(team -> main.teams().get(team).look())
                .orElse(TeamCopy.Look.USUAL)
                .with(Component.textOfChildren(Component.space(), mark));
        Team existing = this.board.getTeam(name);
        Team team = existing == null ? this.board.registerNewTeam(name) : existing;
        if (existing == null || !look.equals(this.shown.get(name))) look.applyTo(team);
        this.shown.put(name, look);
        if (!team.hasEntry(player)) team.addEntry(player);
        return name;
    }

    /** Whoever is still in it goes back to the team he is in on the main scoreboard. */
    private void remove(String name, TeamCopy main) {
        this.shown.remove(name);
        Team team = this.board.getTeam(name);
        if (team == null) return;
        Set<String> players = Set.copyOf(team.getEntries());
        team.unregister();
        for (String player : players) {
            main.teamOf(player).map(this.board::getTeam).ifPresent(real -> real.addEntry(player));
        }
    }
}
