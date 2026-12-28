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

import de.datenente.cyberente.commands.FlagCommand;
import de.datenente.cyberente.commands.SignCommand;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.flags.FlagDesign;
import de.datenente.cyberente.flags.FlagDesigns;
import de.datenente.cyberente.flags.FlagItem;
import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.menu.MenuButton;
import de.datenente.cyberente.menu.MenuDialogs;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.switches.Switches;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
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
 * <p>Dialogs are built on every open, so every player only sees buttons for commands they may use.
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
        FLAG("menu.flag", "cyberente.flag", Feature.FLAGS, Material.WHITE_BANNER),
        GAME_MODE("menu.gamemode", "cyberente.gamemode", Feature.GAME_MODE, Material.COMMAND_BLOCK),
        HELP("menu.help", RootCommand.PERMISSION, null, Material.KNOWLEDGE_BOOK);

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

    final MenuDialogs dialogs;
    final Messages messages;
    final FlagDesigns flagDesigns;
    final HomesMenu homes;
    final SignMenu sign;
    private final Switches<Feature> features;

    /** The last button. */
    private @Nullable MenuButton settings;

    /** Buttons of other plugins and for places. */
    private final List<MenuButton> added = new CopyOnWriteArrayList<>();

    public QuickMenu(
            MenuDialogs dialogs,
            Messages messages,
            HomeDatabase homeDatabase,
            FlagDesigns flagDesigns,
            SignCommand signCommand,
            Switches<Feature> features) {
        this.features = features;
        this.dialogs = dialogs;
        this.messages = messages;
        this.flagDesigns = flagDesigns;
        this.homes = new HomesMenu(dialogs, messages, homeDatabase, this::open);
        this.sign = new SignMenu(dialogs, messages, signCommand, this::open);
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
        List<ActionButton> buttons = new ArrayList<>();
        // Places and vehicles first, help and settings last
        addOwn(player, buttons, entry -> entry == Entry.HOMES);
        for (MenuButton button : this.added) addOther(player, buttons, button);
        addOwn(player, buttons, entry -> entry != Entry.HOMES);
        if (this.settings != null) addOther(player, buttons, this.settings);
        if (buttons.isEmpty()) {
            this.messages.send(player, "menu.empty");
            return;
        }
        ActionButton close =
                ActionButton.builder(this.messages.text("menu.close")).build();
        this.dialogs.show(
                player, this.messages.text("menu.title"), List.of(), List.of(), buttons, MenuDialogs.COLUMNS, close);
    }

    private void addOwn(Player player, List<ActionButton> buttons, Predicate<Entry> wanted) {
        for (Entry entry : Entry.values()) {
            if (!wanted.test(entry) || !isShown(entry) || !player.hasPermission(entry.permission)) continue;
            buttons.add(this.dialogs.button(
                    this.messages.text(entry.key), entry.icon, (clicker, view) -> select(clicker, entry)));
        }
    }

    private void addOther(Player player, List<ActionButton> buttons, MenuButton button) {
        if (!button.shown().getAsBoolean() || !player.hasPermission(button.permission())) return;
        buttons.add(this.dialogs.button(
                button.label(),
                button.icon(),
                (clicker, view) -> button.onClick().accept(clicker)));
    }

    boolean isShown(Entry entry) {
        return entry.feature == null || this.features.isOn(entry.feature);
    }

    void select(Player player, Entry entry) {
        switch (entry) {
            case HOMES -> this.homes.homesMenu(player);
            case AFK -> this.dialogs.run(player, "afk");
            case TRASH -> this.dialogs.run(player, "trash");
            case DEATH_MESSAGES -> this.dialogs.run(player, "deathmessages");
            case STATS -> statsMenu(player);
            case SIGN -> this.sign.signMenu(player);
            case FLAG -> flagMenu(player);
            case HELP -> this.dialogs.run(player, "cyberente help");
            case GAME_MODE -> gameModeMenu(player);
        }
    }

    void statsMenu(Player player) {
        List<ActionButton> buttons = new ArrayList<>();
        for (Stat stat : STATS) {
            if (!player.hasPermission(stat.permission())) continue;
            buttons.add(this.dialogs.button(
                    this.messages.text(stat.key()),
                    stat.icon(),
                    (clicker, view) -> this.dialogs.run(clicker, stat.command())));
        }
        this.dialogs.showSubmenu(
                player, "menu.stats.title", List.of(), List.of(), buttons, MenuDialogs.COLUMNS, this::open);
    }

    void flagMenu(Player player) {
        List<SingleOptionDialogInput.OptionEntry> designs = new ArrayList<>();
        for (FlagDesign design : this.flagDesigns.all()) {
            Component display = Component.text(design.name());
            designs.add(SingleOptionDialogInput.OptionEntry.create(design.id(), display, designs.isEmpty()));
        }
        List<SingleOptionDialogInput.OptionEntry> sizes = new ArrayList<>();
        for (String size : FlagItem.Size.NAMES) {
            boolean initial = size.equals(FlagItem.Size.DEFAULT.label());
            sizes.add(SingleOptionDialogInput.OptionEntry.create(size, Component.text(size), initial));
        }
        List<DialogInput> inputs = new ArrayList<>();
        if (!designs.isEmpty()) {
            inputs.add(DialogInput.singleOption("design", this.messages.text("menu.flag.design"), designs)
                    .width(MenuDialogs.INPUT_WIDTH)
                    .build());
        }
        inputs.add(DialogInput.singleOption("size", this.messages.text("menu.flag.size"), sizes)
                .width(MenuDialogs.INPUT_WIDTH)
                .build());
        inputs.add(DialogInput.numberRange("amount", this.messages.text("menu.flag.amount"), 1, FlagCommand.MAX_AMOUNT)
                .step(1f)
                .initial(1f)
                .width(MenuDialogs.INPUT_WIDTH)
                .build());
        List<ActionButton> buttons = List.of(
                this.dialogs.button(this.messages.text("menu.flag.get"), Material.WHITE_BANNER, this::giveFlag),
                this.dialogs.button(
                        this.messages.text("menu.flag.remove"),
                        Material.SHEARS,
                        (clicker, view) -> this.dialogs.run(clicker, "flag remove")),
                this.dialogs.button(
                        this.messages.text("menu.flag.list"),
                        Material.FILLED_MAP,
                        (clicker, view) -> this.dialogs.run(clicker, "flag list")));
        this.dialogs.showSubmenu(
                player, "menu.flag.title", List.of(), inputs, buttons, MenuDialogs.COLUMNS, this::open);
    }

    void giveFlag(Player player, DialogResponseView view) {
        String design = view.getText("design");
        String size = view.getText("size");
        Float amount = view.getFloat("amount");
        if (design == null || size == null) return;
        int count = amount == null ? 1 : Math.round(amount);
        this.dialogs.run(player, "flag item " + design + " " + size + " " + count);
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
        List<ActionButton> buttons = new ArrayList<>();
        for (String mode : GAME_MODES) {
            Component label = this.messages.text("gamemode.name." + mode);
            buttons.add(this.dialogs.button(
                    label, gameModeIcon(mode), (clicker, view) -> this.dialogs.run(clicker, "gm " + mode)));
        }
        this.dialogs.showSubmenu(
                player, "menu.gamemode", List.of(), List.of(), buttons, MenuDialogs.COLUMNS, this::open);
    }
    // endregion
}
