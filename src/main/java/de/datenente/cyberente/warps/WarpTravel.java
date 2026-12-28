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

import de.datenente.cyberente.back.Teleports;
import de.datenente.cyberente.commands.teleport.TeleportWarmup;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.Arrival;
import java.util.Optional;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/** Brings players to a warp after a countdown, the same as for {@code /spawn}. */
final class WarpTravel {

    private final Messages messages;
    private final Warps warps;
    private final Teleports teleports;
    private final Arrival arrival;
    private final TeleportWarmup warmup;
    private final int warmupSeconds;

    WarpTravel(
            Messages messages,
            Warps warps,
            Teleports teleports,
            Arrival arrival,
            TeleportWarmup warmup,
            int warmupSeconds) {
        this.messages = messages;
        this.warps = warps;
        this.teleports = teleports;
        this.arrival = arrival;
        this.warmup = warmup;
        this.warmupSeconds = warmupSeconds;
    }

    /** On the player's thread. */
    void start(Player player, String name) {
        if (this.warps.find(name).isEmpty()) {
            this.messages.send(player, "warp.unknown", name);
            return;
        }
        this.warmup.start(
                player, TeleportWarmup.secondsFor(player, this.warmupSeconds), null, mover -> depart(mover, name));
    }

    /** Looks for a free place first: somebody may have built there. */
    private void depart(Player player, String name) {
        Warp warp = this.warps.find(name).orElse(null);
        // Deleted or its world unloaded during the countdown
        if (warp == null) {
            this.messages.send(player, "warp.unknown", name);
            return;
        }
        this.arrival.find(player, warp.place(), Arrival.Search.NEAR, free -> arrive(player, warp, free));
    }

    private void arrive(Player player, Warp warp, Optional<Location> free) {
        if (free.isEmpty()) {
            this.messages.send(player, "warp.blocked", warp.name());
            return;
        }
        this.teleports.start(player, free.get()).thenAccept(moved -> {
            if (moved) this.arrival.tell(player, "warp.arrived", warp.name());
        });
    }
}
