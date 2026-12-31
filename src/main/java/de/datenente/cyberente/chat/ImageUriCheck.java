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

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.util.Locale;

/** Which addresses the server may download an image from: only public ones. */
final class ImageUriCheck {

    private ImageUriCheck() {}

    /**
     * Rejects non-http(s) URLs and hosts that resolve to local or private addresses (SSRF).
     *
     * <p>Known limitation (DNS rebinding): the host is resolved here and again by the
     * {@link HttpClient} when it connects, so a DNS server answering with a public address first
     * and an internal one second could bypass this check. Pinning the checked address is not
     * possible with the JDK client (the {@code Host} header is restricted and TLS needs the host
     * name). Accepted because {@code /ci} is restricted to OPs ({@code cyberente.chatimage}).
     */
    static void validateUri(URI uri) throws ImageRejectedException {
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            throw new ImageRejectedException("chatimage.reject.scheme");
        }
        String host = uri.getHost();
        if (host == null || host.isBlank() || uri.getUserInfo() != null) {
            throw new ImageRejectedException("chatimage.reject.invalid-url");
        }

        InetAddress[] addresses;
        try {
            addresses = InetAddress.getAllByName(host);
        } catch (UnknownHostException ex) {
            throw new ImageRejectedException("chatimage.reject.unknown-host");
        }
        for (InetAddress address : addresses) {
            if (isInternalAddress(address)) {
                throw new ImageRejectedException("chatimage.reject.internal");
            }
        }
    }

    static boolean isInternalAddress(InetAddress address) {
        if (address.isLoopbackAddress()
                || address.isSiteLocalAddress()
                || address.isLinkLocalAddress()
                || address.isAnyLocalAddress()
                || address.isMulticastAddress()) {
            return true;
        }
        byte[] bytes = address.getAddress();
        if (address instanceof Inet6Address) {
            // Unique local addresses fc00::/7
            if ((bytes[0] & 0xFE) == 0xFC) return true;
            // IPv4-mapped / -compatible: check the embedded IPv4 address
            boolean mapped = true;
            for (int i = 0; i < 10; i++) mapped &= bytes[i] == 0;
            if (mapped
                    && ((bytes[10] == (byte) 0xFF && bytes[11] == (byte) 0xFF) || (bytes[10] == 0 && bytes[11] == 0))) {
                try {
                    return isInternalAddress(
                            InetAddress.getByAddress(new byte[] {bytes[12], bytes[13], bytes[14], bytes[15]}));
                } catch (UnknownHostException ex) {
                    return true;
                }
            }
            return false;
        }
        int first = bytes[0] & 0xFF;
        int second = bytes[1] & 0xFF;
        // 0.0.0.0/8, carrier-grade NAT 100.64.0.0/10
        return first == 0 || (first == 100 && second >= 64 && second <= 127);
    }
}
