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

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.Vanish;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;

/**
 * Who sees which mark. God mode is for the staff only, and vanished players are only there for other vanished players, so
 * the marks must never be part of something everybody gets.
 */
public final class StaffMarks {

    private final Vanish vanish;
    private final Component god;
    private final Component vanished;

    public StaffMarks(Vanish vanish, Messages messages) {
        this.vanish = vanish;
        this.god = messages.text("staff.mark.god");
        this.vanished = messages.text("staff.mark.vanish");
    }

    /** Whether the player may use {@code /god} or {@code /vanish}. */
    static boolean isStaff(Player player) {
        return player.hasPermission(GodMode.PERMISSION) || player.hasPermission(Vanish.PERMISSION);
    }

    /** What {@code viewer} sees at the name of {@code subject}, also at his own; empty without a mark. */
    Optional<Component> of(Player viewer, Player subject, boolean subjectIsGod) {
        boolean subjectVanished = this.vanish.isVanished(subject);
        if (subjectVanished && !this.vanish.isVanished(viewer)) return Optional.empty();
        List<Component> marks = new ArrayList<>(2);
        if (subjectIsGod && isStaff(viewer)) marks.add(this.god);
        if (subjectVanished) marks.add(this.vanished);
        if (marks.isEmpty()) return Optional.empty();
        return Optional.of(Component.join(JoinConfiguration.spaces(), marks));
    }
}
