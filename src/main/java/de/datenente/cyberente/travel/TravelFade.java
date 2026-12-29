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
package de.datenente.cyberente.travel;

import de.datenente.cyberente.scheduler.TaskHandle;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jspecify.annotations.Nullable;

/**
 * Lets it get dark a moment before a player travels, see {@link TravelBlindness}. For everything that moves a player itself:
 *
 * <pre>{@code
 * services.getTravelFade().depart(player, target, () -> player.teleportAsync(target));
 * }</pre>
 */
public final class TravelFade implements Listener {

    /** The client needs a moment to go dark. */
    static final long LEAD_TICKS = 10;

    /** Shorter than the effect, so it stays dark while the chunks of the target are loading. */
    static final long RENEW_TICKS = 5;

    /** Nobody stays blind because a journey never ends. */
    private static final int MAX_RENEWALS = 60;

    /** Somebody who waits for the dark. */
    private record Departure(@Nullable Entity vehicle, CompletableFuture<Boolean> arrived) {}

    private final TaskScheduler scheduler;
    private final TravelBlindness blindness;
    private final Map<UUID, Departure> waiting = new ConcurrentHashMap<>();

    public TravelFade(TaskScheduler scheduler, TravelBlindness blindness) {
        this.scheduler = scheduler;
        this.blindness = blindness;
    }

    /**
     * Makes the player blind and starts the journey shortly after; at once if he does not want that or the way is short. A new
     * departure replaces one that still waits.
     *
     * @param target only to see whether it is far
     * @param journey runs on the player's thread and says whether he arrived
     * @return always completes; false if he left, died or got into a vehicle meanwhile, or departed anew. From any thread
     */
    public CompletableFuture<Boolean> depart(
            Player player, Location target, Supplier<CompletableFuture<Boolean>> journey) {
        cancel(player);
        if (!this.blindness.isOn(player) || !TravelBlindness.isTravel(player.getLocation(), target)) {
            return journey.get();
        }
        Departure departure = new Departure(player.getVehicle(), new CompletableFuture<>());
        this.waiting.put(player.getUniqueId(), departure);
        this.blindness.blind(player);
        Runnable gone = () -> cancel(player, departure);
        TaskHandle task = this.scheduler.runOnLater(player, () -> travel(player, departure, journey), gone, LEAD_TICKS);
        if (task == null) gone.run();
        return departure.arrived();
    }

    private void travel(Player player, Departure departure, Supplier<CompletableFuture<Boolean>> journey) {
        // Replaced or cancelled meanwhile
        if (!this.waiting.remove(player.getUniqueId(), departure)) return;
        Entity vehicle = player.getVehicle();
        boolean gotIn = vehicle != null && !vehicle.equals(departure.vehicle());
        if (!player.isConnected() || player.isDead() || gotIn) {
            departure.arrived().complete(false);
            return;
        }
        stayDark(player, departure.arrived());
        try {
            journey.get().whenComplete((moved, problem) -> {
                boolean arrived = problem == null && Boolean.TRUE.equals(moved);
                // Folia has no event for it
                if (arrived) this.scheduler.runOn(player, () -> this.blindness.blind(player), null);
                if (problem == null) departure.arrived().complete(arrived);
                else departure.arrived().completeExceptionally(problem);
            });
        } catch (RuntimeException ex) {
            departure.arrived().completeExceptionally(ex);
        }
    }

    private void stayDark(Player player, CompletableFuture<Boolean> arrived) {
        this.blindness.blind(player);
        int[] renewals = {0};
        this.scheduler.runOnTimer(
                player,
                timer -> {
                    if (arrived.isDone() || ++renewals[0] > MAX_RENEWALS) timer.cancel();
                    else this.blindness.blind(player);
                },
                null,
                RENEW_TICKS,
                RENEW_TICKS);
    }

    // region Cancelled
    private void cancel(Player player) {
        Departure departure = this.waiting.get(player.getUniqueId());
        if (departure != null) cancel(player, departure);
    }

    private void cancel(Player player, Departure departure) {
        if (this.waiting.remove(player.getUniqueId(), departure))
            departure.arrived().complete(false);
    }

    /** He may be alive again before the journey starts. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        cancel(event.getEntity());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        cancel(event.getPlayer());
    }

    /** Nobody travels any more. */
    public void stop() {
        List<Departure> left = List.copyOf(this.waiting.values());
        this.waiting.clear();
        left.forEach(departure -> departure.arrived().complete(false));
    }
    // endregion
}
