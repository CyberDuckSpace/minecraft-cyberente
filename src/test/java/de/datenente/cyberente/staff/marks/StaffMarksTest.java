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
package de.datenente.cyberente.staff.marks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.Vanish;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StaffMarksTest {

    private final Vanish vanish = mock();
    private final Player staff = player(GodMode.PERMISSION);
    private final Player guest = mock();
    private final Player subject = mock();

    private StaffMarks marks;

    private static Player player(String permission) {
        Player player = mock();
        when(player.hasPermission(permission)).thenReturn(true);
        return player;
    }

    @BeforeEach
    void texts() {
        Messages messages = mock();
        when(messages.text(anyString())).thenAnswer(call -> Component.text((String) call.getArgument(0)));
        this.marks = new StaffMarks(this.vanish, messages);
    }

    private String seen(Player viewer, boolean god) {
        return this.marks
                .of(viewer, this.subject, god)
                .map(PlainTextComponentSerializer.plainText()::serialize)
                .orElse("");
    }

    @Test
    void onlyStaffSeesGodMode() {
        assertEquals("staff.mark.god", seen(this.staff, true));
        assertEquals("staff.mark.god", seen(player(Vanish.PERMISSION), true));
        assertEquals("", seen(this.guest, true));
        assertEquals("", seen(this.staff, false));
    }

    @Test
    void visibleStaffSeesNothingOfVanishedPlayers() {
        when(this.vanish.isVanished(this.subject)).thenReturn(true);
        assertEquals("", seen(this.staff, false));
        assertEquals("", seen(this.staff, true));
        assertEquals("", seen(this.guest, true));
    }

    @Test
    void vanishedPlayersSeeEachOther() {
        when(this.vanish.isVanished(this.subject)).thenReturn(true);
        when(this.vanish.isVanished(this.staff)).thenReturn(true);
        when(this.vanish.isVanished(this.guest)).thenReturn(true);
        assertEquals("staff.mark.vanish", seen(this.staff, false));
        assertEquals("staff.mark.god staff.mark.vanish", seen(this.staff, true));
        assertEquals("staff.mark.vanish", seen(this.guest, true), "vanished by somebody else");
    }
}
