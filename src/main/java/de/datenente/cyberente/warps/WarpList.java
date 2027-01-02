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
package de.datenente.cyberente.warps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/** Puts warps in the order of the menu: a group stands where its first warp would be. */
final class WarpList {

    /**
     * A button of the menu.
     *
     * @param group null for a single warp
     * @param warps what is behind it, never empty
     */
    record Entry(@Nullable WarpGroup group, List<Warp> warps) {}

    private WarpList() {}

    /** A group with a single warp is none: that one stands there itself. */
    static List<Entry> of(List<Warp> warps) {
        Map<String, List<Warp>> groups = new LinkedHashMap<>();
        for (Warp warp : warps) {
            // No id of a group has a space
            String key = warp.group() == null ? " " + warp.id() : warp.group().id();
            groups.computeIfAbsent(key, first -> new ArrayList<>()).add(warp);
        }
        return groups.values().stream()
                .map(all -> new Entry(all.size() == 1 ? null : all.getFirst().group(), List.copyOf(all)))
                .toList();
    }
}
