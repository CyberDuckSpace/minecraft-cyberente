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

import de.datenente.cyberente.switches.Switch;

/** What a server admin can switch on and off, in {@code config.json} or with {@code /cyberente features}. */
public enum Feature implements Switch<Feature> {
    // Chat
    /** Colors, pings, links and the look of chat messages. */
    CHAT("chat", "feature.chat"),
    CLEAR_CHAT("clearChat", "feature.clear-chat"),
    CHAT_IMAGE("chatImage", "feature.chat-image"),
    JOIN_LEAVE("joinLeave", "feature.join-leave"),
    /** The line on join and the hint about the mod. */
    WELCOME("welcome", "feature.welcome"),
    /** Texts above and below the names in the tab list. */
    TAB_LIST("tabList", "feature.tab-list"),
    // Players
    HOMES("homes", "feature.homes"),
    SPAWN("spawn", "feature.spawn"),
    /** Off unless switched on: fixed places are not wanted on every server. */
    WARPS("warps", "feature.warps", false),
    TPA("tpa", "feature.tpa"),
    /** {@code /back} to the place before a teleport. Off unless switched on, like the next one. */
    BACK_TELEPORT("backTeleport", "feature.back-teleport", false),
    /** {@code /back} to the place of a death: the way there would be part of the game. */
    BACK_DEATH("backDeath", "feature.back-death", false),
    MENU("menu", "feature.menu"),
    AFK("afk", "feature.afk"),
    /** The commands; the numbers are always counted. */
    STATS("stats", "feature.stats"),
    PING("ping", "feature.ping"),
    TRASH("trash", "feature.trash"),
    // World
    SIGNS("signs", "feature.signs"),
    SIT("sit", "feature.sit"),
    DROP_CHEST("dropChest", "feature.drop-chest"),
    REPLANT("replant", "feature.replant"),
    RECIPES("recipes", "feature.recipes"),
    DAY_NIGHT("dayNight", "feature.day-night"),
    // Death
    /** New skulls; those in the world can always be opened. */
    DEATH_SKULL("deathSkull", "feature.death-skull"),
    DEATH_LOCATION("deathLocation", "feature.death-location"),
    DEATH_MESSAGES("deathMessages", "feature.death-messages"),
    // Staff
    GAME_MODE("gameMode", "feature.game-mode"),
    TELEPORT("teleport", "feature.teleport"),
    HEAL("heal", "feature.heal"),
    GOD("god", "feature.god"),
    VANISH("vanish", "feature.vanish"),
    /** Marks for the two above, only for the staff. Off unless switched on. */
    STAFF_MARKS("staffMarks", "feature.staff-marks", false),
    INVSEE("invsee", "feature.invsee"),
    /** Off unless switched on: it breaks the creative mode in creative worlds and {@code /gm}. */
    CHEAT_BLOCK("cheatBlock", "feature.cheat-block", false);

    private final String id;
    private final String messageKey;

    /** What a missing entry in the file means. */
    private final boolean onByDefault;

    Feature(String id, String messageKey) {
        this(id, messageKey, true);
    }

    Feature(String id, String messageKey, boolean onByDefault) {
        this.id = id;
        this.messageKey = messageKey;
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

    public boolean isOnByDefault() {
        return this.onByDefault;
    }
}
