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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class WarpNpcTest {

    static final Warp MARKET =
            new Warp("markt", Component.text("Der Markt"), Material.CHEST, new Location(null, 0, 64, 0));

    final Messages messages = mock(Messages.class);
    final Warps warps = mock(Warps.class);
    final WarpTravel travel = mock(WarpTravel.class);
    final Player player = mock(Player.class);
    boolean enabled = true;
    final WarpNpc npc = new WarpNpc(this.messages, this.warps, this.travel, () -> this.enabled);

    @BeforeEach
    void market() {
        when(this.warps.all()).thenReturn(List.of(MARKET));
        when(this.warps.find("markt")).thenReturn(Optional.of(MARKET));
        when(this.messages.text(anyString())).thenReturn(Component.empty());
        when(this.player.hasPermission(WarpCommand.PERMISSION)).thenReturn(true);
    }

    @Test
    void aClickStartsTheJourney() {
        this.npc.click(this.player, "markt");
        verify(this.travel).start(this.player, "markt");
    }

    @Test
    void nobodyTravelsWithoutPermissionOrWhileWarpsAreOff() {
        when(this.player.hasPermission(WarpCommand.PERMISSION)).thenReturn(false);
        this.npc.click(this.player, "markt");
        verify(this.messages).send(this.player, "warp.npc.no-permission");
        when(this.player.hasPermission(WarpCommand.PERMISSION)).thenReturn(true);
        this.enabled = false;
        this.npc.click(this.player, "markt");
        verify(this.messages).send(this.player, "warp.npc.off");
        verify(this.travel, never()).start(any(), anyString());
    }

    @Test
    void itIsCalledLikeTheWarp() {
        assertEquals(MARKET.name(), this.npc.look("markt").name());
        assertEquals(Component.text("weg"), this.npc.look("weg").name(), "deleted since");
        assertEquals(List.of("markt"), this.npc.targets());
        assertEquals(Optional.of("markt"), this.npc.findTarget("Markt"));
    }
}
