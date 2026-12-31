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
package de.datenente.cyberente.install;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Downloads a CyberEnte plugin that is missing from its latest GitHub release. Uses only the JDK: it also has to work
 * without CyberEnte-Core, where the updater is. A file without the right SHA-256 is never put into the plugins folder.
 */
public final class PluginInstaller {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(5);
    private static final int STATUS_OK = 200;
    private static final String CHECKSUMS = "SHA256SUMS.txt";
    private static final String USER_AGENT =
            "CyberEnte-Installer (+https://github.com/CyberDuckSpace/minecraft-cyberente)";

    private final Logger logger;
    private final Path pluginsFolder;

    public PluginInstaller(Logger logger, Path pluginsFolder) {
        this.logger = logger;
        this.pluginsFolder = pluginsFolder;
    }

    /** Blocks until done; problems are logged. An existing file is left alone. */
    public void install(String plugin, String repository) {
        String fileName = plugin + "-paper.jar";
        Path target = this.pluginsFolder.resolve(fileName);
        if (Files.exists(target)) {
            this.logger.warning(target + " is already there but not running: restart the server or check its log");
            return;
        }
        this.logger.info("Downloading " + plugin + " from GitHub " + repository);
        String base = "https://github.com/" + repository + "/releases/latest/download/";
        Path download = null;
        try (HttpClient client = HttpClient.newBuilder()
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build()) {
            String expected = checksum(text(client, base + CHECKSUMS), fileName)
                    .orElseThrow(() -> new IOException("No checksum for " + fileName));
            // Not .jar: a half download must never be loaded
            download = Files.createTempFile(this.pluginsFolder, plugin, ".download");
            String actual = download(client, base + fileName, download);
            if (!expected.equalsIgnoreCase(actual)) throw new IOException("Wrong checksum of " + fileName);
            Files.move(download, target, StandardCopyOption.ATOMIC_MOVE);
            this.logger.warning(plugin + " is installed. Please restart the server to use it.");
        } catch (IOException ex) {
            this.logger.log(Level.SEVERE, "Could not install " + plugin + ", get it from " + base + fileName, ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } finally {
            deleteQuietly(download);
        }
    }

    /** The SHA-256 of a file in the format of {@code sha256sum}. */
    static Optional<String> checksum(String sums, String fileName) {
        return sums.lines()
                .map(line -> line.trim().split("\\s+\\*?", 2))
                .filter(parts -> parts.length == 2 && parts[1].equals(fileName))
                .map(parts -> parts[0])
                .findFirst();
    }

    private static String text(HttpClient client, String url) throws IOException, InterruptedException {
        try (InputStream body = open(client, url)) {
            return new String(body.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String download(HttpClient client, String url, Path target)
            throws IOException, InterruptedException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Every JDK has SHA-256", ex);
        }
        try (InputStream body = new DigestInputStream(open(client, url), digest)) {
            Files.copy(body, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static InputStream open(HttpClient client, String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .header("User-Agent", USER_AGENT)
                .build();
        HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() == STATUS_OK) return response.body();
        response.body().close();
        throw new IOException("HTTP " + response.statusCode() + " for " + url);
    }

    private void deleteQuietly(Path file) {
        if (file == null) return;
        try {
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            this.logger.log(Level.WARNING, "Could not delete " + file, ex);
        }
    }
}
