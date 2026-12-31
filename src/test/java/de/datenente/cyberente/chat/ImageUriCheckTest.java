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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Only literal addresses, so no test asks a DNS server. */
class ImageUriCheckTest {

    @ParameterizedTest
    @ValueSource(
            strings = {
                "127.0.0.1",
                "127.8.9.10",
                "0.0.0.0",
                "0.1.2.3",
                "10.0.0.1",
                "172.16.0.1",
                "172.31.255.255",
                "192.168.1.1",
                "169.254.169.254",
                "100.64.0.1",
                "100.127.255.255",
                "224.0.0.1",
                "2130706433",
                "[::]",
                "[::1]",
                "[fe80::1]",
                "[fec0::1]",
                "[fc00::1]",
                "[fdff::1]",
                "[ff02::1]",
                "[::ffff:127.0.0.1]",
                "[::ffff:10.0.0.1]",
                "[::192.168.1.1]",
                "[::100.64.0.1]"
            })
    void rejectsInternalAddresses(String host) {
        assertEquals("chatimage.reject.internal", rejection("http://" + host + "/image.png"));
        assertEquals("chatimage.reject.internal", rejection("https://" + host + ":8443/image.png"));
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "1.1.1.1",
                "9.255.255.255",
                "11.0.0.0",
                "100.63.255.255",
                "100.128.0.0",
                "172.15.255.255",
                "172.32.0.0",
                "192.167.1.1",
                "[2606:4700:4700::1111]",
                "[::ffff:1.1.1.1]",
                "[::1.1.1.1]"
            })
    void allowsPublicAddresses(String host) {
        assertDoesNotThrow(() -> ImageUriCheck.validateUri(URI.create("http://" + host + "/image.png")));
        assertDoesNotThrow(() -> ImageUriCheck.validateUri(URI.create("HTTPS://" + host + "/image.png")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"file:///etc/passwd", "ftp://1.1.1.1/image.png", "jar:file:/a.jar!/b.png", "image.png"})
    void rejectsOtherSchemes(String uri) {
        assertEquals("chatimage.reject.scheme", rejection(uri));
    }

    @ParameterizedTest
    @ValueSource(strings = {"http:///image.png", "http:image.png", "http://bad_host/image.png"})
    void rejectsUrisWithoutAHost(String uri) {
        assertEquals("chatimage.reject.invalid-url", rejection(uri));
    }

    @Test
    void rejectsUserInfo() {
        assertEquals("chatimage.reject.invalid-url", rejection("http://name:secret@1.1.1.1/image.png"));
    }

    private static String rejection(String uri) {
        return assertThrows(ImageRejectedException.class, () -> ImageUriCheck.validateUri(URI.create(uri)))
                .key();
    }
}
