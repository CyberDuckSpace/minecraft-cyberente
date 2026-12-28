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
package de.datenente.cyberente.back;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.back.LastPlaces.LastPlace;
import de.datenente.cyberente.places.SavedPlace;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LastPlacesTest {

    private static final SavedPlace HERE = new SavedPlace("world", 1, 64, 1, 0, 0);
    private static final SavedPlace THERE = new SavedPlace("moon", 9, 70, 9, 0, 0);

    private final LastPlaces places = new LastPlaces();
    private final UUID player = UUID.randomUUID();

    private SavedPlace latest() {
        return this.places.latest(this.player, kind -> true).orElseThrow().place();
    }

    @Test
    void theLaterPlaceCounts() {
        this.places.remember(this.player, BackKind.TELEPORT, HERE);
        this.places.remember(this.player, BackKind.DEATH, THERE);
        assertEquals(THERE, latest());
        this.places.remember(this.player, BackKind.TELEPORT, HERE);
        assertEquals(HERE, latest());
    }

    @Test
    void aKindThatIsNotAllowedDoesNotHideTheOther() {
        this.places.remember(this.player, BackKind.DEATH, THERE);
        this.places.remember(this.player, BackKind.TELEPORT, HERE);
        assertEquals(
                THERE,
                this.places
                        .latest(this.player, kind -> kind == BackKind.DEATH)
                        .orElseThrow()
                        .place());
        assertTrue(this.places.latest(this.player, kind -> false).isEmpty());
    }

    @Test
    void aPlaceIsUsedOnceButNotTheOneThatReplacedIt() {
        this.places.remember(this.player, BackKind.TELEPORT, HERE);
        LastPlace used = this.places.latest(this.player, kind -> true).orElseThrow();
        // Going back is a teleport too
        this.places.remember(this.player, BackKind.TELEPORT, THERE);
        this.places.used(this.player, used);
        assertEquals(THERE, latest());
        this.places.used(
                this.player, this.places.latest(this.player, kind -> true).orElseThrow());
        assertTrue(this.places.latest(this.player, kind -> true).isEmpty());
    }

    @Test
    void nothingIsLeftOfAPlayerWhoIsGone() {
        this.places.remember(this.player, BackKind.DEATH, HERE);
        this.places.forget(this.player);
        assertTrue(this.places.latest(this.player, kind -> true).isEmpty());
        assertTrue(this.places.latest(UUID.randomUUID(), kind -> true).isEmpty());
    }
}
