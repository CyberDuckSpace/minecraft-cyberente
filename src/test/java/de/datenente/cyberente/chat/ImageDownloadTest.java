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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sun.net.httpserver.HttpServer;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ImageDownloadTest {

    private final List<URI> checked = new ArrayList<>();
    private final AtomicInteger requests = new AtomicInteger();
    private final ImageDownload anywhere = new ImageDownload(this.checked::add);

    private HttpServer server;
    private String address;

    @BeforeEach
    void startServer() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        this.address = "http://127.0.0.1:" + this.server.getAddress().getPort();
        this.server.start();
    }

    @AfterEach
    void stopServer() {
        this.server.stop(0);
    }

    @Test
    void loadsAnImage() throws IOException {
        answer("/image.png", 200, png(3, 2));

        BufferedImage image = this.anywhere.image(this.address + "/image.png");

        assertEquals(3, image.getWidth());
        assertEquals(2, image.getHeight());
    }

    @Test
    void asksNoInternalServer() throws IOException {
        answer("/image.png", 200, png(3, 2));

        assertEquals(
                "chatimage.reject.internal",
                rejection(new ImageDownload(), "/image.png").key());
        assertEquals(0, this.requests.get());
    }

    @Test
    void checksTheTargetOfARedirect() throws IOException {
        redirect("/start", "/image.png");
        answer("/image.png", 200, png(3, 2));
        ImageDownload onlyStart = new ImageDownload(uri -> {
            if (!uri.getPath().equals("/start")) throw new ImageRejectedException("chatimage.reject.internal");
        });

        assertEquals("chatimage.reject.internal", rejection(onlyStart, "/start").key());
        assertEquals(1, this.requests.get());
    }

    @Test
    void followsThreeRedirectsAndChecksEach() throws IOException {
        redirect("/1", "/2");
        redirect("/2", "/3");
        redirect("/3", "/image.png");
        answer("/image.png", 200, png(3, 2));

        this.anywhere.image(this.address + "/1");

        assertEquals(
                List.of("/1", "/2", "/3", "/image.png"),
                this.checked.stream().map(URI::getPath).toList());
    }

    @Test
    void stopsAfterTooManyRedirects() {
        redirect("/loop", "/loop");

        assertEquals(
                "chatimage.reject.redirects", rejection(this.anywhere, "/loop").key());
        assertEquals(ImageDownload.MAX_REDIRECTS + 1, this.requests.get());
    }

    @Test
    void namesTheStatusOfAFailure() {
        answer("/gone.png", 404, new byte[] {1});

        ImageRejectedException rejection = rejection(this.anywhere, "/gone.png");

        assertEquals("chatimage.reject.http-status", rejection.key());
        assertArrayEquals(new Object[] {404}, rejection.replacements());
    }

    @Test
    void rejectsAFileThatSaysItIsTooLarge() {
        answer("/large.png", 200, new byte[ImageDownload.MAX_DOWNLOAD_BYTES + 1]);

        ImageRejectedException rejection = rejection(this.anywhere, "/large.png");

        assertEquals("chatimage.reject.file-size", rejection.key());
        assertArrayEquals(new Object[] {5L}, rejection.replacements());
    }

    @Test
    void readsUpToTheLimitWithoutAKnownSize() throws IOException {
        byte[] largest = new byte[ImageDownload.MAX_DOWNLOAD_BYTES];

        assertEquals(largest.length, ImageDownload.readBounded(new ByteArrayInputStream(largest)).length);
        ByteArrayInputStream larger = new ByteArrayInputStream(new byte[largest.length + 1]);
        assertEquals(
                "chatimage.reject.file-size",
                assertThrows(ImageRejectedException.class, () -> ImageDownload.readBounded(larger))
                        .key());
    }

    @Test
    void rejectsWhatIsNoImage() {
        answer("/page", 200, "<html></html>".getBytes());

        assertEquals(
                "chatimage.reject.format", rejection(this.anywhere, "/page").key());
    }

    @Test
    void rejectsTooManyPixels() throws IOException {
        byte[] wide = png(ImageDownload.MAX_IMAGE_DIMENSION + 1, 1);

        assertEquals(
                "chatimage.reject.dimensions",
                assertThrows(ImageRejectedException.class, () -> ImageDownload.decodeBounded(wide))
                        .key());
        assertEquals(
                ImageDownload.MAX_IMAGE_DIMENSION,
                ImageDownload.decodeBounded(png(1, ImageDownload.MAX_IMAGE_DIMENSION))
                        .getHeight());
    }

    @Test
    void rejectsAnInvalidUrl() {
        ImageRejectedException rejection =
                assertThrows(ImageRejectedException.class, () -> this.anywhere.image("http://a b"));

        assertEquals("chatimage.reject.invalid-url", rejection.key());
    }

    private ImageRejectedException rejection(ImageDownload download, String path) {
        return assertThrows(ImageRejectedException.class, () -> download.image(this.address + path));
    }

    private void redirect(String path, String target) {
        this.server.createContext(path, exchange -> {
            this.requests.incrementAndGet();
            exchange.getResponseHeaders().add("Location", target);
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });
    }

    private void answer(String path, int status, byte[] body) {
        this.server.createContext(path, exchange -> {
            this.requests.incrementAndGet();
            try (exchange) {
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            } catch (IOException ex) {
                // The client hangs up when it has seen enough
            }
        });
    }

    private static byte[] png(int width, int height) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), "png", out);
        return out.toByteArray();
    }
}
