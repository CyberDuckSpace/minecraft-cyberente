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
package de.datenente.cyberente.tablist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.network.NetworkServer;
import de.datenente.cyberente.network.ServerAddress;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

class TabListTextsTest {

    static final Messages MESSAGES = Messages.bundled(Logger.getLogger(TabListTextsTest.class.getName()));
    static final String LOGO = "\uE000";

    static NetworkServer server(String name, boolean online, int players, String... names) {
        Map<UUID, String> named =
                List.of(names).stream().collect(Collectors.toMap(player -> UUID.randomUUID(), player -> player));
        ServerAddress address = new ServerAddress("localhost", 25565);
        return new NetworkServer(name, "", Map.of(), address, address, true, online, players, 20, named);
    }

    static String plain(Component text) {
        return PlainTextComponentSerializer.plainText().serialize(text);
    }

    static TranslatableComponent logo(Component text) {
        if (text instanceof TranslatableComponent translatable) return translatable;
        return text.children().stream()
                .map(TabListTextsTest::logo)
                .filter(found -> found != null)
                .findFirst()
                .orElse(null);
    }

    @Test
    void theHeaderNamesTheServer() {
        assertTrue(plain(new TabListTexts(MESSAGES, "space").header(true)).contains("Server: space"));
        assertTrue(plain(new TabListTexts(MESSAGES, "server").header(true)).contains("Server: CyberEnte"));
    }

    /** The client takes the first argument if its pack knows the key, else the second. */
    @Test
    void javaPlayersWithoutTheLogoSeeText() {
        TranslatableComponent logo = logo(new TabListTexts(MESSAGES, "space").header(false));
        assertEquals("cyberente.logo", logo.key());
        assertEquals("%2$s", logo.fallback());
        Component glyph = logo.arguments().get(0).asComponent();
        assertTrue(plain(glyph).startsWith(LOGO), plain(glyph));
        assertTrue(
                glyph.toString().contains("cyberente:logo") || glyph.toString().contains("\"logo\""), glyph.toString());
        assertEquals("CyberEnte", plain(logo.arguments().get(1).asComponent()));
    }

    @Test
    void bedrockPlayersGetNoLogo() {
        Component header = new TabListTexts(MESSAGES, "space").header(true);
        assertEquals(null, logo(header));
        assertFalse(plain(header).contains(LOGO));
        assertTrue(plain(header).contains("CyberEnte"));
    }

    @Test
    void theFooterListsTheOthersThatAreOnline() {
        TabListTexts texts = new TabListTexts(MESSAGES, "space");
        List<OtherServer> others = OtherServer.of(
                List.of(
                        server("creative", true, 2),
                        server("old", false, 0),
                        server("space", true, 1, "Here"),
                        server("survival", true, 2, "bob", "Anna")),
                "space");
        assertEquals(
                List.of("creative", "survival"),
                others.stream().map(OtherServer::name).toList());
        String footer = plain(texts.footer(others));
        assertTrue(footer.endsWith("creative (2)\nsurvival (2): Anna, bob"), footer);
        assertEquals(Component.empty(), texts.footer(List.of()));
    }

    @Test
    void longListsAreCut() {
        String[] names =
                IntStream.range(0, 12).mapToObj(i -> "P" + (char) ('a' + i)).toArray(String[]::new);
        List<OtherServer> others = OtherServer.of(List.of(server("survival", true, 12, names)), "space");
        assertEquals(OtherServer.MAX_NAMES, others.getFirst().names().size());
        String footer = plain(new TabListTexts(MESSAGES, "space").footer(others));
        assertTrue(footer.endsWith("Pf und 6 weitere"), footer);
    }

    @Test
    void longNamesAreCutEarlier() {
        String[] names = IntStream.range(0, 5)
                .mapToObj(i -> (char) ('a' + i) + "x".repeat(15))
                .toArray(String[]::new);
        OtherServer other = OtherServer.of(List.of(server("survival", true, 5, names)), "space")
                .getFirst();
        assertEquals(3, other.names().size());
        assertEquals(2, other.more());
    }
}
