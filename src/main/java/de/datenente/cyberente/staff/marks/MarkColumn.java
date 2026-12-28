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

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;

/**
 * Marks in the column for scores at the right of the tab list, with the mark instead of a number. If something else is shown
 * there, such as health, that stays. On the main thread.
 */
final class MarkColumn {

    private static final String OBJECTIVE = "cyberente_marks";

    private final Scoreboard board;
    private final boolean enabled;

    private Map<String, Component> shown = Map.of();

    MarkColumn(Scoreboard board, boolean enabled) {
        this.board = board;
        this.enabled = enabled;
    }

    /** @param marks by name of the player */
    void show(Map<String, Component> marks) {
        if (!this.enabled) return;
        Objective there = this.board.getObjective(DisplaySlot.PLAYER_LIST);
        Objective own = this.board.getObjective(OBJECTIVE);
        boolean taken = there != null && !there.getName().equals(OBJECTIVE);
        if (marks.isEmpty() || taken) {
            if (own != null) own.unregister();
            this.shown = Map.of();
            return;
        }
        if (own == null) {
            own = this.board.registerNewObjective(OBJECTIVE, Criteria.DUMMY, Component.empty());
            own.numberFormat(NumberFormat.blank());
            this.shown = Map.of();
        }
        if (there == null) own.setDisplaySlot(DisplaySlot.PLAYER_LIST);
        apply(own, marks);
    }

    private void apply(Objective own, Map<String, Component> marks) {
        Set<String> gone = new HashSet<>(this.shown.keySet());
        gone.removeAll(marks.keySet());
        gone.forEach(player -> own.getScore(player).resetScore());
        marks.forEach((player, mark) -> {
            if (mark.equals(this.shown.get(player))) return;
            Score score = own.getScore(player);
            score.setScore(1);
            score.numberFormat(NumberFormat.fixed(mark));
        });
        this.shown = Map.copyOf(marks);
    }
}
