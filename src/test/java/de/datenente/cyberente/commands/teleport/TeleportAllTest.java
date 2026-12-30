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
package de.datenente.cyberente.commands.teleport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

/** {@code all} of {@code /tphere} and {@code /tpahere}, and who may use it. */
class TeleportAllTest {

    private final MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class);
    private final Player staff = player("Staff");
    private final Player anna = player("Anna");
    private final Player ben = player("Ben");
    private final Messages messages = mock();
    private final TeleportCommand teleport = mock();
    private final TpaService requests = mock();

    private static Player player(String name) {
        Player player = mock();
        when(player.getName()).thenReturn(name);
        when(player.getLocation()).thenReturn(new Location(null, 1, 2, 3));
        return player;
    }

    @BeforeEach
    void online() {
        when(this.messages.raw(anyString())).thenReturn("text");
        this.bukkit.when(Bukkit::getOnlinePlayers).thenReturn(List.of(this.staff, this.anna, this.ben));
        for (Player player : List.of(this.staff, this.anna)) {
            doReturn(true).when(player).hasPermission("cyberente.tpa");
        }
        for (String permission : List.of("cyberente.tpo", "cyberente.tphere", TpaService.ALL_PERMISSION)) {
            doReturn(true).when(this.staff).hasPermission(permission);
        }
    }

    @AfterEach
    void close() {
        this.bukkit.close();
    }

    @Test
    void everybodyElseIsBrought() {
        DirectTeleportCommand.here(this.teleport, this.messages).execute(this.staff, "tphere", new String[] {"all"});
        for (Player other : List.of(this.anna, this.ben)) {
            verify(this.teleport).bring(eq(this.staff), eq(other), any(), eq("Staff"));
        }
        verify(this.teleport, never()).bring(any(), eq(this.staff), any(), any());
    }

    @Test
    void onePlayerIsBroughtOrVisited() {
        when(this.teleport.mover(this.staff, "Anna")).thenReturn(Optional.of(this.anna));
        DirectTeleportCommand.here(this.teleport, this.messages).execute(this.staff, "tphere", new String[] {"Anna"});
        verify(this.teleport).toPlayer(this.staff, this.anna, "Staff");
        DirectTeleportCommand.to(this.teleport, this.messages).execute(this.staff, "tpo", new String[] {"Anna"});
        verify(this.teleport).toPlayer(this.staff, this.staff, "Anna");
    }

    @Test
    void onlyStaffAsksEverybody() {
        TpaCommand here = TpaCommand.tpaHere(this.requests, this.messages);
        here.execute(this.anna, "tpahere", new String[] {"all"});
        TpaCommand.tpa(this.requests, this.messages).execute(this.staff, "tpa", new String[] {"all"});
        verify(this.requests, never()).requestAll(any());
        here.execute(this.staff, "tpahere", new String[] {"all"});
        verify(this.requests).requestAll(this.staff);
    }
}
