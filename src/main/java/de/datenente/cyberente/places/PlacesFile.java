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
package de.datenente.cyberente.places;

import de.datenente.cyberente.places.PlacesObject.SavedWarp;
import de.datenente.cyberente.utils.configuration.JsonDocument;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.Executor;
import java.util.logging.Logger;

/**
 * {@code plugins/CyberEnte/places.json}: the main spawn and the warps of this server. A file and not the database, because
 * several servers share that. Read on start, usable from any thread.
 */
public final class PlacesFile extends JsonDocument<PlacesObject> {

    public static final String FILE_NAME = "places.json";

    private final Executor writer;

    /** @param writer runs what writes the file */
    public PlacesFile(Logger logger, Path dataDirectory, Executor writer) {
        super(logger, dataDirectory, PlacesObject.class, FILE_NAME);
        this.writer = writer;
    }

    /** What somebody wrote by hand may be incomplete. */
    @Override
    public void loadContent() {
        Map<String, SavedWarp> warps = new TreeMap<>();
        if (this.getStorage().getWarps() != null) {
            this.getStorage().getWarps().forEach((name, warp) -> {
                if (warp != null && warp.place() != null) warps.put(name, warp);
            });
        }
        this.getStorage().setWarps(warps);
    }

    @Override
    public synchronized void save() {
        super.save();
    }

    public synchronized Optional<SavedPlace> spawn() {
        return Optional.ofNullable(this.getStorage().getSpawn());
    }

    public void setSpawn(SavedPlace place) {
        synchronized (this) {
            this.getStorage().setSpawn(place);
        }
        this.writer.execute(this::save);
    }

    /** By name. */
    public synchronized Map<String, SavedWarp> warps() {
        return new TreeMap<>(this.getStorage().getWarps());
    }

    public void putWarp(String name, SavedWarp warp) {
        synchronized (this) {
            this.getStorage().getWarps().put(name, warp);
        }
        this.writer.execute(this::save);
    }

    /** @return false if there is none with this name */
    public boolean removeWarp(String name) {
        synchronized (this) {
            if (this.getStorage().getWarps().remove(name) == null) return false;
        }
        this.writer.execute(this::save);
        return true;
    }
}
