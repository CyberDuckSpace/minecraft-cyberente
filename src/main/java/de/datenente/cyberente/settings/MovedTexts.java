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
import de.datenente.cyberente.utils.configuration.JsonFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * The texts of {@code /worlds} and of the flags, which moved to CyberEnte-Space: an admin may have changed them. Copies
 * them to the file of Space before CyberEnte drops them from its own; texts Space already has win. Only those of the flags
 * win over them until Space has taken over the flags: a new Space beside an older CyberEnte has written its defaults.
 */
public final class MovedTexts {

    static final String FILE_NAME = "messages.json";
    static final String SPACE_FOLDER = "CyberEnte-Space";

    /** Space writes it when it takes over the flags. */
    static final String FLAGS_TAKEN = "flag-settings.json";

    private static final String MENU = "menu.";
    private static final List<String> WORLDS = List.of("worlds.", "command.worlds.", MENU + "worlds");
    private static final List<String> FLAGS = List.of("flag.", "command.flag.", MENU + "flag", "feature." + "flags");

    private MovedTexts() {}

    /**
     * Call before the texts of CyberEnte are loaded.
     *
     * @param dataDirectory the folder of CyberEnte
     */
    public static void toSpace(Path dataDirectory, Logger logger) {
        Path folder = dataDirectory.resolveSibling(SPACE_FOLDER);
        Path target = folder.resolve(FILE_NAME);
        JsonObject texts = JsonFiles.file(target, logger).orElseGet(JsonObject::new);
        // Broken: the admin has to repair it
        if (texts.isEmpty() && Files.exists(target)) return;

        JsonObject old =
                JsonFiles.file(dataDirectory.resolve(FILE_NAME), logger).orElseGet(JsonObject::new);
        boolean flagsTaken = Files.exists(folder.resolve(FLAGS_TAKEN));
        int moved = 0;
        for (Map.Entry<String, JsonElement> text : old.entrySet()) {
            boolean flag = isOf(FLAGS, text.getKey());
            if (!flag && !isOf(WORLDS, text.getKey())) continue;
            JsonElement there = texts.get(text.getKey());
            if (text.getValue().equals(there) || (there != null && (!flag || flagsTaken))) continue;
            texts.add(text.getKey(), text.getValue());
            moved++;
        }
        if (moved == 0) return;
        JsonFiles.write(target, texts, logger);
        logger.info("Moved " + moved + " texts to " + target);
    }

    private static boolean isOf(List<String> prefixes, String key) {
        return prefixes.stream().anyMatch(key::startsWith);
    }
}
