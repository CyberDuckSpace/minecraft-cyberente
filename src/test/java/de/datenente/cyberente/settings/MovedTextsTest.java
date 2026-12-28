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

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.logging.Logger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MovedTextsTest {

    static final Logger LOGGER = Logger.getLogger(MovedTextsTest.class.getName());
    static final String OLD = "{\"home.saved\": \"x\", \"menu.worlds\": \"Planeten\", \"worlds.list\": \"Meine: {0}\","
            + " \"command.worlds.usage\": \"/w\"}";

    @TempDir
    Path plugins;

    Path own;
    Path space;

    @BeforeEach
    void folders() throws IOException {
        this.own = Files.createDirectory(this.plugins.resolve("CyberEnte"));
        this.space = this.plugins.resolve(MovedTexts.SPACE_FOLDER).resolve(MovedTexts.FILE_NAME);
        Files.writeString(this.own.resolve(MovedTexts.FILE_NAME), OLD);
    }

    JsonObject written() throws IOException {
        return JsonParser.parseString(Files.readString(this.space)).getAsJsonObject();
    }

    @Test
    void onlyTheTextsOfWorldsMove() throws IOException {
        MovedTexts.toSpace(this.own, LOGGER);
        assertEquals(
                Set.of("menu.worlds", "worlds.list", "command.worlds.usage"),
                written().keySet());
        assertEquals("Meine: {0}", written().get("worlds.list").getAsString());
    }

    @Test
    void textsOfSpaceStay() throws IOException {
        Files.createDirectory(this.space.getParent());
        Files.writeString(this.space, "{\"feature.car\": \"Karre\", \"worlds.list\": \"Neu\"}");
        MovedTexts.toSpace(this.own, LOGGER);
        assertEquals("Karre", written().get("feature.car").getAsString());
        assertEquals("Neu", written().get("worlds.list").getAsString());
        assertEquals("Planeten", written().get("menu.worlds").getAsString());
    }

    /** A new Space beside an older CyberEnte has written its own texts of the flags. */
    @Test
    void textsOfFlagsWinUntilSpaceHasTakenThem() throws IOException {
        Files.writeString(
                this.own.resolve(MovedTexts.FILE_NAME),
                "{\"flag.removed\": \"Weg\", \"menu.flag\": \"Fahnen\", \"menu.flag.get\": \"Holen\","
                        + " \"command.flag.usage\": \"/flag\", \"feature.flags\": \"Fahnen\", \"feature.afk\": \"x\"}");
        Files.createDirectory(this.space.getParent());
        Files.writeString(this.space, "{\"flag.removed\": \"Flagge entfernt\"}");
        MovedTexts.toSpace(this.own, LOGGER);
        assertEquals(
                Set.of("flag.removed", "menu.flag", "menu.flag.get", "command.flag.usage", "feature.flags"),
                written().keySet());
        assertEquals("Weg", written().get("flag.removed").getAsString());

        Files.writeString(this.space.resolveSibling(MovedTexts.FLAGS_TAKEN), "{}");
        Files.writeString(this.space, "{\"flag.removed\": \"Neu\"}");
        MovedTexts.toSpace(this.own, LOGGER);
        assertEquals("Neu", written().get("flag.removed").getAsString());
        assertEquals("Fahnen", written().get("menu.flag").getAsString());
    }

    @Test
    void aBrokenFileOfSpaceIsLeftAlone() throws IOException {
        Files.createDirectory(this.space.getParent());
        Files.writeString(this.space, "{ broken");
        MovedTexts.toSpace(this.own, LOGGER);
        assertEquals("{ broken", Files.readString(this.space));
    }

    @Test
    void withoutOwnTextsNothingIsWritten() throws IOException {
        Files.writeString(this.own.resolve(MovedTexts.FILE_NAME), "{\"home.saved\": \"x\"}");
        MovedTexts.toSpace(this.own, LOGGER);
        assertFalse(Files.exists(this.space));
    }
}
