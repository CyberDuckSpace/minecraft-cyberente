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
package de.datenente.cyberente.quickmenu;

import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuAnswers;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.MenuInput;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/** The homes of a player: teleport, set and delete. {@code /home list} and a part of the {@link QuickMenu}. */
public final class HomesMenu {

    /** Same limit as the home names of {@code /home}. */
    static final int HOME_NAME_LENGTH = 32;

    private static final String NAME = "name";

    private final Menus menus;
    private final Messages messages;
    private final HomeDatabase homeDatabase;

    /** Homes per player. */
    private final int maxHomes;

    public HomesMenu(Menus menus, Messages messages, HomeDatabase homeDatabase, int maxHomes) {
        this.menus = menus;
        this.messages = messages;
        this.homeDatabase = homeDatabase;
        this.maxHomes = maxHomes;
    }

    /**
     * Homes as buttons (click = teleport), plus setting and deleting. On the player's thread.
     *
     * @param back the menu before, null for none
     */
    public void open(Player player, @Nullable Consumer<Player> back) {
        List<String> homes = cachedHomes(player);
        Menu.Builder menu = Menu.list(this.messages.text("menu.homes.title")).searchable();
        if (back != null) menu.back(back);
        if (homes.isEmpty()) menu.text(this.messages.text("menu.homes.none"));
        else menu.text(this.messages.text("menu.homes.count", homes.size(), this.maxHomes));
        for (String home : homes) {
            menu.button(MenuEntry.of(
                    Component.text(home), Material.OAK_DOOR, clicker -> clicker.performCommand("home " + home)));
        }
        menu.button(MenuEntry.of(
                this.messages.text("menu.homes.new"), Material.LIME_DYE, clicker -> this.setHomeMenu(clicker, back)));
        if (!homes.isEmpty()) {
            menu.button(MenuEntry.of(
                    this.messages.text("menu.homes.delete"),
                    Material.LAVA_BUCKET,
                    clicker -> this.deleteHomeMenu(clicker, back)));
        }
        this.menus.show(player, menu.build());
    }

    /** Cached per player (refreshed on join and after set/delete), no DB query in a menu. */
    private List<String> cachedHomes(Player player) {
        return this.homeDatabase.getCachedHomeNames(player.getUniqueId());
    }

    /** Closing it counts as a click; without a name that is "back". */
    private void setHomeMenu(Player player, @Nullable Consumer<Player> back) {
        this.menus.show(
                player,
                Menu.page(
                        this.messages.text("menu.homes.set.title"),
                        List.of(this.messages.text("menu.homes.set.hint")),
                        List.of(new MenuInput.Text(NAME, this.messages.text("menu.homes.name"), HOME_NAME_LENGTH)),
                        MenuEntry.withAnswers(
                                this.messages.text("menu.homes.set"),
                                Material.LIME_DYE,
                                (clicker, answers) -> this.setHome(clicker, answers, back))));
    }

    private void setHome(Player player, MenuAnswers answers, @Nullable Consumer<Player> back) {
        String name = answers.text(NAME).orElse("").strip();
        if (name.isEmpty()) open(player, back);
        else player.performCommand("home set " + name);
    }

    private void deleteHomeMenu(Player player, @Nullable Consumer<Player> back) {
        List<String> homes = cachedHomes(player);
        if (homes.isEmpty()) {
            open(player, back);
            return;
        }
        Menu.Builder menu = Menu.list(this.messages.text("menu.homes.delete.title"))
                .searchable()
                .back(clicker -> this.open(clicker, back));
        for (String home : homes) {
            menu.button(MenuEntry.of(
                    Component.text(home), Material.OAK_DOOR, clicker -> confirmDeleteHome(clicker, home, back)));
        }
        this.menus.show(player, menu.build());
    }

    private void confirmDeleteHome(Player player, String home, @Nullable Consumer<Player> back) {
        this.menus.show(
                player,
                Menu.question(
                        this.messages.text("menu.homes.delete.title"),
                        List.of(this.messages.text("menu.homes.delete.confirm", home)),
                        MenuEntry.of(
                                this.messages.text("menu.homes.delete.yes"),
                                Material.LAVA_BUCKET,
                                clicker -> clicker.performCommand("home delete " + home)),
                        MenuEntry.of(
                                this.messages.text("menu.homes.delete.no"),
                                Material.ARROW,
                                clicker -> this.deleteHomeMenu(clicker, back))));
    }
}
