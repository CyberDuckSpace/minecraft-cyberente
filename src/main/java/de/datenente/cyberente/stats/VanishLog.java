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

import de.datenente.cyberente.staff.Vanish;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Stores what the others may know of vanished players, so that it also holds after they left or the server stopped.
 * Written at once with every change, because a stop fires no quit; the quit writes it again in case the database was
 * away.
 */
public final class VanishLog implements Listener {

    private final Vanish vanish;
    private final VanishTables tables;
    private final Map<UUID, Instant> joined = new ConcurrentHashMap<>();

    public VanishLog(Vanish vanish, VanishTables tables) {
        this.vanish = vanish;
        this.tables = tables;
        vanish.onTurn(tables::turned);
    }

    /** After {@link Vanish} knows whether he is vanished. */
    @EventHandler
    public void onJoin(PlayerJoinEvent joinEvent) {
        UUID player = joinEvent.getPlayer().getUniqueId();
        this.joined.put(player, Instant.now());
        this.save(player);
    }

    /** Before {@link Vanish} forgets him. */
    @EventHandler
    public void onQuit(PlayerQuitEvent quitEvent) {
        UUID player = quitEvent.getPlayer().getUniqueId();
        this.save(player);
        this.joined.remove(player);
    }

    private void save(UUID player) {
        boolean vanished = this.vanish.isVanished(player);
        Instant turned = this.vanish.turnedAt(player).orElse(null);
        Instant join = this.joined.get(player);
        if (turned != null) this.tables.turned(player, vanished, turned);
        else if (join == null) return;
        else if (vanished) this.tables.joinedVanished(player, join);
        else this.tables.joinedVisibly(player, join);
    }
}
