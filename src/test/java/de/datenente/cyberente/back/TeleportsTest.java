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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.places.SavedPlace;
import de.datenente.cyberente.travel.TravelFade;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

class TeleportsTest {

    /** The player may walk on while it gets dark. */
    @Test
    @SuppressWarnings("unchecked")
    void backLeadsToWhereTheTeleportBegan() {
        World world = mock(World.class);
        when(world.getName()).thenReturn("world");
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getLocation()).thenReturn(new Location(world, 0, 64, 0));
        when(player.teleportAsync(any(), any(TeleportCause.class))).thenReturn(CompletableFuture.completedFuture(true));
        TravelFade fade = mock(TravelFade.class);
        Teleports teleports = new Teleports(fade);

        teleports.start(player, new Location(world, 500, 64, 0));
        assertTrue(teleports.places().latest(player.getUniqueId(), kind -> true).isEmpty());
        ArgumentCaptor<Supplier<CompletableFuture<Boolean>>> journey = ArgumentCaptor.forClass(Supplier.class);
        Mockito.verify(fade).depart(any(), any(), journey.capture());
        Location moved = new Location(world, 3, 64, 0);
        when(player.getLocation()).thenReturn(moved);
        journey.getValue().get().join();
        assertEquals(
                SavedPlace.of(moved),
                teleports
                        .places()
                        .latest(player.getUniqueId(), kind -> true)
                        .orElseThrow()
                        .place());
    }
}
