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

import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/** All warps as buttons. On the player's thread. */
public final class WarpMenu {

    private final Menus menus;
    private final Messages messages;
    private final Warps warps;

    public WarpMenu(Menus menus, Messages messages, Warps warps) {
        this.menus = menus;
        this.messages = messages;
        this.warps = warps;
    }

    void open(Player player) {
        open(player, null);
    }

    /** @param back opens the menu this one was opened from, null for none */
    public void open(Player player, @Nullable Consumer<Player> back) {
        List<Warp> all = this.warps.all();
        if (all.isEmpty()) {
            this.messages.send(player, "warp.none");
            return;
        }
        Menu.Builder menu = Menu.list(this.messages.text("menu.warps.title")).searchable();
        for (Warp warp : all) {
            menu.button(MenuEntry.of(warp.name(), warp.icon(), clicker -> clicker.performCommand("warp " + warp.id())));
        }
        if (back != null) menu.back(back);
        this.menus.show(player, menu.build());
    }
}
