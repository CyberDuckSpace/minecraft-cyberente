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

import de.datenente.cyberente.menu.MenuDialogs;
import de.datenente.cyberente.messages.Messages;
import io.papermc.paper.registry.data.dialog.ActionButton;
import java.util.List;
import java.util.function.Consumer;
import org.bukkit.entity.Player;

/** All warps as buttons, as form or chest. On the player's thread. */
public final class WarpMenu {

    private final MenuDialogs dialogs;
    private final Messages messages;
    private final Warps warps;

    public WarpMenu(MenuDialogs dialogs, Messages messages, Warps warps) {
        this.dialogs = dialogs;
        this.messages = messages;
        this.warps = warps;
    }

    void open(Player player) {
        List<ActionButton> buttons = buttons(player);
        if (buttons.isEmpty()) return;
        ActionButton close =
                ActionButton.builder(this.messages.text("menu.close")).build();
        this.dialogs.show(
                player,
                this.messages.text("menu.warps.title"),
                List.of(),
                List.of(),
                buttons,
                MenuDialogs.COLUMNS,
                close);
    }

    /** @param back opens the menu this one was opened from */
    public void open(Player player, Consumer<Player> back) {
        List<ActionButton> buttons = buttons(player);
        if (buttons.isEmpty()) return;
        this.dialogs.showSubmenu(player, "menu.warps.title", List.of(), List.of(), buttons, MenuDialogs.COLUMNS, back);
    }

    /** Tells the player if there are none. */
    private List<ActionButton> buttons(Player player) {
        List<Warp> all = this.warps.all();
        if (all.isEmpty()) this.messages.send(player, "warp.none");
        return all.stream()
                .map(warp -> this.dialogs.button(
                        warp.name(), warp.icon(), (clicker, view) -> this.dialogs.run(clicker, "warp " + warp.id())))
                .toList();
    }
}
