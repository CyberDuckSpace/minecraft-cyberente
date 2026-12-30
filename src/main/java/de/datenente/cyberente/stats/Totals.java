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

import de.datenente.cyberente.hibernate.database.PlayerStats;

/**
 * A value of this server next to the sum over all servers (ADR-074).
 *
 * @param here on this server or group
 * @param everywhere on all servers that use the database
 */
public record Totals(long here, long everywhere) {

    public static Totals playtime(PlayerStats stats) {
        return new Totals(stats.playtime(), stats.playtimeEverywhere());
    }

    public static Totals deaths(PlayerStats stats) {
        return new Totals(stats.deaths(), stats.deathsEverywhere());
    }

    /** Whether other servers add something: only then the sum is worth a line. */
    public boolean hasOthers() {
        return this.everywhere > this.here;
    }

    /** Whether other servers add playtime or deaths. */
    public static boolean hasOthers(PlayerStats stats) {
        return playtime(stats).hasOthers() || deaths(stats).hasOthers();
    }
}
