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
package de.datenente.cyberente.deathskull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import de.datenente.cyberente.utils.configuration.JsonFiles;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Location;

/** One JSON file for each head, named after its place. New fields may come, the old ones and the names stay. */
final class SkullFiles {

    private static final String ENDING = ".json";

    private final Path folder;
    private final Logger logger;
    private final Gson gson =
            new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    SkullFiles(Path dataDirectory, Logger logger) {
        this.folder = dataDirectory.resolve("deathskulls");
        this.logger = logger;
    }

    Path file(Location place) {
        return this.folder.resolve(place.getWorld().getName() + "_" + place.getBlockX() + "_" + place.getBlockY() + "_"
                + place.getBlockZ() + ENDING);
    }

    boolean has(Location place) {
        return Files.isRegularFile(file(place));
    }

    /** Empty (logged) if there is none or it cannot be read. */
    Optional<StoredSkull> read(Location place) {
        return read(file(place));
    }

    Optional<StoredSkull> read(Path file) {
        try {
            return Optional.ofNullable(
                    this.gson.fromJson(Files.readString(file, StandardCharsets.UTF_8), StoredSkull.class));
        } catch (IOException | JsonParseException ex) {
            this.logger.log(Level.WARNING, "Could not read " + file, ex);
            return Optional.empty();
        }
    }

    boolean write(Location place, StoredSkull skull) {
        return write(file(place), skull);
    }

    /** @return false (logged) if it failed; the items must stay where they are then */
    boolean write(Path file, StoredSkull skull) {
        try {
            Files.createDirectories(this.folder);
            JsonFiles.replace(file, this.gson.toJson(skull));
            return true;
        } catch (IOException ex) {
            this.logger.log(Level.SEVERE, "Could not save " + file, ex);
            return false;
        }
    }

    void delete(Location place) {
        delete(file(place));
    }

    void delete(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            this.logger.log(Level.WARNING, "Could not delete " + file, ex);
        }
    }

    List<Path> all() {
        if (!Files.isDirectory(this.folder)) return List.of();
        List<Path> files = new ArrayList<>();
        try (DirectoryStream<Path> found = Files.newDirectoryStream(this.folder, "*" + ENDING)) {
            found.forEach(files::add);
        } catch (IOException ex) {
            this.logger.log(Level.WARNING, "Could not list " + this.folder, ex);
        }
        return files;
    }
}
