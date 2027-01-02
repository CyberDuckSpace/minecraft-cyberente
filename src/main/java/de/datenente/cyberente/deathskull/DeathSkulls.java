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

import de.datenente.cyberente.deathskull.StoredSkull.Claim;
import de.datenente.cyberente.menu.OwnWindow;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.utils.Experience;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Skull;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jspecify.annotations.Nullable;

/**
 * The heads with the things of the dead. A right click shows the items to everybody, as a window; who breaks the head gets
 * them all at once, its owner each in its old slot. Everything runs on the thread of the block, where the player is as well.
 */
public final class DeathSkulls {

    /** A double chest. What does not fit comes out when it is closed. */
    static final int WINDOW_SIZE = 9 * 6;

    /** The {@link Claim} a player got last: saved together with his inventory, so a crash keeps both or neither. */
    static final NamespacedKey CLAIM = new NamespacedKey("cyberente", "death_skull_claim");

    /**
     * @param skull what is in its file while somebody looks into it
     * @param overflow what had no room in the window
     */
    private record OpenSkull(Block block, StoredSkull skull, Inventory window, Collection<ItemStack> overflow) {

        List<ItemStack> left() {
            List<ItemStack> left = new ArrayList<>(this.overflow);
            Arrays.stream(this.window.getContents()).filter(Objects::nonNull).forEach(left::add);
            return left;
        }
    }

    private final Logger logger;
    private final Messages messages;
    private final SkullSharing sharing;
    private final SkullFiles files;

    /** By who looks into it. Players can be on different threads (Folia). */
    private final Map<UUID, OpenSkull> open = new ConcurrentHashMap<>();

    public DeathSkulls(Path dataDirectory, Logger logger, Messages messages, SkullSharing sharing) {
        this.logger = logger;
        this.messages = messages;
        this.sharing = sharing;
        this.files = new SkullFiles(dataDirectory, logger);
    }

    // region Death
    /** Puts the drops and the XP into a new head. If that is not possible, they drop as always. */
    void place(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        Block block = freeBlock(player.getLocation());
        if (block == null) return;

        block.setType(Material.PLAYER_HEAD);
        if (!(block.getState() instanceof Skull head)) {
            block.setType(Material.AIR);
            return;
        }
        head.setProfile(ResolvableProfile.resolvableProfile(player.getPlayerProfile()));
        head.update();

        if (!this.files.write(block.getLocation(), skullOf(event))) {
            block.setType(Material.AIR);
            // An older file would make a later head on this block look like one of these
            this.files.delete(block.getLocation());
            return;
        }
        event.getDrops().clear();
        if (!event.getKeepLevel()) event.setDroppedExp(0);
    }

    private static StoredSkull skullOf(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        List<ItemStack> drops = event.getDrops();
        StoredSkull skull = new StoredSkull(
                null,
                player.getLevel(),
                // Progress to the next level, not points
                player.getExp(),
                player.getUniqueId(),
                System.currentTimeMillis(),
                null,
                SkullSharing.SETTING.of(player),
                null);
        skull = skull.withItems(
                drops.toArray(new ItemStack[0]),
                DropSlots.of(drops, player.getInventory().getContents()));
        return event.getKeepLevel() ? skull.withoutXp() : skull;
    }

    /** First air block at or above the place. Null if there is none. */
    private static @Nullable Block freeBlock(Location place) {
        World world = place.getWorld();
        for (int y = Math.max(place.getBlockY(), world.getMinHeight()); y < world.getMaxHeight(); y++) {
            Block block = world.getBlockAt(place.getBlockX(), y, place.getBlockZ());
            if (block.getType().isAir()) return block;
        }
        return null;
    }
    // endregion

    /** Whether the block is a head with the things of somebody. */
    boolean isSkull(Block block) {
        return block.getType() == Material.PLAYER_HEAD && (isOpen(block) || this.files.has(block.getLocation()));
    }

    private boolean isOpen(Block block) {
        return this.open.values().stream().anyMatch(skull -> skull.block().equals(block));
    }

    // region Window
    /** Shows the items and gives the XP. While somebody looks into it, nothing happens for others. */
    void open(Player player, Block block) {
        if (isOpen(block)) return;
        Location place = block.getLocation();
        StoredSkull skull = this.files.read(place).orElse(null);
        if (skull == null) {
            this.messages.send(player, "deathskull.empty");
            return;
        }
        ItemStack[] items = items(player, block, skull);
        if (items == null) return;

        Inventory window = OwnWindow.create(null, WINDOW_SIZE, this.messages.text("deathskull.title"));
        Collection<ItemStack> overflow = window.addItem(
                        Arrays.stream(items).filter(Objects::nonNull).toArray(ItemStack[]::new))
                .values();
        // Cancelled by another plugin: everything stays
        if (player.openInventory(window) == null) return;
        this.open.put(player.getUniqueId(), new OpenSkull(block, skull.withoutXp(), window, List.copyOf(overflow)));

        // The file stays until the window is closed: after a crash the items may exist twice, but they are never lost.
        // Only the XP is given right away
        if (skull.hasXp()) this.files.write(place, skull.withoutXp());
        player.giveExp(Experience.totalExperience(skull.levels(), skull.progress()));
    }

