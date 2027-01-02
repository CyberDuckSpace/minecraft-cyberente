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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.places.PlacesFile;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

class WarpsTest {

    static final Logger LOGGER = Logger.getLogger(WarpsTest.class.getName());

    @TempDir
    Path folder;

    private final World world = mock(World.class);
    private final Location here = new Location(this.world, 1.5, 64, 2.5);
    private MockedStatic<Bukkit> bukkit;
    private Warps warps;

    /** Where the fixed warp is. */
    private Optional<Location> station = Optional.empty();

    @BeforeEach
    void setUp() {
        when(this.world.getName()).thenReturn("world");
        this.bukkit = mockStatic(Bukkit.class);
        this.bukkit.when(() -> Bukkit.getWorld("world")).thenReturn(this.world);
        this.warps = new Warps(new PlacesFile(LOGGER, this.folder, Runnable::run));
    }

    @AfterEach
    void tearDown() {
        this.bukkit.close();
    }

    private List<String> ids() {
        return this.warps.all().stream().map(Warp::id).toList();
    }

    @Test
    void ownWarpsAreFoundIgnoringCaseAndCanBeMovedAndDeleted() {
        this.warps.set("Farm", this.here, null);
        assertEquals(this.here, this.warps.find("fARM").orElseThrow().place());
        assertEquals(Warps.DEFAULT_ICON, this.warps.find("farm").orElseThrow().icon());
        Location there = this.here.clone().add(5, 0, 0);
        this.warps.set("farm", there, null);
        assertEquals(List.of("farm"), ids());
        assertEquals(there, this.warps.find("farm").orElseThrow().place());
        assertTrue(this.warps.delete("FARM"));
        assertFalse(this.warps.delete("farm"));
        assertTrue(ids().isEmpty());
    }

    @Test
    void aWarpWaitsForItsWorldAndCanStillBeDeleted() {
        this.warps.set("farm", this.here, null);
        this.bukkit.when(() -> Bukkit.getWorld("world")).thenReturn(null);
        assertTrue(this.warps.all().isEmpty());
        assertEquals(List.of("farm"), this.warps.ownNames());
        assertTrue(this.warps.delete("farm"));
    }

    @Test
    void aFixedWarpComesFirstAndHidesAnOwnOne() {
        this.warps.set("station", this.here, null);
        this.warps.set("alt", this.here, null);
        this.warps.add(new FixedWarp("station", Component.text("Station"), Material.BEACON, () -> this.station));
        assertTrue(this.warps.isFixed("Station"));
        assertEquals(List.of("alt"), ids(), "not built yet");
        this.station = Optional.of(this.here.clone().add(0, 10, 0));
        assertEquals(List.of("station", "alt"), ids());
        assertEquals(74, this.warps.find("station").orElseThrow().place().getY());
    }

    @Test
    void aWarpForSomeIsNoneForOthers() {
        Player friend = mock(Player.class);
        Player stranger = mock(Player.class);
        this.warps.add(new FixedWarp("geheim", Component.text("Geheim"), Material.BEACON, () -> Optional.of(this.here))
                .onlyFor(friend::equals));
        assertTrue(this.warps.findFor(friend, "Geheim").isPresent());
        assertTrue(this.warps.findFor(stranger, "geheim").isEmpty());
        assertTrue(this.warps.allFor(stranger).isEmpty());
        assertTrue(this.warps.find("geheim").isPresent(), "for NPCs");
    }

    @Test
    void namesAreLikeThoseOfHomes() {
        assertTrue(Warps.isValidName("Höhle_2-b"));
        for (String name : List.of("", "<red>", "zwei worte", "x".repeat(33))) {
            assertFalse(Warps.isValidName(name), name);
        }
        assertThrows(
                IllegalArgumentException.class,
                () -> new FixedWarp("Station", Component.text("Station"), Material.BEACON, Optional::empty));
    }
}
