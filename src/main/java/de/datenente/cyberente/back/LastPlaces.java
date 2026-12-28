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

import de.datenente.cyberente.places.SavedPlace;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/** The places players can go back to, one of each {@link BackKind}, until they leave. Usable from any thread. */
final class LastPlaces {

    /** @param number a later place has a higher one */
    record LastPlace(BackKind kind, SavedPlace place, long number) {}

    private final AtomicLong numbers = new AtomicLong();
    private final Map<UUID, Map<BackKind, LastPlace>> places = new ConcurrentHashMap<>();

    void remember(UUID player, BackKind kind, SavedPlace place) {
        this.places
                .computeIfAbsent(player, id -> new ConcurrentHashMap<>())
                .put(kind, new LastPlace(kind, place, this.numbers.incrementAndGet()));
    }

    /** The latest place of an allowed kind. */
    Optional<LastPlace> latest(UUID player, Predicate<BackKind> allowed) {
        return this.places.getOrDefault(player, Map.of()).values().stream()
                .filter(last -> allowed.test(last.kind()))
                .max(Comparator.comparingLong(LastPlace::number));
    }

    /** The player went there. A newer place of the kind stays. */
    void used(UUID player, LastPlace place) {
        this.places.getOrDefault(player, Map.of()).remove(place.kind(), place);
    }

    void forget(UUID player) {
        this.places.remove(player);
    }
}
