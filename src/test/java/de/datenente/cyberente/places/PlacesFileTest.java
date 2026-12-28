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

import de.datenente.cyberente.places.PlacesObject.SavedWarp;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlacesFileTest {

    static final Logger LOGGER = Logger.getLogger(PlacesFileTest.class.getName());

    @TempDir
    Path folder;

    PlacesFile load() {
        return new PlacesFile(LOGGER, this.folder, Runnable::run);
    }

    @Test
    void everythingSurvivesARestart() {
        SavedPlace place = new SavedPlace("world", 1.5, 64, -2.5, 90, 10);
        PlacesFile file = load();
        assertTrue(file.spawn().isEmpty());
        file.setSpawn(place);
        file.putWarp("farm", new SavedWarp(place, "minecraft:wheat"));
        file.putWarp("alt", new SavedWarp(place, null));

        PlacesFile again = load();
        assertEquals(place, again.spawn().orElseThrow());
        assertEquals(List.of("alt", "farm"), List.copyOf(again.warps().keySet()));
        assertEquals("minecraft:wheat", again.warps().get("farm").icon());

        assertTrue(again.removeWarp("alt"));
        assertFalse(again.removeWarp("alt"));
        assertEquals(List.of("farm"), List.copyOf(load().warps().keySet()));
    }

    @Test
    void entriesWithoutAPlaceAreSkipped() throws IOException {
        Files.writeString(
                this.folder.resolve(PlacesFile.FILE_NAME),
                "{\"warps\": {\"leer\": null, \"halb\": {\"icon\": \"minecraft:stone\"}}}",
                StandardCharsets.UTF_8);
        assertTrue(load().warps().isEmpty());
        Files.writeString(this.folder.resolve(PlacesFile.FILE_NAME), "{\"warps\": null}", StandardCharsets.UTF_8);
        assertTrue(load().warps().isEmpty());
    }
}
