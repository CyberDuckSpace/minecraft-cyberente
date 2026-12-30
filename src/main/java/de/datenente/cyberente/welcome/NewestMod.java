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
package de.datenente.cyberente.welcome;

import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.updater.Release;
import de.datenente.cyberente.updater.ReleaseParser;
import de.datenente.cyberente.updater.UpdateHttp;
import de.datenente.cyberente.updater.Version;
import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Logger;
import org.jspecify.annotations.Nullable;

/** The newest version of one of our mods, looked up on GitHub when somebody joins who could use it. */
public final class NewestMod {

    private static final String RELEASES = "https://api.github.com/repos/CyberDuckSpace/%s/releases?per_page=10";

    /** A lookup counts for this long, also a failed one: GitHub only allows a few per hour. */
    static final long LIFETIME_NANOS = Duration.ofHours(1).toNanos();

    private static final long MAX_BYTES = 1024L * 1024;

    private final String repository;
    private final Logger logger;
    private final TaskScheduler scheduler;
    private final UpdateHttp http;

    // Both only inside lookUp()
    private @Nullable Version newest;
    private @Nullable Long lookedUp;

    /** @param repository its name on GitHub */
    public NewestMod(String repository, Logger logger, TaskScheduler scheduler, UpdateHttp http) {
        this.repository = repository;
        this.logger = logger;
        this.scheduler = scheduler;
        this.http = http;
    }

    /** @param found runs on an async thread; not at all if the version is unknown */
    void find(Consumer<Version> found) {
        this.scheduler.runAsync(() -> lookUp().ifPresent(found));
    }

    private synchronized Optional<Version> lookUp() {
        long now = System.nanoTime();
        if (this.lookedUp == null || now - this.lookedUp > LIFETIME_NANOS) {
            this.lookedUp = now;
            try {
                this.newest = newestOf(this.http.text(URI.create(RELEASES.formatted(this.repository)), MAX_BYTES))
                        .orElse(this.newest);
            } catch (IOException | RuntimeException failure) {
                // Gson throws unchecked exceptions for unexpected answers
                this.logger.info("The newest version of " + this.repository + " is unknown: " + failure.getMessage());
            }
        }
        return Optional.ofNullable(this.newest);
    }

    static Optional<Version> newestOf(String releases) {
        return ReleaseParser.parse(releases).stream()
                .filter(Release::isStable)
                .flatMap(release -> release.version().stream())
                .max(Comparator.naturalOrder());
    }
}
