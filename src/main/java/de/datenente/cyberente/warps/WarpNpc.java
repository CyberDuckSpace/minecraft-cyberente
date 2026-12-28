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
package de.datenente.cyberente.warps;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.npc.NpcKind;
import de.datenente.cyberente.npc.NpcLook;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.entity.Player;

/** An NPC of {@code /npc} that brings players to a warp, with the countdown and the permission of {@code /warp}. */
final class WarpNpc implements NpcKind {

    private final Messages messages;
    private final Warps warps;
    private final WarpTravel travel;
    private final BooleanSupplier enabled;

    WarpNpc(Messages messages, Warps warps, WarpTravel travel, BooleanSupplier enabled) {
        this.messages = messages;
        this.warps = warps;
        this.travel = travel;
        this.enabled = enabled;
    }

    /** In the file of the NPCs, so it never changes. */
    @Override
    public String id() {
        return "warp";
    }

    @Override
    public boolean needsTarget() {
        return true;
    }

    @Override
    public List<String> targets() {
        return this.warps.all().stream().map(Warp::id).toList();
    }

    @Override
    public NpcLook look(String warp) {
        Component name = this.warps.find(warp).map(Warp::name).orElseGet(() -> Component.text(warp));
        return new NpcLook(name, this.messages.text("warp.npc.description"), Color.TEAL);
    }

    @Override
    public void click(Player player, String warp) {
        if (!this.enabled.getAsBoolean()) {
            this.messages.send(player, "warp.npc.off");
            return;
        }
        if (!player.hasPermission(WarpCommand.PERMISSION)) {
            this.messages.send(player, "warp.npc.no-permission");
            return;
        }
        this.travel.start(player, warp);
    }
}
