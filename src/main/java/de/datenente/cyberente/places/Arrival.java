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
package de.datenente.cyberente.places;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

/** Looks for a free place before a teleport, as somebody may have built there meanwhile; loads the chunks for it. */
public final class Arrival {

    private static final int CHUNK_BITS = 4;

    /** How often the chunks are loaded again if they are gone. */
    private static final int ATTEMPTS = 3;

    /** Where a free place may be. */
    public enum Search {
        /** At the place or right beside it. */
        NEAR,
        /** Also on the ground below or on the water, for places where nobody had to stand. */
        ALSO_BELOW
    }

    private final TaskScheduler scheduler;
    private final Messages messages;

    public Arrival(TaskScheduler scheduler, Messages messages) {
        this.scheduler = scheduler;
        this.messages = messages;
    }

    /** @param next gets the free place, on the player's thread */
    public void find(Player player, Location place, Search search, Consumer<Optional<Location>> next) {
        find(player, place, search, next, ATTEMPTS);
    }

    private void find(Player player, Location place, Search search, Consumer<Optional<Location>> next, int attempts) {
        World world = place.getWorld();
        int minX = place.getBlockX() - SafePlace.REACH >> CHUNK_BITS;
        int minZ = place.getBlockZ() - SafePlace.REACH >> CHUNK_BITS;
        int maxX = place.getBlockX() + SafePlace.REACH >> CHUNK_BITS;
        int maxZ = place.getBlockZ() + SafePlace.REACH >> CHUNK_BITS;
        Runnable look = () -> {
            // Chunks somebody has just left can unload before this runs, and then no place looks free
            if (attempts > 1 && !areLoaded(world, minX, minZ, maxX, maxZ)) {
                find(player, place, search, next, attempts - 1);
                return;
            }
            Optional<Location> free = freePlace(place, search);
            this.scheduler.runOn(player, () -> next.accept(free), null);
        };
        world.getChunksAtAsync(minX, minZ, maxX, maxZ, true, () -> this.scheduler.runAt(place, look));
    }

    private static boolean areLoaded(World world, int minX, int minZ, int maxX, int maxZ) {
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (!world.isChunkLoaded(x, z)) return false;
            }
        }
        return true;
    }

    private static Optional<Location> freePlace(Location place, Search search) {
        return switch (search) {
            case NEAR -> SafePlace.near(place);
            case ALSO_BELOW ->
                SafePlace.nearOrBelow(
                                place, place.getBlockY() - place.getWorld().getMinHeight())
                        .or(() -> SafePlace.onWater(place));
        };
    }

    /** From any thread; nothing if the player is gone. */
    public void tell(Player player, String key, Object... replacements) {
        this.scheduler.runOn(player, () -> this.messages.send(player, key, replacements), null);
    }
}