    /** What is left falls to the ground, and the head is gone. */
    void close(Player player, Inventory window) {
        OpenSkull skull = this.open.get(player.getUniqueId());
        if (skull == null || skull.window() != window) return;
        this.open.remove(player.getUniqueId());

        Block block = skull.block();
        skull.left().forEach(item -> block.getWorld().dropItemNaturally(block.getLocation(), item));
        // Only now everything is out of it
        this.files.delete(block.getLocation());
        if (block.getType() == Material.PLAYER_HEAD) block.setType(Material.AIR);
    }

    /**
     * The server stops: plugins are disabled before the players are kicked, so nobody tells of closed windows any more. What
     * is left goes back into the files, and the heads stay. The XP is given already.
     */
    public void saveOpen() {
        for (OpenSkull skull : this.open.values()) {
            List<ItemStack> left = skull.left();
            Location place = skull.block().getLocation();
            List<Integer> places = DropSlots.of(left, bySlot(skull.skull()));
            this.files.write(place, skull.skull().withItems(left.toArray(new ItemStack[0]), places));
            skull.window().clear();
        }
        this.open.clear();
    }

    /** The items where their owner had them. */
    private static @Nullable ItemStack[] bySlot(StoredSkull skull) {
        @Nullable ItemStack[] inventory = new ItemStack[DropSlots.COUNT];
        try {
            ItemStack[] items = skull.items();
            for (int i = 0; i < items.length; i++) {
                int slot = skull.slot(i);
                if (slot >= 0 && slot < inventory.length) inventory[slot] = items[i];
            }
        } catch (IOException ex) {
            // Only the places are lost: these items were just taken from there
        }
        return inventory;
    }
    // endregion

    // region Breaking
    /** Why the player cannot break the head now; empty if he can. */
    Optional<Component> refusal(Player player, Block block) {
        if (isOpen(block)) return Optional.of(this.messages.text("deathskull.open"));
        if (DiggingRules.hasOtherThings(player)) return Optional.of(this.messages.text("deathskull.other-things"));
        StoredSkull skull = this.files.read(block.getLocation()).orElse(null);
        if (skull == null) return Optional.of(this.messages.text("common.inventory-load-failed"));
        Duration protection = skull.protection(System.currentTimeMillis());
        if (!protection.isPositive() || isFor(player.getUniqueId(), skull)) return Optional.empty();
        return Optional.of(this.messages.text("deathskull.protected", minutes(protection)));
    }

    private boolean isFor(UUID player, StoredSkull skull) {
        return player.equals(skull.owner()) || this.sharing.allows(skull.owner(), player, skull.isShared());
    }

    /** Rounded up: it never says 0. */
    static long minutes(Duration left) {
        return left.plusMinutes(1).minusMillis(1).toMinutes();
    }

    /**
     * Gives him everything and removes the head, if nothing is against it ({@link #refusal}). All in one tick, so nobody else
     * comes in between. Every step is safe against a crash: the file is there until his inventory is saved, and from then on
     * his {@link #CLAIM} tells that he has it ({@link #recover}).
     */
    void take(Player player, Block block) {
        Location place = block.getLocation();
        StoredSkull skull = this.files.read(place).orElse(null);
        if (skull == null) return;
        ItemStack[] items = items(player, block, skull);
        if (items == null) return;
        Claim claim = new Claim(player.getUniqueId(), UUID.randomUUID());
        if (!this.files.write(place, skull.claimedBy(claim))) {
            this.messages.send(player, "common.inventory-load-failed");
            return;
        }

        showBreaking(block);
        block.setType(Material.AIR);
        player.getPersistentDataContainer()
                .set(CLAIM, PersistentDataType.STRING, claim.id().toString());
        int onGround = SkullReturn.give(player, skull, items);
        player.saveData();
        this.files.delete(place);
        if (onGround > 0) this.messages.send(player, "deathskull.full");
    }

    /** As the game does it, for everybody around. */
    private static void showBreaking(Block block) {
        BlockData data = block.getBlockData();
        Location middle = block.getLocation().add(0.5, 0.25, 0.5);
        block.getWorld().playSound(middle, data.getSoundGroup().getBreakSound(), 1, 1);
        block.getWorld().spawnParticle(Particle.BLOCK, middle, 30, 0.2, 0.2, 0.2, data);
    }

    /**
     * After a crash while somebody was getting his things: if they are in his saved inventory, the file goes, else everything
     * is still in the head. Before anybody joins.
     */
    public void recover() {
        for (Path file : this.files.all()) {
            StoredSkull skull = this.files.read(file).orElse(null);
            if (skull == null || skull.claim() == null) continue;
            if (hasGot(skull.claim())) this.files.delete(file);
            else this.files.write(file, skull.claimedBy(null));
        }
    }

    private static boolean hasGot(Claim claim) {
        String last = Bukkit.getOfflinePlayer(claim.player())
                .getPersistentDataContainer()
                .get(CLAIM, PersistentDataType.STRING);
        return claim.id().toString().equals(last);
    }
    // endregion

    /** Null if they cannot be read; he is told so, and everything stays where it is. */
    private @Nullable ItemStack @Nullable [] items(Player player, Block block, StoredSkull skull) {
        try {
            return skull.items();
        } catch (IOException ex) {
            this.logger.log(Level.WARNING, "The head at " + block.getLocation() + " could not be read", ex);
            this.messages.send(player, "common.inventory-load-failed");
            return null;
        }
    }
}
