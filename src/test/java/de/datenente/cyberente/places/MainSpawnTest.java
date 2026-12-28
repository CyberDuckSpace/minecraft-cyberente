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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

class MainSpawnTest {

    static final Logger LOGGER = Logger.getLogger(MainSpawnTest.class.getName());

    @TempDir
    Path folder;

    private final World main = world("world", 10);
    private final World lobby = world("lobby", 20);
    private final World moon = world("moon", 30);
    private MockedStatic<Bukkit> bukkit;

    static World world(String name, int x) {
        World world = mock(World.class);
        when(world.getName()).thenReturn(name);
        when(world.getSpawnLocation()).thenAnswer(call -> new Location(world, x, 64, x, 90, 0));
        return world;
    }

    @BeforeEach
    void setUp() {
        this.bukkit = mockStatic(Bukkit.class);
        this.bukkit.when(Bukkit::getWorlds).thenReturn(List.of(this.main, this.lobby, this.moon));
        this.bukkit
                .when(() -> Bukkit.getWorld(anyString()))
                .thenAnswer(call -> Bukkit.getWorlds().stream()
                        .filter(world -> world.getName().equals(call.getArgument(0)))
                        .findFirst()
                        .orElse(null));
    }

    @AfterEach
    void tearDown() {
        this.bukkit.close();
    }

    private MainSpawn load() {
        return new MainSpawn(new PlacesFile(LOGGER, this.folder, Runnable::run));
    }

    @Test
    void withoutASetOneItIsTheSpawnOfTheHomeWorld() {
        MainSpawn spawn = load();
        assertEquals(new Location(this.main, 10.5, 64, 10.5, 90, 0), spawn.location());
        spawn.homeIn(() -> Optional.of(this.lobby));
        assertEquals(new Location(this.lobby, 20.5, 64, 20.5, 90, 0), spawn.location());
        spawn.homeIn(Optional::empty);
        assertEquals(this.main, spawn.homeWorld());
    }

    @Test
    void itMovesIntoAnyWorldAndStaysThereAfterARestart() {
        Location place = new Location(this.moon, 1.2, 70, 3.4, 45, 10);
        load().move(place);
        verify(this.moon).setSpawnLocation(place);

        MainSpawn spawn = load();
        spawn.homeIn(() -> Optional.of(this.lobby));
        assertEquals(place, spawn.location());
    }

    @Test
    void withoutItsWorldItIsTheHomeAgain() {
        MainSpawn spawn = load();
        spawn.move(new Location(this.moon, 1, 70, 3));
        this.bukkit.when(Bukkit::getWorlds).thenReturn(List.of(this.main));
        assertEquals(this.main, spawn.location().getWorld());
    }
}
