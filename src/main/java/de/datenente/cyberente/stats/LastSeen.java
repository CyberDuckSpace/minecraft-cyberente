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

import java.time.Instant;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * When a player was last online, for {@code /seen} and {@code /info}.
 *
 * @param time the last moment he was seen
 * @param unsure the quit was not saved (crash), {@code time} is the join
 */
public record LastSeen(Instant time, boolean unsure) {

    /** Offline: the quit; after a crash the last known time is the join. Empty if neither is stored. */
    public static Optional<LastSeen> offline(@Nullable Instant lastJoin, @Nullable Instant lastLeave) {
        if (lastLeave != null && (lastJoin == null || !lastLeave.isBefore(lastJoin))) {
            return Optional.of(new LastSeen(lastLeave, false));
        }
        return Optional.ofNullable(lastJoin).map(join -> new LastSeen(join, true));
    }

    /**
     * Offline for somebody who does not see vanished players: a join, quit or time online while vanished never happened
     * for him.
     *
     * @param state null if he was never vanished
     */
    public static Optional<LastSeen> forOthers(
            @Nullable VanishState state, @Nullable Instant lastJoin, @Nullable Instant lastLeave) {
        if (state != null && state.vanished()) {
            return Optional.ofNullable(state.since()).map(seen -> new LastSeen(seen, false));
        }
        return offline(joinForOthers(state, lastJoin), lastLeave);
    }

    /** Since when the others see a visible player: if he joined vanished, he came when he became visible. */
    static @Nullable Instant joinForOthers(@Nullable VanishState state, @Nullable Instant lastJoin) {
        if (state == null || state.vanished() || state.since() == null) return lastJoin;
        return lastJoin == null || state.since().isAfter(lastJoin) ? state.since() : lastJoin;
    }
}
