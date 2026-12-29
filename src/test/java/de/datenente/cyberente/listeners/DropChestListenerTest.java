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
package de.datenente.cyberente.listeners;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DropChestListenerTest {

    final Player player = mock(Player.class);
    final Item item = mock(Item.class);
    final Inventory inventory = mock(Inventory.class);
    final ItemStack stack = mock(ItemStack.class);
    PlayerDropItemEvent event;

    @BeforeEach
    void lookAtChest() {
        Block block = mock(Block.class);
        Chest chest = mock(Chest.class);
        when(player.getTargetBlockExact(5)).thenReturn(block);
        when(block.getType()).thenReturn(Material.CHEST);
        when(block.getState()).thenReturn(chest);
        when(chest.getBlockInventory()).thenReturn(inventory);
        when(inventory.addItem(any(ItemStack[].class))).thenReturn(new HashMap<>());
        when(item.getItemStack()).thenReturn(stack);
        event = new PlayerDropItemEvent(player, item);
    }

    @Test
    void dropGoesIntoTheChest() throws Exception {
        call();
        verify(inventory).addItem(stack);
        verify(item).remove();
    }

    @Test
    void cancelledDropIsNotDoubled() throws Exception {
        event.setCancelled(true);
        call();
        verify(inventory, never()).addItem(stack);
        verify(item, never()).remove();
    }

    /** The way the server does it, with what the annotation of the method says. */
    private void call() throws Exception {
        DropChestListener listener = new DropChestListener(5);
        EventHandler handler = DropChestListener.class
                .getMethod("onDropChest", PlayerDropItemEvent.class)
                .getAnnotation(EventHandler.class);
        new RegisteredListener(
                        listener,
                        (target, called) -> listener.onDropChest((PlayerDropItemEvent) called),
                        handler.priority(),
                        mock(Plugin.class),
                        handler.ignoreCancelled())
                .callEvent(event);
    }
}
