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
package de.datenente.cyberente.features;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.datenente.cyberente.settings.FeatureKeys;
import de.datenente.cyberente.settings.PluginConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FeatureTest {

    static final Logger LOGGER = Logger.getLogger(FeatureTest.class.getName());

    private static final Set<Feature> OFF = Set.of(
            Feature.CHEAT_BLOCK,
            Feature.WARPS,
            Feature.BACK_TELEPORT,
            Feature.BACK_DEATH,
            Feature.STAFF_MARKS,
            Feature.FRIENDS);

    @TempDir
    Path folder;

    Switches<Feature> load() {
        return new Switches<>(Feature.class, new PluginConfig(LOGGER, this.folder));
    }

    String written() throws IOException {
        return Files.readString(file(), StandardCharsets.UTF_8);
    }

    Path file() {
        return this.folder.resolve(PluginConfig.FILE_NAME);
    }

    @Test
    void onlyWhatIsNotWantedEverywhereIsOffByDefault() throws IOException {
        Switches<Feature> features = load();
        for (Feature feature : Feature.values()) {
            assertEquals(!OFF.contains(feature), features.isOn(feature), feature.id());
            assertTrue(
                    FeatureKeys.read(JsonParser.parseString(written()).getAsJsonObject(), feature)
                            .isPresent(),
                    written());
        }
    }

    /** The file of 3.11.0 and before knows two switches. */
    @Test
    void anExistingFileKeepsItsSwitchesAndGetsTheOthers() throws IOException {
        Files.writeString(
                file(),
                "{\"configVersion\": 1, \"features\": {\"cheatBlock\": true, \"deathMessages\": false, \"later\": false}}");
        Switches<Feature> features = load();
        assertTrue(features.isOn(Feature.CHEAT_BLOCK));
        assertFalse(features.isOn(Feature.DEATH_MESSAGES));
        assertTrue(features.isOn(Feature.HOMES));
        assertFalse(features.isOn(Feature.WARPS), "new and off");
        assertFalse(written().contains("later"), "unknown names are dropped: " + written());
    }

    @Test
    void switchesWithValuesAreInTheirSection() throws IOException {
        Switches<Feature> features = load();
        assertTrue(features.set(Feature.HOMES, false));
        assertTrue(features.set(Feature.BACK_DEATH, true));

        JsonObject root = JsonParser.parseString(written()).getAsJsonObject();
        assertFalse(root.getAsJsonObject("homes").get("enabled").getAsBoolean());
        assertTrue(root.getAsJsonObject("back").get("afterDeath").getAsBoolean());
        assertFalse(root.has("backDeath"));
        assertFalse(load().isOn(Feature.HOMES));
        assertEquals(3, new PluginConfig(LOGGER, this.folder).getMaxHomes(), "the values of the section stay");
    }

    @Test
    void aSwitchIsSavedWithoutTouchingOtherEditsInTheFile() throws IOException {
        Switches<Feature> features = load();
        Files.writeString(file(), written().replace("\"max\": 3", "\"max\": 7"));
        List<Boolean> changes = new ArrayList<>();
        features.onChange(Feature.AFK, changes::add);

        assertTrue(features.set(Feature.AFK, false));
        assertFalse(features.set(Feature.AFK, false), "already off");
        assertEquals(List.of(false), changes);

        assertFalse(load().isOn(Feature.AFK));
        assertEquals(7, new PluginConfig(LOGGER, this.folder).getMaxHomes());
    }

    /** Friends and the blindness were in the core before. */
    @Test
    void switchesOfTheCoreAreKept() throws IOException {
        assertTrue(new PluginConfig(LOGGER, this.folder).takeSwitches(Map.of("friends", true, "blindness", false)));
        assertTrue(load().isOn(Feature.FRIENDS));
        assertFalse(load().isOn(Feature.BLINDNESS));

        PluginConfig config = new PluginConfig(LOGGER, this.folder);
        Files.writeString(file(), "{ broken");
        assertFalse(config.takeSwitches(Map.of("friends", true)), "the core has to keep it");
    }

    @Test
    void aBrokenFileIsNotOverwritten() throws IOException {
        Switches<Feature> features = load();
        Files.writeString(file(), "{ broken");
        assertTrue(features.set(Feature.AFK, false));
        assertFalse(features.isOn(Feature.AFK));
        assertEquals("{ broken", written());
    }

    @Test
    void wordsForCommandsAreSnakeCaseAndUnique() {
        Switches<Feature> features = load();
        assertEquals(Feature.values().length, new HashSet<>(features.words()).size());
        for (String word : features.words()) assertTrue(word.matches("[a-z]+(_[a-z]+)*"), word);
        assertEquals(Feature.DAY_NIGHT, features.find("dayNight").orElseThrow());
        assertTrue(features.find("moon").isEmpty());
    }
}
