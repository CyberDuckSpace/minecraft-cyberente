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
package de.datenente.cyberente.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.staff.SilentContainers;
import de.datenente.cyberente.staff.Vanish;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PresenceTest {

    private static final Instant JOIN = Instant.parse("2026-12-31T08:00:00Z");
    private static final Instant LEAVE = Instant.parse("2026-12-30T12:00:00Z");
    private static final Instant VANISHED = Instant.parse("2026-12-31T09:00:00Z");

    private final Player hidden = player();
    private final Player guest = player();
    private final Player staff = player();
    private Vanish vanish;
    private Presence presence;

    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        return player;
    }

    @BeforeEach
    void start() {
        Plugin plugin = mock(Plugin.class);
        when(plugin.namespace()).thenReturn("cyberente");
        this.vanish = spy(new Vanish(
                plugin,
                mock(TaskScheduler.class),
                new Vanish.Settings(false, true, true),
                mock(SilentContainers.class),
                mock(Messages.class),
                () -> true));
        vanished(this.hidden);
        vanished(this.staff);
        UUID hiddenId = id(this.hidden);
        doReturn(Optional.of(VANISHED)).when(this.vanish).vanishedAt(hiddenId);
        Map<UUID, Player> online =
                Map.of(id(this.hidden), this.hidden, id(this.guest), this.guest, id(this.staff), this.staff);
        this.presence = new Presence(this.vanish, online::get);
    }

    private void vanished(Player player) {
        UUID id = id(player);
        doReturn(true).when(this.vanish).isVanished(id);
    }

    private static UUID id(Player player) {
        return player.getUniqueId();
    }

    @Test
    void aVanishedPlayerIsOfflineForOthers() {
        assertEquals(Optional.empty(), this.presence.online(this.guest, id(this.hidden)));
        assertEquals(Optional.of(new LastSeen(VANISHED, false)), this.presence.lastSeen(id(this.hidden), JOIN, LEAVE));
    }

    @Test
    void vanishedPlayersAndTheConsoleSeeTheTruth() {
        assertEquals(Optional.of(this.hidden), this.presence.online(this.staff, id(this.hidden)));
        assertEquals(Optional.of(this.hidden), this.presence.online(this.hidden, id(this.hidden)));
        assertEquals(Optional.of(this.hidden), this.presence.online(mock(ConsoleCommandSender.class), id(this.hidden)));
        assertTrue(this.presence.isVanished(id(this.hidden)));
    }

    @Test
    void othersAreOnlineForEverybody() {
        assertEquals(Optional.of(this.guest), this.presence.online(this.hidden, id(this.guest)));
        assertEquals(Optional.of(this.guest), this.presence.online(this.guest, id(this.guest)));
    }

    @Test
    void whoCameBackVanishedWasLastSeenAtTheQuitBefore() {
        assertEquals(Optional.of(new LastSeen(LEAVE, false)), this.presence.lastSeen(id(this.staff), JOIN, LEAVE));
    }

    @Test
    void offlinePlayersKeepTheirQuit() {
        UUID away = UUID.randomUUID();
        assertEquals(Optional.of(new LastSeen(LEAVE, false)), this.presence.lastSeen(away, null, LEAVE));
        assertEquals(Optional.empty(), this.presence.online(this.staff, away));
    }

    @Test
    void theCountLeavesOutWhoIsHidden() {
        List<Player> all = List.of(this.hidden, this.guest, this.staff);
        assertEquals(1, this.presence.count(this.guest, all));
        assertEquals(3, this.presence.count(this.staff, all));
        assertEquals(3, this.presence.count(mock(ConsoleCommandSender.class), all));
    }
}
