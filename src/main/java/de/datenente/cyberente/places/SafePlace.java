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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

/** Finds room for a player: air to stand in and a floor below. On the thread of the region, with its chunks loaded. */
public final class SafePlace {

    /** How far away a free place may be, sideways. */
    public static final int REACH = 3;

    private static final int HEIGHT_REACH = 2;

    private static final double HALF_WIDTH = 0.3;
    private static final double HEIGHT = 1.8;

    /** Touching the floor or a wall is not standing in it. */
    private static final double TOLERANCE = 0.01;

    /** A floor this far below is one: stairs, slabs, or a short fall. */
    private static final double FLOOR_DEPTH = 0.6;

    /** How deep the feet of a swimmer are, the head is in the air. */
    private static final double SWIMMING_DEPTH = 0.9;

    private static final Set<Material> HARMFUL = EnumSet.of(
            Material.LAVA,
            Material.FIRE,
            Material.SOUL_FIRE,
            Material.CAMPFIRE,
            Material.SOUL_CAMPFIRE,
            Material.MAGMA_BLOCK,
            Material.CACTUS,
            Material.SWEET_BERRY_BUSH,
            Material.WITHER_ROSE,
            Material.POWDER_SNOW);

    /** From the middle of the block, the nearest first. */
    private static final List<Vector> AROUND = around();

    private SafePlace() {}

    /** The place itself if it is free, otherwise the nearest free one. */
    public static Optional<Location> near(Location place) {
        if (isSafe(place)) return Optional.of(place);
        Location middle = place.toCenterLocation();
        middle.setY(place.getBlockY());
        return AROUND.stream()
                .map(offset -> middle.clone().add(offset))
                .filter(SafePlace::isSafe)
                .findFirst();
    }

    /**
     * Like {@link #near}, otherwise the ground straight below, as long as there is nothing but air on the way: not a
     * cave below a lake of lava.
     */
    public static Optional<Location> nearOrBelow(Location place, int depth) {
        return near(place)
                .or(() -> IntStream.rangeClosed(1, depth)
                        .mapToObj(down -> place.clone().subtract(0, down, 0))
                        .takeWhile(below -> below.getBlock().isEmpty())
                        .filter(SafePlace::isSafe)
                        .findFirst());
    }

    /** The surface of the water at the place or below it, to swim there. */
    public static Optional<Location> onWater(Location place) {
        World world = place.getWorld();
        Location water = place.clone();
        while (water.getBlockY() > world.getMinHeight() && water.getBlock().isEmpty()) water.subtract(0, 1, 0);
        if (water.getBlock().getType() != Material.WATER) return Optional.empty();
        while (water.getBlockY() < world.getMaxHeight() && water.getBlock().getType() == Material.WATER) {
            water.add(0, 1, 0);
        }
        // Under ice or a ship there is no air
        if (!water.getBlock().isEmpty()) return Optional.empty();
        water.setY(water.getBlockY() - SWIMMING_DEPTH);
        return Optional.of(water);
    }

    public static boolean isSafe(Location place) {
        World world = place.getWorld();
        Vector feet = place.toVector();
        BoundingBox body = box(feet, TOLERANCE, HEIGHT);
        BoundingBox floor = box(feet, -FLOOR_DEPTH, -TOLERANCE);
        if (world.hasCollisionsIn(body) || !world.hasCollisionsIn(floor)) return false;
        for (int up = -1; up <= 1; up++) {
            if (HARMFUL.contains(place.clone().add(0, up, 0).getBlock().getType())) return false;
        }
        return true;
    }

    private static BoundingBox box(Vector feet, double from, double to) {
        double side = HALF_WIDTH - TOLERANCE;
        return new BoundingBox(
                feet.getX() - side,
                feet.getY() + from,
                feet.getZ() - side,
                feet.getX() + side,
                feet.getY() + to,
                feet.getZ() + side);
    }

    private static List<Vector> around() {
        List<Vector> offsets = new ArrayList<>();
        for (int x = -REACH; x <= REACH; x++) {
            for (int y = -HEIGHT_REACH; y <= HEIGHT_REACH; y++) {
                for (int z = -REACH; z <= REACH; z++) offsets.add(new Vector(x, y, z));
            }
        }
        offsets.sort(Comparator.comparingDouble(Vector::lengthSquared));
        return List.copyOf(offsets);
    }
}
