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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.util.BoundingBox;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SafePlaceTest {

    private static final int FLOOR = 63;

    /** Stone up to the floor, air above, and what a test changes. */
    private final Map<Location, Material> blocks = new HashMap<>();

    private final World world = mock(World.class);

    @BeforeEach
    void setUp() {
        when(this.world.getBlockAt(any(Location.class))).thenAnswer(call -> {
            Block block = mock(Block.class);
            Material type = type(call.getArgument(0));
            when(block.getType()).thenReturn(type);
            when(block.isEmpty()).thenReturn(type == Material.AIR);
            return block;
        });
        when(this.world.hasCollisionsIn(any(BoundingBox.class))).thenAnswer(call -> collides(call.getArgument(0)));
    }

    private Material type(Location place) {
        Material changed = this.blocks.get(place.toBlockLocation());
        if (changed != null) return changed;
        return place.getBlockY() <= FLOOR ? Material.STONE : Material.AIR;
    }

    private boolean collides(BoundingBox box) {
        for (double x = Math.floor(box.getMinX()); x < box.getMaxX(); x++) {
            for (double y = Math.floor(box.getMinY()); y < box.getMaxY(); y++) {
                for (double z = Math.floor(box.getMinZ()); z < box.getMaxZ(); z++) {
                    Material type = type(at(x, y, z));
                    if (type != Material.AIR && type != Material.LAVA) return true;
                }
            }
        }
        return false;
    }

    private Location at(double x, double y, double z) {
        return new Location(this.world, x, y, z);
    }

    @Test
    void aFreePlaceStaysExactly() {
        Location place = new Location(this.world, 0.3, 64, 0.8, 90, 5);
        assertEquals(place, SafePlace.near(place).orElseThrow());
    }

    @Test
    void besideABlockSomebodyPutThere() {
        this.blocks.put(at(0, 65, 0), Material.STONE);
        Location place = new Location(this.world, 0.5, 64, 0.5, 90, 5);
        Location free = SafePlace.near(place).orElseThrow();
        assertEquals(1, free.distance(place), 0.01);
        assertEquals(64, free.getY());
        assertEquals(90, free.getYaw());
    }

    @Test
    void onTheGroundBelowAFlyingPlayer() {
        assertEquals(
                at(0.5, 64, 0.5), SafePlace.nearOrBelow(at(0.5, 90, 0.5), 64).orElseThrow());
        assertTrue(SafePlace.nearOrBelow(at(0.5, 90, 0.5), 10).isEmpty(), "too deep");
        this.blocks.put(at(0, 80, 0), Material.LAVA);
        assertTrue(SafePlace.nearOrBelow(at(0.5, 90, 0.5), 64).isEmpty(), "lava on the way");
    }

    @Test
    void lavaAndHolesAreNotSafe() {
        this.blocks.put(at(0, 64, 0), Material.LAVA);
        assertFalse(SafePlace.isSafe(at(0.5, 64, 0.5)));
        assertFalse(SafePlace.isSafe(at(5.5, 66, 5.5)), "in the air");
        assertTrue(SafePlace.isSafe(at(5.5, 64, 5.5)));
        assertTrue(SafePlace.near(at(0.5, 90, 0.5)).isEmpty());
    }
}
