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
package de.datenente.cyberente.deathskull;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.deathskull.StoredSkull.Claim;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

class StoredSkullTest {

    private static final long NOW = 1_800_000_000_000L;
    private static final UUID OWNER = UUID.randomUUID();

    @TempDir
    Path folder;

    private static StoredSkull skull(UUID owner, Long diedAt) {
        return new StoredSkull("items", 3, 0.5f, owner, diedAt, List.of(4, -1), true, null);
    }

    private SkullFiles files() {
        return new SkullFiles(this.folder, Logger.getAnonymousLogger());
    }

    @Test
    void belongsToTheOwnerForHalfAnHour() {
        assertEquals(Duration.ofMinutes(30), skull(OWNER, NOW).protection(NOW));
        assertEquals(Duration.ofMillis(1), skull(OWNER, NOW).protection(NOW + 30 * 60_000 - 1));
        assertFalse(skull(OWNER, NOW).protection(NOW + 30 * 60_000).isPositive());
        // The clock went back
        assertEquals(Duration.ofMinutes(30), skull(OWNER, NOW).protection(NOW - 999_999_999));
        assertFalse(skull(null, null).protection(NOW).isPositive());
    }

    @Test
    void minutesAreRoundedUp() {
        assertEquals(1, DeathSkulls.minutes(Duration.ofMillis(1)));
        assertEquals(1, DeathSkulls.minutes(Duration.ofMinutes(1)));
        assertEquals(2, DeathSkulls.minutes(Duration.ofMinutes(1).plusMillis(1)));
        assertEquals(30, DeathSkulls.minutes(StoredSkull.PROTECTION));
    }

    @Test
    void readsWhatItHasWritten() {
        Path file = this.folder.resolve("deathskulls/world_1_2_3.json");
        StoredSkull skull = skull(OWNER, NOW).claimedBy(new Claim(OWNER, UUID.randomUUID()));
        assertTrue(files().write(file, skull));
        assertEquals(skull, files().read(file).orElseThrow());
        assertEquals(List.of(file), files().all());
        files().delete(file);
        assertTrue(files().all().isEmpty());
    }

    @Test
    void readsHeadsFromBefore() throws Exception {
        World world = Mockito.mock(World.class);
        Mockito.when(world.getName()).thenReturn("world_nether");
        Location place = new Location(world, -1.5, 64, 7);
        Files.createDirectories(this.folder.resolve("deathskulls"));
        Files.writeString(
                this.folder.resolve("deathskulls/world_nether_-2_64_7.json"),
                "{\"base64\": \"paper:abc\", \"level\": 7, \"xp\": 0.25}");
        StoredSkull skull = files().read(place).orElseThrow();
        assertEquals("paper:abc", skull.base64());
        assertEquals(7, skull.levels());
        assertEquals(DropSlots.NONE, skull.slot(0));
        assertFalse(skull.isShared());
        assertFalse(skull.protection(NOW).isPositive());
    }

    @Test
    void spawnProtectionIsASquare() {
        Location spawn = new Location(null, 0, 64, 0);
        assertTrue(DiggingRules.isNear(spawn, 16, new Location(null, 16, 0, -16)));
        assertFalse(DiggingRules.isNear(spawn, 16, new Location(null, 17, 64, 0)));
        assertFalse(DiggingRules.isNear(spawn, 0, spawn));
    }
}
