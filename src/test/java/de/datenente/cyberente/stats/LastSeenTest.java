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
package de.datenente.cyberente.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LastSeenTest {

    private static final Instant JOIN = Instant.parse("2026-12-30T10:00:00Z");
    private static final Instant LEAVE = Instant.parse("2026-12-30T12:00:00Z");
    private static final Instant VANISHED = Instant.parse("2026-12-31T09:00:00Z");

    @Test
    void offlineIsTheQuit() {
        assertEquals(Optional.of(new LastSeen(LEAVE, false)), LastSeen.offline(JOIN, LEAVE));
        assertEquals(Optional.of(new LastSeen(LEAVE, false)), LastSeen.offline(null, LEAVE));
    }

    @Test
    void afterACrashTheJoinIsAllThereIs() {
        Instant later = LEAVE.plusSeconds(60);
        assertEquals(Optional.of(new LastSeen(later, true)), LastSeen.offline(later, LEAVE));
        assertEquals(Optional.of(new LastSeen(JOIN, true)), LastSeen.offline(JOIN, null));
        assertEquals(Optional.empty(), LastSeen.offline(null, null));
    }

    @Test
    void othersSawAVanishedPlayerWhenHeVanished() {
        VanishState hidden = new VanishState(true, VANISHED);
        Instant secretQuit = VANISHED.plusSeconds(3600);
        assertEquals(Optional.of(new LastSeen(VANISHED, false)), LastSeen.forOthers(hidden, JOIN, secretQuit));
        assertEquals(Optional.empty(), LastSeen.forOthers(new VanishState(true, null), JOIN, secretQuit));
    }

    /** The server stopped, so there is a join of its own time and no quit. */
    @Test
    void aStopTellsNobodyOfAVanishedJoin() {
        Instant secretJoin = VANISHED.plusSeconds(3600);
        assertEquals(
                Optional.of(new LastSeen(VANISHED, false)),
                LastSeen.forOthers(new VanishState(true, VANISHED), secretJoin, LEAVE));
    }

    @Test
    void whoBecameVisibleCameAtThatMoment() {
        VanishState visible = new VanishState(false, VANISHED);
        assertEquals(VANISHED, LastSeen.joinForOthers(visible, JOIN));
        assertEquals(Optional.of(new LastSeen(VANISHED, true)), LastSeen.forOthers(visible, JOIN, LEAVE));
        Instant quit = VANISHED.plusSeconds(60);
        assertEquals(Optional.of(new LastSeen(quit, false)), LastSeen.forOthers(visible, JOIN, quit));
        Instant nextJoin = quit.plusSeconds(60);
        assertEquals(nextJoin, LastSeen.joinForOthers(visible, nextJoin));
    }

    @Test
    void whoWasNeverVanishedHasNothingToHide() {
        assertEquals(LastSeen.offline(JOIN, LEAVE), LastSeen.forOthers(null, JOIN, LEAVE));
        assertEquals(JOIN, LastSeen.joinForOthers(null, JOIN));
    }
}
