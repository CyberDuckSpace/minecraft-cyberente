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

import de.datenente.cyberente.commands.HelpSubcommand;
import de.datenente.cyberente.commands.SignCommand;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuButton;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * The quick menu ({@code /menu}): menus with buttons for the most used commands, for Java and
 * Bedrock players alike (Geyser shows dialogs as forms).
 *
 * <p>Menus are built on every open, so every player only sees buttons for commands they may use.
 * Buttons run server callbacks; the callback hops to the player's entity scheduler and runs the
 * command there, so inputs go through the same checks as in the chat.
 */
public final class QuickMenu {

    /** Permission for {@code /menu} and the quick actions entry. */
    public static final String PERMISSION = "cyberente.menu";

    /** Custom click identifier of the quick actions dialog in the datapack. */
    public static final Key OPEN_ACTION = Key.key("cyberente", "menu");

    /** Game modes offered by the game mode menu, in this order. */
    static final List<String> GAME_MODES = List.of("survival", "creative", "adventure", "spectator");

    // region Entries
    /** The buttons of the main menu, each only with the permission of its command and while its feature is on. */
    public enum Entry {
        HOMES("menu.homes", "cyberente.home", Feature.HOMES, Material.OAK_DOOR),
        AFK("menu.afk", "cyberente.afk", Feature.AFK, Material.CLOCK),
        TRASH("menu.trash", "cyberente.trash", Feature.TRASH, Material.LAVA_BUCKET),
        DEATH_MESSAGES(
                "menu.deathmessages", "cyberente.deathmessages", Feature.DEATH_MESSAGES, Material.SKELETON_SKULL),
        STATS("menu.stats", "cyberente.playtime", Feature.STATS, Material.WRITABLE_BOOK),
        SIGN("menu.sign", "cyberente.sign.color", Feature.SIGNS, Material.OAK_SIGN),
        GAME_MODE("menu.gamemode", "cyberente.gamemode", Feature.GAME_MODE, Material.COMMAND_BLOCK),
        HELP("menu.help", HelpSubcommand.PERMISSION, null, Material.KNOWLEDGE_BOOK);

        final String key;
        final String permission;

        /** The button is there while this feature is on; null for always. */
        final @Nullable Feature feature;

        /** Its item for players who see menus as chest. */
        final Material icon;

        Entry(String key, String permission, @Nullable Feature feature, Material icon) {
            this.icon = icon;
            this.key = key;
            this.permission = permission;
            this.feature = feature;
        }

        public String key() {
            return this.key;
        }

        public String permission() {
            return this.permission;
        }
    }

    /** The buttons of the statistics menu: label, command and permission. */
    record Stat(String key, String command, String permission, Material icon) {}

    static final List<Stat> STATS = List.of(
            new Stat("menu.stats.playtime", "playtime", "cyberente.playtime", Material.CLOCK),
            new Stat("menu.stats.death", "death", "cyberente.death", Material.SKELETON_SKULL),
            new Stat("menu.stats.seen", "seen", "cyberente.seen", Material.ENDER_EYE),
            new Stat("menu.stats.info", "info", "cyberente.info", Material.NAME_TAG));
    // endregion

    private final Menus menus;
    private final Messages messages;
    private final HomesMenu homes;
    private final SignMenu sign;
    private final Switches<Feature> features;

    /** The last button. */
    private @Nullable MenuButton settings;

    /** Buttons of other plugins and for places. */
    private final List<MenuButton> added = new CopyOnWriteArrayList<>();

    /** @param travelMenus for the homes */
    public QuickMenu(
            Menus menus,
            Menus travelMenus,
            Messages messages,
            HomeDatabase homeDatabase,
            SignCommand signCommand,
            Switches<Feature> features) {
        this.features = features;
        this.menus = menus;
        this.messages = messages;
        this.homes = new HomesMenu(travelMenus, messages, homeDatabase, this::open);
        this.sign = new SignMenu(menus, messages, signCommand, this::open);
    }

    /** The button for the settings of the player, always at the end. */
    public void setSettings(MenuButton button) {
        this.settings = button;
    }

    /** Adds a button to the main menu, mostly of another plugin. */
    public void addButton(MenuButton button) {
        this.added.add(button);
    }

    // region Menus
    /** Opens the main menu, if the feature is on. Call on the player's thread. */
    public void open(Player player) {
        if (!this.features.isOn(Feature.MENU)) {
            this.messages.send(player, "menu.disabled");
            return;
        }
        List<MenuEntry> buttons = new ArrayList<>();
        // Places and vehicles first, help and settings last
        addOwn(player, buttons, entry -> entry == Entry.HOMES);
        for (MenuButton button : this.added) addOther(player, buttons, button);
        addOwn(player, buttons, entry -> entry != Entry.HOMES);
        if (this.settings != null) addOther(player, buttons, this.settings);
        if (buttons.isEmpty()) {
            this.messages.send(player, "menu.empty");
            return;
        }
        this.menus.show(
                player,
                Menu.list(this.messages.text("menu.title")).buttons(buttons).build());
    }

    private void addOwn(Player player, List<MenuEntry> buttons, Predicate<Entry> wanted) {
        for (Entry entry : Entry.values()) {
            if (!wanted.test(entry) || !isShown(entry) || !player.hasPermission(entry.permission)) continue;
            buttons.add(MenuEntry.of(this.messages.text(entry.key), entry.icon, clicker -> select(clicker, entry)));
        }
    }

    private void addOther(Player player, List<MenuEntry> buttons, MenuButton button) {
        if (!button.shown().getAsBoolean() || !player.hasPermission(button.permission())) return;
        buttons.add(MenuEntry.of(button.label(), button.icon(), button.onClick()));
    }

    boolean isShown(Entry entry) {
        return entry.feature == null || this.features.isOn(entry.feature);
    }

    void select(Player player, Entry entry) {
        switch (entry) {
            case HOMES -> this.homes.homesMenu(player);
            case AFK -> player.performCommand("afk");
            case TRASH -> player.performCommand("trash");
            case DEATH_MESSAGES -> player.performCommand("deathmessages");
            case STATS -> statsMenu(player);
            case SIGN -> this.sign.signMenu(player);
            case HELP -> player.performCommand("cyberente help");
            case GAME_MODE -> gameModeMenu(player);
        }
    }

    void statsMenu(Player player) {
        List<MenuEntry> buttons = new ArrayList<>();
        for (Stat stat : STATS) {
            if (!player.hasPermission(stat.permission())) continue;
            buttons.add(MenuEntry.of(
                    this.messages.text(stat.key()), stat.icon(), clicker -> clicker.performCommand(stat.command())));
        }
        submenu(player, "menu.stats.title", buttons);
    }

    private static Material gameModeIcon(String mode) {
        return switch (mode) {
            case "creative" -> Material.GRASS_BLOCK;
            case "adventure" -> Material.FILLED_MAP;
            case "spectator" -> Material.ENDER_EYE;
            default -> Material.IRON_SWORD;
        };
    }

    void gameModeMenu(Player player) {
        List<MenuEntry> buttons = new ArrayList<>();
        for (String mode : GAME_MODES) {
            Component label = this.messages.text("gamemode.name." + mode);
            buttons.add(MenuEntry.of(label, gameModeIcon(mode), clicker -> clicker.performCommand("gm " + mode)));
        }
        submenu(player, "menu.gamemode", buttons);
    }

    private void submenu(Player player, String titleKey, List<MenuEntry> buttons) {
        this.menus.show(
                player,
                Menu.list(this.messages.text(titleKey))
                        .buttons(buttons)
                        .back(this::open)
                        .build());
    }
    // endregion
}
