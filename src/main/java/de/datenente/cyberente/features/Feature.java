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
package de.datenente.cyberente.features;

import java.util.Optional;

/** What a server admin can switch on and off, in {@code config.json} or with {@code /cyberente features}. */
public enum Feature implements Switch<Feature> {
    // Chat
    /** Colors, pings, links and the look of chat messages. */
    CHAT("chat", "feature.chat", Group.CHAT),
    CLEAR_CHAT("clearChat", "feature.clear-chat", Group.CHAT),
    CHAT_IMAGE("chatImage", "feature.chat-image", Group.CHAT),
    JOIN_LEAVE("joinLeave", "feature.join-leave", Group.CHAT),
    /** The line on join and the hint about the mod. */
    WELCOME("welcome", "feature.welcome", Group.CHAT),
    /** Texts above and below the names in the tab list. */
    TAB_LIST("tabList", "feature.tab-list", Group.CHAT),
    // Players
    HOMES("homes", "feature.homes", Group.TRAVEL),
    SPAWN("spawn", "feature.spawn", Group.TRAVEL),
    /** Off unless switched on: fixed places are not wanted on every server. */
    WARPS("warps", "feature.warps", Group.TRAVEL, false),
    TPA("tpa", "feature.tpa", Group.TRAVEL),
    /** {@code /back} to the place before a teleport. Off unless switched on, like the next one. */
    BACK_TELEPORT("backTeleport", "feature.back-teleport", Group.TRAVEL, false),
    /** {@code /back} to the place of a death: the way there would be part of the game. */
    BACK_DEATH("backDeath", "feature.back-death", Group.TRAVEL, false),
    /** Blind for a moment when travelling; each player can switch it off in {@code /settings}. */
    BLINDNESS("blindness", "feature.blindness", Group.TRAVEL),
    /** Friends on all servers; needs the database. Off unless switched on. */
    FRIENDS("friends", "feature.friends", Group.PEOPLE, false),
    MENU("menu", "feature.menu", Group.PEOPLE),
    AFK("afk", "feature.afk", Group.PEOPLE),
    /** The commands; the numbers are always counted. */
    STATS("stats", "feature.stats", Group.PEOPLE),
    PING("ping", "feature.ping", Group.PEOPLE),
    TRASH("trash", "feature.trash", Group.PEOPLE),
    // World
    SIGNS("signs", "feature.signs", Group.WORLD),
    SIT("sit", "feature.sit", Group.WORLD),
    DROP_CHEST("dropChest", "feature.drop-chest", Group.WORLD),
    REPLANT("replant", "feature.replant", Group.WORLD),
    RECIPES("recipes", "feature.recipes", Group.WORLD),
    DAY_NIGHT("dayNight", "feature.day-night", Group.WORLD),
    // Death
    /** New skulls; those in the world can always be opened. */
    DEATH_SKULL("deathSkull", "feature.death-skull", Group.DEATH),
    DEATH_LOCATION("deathLocation", "feature.death-location", Group.DEATH),
    DEATH_MESSAGES("deathMessages", "feature.death-messages", Group.DEATH),
    // Staff
    GAME_MODE("gameMode", "feature.game-mode", Group.ADMIN),
    TELEPORT("teleport", "feature.teleport", Group.ADMIN),
    HEAL("heal", "feature.heal", Group.ADMIN),
    GOD("god", "feature.god", Group.ADMIN),
    VANISH("vanish", "feature.vanish", Group.ADMIN),
    /** Marks for the two above, only for the staff. Off unless switched on. */
    STAFF_MARKS("staffMarks", "feature.staff-marks", Group.ADMIN, false),
    INVSEE("invsee", "feature.invsee", Group.ADMIN),
    /** Empties inventories for good. Off unless switched on. */
    INVCLEAR("invclear", "feature.invclear", Group.ADMIN, false),
    /** Off unless switched on: it breaks the creative mode in creative worlds and {@code /gm}. */
    CHEAT_BLOCK("cheatBlock", "feature.cheat-block", Group.ADMIN, false);

    /** In the window of the switches; some names are in the core. */
    private enum Group {
        CHAT("features.group.chat"),
        TRAVEL("features.group.travel"),
        PEOPLE("features.group.people"),
        WORLD("features.group.world"),
        DEATH("features.group.death"),
        ADMIN("features.group.admin");

        private final String key;

        Group(String key) {
            this.key = key;
        }
    }

    private final String id;
    private final String messageKey;
    private final Group group;

    /** What a missing entry in the file means. */
    private final boolean onByDefault;

    Feature(String id, String messageKey, Group group) {
        this(id, messageKey, group, true);
    }

    Feature(String id, String messageKey, Group group, boolean onByDefault) {
        this.id = id;
        this.messageKey = messageKey;
        this.group = group;
        this.onByDefault = onByDefault;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public String messageKey() {
        return this.messageKey;
    }

    @Override
    public Optional<String> groupKey() {
        return Optional.of(this.group.key);
    }

    /** Friends have an own command, menus and tables: they are only set up while the server starts. */
    @Override
    public boolean needsRestart() {
        return this == FRIENDS;
    }

    public boolean isOnByDefault() {
        return this.onByDefault;
    }
}
