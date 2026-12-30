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
import de.datenente.cyberente.features.Feature;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where the switch of a feature is in {@code config.json}: a feature without values at the top under its id, one with
 * values as {@code enabled} in its section, the ways of {@code /back} and the parts of death in their sections.
 */
public final class FeatureKeys {

    private static final String ENABLED = PluginConfigUpgrade.ENABLED;

    private static final Map<Feature, List<String>> IN_SECTIONS = sections();

    private FeatureKeys() {}

    /** The keys from the top of the file down to the switch. */
    public static List<String> of(Feature feature) {
        return IN_SECTIONS.getOrDefault(feature, List.of(feature.id()));
    }

    /** The switch in {@code root}; empty if it is missing or no boolean. */
    public static Optional<Boolean> read(JsonObject root, Feature feature) {
        JsonElement element = root;
        for (String key : of(feature)) {
            if (!(element instanceof JsonObject object)) return Optional.empty();
            element = object.get(key);
        }
        return element instanceof JsonPrimitive value && value.isBoolean()
                ? Optional.of(value.getAsBoolean())
                : Optional.empty();
    }

    /** Sets the switch in {@code root}, adding its section if needed. */
    static void write(JsonObject root, Feature feature, boolean on) {
        List<String> keys = of(feature);
        JsonObject object = root;
        for (String key : keys.subList(0, keys.size() - 1)) {
            if (!(object.get(key) instanceof JsonObject)) object.add(key, new JsonObject());
            object = object.getAsJsonObject(key);
        }
        object.addProperty(keys.getLast(), on);
    }

    private static Map<Feature, List<String>> sections() {
        Map<Feature, List<String>> keys = new EnumMap<>(Feature.class);
        for (Feature feature : List.of(
                Feature.HOMES,
                Feature.AFK,
                Feature.CHAT_IMAGE,
                Feature.SIGNS,
                Feature.DROP_CHEST,
                Feature.STATS,
                Feature.TPA,
                Feature.SPAWN,
                Feature.VANISH)) {
            keys.put(feature, List.of(feature.id(), ENABLED));
        }
        keys.put(Feature.BACK_TELEPORT, List.of("back", "afterTeleport"));
        keys.put(Feature.BACK_DEATH, List.of("back", "afterDeath"));
        keys.put(Feature.DEATH_SKULL, List.of("death", "skull"));
        keys.put(Feature.DEATH_LOCATION, List.of("death", "location"));
        keys.put(Feature.DEATH_MESSAGES, List.of("death", "messages"));
        return Map.copyOf(keys);
    }
}
