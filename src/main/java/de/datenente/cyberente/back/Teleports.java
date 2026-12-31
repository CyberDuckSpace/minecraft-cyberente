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

import de.datenente.cyberente.places.SavedPlace;
import de.datenente.cyberente.travel.TravelFade;
import java.util.concurrent.CompletableFuture;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;

/**
 * Teleports of all commands go through here: it remembers where the player was, for {@code /back}. Not by the event of the
 * teleport, which Folia does not have and which also comes for ships and falls.
 */
public final class Teleports implements Listener {

    private final LastPlaces places = new LastPlaces();
    private final TravelFade fade;

    public Teleports(TravelFade fade) {
        this.fade = fade;
    }

    /** For other plugins this is a teleport of a plugin. On the player's thread. */
    public CompletableFuture<Boolean> start(Player player, Location target) {
        return start(player, target, TeleportCause.PLUGIN);
    }

    /**
     * On the player's thread. A long way starts a moment later, once it is dark ({@link TravelFade}).
     *
     * @return false if somebody forbids it or he cannot travel any more
     */
    public CompletableFuture<Boolean> start(Player player, Location target, TeleportCause cause) {
        return this.fade.depart(player, target, () -> teleport(player, target, cause));
    }

    private CompletableFuture<Boolean> teleport(Player player, Location target, TeleportCause cause) {
        SavedPlace origin = SavedPlace.of(player.getLocation());
        // Folia refuses whoever rides something; Paper would make him get off itself
        if (player.isInsideVehicle()) player.leaveVehicle();
        return player.teleportAsync(target, cause).thenApply(moved -> {
            if (moved) this.places.remember(player.getUniqueId(), BackKind.TELEPORT, origin);
            return moved;
        });
    }

    LastPlaces places() {
        return this.places;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        this.places.remember(player.getUniqueId(), BackKind.DEATH, SavedPlace.of(player.getLocation()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        this.places.forget(event.getPlayer().getUniqueId());
    }
}
