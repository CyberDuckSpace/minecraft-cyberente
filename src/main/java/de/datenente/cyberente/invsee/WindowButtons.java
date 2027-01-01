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
package de.datenente.cyberente.invsee;

import de.datenente.cyberente.inventories.ViewedItems;
import de.datenente.cyberente.invsee.InvseeWindow.Target;
import de.datenente.cyberente.invsee.Layout.Button;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.modes.PlayMode;
import de.datenente.cyberente.modes.PlayModes;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

/** How the buttons of an {@link InvseeWindow} look, and which of them there are for the shown items. */
final class WindowButtons {

    private final Target target;
    private final InventoryServers.Choice server;
    private final boolean mayModify;
    private final PlayModes modes;
    private final Messages messages;

    WindowButtons(
            Target target, InventoryServers.Choice server, boolean mayModify, PlayModes modes, Messages messages) {
        this.target = target;
        this.server = server;
        this.mayModify = mayModify;
        this.modes = modes;
        this.messages = messages;
    }

    /** Modes are only worth a button if there is a choice; an inventory has world groups instead. */
    static boolean isThere(Button button, ViewedItems items) {
        return button != Button.MODE || items.modes().size() > 1;
    }

    ItemStack icon(Button button, ViewedItems items) {
        return switch (button) {
            case INVENTORY -> icon(Material.CHEST, this.messages.text("invsee.button.inventory"), List.of());
            case ENDER_CHEST -> icon(Material.ENDER_CHEST, this.messages.text("invsee.button.ender"), List.of());
            case MODE ->
                icon(
                        Material.ENDER_EYE,
                        this.messages.text("invsee.button.mode", this.name(items.mode())),
                        this.choice(items.modes(), items.mode()));
            case GROUP ->
                icon(
                        Material.COMPASS,
                        this.messages.text("invsee.button.group", items.group()),
                        this.choice(items.groups(), items.group()));
            case INFO -> icon(Material.NAME_TAG, this.who(items), this.info(items));
            case LOG -> icon(Material.WRITABLE_BOOK, this.messages.text("invsee.button.log"), List.of());
            case CLOSE -> icon(Material.BARRIER, this.messages.text("invsee.button.close"), List.of());
        };
    }

    /** Plugins name the main mode of their own server only. */
    private String name(PlayMode mode) {
        return mode.isMain() && !this.server.own() ? this.messages.raw("modes.main") : this.modes.name(mode);
    }

    private <T> List<Component> choice(List<T> all, T now) {
        return this.messages.lines("invsee.button.choice-lore", all.indexOf(now) + 1, all.size());
    }

    private Component who(ViewedItems items) {
        if (!this.server.own()) {
            return this.messages.text("invsee.info.elsewhere", this.target.name(), this.server.name());
        }
        return this.messages.text(items.online() ? "invsee.info.online" : "invsee.info.offline", this.target.name());
    }

    private List<Component> info(ViewedItems items) {
        if (!this.mayModify) return this.messages.lines("invsee.info.view");
        if (!this.server.own()) return this.messages.lines("invsee.info.modify-elsewhere");
        return this.messages.lines(items.online() ? "invsee.info.modify" : "invsee.info.modify-offline");
    }

    static ItemStack icon(Material material, Component name, List<Component> lore) {
        ItemStack item = ItemStack.of(material);
        item.editMeta(meta -> {
            meta.displayName(name.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            meta.lore(lore.stream()
                    .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                    .toList());
        });
        return item;
    }
}
