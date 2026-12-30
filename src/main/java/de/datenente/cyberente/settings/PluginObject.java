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
package de.datenente.cyberente.settings;

import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/**
 * {@code plugins/CyberEnte/config.json}: values a server admin may change. A feature without values is a switch at the
 * top, one with values a section with {@code enabled} (layout 2, {@link PluginConfigUpgrade}). Gson keeps the defaults
 * below for keys missing in the file; the file is saved once on start, so new keys show up. Read on start, changes need
 * a restart; {@code /cyberente features} changes the switches while the server runs. Limits are checked in
 * {@code PluginConfig}.
 */
@Getter
@Setter
public class PluginObject {
    // Version of the file layout (PluginConfig#CONFIG_VERSION). Not to be changed by hand
    int configVersion = 0;

    // region Switches
    boolean blindness = true;
    boolean chat = true;
    // Off: it breaks the creative mode in creative worlds and /gm
    boolean cheatBlock = false;
    boolean clearChat = true;
    boolean dayNight = true;
    // Off: needs the database
    boolean friends = false;
    boolean gameMode = true;
    boolean god = true;
    boolean heal = true;
    boolean joinLeave = true;
    boolean menu = true;
    boolean ping = true;
    // /player
    boolean player = true;
    boolean recipes = true;
    boolean replant = true;
    boolean sit = true;
    // Off: [God] and [Vanish] at the names only where wanted
    boolean staffMarks = false;
    boolean tabList = true;
    boolean teleport = true;
    boolean trash = true;
    // Off: fixed places are not wanted on every server
    boolean warps = false;
    boolean welcome = true;
    // endregion

    // region Sections
    // /home
    Homes homes = new Homes();
    // AFK detection
    Afk afk = new Afk();
    // /chatimage (/ci)
    ChatImage chatImage = new ChatImage();
    // /sign and colored signs
    Signs signs = new Signs();
    // Throwing items into a chest
    DropChest dropChest = new DropChest();
    // /playtime top, /death top
    Stats stats = new Stats();
    // /tpa, /tpahere
    Tpa tpa = new Tpa();
    // /spawn, /warp, /back
    Spawn spawn = new Spawn();
    // /vanish
    Vanish vanish = new Vanish();
    // /back
    Back back = new Back();
    // Death skull, place and messages
    Death death = new Death();
    // endregion

    // region Flags of layout 1
    /*
     * The switch (features.flags) and the limits of the flags up to 3.11.6. Never used here, kept until CyberEnte-Space
     * has taken them over from this file (FlagTakeover). Missing in new files.
     */
    @Nullable JsonElement features;

    @Nullable JsonElement flags;
    // endregion

    /** {@code "homes"}. */
    @Getter
    @Setter
    public static class Homes {
        boolean enabled = true;
        // Homes per player
        int max = 3;
    }

    /** {@code "afk"}. */
    @Getter
    @Setter
    public static class Afk {
        boolean enabled = true;
        // Seconds without moving until a player is AFK
        int timeoutSeconds = 300;
    }

    /** {@code "chatImage"}. */
    @Getter
    @Setter
    public static class ChatImage {
        boolean enabled = true;
        // Waiting time between two images of a player (permission cyberente.chatimage.bypasscooldown skips it)
        int cooldownSeconds = 30;
        // Largest picture in the chat, in characters and lines
        int maxWidth = 60;
        int maxHeight = 40;
    }

    /** {@code "signs"}. */
    @Getter
    @Setter
    public static class Signs {
        boolean enabled = true;
        // How far away (blocks) the sign for /sign may be
        int range = 5;
    }

    /** {@code "dropChest"}. */
    @Getter
    @Setter
    public static class DropChest {
        boolean enabled = true;
        // How far away (blocks) a chest may be to throw items into it
        int range = 10;
    }

    /** {@code "stats"}. */
    @Getter
    @Setter
    public static class Stats {
        boolean enabled = true;
        // Entries of the leaderboards (/playtime top, /death top)
        int topLimit = 10;
    }

    /** {@code "tpa"}. */
    @Getter
    @Setter
    public static class Tpa {
        boolean enabled = true;
        // A request expires after this many seconds
        int timeoutSeconds = 60;
        // Waiting time between two requests of a player
        int cooldownSeconds = 10;
        // Countdown before the teleport after accepting; moving to another block cancels it. 0 = at once
        int warmupSeconds = 3;
    }

    /** {@code "spawn"}. */
    @Getter
    @Setter
    public static class Spawn {
        boolean enabled = true;
        // Countdown before /spawn, /warp and /back; moving to another block cancels it. 0 = at once
        int warmupSeconds = 3;
    }

    /** {@code "vanish"}. */
    @Getter
    @Setter
    public static class Vanish {
        boolean enabled = true;
        // Vanished players pick up items
        boolean itemPickup = false;
        // Vanished players open chests, barrels and shulker boxes without animation and sound
        boolean silentContainers = true;
        // Vanished players see other vanished players glowing
        boolean glow = true;
    }

    /** {@code "back"}: where {@code /back} leads, no {@code enabled}. Off: the way back would be part of the game. */
    @Getter
    @Setter
    public static class Back {
        boolean afterTeleport = false;
        boolean afterDeath = false;
    }

    /** {@code "death"}. */
    @Getter
    @Setter
    public static class Death {
        // New skulls with the items; those in the world can always be opened
        boolean skull = true;
        boolean location = true;
        boolean messages = true;
    }
}
