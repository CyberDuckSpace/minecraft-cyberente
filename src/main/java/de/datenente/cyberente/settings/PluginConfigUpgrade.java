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
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Turns layout 1 of {@code config.json} (3.8.0 up to 3.11) into layout 2: a feature without values is a switch at the
 * top, one with values a section with {@code enabled}, the object {@code features} is gone. Every value is kept, keys
 * this layout does not know are dropped. Pure, so it runs on the raw JSON before Gson reads the file.
 */
final class PluginConfigUpgrade {

    static final String VERSION = "configVersion";
    static final int FROM = 1;
    static final int TO = 2;

    /** Layout 1: the switches. Still read by CyberEnte-Space for {@link #FLAGS}. */
    static final String FEATURES = "features";

    /** Switch and section of the flags, which CyberEnte-Space takes over from this file once. */
    static final String FLAGS = "flags";

    static final String ENABLED = "enabled";

    /** Where a value of layout 1 goes; no section means the top. */
    private record Move(
            String fromSection, String fromKey, @Nullable String toSection, String toKey) {}

    private static final List<Move> MOVES = moves();

    private PluginConfigUpgrade() {}

    /** Whether {@code file} has layout 1. A file without version is new and already has the current layout. */
    static boolean isNeeded(JsonObject file) {
        JsonElement version = file.get(VERSION);
        return version != null
                && version.isJsonPrimitive()
                && version.getAsJsonPrimitive().isNumber()
                && version.getAsInt() == FROM;
    }

    /** Layout 2 with all values of {@code old}, which stays unchanged. */
    static JsonObject upgrade(JsonObject old) {
        JsonObject result = new JsonObject();
        result.addProperty(VERSION, TO);
        for (Move move : MOVES) {
            if (!(old.get(move.fromSection()) instanceof JsonObject from)) continue;
            JsonElement value = from.get(move.fromKey());
            if (value == null || value.isJsonNull()) continue;
            target(result, move.toSection()).add(move.toKey(), value.deepCopy());
        }
        keepFlags(old, result);
        return result;
    }

    private static JsonObject target(JsonObject root, @Nullable String section) {
        if (section == null) return root;
        if (!(root.get(section) instanceof JsonObject existing)) {
            JsonObject created = new JsonObject();
            root.add(section, created);
            return created;
        }
        return existing;
    }

    /** Until CyberEnte-Space has taken them: {@code features.flags} and the section {@code flags}, as they were. */
    private static void keepFlags(JsonObject old, JsonObject result) {
        if (old.get(FEATURES) instanceof JsonObject features && features.has(FLAGS)) {
            JsonObject kept = new JsonObject();
            kept.add(FLAGS, features.get(FLAGS).deepCopy());
            result.add(FEATURES, kept);
        }
        if (old.get(FLAGS) instanceof JsonObject limits) result.add(FLAGS, limits.deepCopy());
    }

    // region Moves
    private static List<Move> moves() {
        List<Move> moves = new ArrayList<>();
        for (String name : List.of(
                "blindness",
                "chat",
                "cheatBlock",
                "clearChat",
                "dayNight",
                "friends",
                "gameMode",
                "god",
                "heal",
                "joinLeave",
                "menu",
                "ping",
                "recipes",
                "replant",
                "sit",
                "staffMarks",
                "tabList",
                "teleport",
                "trash",
                "warps",
                "welcome")) {
            moves.add(new Move(FEATURES, name, null, name));
        }
        moves.add(new Move(FEATURES, "invsee", null, "player"));
        for (String section :
                List.of("homes", "afk", "chatImage", "signs", "dropChest", "stats", "tpa", "spawn", "vanish")) {
            moves.add(new Move(FEATURES, section, section, ENABLED));
        }
        moves.add(new Move("homes", "maxHomes", "homes", "max"));
        moves.add(new Move("afk", "timeoutSeconds", "afk", "timeoutSeconds"));
        for (String key : List.of("cooldownSeconds", "maxWidth", "maxHeight")) {
            moves.add(new Move("chatImage", key, "chatImage", key));
        }
        moves.add(new Move("sign", "range", "signs", "range"));
        moves.add(new Move("dropChest", "range", "dropChest", "range"));
        moves.add(new Move("stats", "topLimit", "stats", "topLimit"));
        moves.add(new Move("teleport", "tpaTimeoutSeconds", "tpa", "timeoutSeconds"));
        moves.add(new Move("teleport", "tpaCooldownSeconds", "tpa", "cooldownSeconds"));
        moves.add(new Move("teleport", "tpaWarmupSeconds", "tpa", "warmupSeconds"));
        moves.add(new Move("teleport", "spawnWarmupSeconds", "spawn", "warmupSeconds"));
        for (String key : List.of("itemPickup", "silentContainers", "glow")) {
            moves.add(new Move("vanish", key, "vanish", key));
        }
        moves.add(new Move(FEATURES, "backTeleport", "back", "afterTeleport"));
        moves.add(new Move(FEATURES, "backDeath", "back", "afterDeath"));
        moves.add(new Move(FEATURES, "deathSkull", "death", "skull"));
        moves.add(new Move(FEATURES, "deathLocation", "death", "location"));
        moves.add(new Move(FEATURES, "deathMessages", "death", "messages"));
        return List.copyOf(moves);
    }
    // endregion
}
