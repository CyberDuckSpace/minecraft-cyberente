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

import de.datenente.cyberente.scoreboard.ObjectiveCopy;
import de.datenente.cyberente.scoreboard.TeamCopy;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Scoreboard;

/** A copy of the main scoreboard for one viewer, so that what is added there is only for him. On the main thread. */
final class OwnBoard {

    private final Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

    private TeamCopy teams = TeamCopy.NONE;
    private ObjectiveCopy objectives = ObjectiveCopy.NONE;

    Scoreboard board() {
        return this.board;
    }

    void copy(TeamCopy teams, ObjectiveCopy objectives) {
        if (!teams.equals(this.teams)) teams.applyTo(this.board, this.teams);
        if (!objectives.equals(this.objectives)) objectives.applyTo(this.board, this.objectives);
        this.teams = teams;
        this.objectives = objectives;
    }
}
