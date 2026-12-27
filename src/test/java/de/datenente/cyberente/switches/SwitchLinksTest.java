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
package de.datenente.cyberente.switches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.logging.Logger;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

class SwitchLinksTest {

    private static final SwitchLinks.Link OWN =
            new SwitchLinks.Link("cyberente features", "cyberente.features", "CyberEnte");
    private static final SwitchLinks.Link SPACE = new SwitchLinks.Link("space", "cyberente.space", "Space");

    @Test
    void pointsToTheOtherListsTheSenderMayOpen() {
        SwitchLinks links = new SwitchLinks(
                Messages.bundled(Logger.getLogger(SwitchLinksTest.class.getName())), mock(SwitchMenu.class));
        links.add(OWN);
        CommandSender admin = mock(CommandSender.class);
        when(admin.hasPermission("cyberente.space")).thenReturn(true);
        assertTrue(links.others(admin, OWN).isEmpty());

        links.add(SPACE);
        String line = PlainTextComponentSerializer.plainText()
                .serialize(links.others(admin, OWN).orElseThrow());
        assertEquals("Weitere Schalter: [Space]", line);
        assertTrue(links.others(admin, OWN).orElseThrow().toString().contains("/space"));
        assertEquals(List.of(SPACE), links.allowed(admin, OWN));
        // Not his own list, and none he may not open
        assertTrue(links.others(admin, SPACE).isEmpty());
    }
}
