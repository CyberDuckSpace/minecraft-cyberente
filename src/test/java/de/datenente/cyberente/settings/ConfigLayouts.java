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

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Files for the tests of the layouts of {@code config.json}. */
final class ConfigLayouts {

    /** The file of a live server in layout 1 (3.11), every key set. */
    static final String LIVE_V1 = """
            {"configVersion": 1, "features": {"chat": true, "clearChat": false, "chatImage": false, "joinLeave": true,
            "welcome": true, "tabList": true, "homes": true, "spawn": true, "warps": false, "tpa": true,
            "backTeleport": false, "backDeath": true, "blindness": true, "friends": false, "menu": true, "afk": true,
            "stats": true, "ping": true, "trash": false, "signs": true, "sit": true, "dropChest": true, "replant": true,
            "recipes": false, "dayNight": true, "deathSkull": true, "deathLocation": true, "deathMessages": true,
            "gameMode": true, "teleport": true, "heal": false, "god": true, "vanish": false, "staffMarks": true,
            "invsee": false, "cheatBlock": false, "flags": true}, "homes": {"maxHomes": 3}, "afk": {"timeoutSeconds": 300},
            "chatImage": {"cooldownSeconds": 30, "maxWidth": 60, "maxHeight": 40}, "sign": {"range": 5},
            "dropChest": {"range": 10}, "stats": {"topLimit": 10}, "teleport": {"tpaTimeoutSeconds": 60,
            "tpaCooldownSeconds": 10, "tpaWarmupSeconds": 3, "spawnWarmupSeconds": 3}, "vanish": {"itemPickup": false,
            "silentContainers": true, "glow": true}, "flags": {"maxPerChunk": 8, "maxDisplays": 128, "updatePeriod": 4,
            "maxDesignSize": 64, "maxLength": 8.0, "maxHeight": 6.0}}
            """;

    /** {@link #LIVE_V1} in layout 2, in the order of the file. */
    static final String LIVE_V2 = """
            {"configVersion": 2, "blindness": true, "chat": true, "cheatBlock": false, "clearChat": false,
            "dayNight": true, "friends": false, "gameMode": true, "god": true, "heal": false, "joinLeave": true,
            "menu": true, "ping": true, "player": false, "recipes": false, "replant": true, "sit": true,
            "staffMarks": true, "tabList": true, "teleport": true, "trash": false, "warps": false, "welcome": true,
            "homes": {"enabled": true, "max": 3}, "afk": {"enabled": true, "timeoutSeconds": 300},
            "chatImage": {"enabled": false, "cooldownSeconds": 30, "maxWidth": 60, "maxHeight": 40},
            "signs": {"enabled": true, "range": 5}, "dropChest": {"enabled": true, "range": 10},
            "stats": {"enabled": true, "topLimit": 10},
            "tpa": {"enabled": true, "timeoutSeconds": 60, "cooldownSeconds": 10, "warmupSeconds": 3},
            "spawn": {"enabled": true, "warmupSeconds": 3},
            "vanish": {"enabled": false, "itemPickup": false, "silentContainers": true, "glow": true},
            "back": {"afterTeleport": false, "afterDeath": true},
            "death": {"skull": true, "location": true, "messages": true},
            "features": {"flags": true}, "flags": {"maxPerChunk": 8, "maxDisplays": 128, "updatePeriod": 4,
            "maxDesignSize": 64, "maxLength": 8.0, "maxHeight": 6.0}}
            """;

    private ConfigLayouts() {}

    static JsonObject parse(String json) {
        return JsonParser.parseString(json).getAsJsonObject();
    }
}
