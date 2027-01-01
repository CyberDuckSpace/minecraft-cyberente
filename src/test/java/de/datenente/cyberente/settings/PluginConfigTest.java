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
package de.datenente.cyberente.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.datenente.cyberente.configuration.WorldsConfig;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.utils.worlds.WorldTypes;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PluginConfigTest {

    static final Logger LOGGER = Logger.getLogger(PluginConfigTest.class.getName());

    static void write(Path folder, String file, String json) throws IOException {
        Files.writeString(folder.resolve(file), json, StandardCharsets.UTF_8);
    }

    static JsonObject written(Path folder) throws IOException {
        return JsonParser.parseString(Files.readString(folder.resolve(PluginConfig.FILE_NAME), StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    @Test
    void newFileHasAllKeysWithTheOldBuiltInValues(@TempDir Path folder) throws IOException {
        PluginConfig config = new PluginConfig(LOGGER, folder);

        JsonObject json = written(folder);
        assertEquals(PluginConfig.CONFIG_VERSION, json.get("configVersion").getAsInt());
        for (String section : new String[] {
            "homes", "afk", "chatImage", "signs", "dropChest", "stats", "tpa", "spawn", "vanish", "back", "death"
        }) {
            assertTrue(json.get(section).isJsonObject(), section);
        }
        assertFalse(json.has("flags"), "a new installation has no limits of flags");
        assertFalse(json.has("features"), "nor the switches of layout 1");
        assertFalse(config.isOn(Feature.CHEAT_BLOCK));
        assertTrue(config.isOn(Feature.DEATH_MESSAGES));
        assertEquals(3, config.getMaxHomes());
        assertEquals(300, config.getAfkTimeoutSeconds());
        assertEquals(30, config.getChatImageCooldownSeconds());
        assertEquals(60, config.getChatImageMaxWidth());
        assertEquals(40, config.getChatImageMaxHeight());
        assertEquals(5, config.getSignRange());
        assertEquals(10, config.getDropChestRange());
        assertEquals(10, config.getStatsTopLimit());
        assertEquals(60, config.getTpaTimeoutSeconds());
        assertEquals(10, config.getTpaCooldownSeconds());
        assertEquals(3, config.getTpaWarmupSeconds());
        assertEquals(3, config.getSpawnWarmupSeconds());
        assertFalse(config.isVanishItemPickup());
        assertTrue(config.isVanishSilentContainers());
        assertTrue(config.isVanishGlow());
    }

    @Test
    void theLiveFileOfLayoutOneKeepsEveryValue(@TempDir Path folder) throws IOException {
        write(folder, PluginConfig.FILE_NAME, ConfigLayouts.LIVE_V1);

        PluginConfig config = new PluginConfig(LOGGER, folder);

        JsonObject expected = ConfigLayouts.parse(ConfigLayouts.LIVE_V2);
        assertEquals(expected, written(folder));
        assertEquals(List.copyOf(expected.keySet()), List.copyOf(written(folder).keySet()), "order of the keys");
        assertTrue(config.isOn(Feature.BACK_DEATH));
        assertFalse(config.isOn(Feature.PLAYER));
        assertFalse(config.isOn(Feature.CHAT_IMAGE));
        assertTrue(config.isOn(Feature.SIGNS));
        assertEquals(3, config.getMaxHomes());
        assertEquals(5, config.getSignRange());
        assertEquals(60, config.getTpaTimeoutSeconds());
        assertEquals(3, config.getSpawnWarmupSeconds());
    }

    @Test
    void aFileOfLayoutTwoStaysAsItIs(@TempDir Path folder) throws IOException {
        String file = ConfigLayouts.LIVE_V2.replace("\"max\": 3", "\"max\": 7").replace("\"range\": 5", "\"range\": 2");
        write(folder, PluginConfig.FILE_NAME, file);

        PluginConfig config = new PluginConfig(LOGGER, folder);

        assertEquals(ConfigLayouts.parse(file), written(folder));
        assertEquals(7, config.getMaxHomes());
        assertEquals(2, config.getSignRange());
    }

    /** The recipes are in CyberEnte-Space now. */
    @Test
    void theSwitchOfTheRecipesIsGone(@TempDir Path folder) throws IOException {
        String file = ConfigLayouts.LIVE_V2.replace("\"player\": false,", "\"player\": false, \"recipes\": false,");
        write(folder, PluginConfig.FILE_NAME, file);

        PluginConfig config = new PluginConfig(LOGGER, folder);

        assertEquals(ConfigLayouts.parse(ConfigLayouts.LIVE_V2), written(folder), "only this key is gone");
        assertFalse(config.isOn(Feature.PLAYER));
        try (Stream<Path> files = Files.list(folder)) {
            assertEquals(1, files.count(), "no copy of a broken file");
        }
    }

    @Test
    void settingsFromStorageJsonAreTakenOnce(@TempDir Path folder) throws IOException {
        write(
                folder,
                "storage.json",
                "{\"cheatBlockEnabled\": true, \"deathMessagesEnabled\": false,"
                        + " \"flagMaxPerChunk\": 4, \"flagMaxDisplays\": 256, \"flagUpdatePeriod\": 2}");

        PluginConfig config = new PluginConfig(LOGGER, folder);

        assertTrue(config.isOn(Feature.CHEAT_BLOCK));
        assertFalse(config.isOn(Feature.DEATH_MESSAGES));

        // storage.json becomes worlds.json and drops the keys; config.json keeps them
        new WorldsConfig(LOGGER, folder, WorldTypes.bundled());
        assertFalse(Files.readString(folder.resolve(WorldsConfig.FILE_NAME)).contains("flagMaxPerChunk"));
        new PluginConfig(LOGGER, folder);
        JsonObject flags = written(folder).getAsJsonObject("flags");
        assertEquals(4, flags.get("maxPerChunk").getAsInt());
        assertEquals(2, flags.get("updatePeriod").getAsInt());
    }

    @Test
    void existingConfigJsonIsNotOverwrittenFromStorageJson(@TempDir Path folder) throws IOException {
        write(folder, "storage.json", "{\"cheatBlockEnabled\": true, \"flagMaxPerChunk\": 4}");
        write(folder, PluginConfig.FILE_NAME, "{\"configVersion\": 2}");

        assertFalse(new PluginConfig(LOGGER, folder).isOn(Feature.CHEAT_BLOCK));
        assertFalse(written(folder).has("flags"));
    }

    /** Space takes them over from here, maybe only with a later start. */
    @Test
    void whatWasSetForFlagsStaysInTheFile(@TempDir Path folder) throws IOException {
        write(
                folder,
                PluginConfig.FILE_NAME,
                "{\"configVersion\": 1, \"features\": {\"flags\": false}, \"flags\": {\"maxPerChunk\": 12}}");
        new PluginConfig(LOGGER, folder).set(Feature.AFK, false);
        new PluginConfig(LOGGER, folder);

        assertEquals(
                12, written(folder).getAsJsonObject("flags").get("maxPerChunk").getAsInt());
        assertFalse(written(folder).getAsJsonObject("features").get("flags").getAsBoolean());
    }

    @Test
    void missingKeysAndSectionsGetTheirDefault(@TempDir Path folder) throws IOException {
        write(
                folder,
                PluginConfig.FILE_NAME,
                "{\"configVersion\": 2, \"tpa\": {\"timeoutSeconds\": 90}, \"homes\": null}");

        PluginConfig config = new PluginConfig(LOGGER, folder);

        assertEquals(3, config.getMaxHomes());
        assertEquals(90, config.getTpaTimeoutSeconds());
        assertTrue(config.isOn(Feature.TPA));
        assertTrue(written(folder).getAsJsonObject("tpa").has("cooldownSeconds"));
        assertTrue(written(folder).getAsJsonObject("homes").has("max"));
    }

    @Test
    void valuesOutsideTheirRangeAreClampedButKeptInTheFile(@TempDir Path folder) throws IOException {
        write(
                folder,
                PluginConfig.FILE_NAME,
                "{\"configVersion\": 2, \"homes\": {\"max\": 1000},"
                        + " \"afk\": {\"timeoutSeconds\": 5},"
                        + " \"chatImage\": {\"cooldownSeconds\": -1}}");

        PluginConfig config = new PluginConfig(LOGGER, folder);

        assertEquals(PluginConfig.MAX_HOMES, config.getMaxHomes());
        assertEquals(PluginConfig.MIN_AFK_SECONDS, config.getAfkTimeoutSeconds());
        assertEquals(0, config.getChatImageCooldownSeconds());
        assertEquals(1000, written(folder).getAsJsonObject("homes").get("max").getAsInt());
    }
}
