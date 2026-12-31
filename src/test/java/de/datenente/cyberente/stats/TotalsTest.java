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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.hibernate.database.PlayerStats;
import org.junit.jupiter.api.Test;

class TotalsTest {

    @Test
    void takesTheValuesOfTheirKind() {
        PlayerStats stats = new PlayerStats(10, 2, 30, 5);
        assertEquals(new Totals(10, 30), Totals.playtime(stats));
        assertEquals(new Totals(2, 5), Totals.deaths(stats));
    }

    @Test
    void showsTheSumOnlyIfOtherServersAddSomething() {
        assertFalse(new Totals(10, 10).hasOthers());
        assertFalse(new Totals(0, 0).hasOthers());
        assertTrue(new Totals(0, 3).hasOthers());
        assertTrue(new Totals(10, 11).hasOthers());
    }

    @Test
    void oneKindIsEnoughForTheLineOfBoth() {
        assertFalse(Totals.hasOthers(new PlayerStats(10, 2, 10, 2)));
        assertFalse(Totals.hasOthers(PlayerStats.NONE));
        assertTrue(Totals.hasOthers(new PlayerStats(10, 2, 10, 3)));
        assertTrue(Totals.hasOthers(new PlayerStats(10, 2, 12, 2)));
    }
}
