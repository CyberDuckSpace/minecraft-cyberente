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

import java.util.Optional;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

/**
 * The one spawn of the server, where {@code /spawn} leads from every world: the place set with {@code /setspawn}, otherwise
 * the spawn of the home world. That is the main world, unless another plugin names one ({@link #homeIn}).
 */
public final class MainSpawn {

    private static final double BLOCK_CENTER = 0.5;

    private final PlacesFile file;

    private volatile Supplier<Optional<World>> home = Optional::empty;

    public MainSpawn(PlacesFile file) {
        this.file = file;
    }

    /**
     * For plugins with an own home world, for example a lobby.
     *
     * @param home asked every time, on the global region; empty for the main world
     */
    public void homeIn(Supplier<Optional<World>> home) {
        this.home = home;
    }

    /** Where players belong who have no other place. On the global region. */
    public World homeWorld() {
        return this.home.get().orElseGet(() -> Bukkit.getWorlds().getFirst());
    }

    /** Where {@code /spawn} leads now. On the global region. */
    public Location location() {
        // The world of the saved place may not be loaded
        return this.file.spawn().flatMap(SavedPlace::location).orElseGet(() -> spawnOf(homeWorld()));
    }

    /** Moves the spawn, also into another world. The spawn of that world moves along. On the global region. */
    public void move(Location location) {
        location.getWorld().setSpawnLocation(location);
        this.file.setSpawn(SavedPlace.of(location));
    }

    /** The middle of the spawn block, with the view direction as set. */
    private static Location spawnOf(World world) {
        Location spawn = world.getSpawnLocation();
        spawn.set(spawn.getBlockX() + BLOCK_CENTER, spawn.getY(), spawn.getBlockZ() + BLOCK_CENTER);
        return spawn;
    }
}
