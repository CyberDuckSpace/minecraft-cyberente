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
package de.datenente.cyberente.chat;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/**
 * Downloads and decodes images, hardened against SSRF and resource exhaustion: only http/https, no
 * loopback/private/link-local targets ({@link ImageUriCheck}, again on every redirect), connect/read timeouts, a
 * size limit and a pixel limit checked before decoding.
 */
final class ImageDownload {

    /** Asked before every request, also for the target of a redirect. */
    @FunctionalInterface
    interface UriCheck {
        void validate(URI uri) throws ImageRejectedException;
    }

    static final int MAX_DOWNLOAD_BYTES = 5 * 1024 * 1024;
    static final int MAX_IMAGE_DIMENSION = 4096;
    static final int MAX_REDIRECTS = 3;
    static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    private final UriCheck uriCheck;

    ImageDownload() {
        this(ImageUriCheck::validateUri);
    }

    /** For tests, which have only a local server. */
    ImageDownload(UriCheck uriCheck) {
        this.uriCheck = uriCheck;
    }

    /**
     * Download and decode an image. Blocking, call async.
     * @param imageUrl the image URL (http or https, public host only)
     * @return the image, never null
     * @throws ImageRejectedException if the URL, host, size or format is not allowed
     * @throws IOException if the download fails
     */
    BufferedImage image(String imageUrl) throws IOException {
        URI uri;
        try {
            uri = URI.create(imageUrl);
        } catch (IllegalArgumentException ex) {
            throw new ImageRejectedException("chatimage.reject.invalid-url");
        }

        for (int redirects = 0; ; redirects++) {
            this.uriCheck.validate(uri);
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(REQUEST_TIMEOUT)
                    .header("Accept", "image/*")
                    .GET()
                    .build();

            HttpResponse<InputStream> response;
            try {
                response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new IOException("Image download interrupted.", ex);
            }

            int status = response.statusCode();
            if (status >= 300 && status < 400) {
                response.body().close();
                String location = response.headers().firstValue("Location").orElse(null);
                if (location == null || redirects >= MAX_REDIRECTS) {
                    throw new ImageRejectedException("chatimage.reject.redirects");
                }
                try {
                    uri = uri.resolve(location);
                } catch (IllegalArgumentException ex) {
                    throw new ImageRejectedException("chatimage.reject.redirect");
                }
                continue;
            }
            if (status != 200) {
                response.body().close();
                throw new ImageRejectedException("chatimage.reject.http-status", status);
            }

            long contentLength =
                    response.headers().firstValueAsLong("Content-Length").orElse(-1);
            if (contentLength > MAX_DOWNLOAD_BYTES) {
                response.body().close();
                throw tooLarge();
            }

            try (InputStream body = response.body()) {
                return decodeBounded(readBounded(body));
            }
        }
    }

    static byte[] readBounded(InputStream body) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = body.read(buffer)) != -1) {
            if (out.size() + read > MAX_DOWNLOAD_BYTES) throw tooLarge();
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /** Decodes the image, checking its dimensions from the header first (no decompression bombs). */
    static BufferedImage decodeBounded(byte[] data) throws IOException {
        try (ImageInputStream input = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> readers = input == null ? null : ImageIO.getImageReaders(input);
            if (readers == null || !readers.hasNext()) {
                throw new ImageRejectedException("chatimage.reject.format");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width <= 0 || height <= 0 || width > MAX_IMAGE_DIMENSION || height > MAX_IMAGE_DIMENSION) {
                    throw new ImageRejectedException("chatimage.reject.dimensions", MAX_IMAGE_DIMENSION);
                }
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        }
    }

    static ImageRejectedException tooLarge() {
        long megabytes = MAX_DOWNLOAD_BYTES / (1024 * 1024);
        return new ImageRejectedException("chatimage.reject.file-size", megabytes);
    }
}
