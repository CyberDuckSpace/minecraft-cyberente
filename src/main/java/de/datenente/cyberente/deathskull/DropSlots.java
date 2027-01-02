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
package de.datenente.cyberente.deathskull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Finds out where the drops of a dead player were. Only the drops count: what stays with him, what vanishes and what another
 * plugin has taken out is not in the list, and what one has added has no place.
 */
final class DropSlots {

    /** For an item without a place. */
    static final int NONE = -1;

    /** Hotbar and storage, armor and the other hand, as {@code PlayerInventory} counts them. */
    static final int COUNT = 41;

    private DropSlots() {}

    /**
     * @param inventory what he had, by slot
     * @return for each drop its slot or {@link #NONE}; no slot twice
     */
    static List<Integer> of(List<ItemStack> drops, @Nullable ItemStack[] inventory) {
        List<Integer> places = new ArrayList<>(Collections.nCopies(drops.size(), NONE));
        boolean[] taken = new boolean[Math.min(inventory.length, COUNT)];
        assign(drops, inventory, places, taken, true);
        // Another plugin has changed the amount
        assign(drops, inventory, places, taken, false);
        return places;
    }

    private static void assign(
            List<ItemStack> drops,
            @Nullable ItemStack[] inventory,
            List<Integer> places,
            boolean[] taken,
            boolean sameAmount) {
        for (int drop = 0; drop < places.size(); drop++) {
            if (places.get(drop) != NONE) continue;
            for (int slot = 0; slot < taken.length; slot++) {
                if (taken[slot] || !matches(drops.get(drop), inventory[slot], sameAmount)) continue;
                places.set(drop, slot);
                taken[slot] = true;
                break;
            }
        }
    }

    private static boolean matches(@Nullable ItemStack drop, @Nullable ItemStack had, boolean sameAmount) {
        if (drop == null || had == null || !drop.isSimilar(had)) return false;
        return !sameAmount || drop.getAmount() == had.getAmount();
    }
}
