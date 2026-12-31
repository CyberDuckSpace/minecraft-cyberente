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

import static de.datenente.cyberente.settings.ConfigLayouts.parse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

class PluginConfigUpgradeTest {

    @Test
    void theLiveFileKeepsEveryValue() {
        JsonObject old = parse(ConfigLayouts.LIVE_V1);

        assertEquals(parse(ConfigLayouts.LIVE_V2), PluginConfigUpgrade.upgrade(old));
        assertEquals(parse(ConfigLayouts.LIVE_V1), old, "the old file stays as it was");
    }

    @Test
    void onlyLayoutOneIsUpgraded() {
        assertTrue(PluginConfigUpgrade.isNeeded(parse("{\"configVersion\": 1}")));
        assertFalse(PluginConfigUpgrade.isNeeded(parse(ConfigLayouts.LIVE_V2)));
        assertFalse(PluginConfigUpgrade.isNeeded(parse("{}")), "new, already the current layout");
        assertFalse(PluginConfigUpgrade.isNeeded(parse("{\"configVersion\": \"one\"}")));
    }

    @Test
    void missingAndUnknownKeysAreLeftOut() {
        JsonObject upgraded = PluginConfigUpgrade.upgrade(
                parse("{\"configVersion\": 1, \"features\": {\"homes\": false, \"later\": true}, \"homes\": null,"
                        + " \"teleport\": {\"spawnWarmupSeconds\": 0}, \"installSpace\": false}"));

        assertEquals(
                parse("{\"configVersion\": 2, \"homes\": {\"enabled\": false}, \"spawn\": {\"warmupSeconds\": 0}}"),
                upgraded);
    }

    /** CyberEnte-Space reads both until it has taken them; without the switch the section means on. */
    @Test
    void theFlagsStayForSpace() {
        JsonObject upgraded =
                PluginConfigUpgrade.upgrade(parse("{\"configVersion\": 1, \"flags\": {\"maxPerChunk\": 12}}"));

        assertFalse(upgraded.has("features"));
        assertEquals(12, upgraded.getAsJsonObject("flags").get("maxPerChunk").getAsInt());
    }
}
