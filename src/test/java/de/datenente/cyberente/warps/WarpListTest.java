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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;

class WarpListTest {

    private static final WarpGroup MOON = new WarpGroup("moon", Component.text("Mond"), Material.END_STONE);

    private static Warp warp(String id, @Nullable WarpGroup group) {
        return new Warp(id, Component.text(id), Material.STONE, new Location(null, 0, 64, 0), group, player -> true);
    }

    private static List<List<String>> ids(List<WarpList.Entry> entries) {
        return entries.stream()
                .map(entry -> entry.warps().stream().map(Warp::id).toList())
                .toList();
    }

    @Test
    void aGroupStandsWhereItsFirstWarpIs() {
        // The same id from another plugin
        WarpGroup same = new WarpGroup("moon", Component.text("Moon"), Material.STONE);
        List<WarpList.Entry> entries =
                WarpList.of(List.of(warp("home", null), warp("a", MOON), warp("farm", null), warp("b", same)));
        assertEquals(List.of(List.of("home"), List.of("a", "b"), List.of("farm")), ids(entries));
        assertNull(entries.getFirst().group());
        assertEquals(MOON, entries.get(1).group(), "the first one names it");
    }

    @Test
    void aSingleWarpNeedsNoGroup() {
        List<WarpList.Entry> entries = WarpList.of(List.of(warp("a", MOON), warp("moon", null)));
        assertEquals(List.of(List.of("a"), List.of("moon")), ids(entries), "a warp with the name of a group");
        assertNull(entries.getFirst().group());
    }

    @Test
    void theIdIsLikeThatOfAWarp() {
        assertThrows(
                IllegalArgumentException.class, () -> new WarpGroup("Der Mond", Component.empty(), Material.STONE));
    }
}
