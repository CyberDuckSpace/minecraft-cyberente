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
package de.datenente.cyberente.invsee;

import de.datenente.cyberente.inventories.InventoryAccess;
import de.datenente.cyberente.inventories.ItemContainer;
import de.datenente.cyberente.inventories.ViewedItems;
import de.datenente.cyberente.inventories.ViewedItems.Answer;
import de.datenente.cyberente.modes.PlayMode;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * Which items of a player the window shows: those of a world group or the ender chest of a mode.
 *
 * @param group null for the one the player carries, also when he changes the world
 * @param mode null for the one the player is in, also when he changes it
 */
record Shown(
        ItemContainer container,
        @Nullable String group,
        @Nullable PlayMode mode) {

    /** What the player has with him. */
    static Shown carried(ItemContainer container) {
        return new Shown(container, null, null);
    }

    static Shown nextGroup(ViewedItems items, int step) {
        return new Shown(ItemContainer.INVENTORY, next(items.groups(), items.group(), step), null);
    }

    static Shown nextEnderChest(ViewedItems items, int step) {
        return new Shown(ItemContainer.ENDER_CHEST, null, next(items.modes(), items.mode(), step));
    }

    /** All the way round, {@code step} may be negative. */
    static <T> T next(List<T> all, @Nullable T now, int step) {
        return all.get(Math.floorMod(all.indexOf(now) + step, all.size()));
    }

    CompletableFuture<Answer> read(InventoryAccess access, Player viewer, UUID target) {
        return this.container == ItemContainer.ENDER_CHEST
                ? access.readEnderChest(viewer, target, this.mode)
                : access.read(viewer, target, this.container, this.group);
    }
}
