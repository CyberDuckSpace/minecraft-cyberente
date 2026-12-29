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

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import de.datenente.cyberente.configuration.BoundedConfig;
import de.datenente.cyberente.configuration.WorldsConfig;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.SwitchStore;
import de.datenente.cyberente.utils.configuration.JsonFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * {@code plugins/CyberEnte/config.json}: limits, times and switches a server admin may change (ADR-035). Read on
 * start; values outside their range are clamped (logged once), the file keeps what was written. Two switches
 * and the flag limits were in {@code storage.json} up to 3.7.0: a file without {@code configVersion}
 * takes them from there once ({@link #migrateFromStorage}).
 */
public class PluginConfig extends BoundedConfig<PluginObject> implements SwitchStore<Feature> {

    public static final String FILE_NAME = "config.json";

    /** Layout of the file. 1: first version (3.8.0). */
    public static final int CONFIG_VERSION = 1;

    /** Up to 3.7.0 the switches and flag limits were here. */
    static final String STORAGE_FILE = "storage.json";

    // region Ranges
    static final int MAX_HOMES = 100;
    static final int MIN_AFK_SECONDS = 30;
    static final int MAX_AFK_SECONDS = 86_400;
    static final int MAX_COOLDOWN_SECONDS = 3600;
    static final int MAX_IMAGE_WIDTH = 120;
    static final int MAX_IMAGE_HEIGHT = 80;
    static final int MAX_SIGN_RANGE = 16;
    static final int MAX_DROP_CHEST_RANGE = 32;
    static final int MAX_TOP_LIMIT = 50;
    static final int MIN_TPA_TIMEOUT_SECONDS = 10;
    static final int MAX_TPA_TIMEOUT_SECONDS = 600;
    static final int MAX_TPA_COOLDOWN_SECONDS = 600;
    static final int MAX_TPA_WARMUP_SECONDS = 30;
    // endregion

    /** Section prefixes for log keys: a dotted lower-case literal would count as a message key (MessagesTest). */
    static final String SIGN = "sign.";

    public PluginConfig(Logger pluginLogger, Path dataDirectory) {
        super(pluginLogger, dataDirectory, PluginObject.class, FILE_NAME);
    }

    @Override
    public void loadContent() {
        if (this.getStorage() == null) return;
        if (this.getStorage().getConfigVersion() < 1) migrateFromStorage();
        fillDefaults(this.getStorage());
        fillSwitches(this.getStorage());
        this.getStorage()
                .setConfigVersion(Math.max(CONFIG_VERSION, this.getStorage().getConfigVersion()));
        // Save once so keys added in newer versions show up in the file
        this.save();
    }

    // region Migration
    /**
     * Takes the values that were in {@code storage.json} up to 3.7.0 ({@code cheatBlockEnabled}, {@code deathMessagesEnabled}, {@code flagMaxPerChunk}, {@code flagMaxDisplays},
     * {@code flagUpdatePeriod}). Missing keys keep their default. {@code storage.json} drops
     * them on its next save. Must run before {@link WorldsConfig} is created.
     */
    void migrateFromStorage() {
        Optional<JsonObject> storage =
                JsonFiles.file(this.getDataDirectory().resolve(STORAGE_FILE), this.getPluginLogger());
        if (storage.isEmpty()) return;
        JsonObject old = storage.get();
        PluginObject config = this.getStorage();
        if (config.getFeatures() == null) config.setFeatures(new LinkedHashMap<>());
        Map<String, Boolean> features = config.getFeatures();
        JsonObject flags = new JsonObject();
        int taken = 0;
        taken += copy(old, "cheatBlockEnabled", value -> features.put(Feature.CHEAT_BLOCK.id(), value.getAsBoolean()));
        taken += copy(
                old, "deathMessagesEnabled", value -> features.put(Feature.DEATH_MESSAGES.id(), value.getAsBoolean()));
        taken += copy(old, "flagMaxPerChunk", value -> flags.add("maxPerChunk", value));
        taken += copy(old, "flagMaxDisplays", value -> flags.add("maxDisplays", value));
        taken += copy(old, "flagUpdatePeriod", value -> flags.add("updatePeriod", value));
        if (!flags.isEmpty()) config.setFlags(flags);
        if (taken > 0) {
            this.getPluginLogger()
                    .info("Moved " + taken + " settings from " + STORAGE_FILE + " to " + FILE_NAME
                            + " (they are removed from " + STORAGE_FILE + ")");
        }
    }

    /** Hands a primitive value of {@code key} to {@code target}; 1 if taken, 0 if missing or unusable. */
    int copy(JsonObject from, String key, Consumer<JsonPrimitive> target) {
        JsonElement value = from.get(key);
        if (value == null || !value.isJsonPrimitive()) return 0;
        try {
            target.accept(value.getAsJsonPrimitive());
            return 1;
        } catch (RuntimeException ex) {
            this.getPluginLogger().warning("Ignoring " + key + " from " + STORAGE_FILE + ": unusable value");
            return 0;
        }
    }

    /** Sections set to {@code null} in the file get their defaults. */
    static void fillDefaults(PluginObject config) {
        if (config.getHomes() == null) config.setHomes(new PluginObject.Homes());
        if (config.getAfk() == null) config.setAfk(new PluginObject.Afk());
        if (config.getChatImage() == null) config.setChatImage(new PluginObject.ChatImage());
        if (config.getSign() == null) config.setSign(new PluginObject.Sign());
        if (config.getDropChest() == null) config.setDropChest(new PluginObject.DropChest());
        if (config.getStats() == null) config.setStats(new PluginObject.Stats());
        if (config.getTeleport() == null) config.setTeleport(new PluginObject.Teleport());
        if (config.getVanish() == null) config.setVanish(new PluginObject.Vanish());
    }

    /** Adds missing switches, in the order of the enum; names this version does not know stay at the end. */
    static void fillSwitches(PluginObject config) {
        Map<String, Boolean> written = config.getFeatures() == null ? Map.of() : config.getFeatures();
        Map<String, Boolean> features = new LinkedHashMap<>();
        for (Feature feature : Feature.values()) {
            Boolean on = written.get(feature.id());
            features.put(feature.id(), on == null ? feature.isOnByDefault() : on);
        }
        written.forEach(features::putIfAbsent);
        config.setFeatures(features);
    }
    // endregion

    // region Features
    @Override
    public boolean isOn(Feature feature) {
        return Boolean.TRUE.equals(this.getStorage().getFeatures().get(feature.id()));
    }

    /**
     * Changes only this switch in the file: the admin may have edited other values since the start, they apply with the next
     * one. A broken file is left alone, the switch then lasts until the restart.
     */
    @Override
    public void set(Feature feature, boolean on) {
        save(feature.id(), on);
    }

    /**
     * Switches of features that were in the core before, by their id.
     *
     * @return whether all are in the file
     */
    public boolean takeSwitches(Map<String, Boolean> switches) {
        boolean saved = true;
        for (Map.Entry<String, Boolean> entry : switches.entrySet()) saved &= save(entry.getKey(), entry.getValue());
        return saved;
    }

    private boolean save(String id, boolean on) {
        this.getStorage().getFeatures().put(id, on);
        Path path = this.getFile().toPath();
        if (Files.notExists(path)) {
            this.save();
            return true;
        }
        Optional<JsonObject> file = JsonFiles.file(path, this.getPluginLogger());
        if (file.isEmpty()) {
            this.getPluginLogger().warning(FILE_NAME + " is broken, " + id + " is not saved");
            return false;
        }
        JsonObject root = file.get();
        if (!(root.get("features") instanceof JsonObject)) root.add("features", new JsonObject());
        root.getAsJsonObject("features").addProperty(id, on);
        JsonFiles.write(path, root, this.getPluginLogger());
        return true;
    }
    // endregion

    // region Others
    public int getMaxHomes() {
        return bounded("homes.maxHomes", this.getStorage().getHomes().getMaxHomes(), 1, MAX_HOMES);
    }

    public int getAfkTimeoutSeconds() {
        return bounded(
                "afk.timeoutSeconds", this.getStorage().getAfk().getTimeoutSeconds(), MIN_AFK_SECONDS, MAX_AFK_SECONDS);
    }

    public int getChatImageCooldownSeconds() {
        return bounded(
                "chatImage.cooldownSeconds",
                this.getStorage().getChatImage().getCooldownSeconds(),
                0,
                MAX_COOLDOWN_SECONDS);
    }

    public int getChatImageMaxWidth() {
        return bounded("chatImage.maxWidth", this.getStorage().getChatImage().getMaxWidth(), 1, MAX_IMAGE_WIDTH);
    }

    public int getChatImageMaxHeight() {
        return bounded("chatImage.maxHeight", this.getStorage().getChatImage().getMaxHeight(), 1, MAX_IMAGE_HEIGHT);
    }

    public int getSignRange() {
        return bounded(SIGN + "range", this.getStorage().getSign().getRange(), 1, MAX_SIGN_RANGE);
    }

    public int getDropChestRange() {
        return bounded("dropChest.range", this.getStorage().getDropChest().getRange(), 1, MAX_DROP_CHEST_RANGE);
    }

    public int getStatsTopLimit() {
        return bounded("stats.topLimit", this.getStorage().getStats().getTopLimit(), 1, MAX_TOP_LIMIT);
    }

    public int getTpaTimeoutSeconds() {
        return bounded(
                "teleport.tpaTimeoutSeconds",
                this.getStorage().getTeleport().getTpaTimeoutSeconds(),
                MIN_TPA_TIMEOUT_SECONDS,
                MAX_TPA_TIMEOUT_SECONDS);
    }

    public int getTpaCooldownSeconds() {
        return bounded(
                "teleport.tpaCooldownSeconds",
                this.getStorage().getTeleport().getTpaCooldownSeconds(),
                0,
                MAX_TPA_COOLDOWN_SECONDS);
    }

    public int getTpaWarmupSeconds() {
        return bounded(
                "teleport.tpaWarmupSeconds",
                this.getStorage().getTeleport().getTpaWarmupSeconds(),
                0,
                MAX_TPA_WARMUP_SECONDS);
    }

    public int getSpawnWarmupSeconds() {
        return bounded(
                "teleport.spawnWarmupSeconds",
                this.getStorage().getTeleport().getSpawnWarmupSeconds(),
                0,
                MAX_TPA_WARMUP_SECONDS);
    }

    public boolean isVanishItemPickup() {
        return this.getStorage().getVanish().isItemPickup();
    }

    public boolean isVanishSilentContainers() {
        return this.getStorage().getVanish().isSilentContainers();
    }

    public boolean isVanishGlow() {
        return this.getStorage().getVanish().isGlow();
    }
    // endregion
}
