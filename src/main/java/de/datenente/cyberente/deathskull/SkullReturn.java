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

import de.datenente.cyberente.utils.Experience;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jspecify.annotations.Nullable;

/** Hands out what was in a head. On the player's thread. */
final class SkullReturn {

    private SkullReturn() {}

    /**
     * Puts every item back where it was. What the player has there now stays: then the old item goes to a free slot, and to
     * the ground next to him if there is none. Only the owner wears armor again, for everybody else it could be a trap (curse
     * of binding).
     *
     * @return how many stacks are on the ground
     */
    static int give(Player player, StoredSkull skull, @Nullable ItemStack[] items) {
        PlayerInventory inventory = player.getInventory();
        boolean isOwner = player.getUniqueId().equals(skull.owner());
        List<ItemStack> others = new ArrayList<>();
        for (int i = 0; i < items.length; i++) {
            ItemStack item = items[i];
            if (item == null) continue;
            int slot = isOwner ? skull.slot(i) : DropSlots.NONE;
            if (slot >= 0 && slot < DropSlots.COUNT && isFree(inventory.getItem(slot))) inventory.setItem(slot, item);
            else others.add(item);
        }
        // Only now: nothing may take the place of another one
        Collection<ItemStack> left =
                inventory.addItem(others.toArray(new ItemStack[0])).values();
        left.forEach(item -> player.getWorld().dropItem(player.getLocation(), item));
        player.giveExp(Experience.totalExperience(skull.levels(), skull.progress()));
        return left.size();
    }

    private static boolean isFree(@Nullable ItemStack item) {
        return item == null || item.isEmpty();
    }
}
