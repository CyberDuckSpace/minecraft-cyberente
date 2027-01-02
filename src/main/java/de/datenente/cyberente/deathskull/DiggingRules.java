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
package de.datenente.cyberente.deathskull;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/** Who cannot dig where he is, and who must not get his things now. On the player's thread. */
final class DiggingRules {

    /** Of Space: the own things of somebody who works with others, for example in {@code /build}; and their group of worlds. */
    private static final NamespacedKey PUT_AWAY = new NamespacedKey("cyberente", "put_away");

    private static final NamespacedKey PUT_AWAY_GROUP = new NamespacedKey("cyberente", "group");

    /** Of Core: the group of worlds his inventory is from. */
    private static final NamespacedKey INVENTORY_GROUP = new NamespacedKey("cyberente", "inventory_group");

    /** Somebody outside reaches this far into the spawn protection; a bit more than he can. */
    private static final int REACH = 8;

    private DiggingRules() {}

    /** Whether the game lets nobody like him break a block here: for him the first hit counts. */
    static boolean refuses(Player player, Block block) {
        return player.getGameMode() == GameMode.ADVENTURE || isSpawnProtected(player, block.getLocation());
    }

    /** The {@code spawn-protection} of the server. The game does not even tell plugins that somebody hits a block there. */
    static boolean isSpawnProtected(Player player, Location place) {
        return isSpawnProtected(player, place, Bukkit.getSpawnRadius());
    }

    /** Whether he may reach a protected block from where he stands. */
    static boolean isAtSpawnProtection(Player player) {
        int radius = Bukkit.getSpawnRadius();
        return radius > 0 && isSpawnProtected(player, player.getLocation(), radius + REACH);
    }

    private static boolean isSpawnProtected(Player player, Location place, int radius) {
        World main = Bukkit.getWorlds().getFirst();
        if (player.isOp() || !main.equals(place.getWorld())) return false;
        return isNear(main.getSpawnLocation(), radius, place);
    }

    /** @param radius in blocks, 0 = no protection */
    static boolean isNear(Location spawn, int radius, Location place) {
        int distance = Math.max(
                Math.abs(place.getBlockX() - spawn.getBlockX()), Math.abs(place.getBlockZ() - spawn.getBlockZ()));
        return radius > 0 && distance <= radius;
    }

    /** Whether what he carries now is taken from him at the end of his work: what he got meanwhile would be gone. */
    static boolean hasOtherThings(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        PersistentDataContainer things = data.get(PUT_AWAY, PersistentDataType.TAG_CONTAINER);
        if (things == null) return false;
        String group = things.get(PUT_AWAY_GROUP, PersistentDataType.STRING);
        return group == null || group.equals(data.get(INVENTORY_GROUP, PersistentDataType.STRING));
    }
}
