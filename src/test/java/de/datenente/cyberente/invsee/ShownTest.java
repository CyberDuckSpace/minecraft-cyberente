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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.inventories.ItemContainer;
import de.datenente.cyberente.inventories.ViewedItems;
import de.datenente.cyberente.invsee.Layout.Button;
import de.datenente.cyberente.modes.PlayMode;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

class ShownTest {

    private static final PlayMode LUCKY = new PlayMode("lucky_block");

    private static ViewedItems enderChest(PlayMode mode, PlayMode... modes) {
        return new ViewedItems(
                ItemContainer.ENDER_CHEST,
                "default",
                true,
                List.of("default", "moon"),
                mode,
                List.of(modes),
                new ItemStack[ItemContainer.ENDER_CHEST.size()],
                null);
    }

    @Test
    void theEnderChestsGoRoundInBothDirections() {
        ViewedItems main = enderChest(PlayMode.MAIN, PlayMode.MAIN, LUCKY);
        ViewedItems lucky = enderChest(LUCKY, PlayMode.MAIN, LUCKY);

        assertEquals(new Shown(ItemContainer.ENDER_CHEST, null, LUCKY), Shown.nextEnderChest(main, 1));
        assertEquals(PlayMode.MAIN, Shown.nextEnderChest(lucky, 1).mode());
        assertEquals(LUCKY, Shown.nextEnderChest(main, -1).mode());
    }

    @Test
    void theNextGroupIsAlwaysAnInventory() {
        Shown next = Shown.nextGroup(enderChest(LUCKY, PlayMode.MAIN, LUCKY), 1);

        assertEquals(new Shown(ItemContainer.INVENTORY, "moon", null), next);
        assertNull(next.mode());
    }

    @Test
    void oneModeNeedsNoButton() {
        assertFalse(WindowButtons.isThere(Button.MODE, enderChest(PlayMode.MAIN, PlayMode.MAIN)));
        assertTrue(WindowButtons.isThere(Button.MODE, enderChest(PlayMode.MAIN, PlayMode.MAIN, LUCKY)));
        assertTrue(WindowButtons.isThere(Button.GROUP, enderChest(PlayMode.MAIN, PlayMode.MAIN)));
    }
}
