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
package de.datenente.cyberente.staff;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.util.UUID;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;

class VanishTest {

    @Test
    void onlyVanishedPlayersSeeVanishedPlayers() {
        assertTrue(Vanish.canSee(false, false));
        assertTrue(Vanish.canSee(true, false));
        assertTrue(Vanish.canSee(true, true));
        assertFalse(Vanish.canSee(false, true));
    }

    @Test
    void hiddenFromThoseWhoDoNotSeeHimInTheWorld() {
        Vanish vanish = vanish();
        Player hidden = player();
        Player guest = player();
        Player staff = player();
        vanish.vanished.add(hidden.getUniqueId());
        vanish.vanished.add(staff.getUniqueId());

        assertTrue(vanish.hiddenFrom(guest, hidden.getUniqueId()));
        assertFalse(vanish.hiddenFrom(staff, hidden.getUniqueId()));
        assertFalse(vanish.hiddenFrom(hidden, hidden.getUniqueId()));
        assertFalse(vanish.hiddenFrom(mock(ConsoleCommandSender.class), hidden.getUniqueId()));
        assertFalse(vanish.hiddenFrom(hidden, guest.getUniqueId()));
    }

    private static Vanish vanish() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.namespace()).thenReturn("cyberente");
        return new Vanish(
                plugin,
                mock(TaskScheduler.class),
                new Vanish.Settings(false, true, true),
                mock(SilentContainers.class),
                mock(Messages.class),
                () -> true);
    }

    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        return player;
    }
}
