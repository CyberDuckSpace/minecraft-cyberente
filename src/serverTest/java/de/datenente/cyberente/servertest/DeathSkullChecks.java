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
package de.datenente.cyberente.servertest;

import static de.datenente.cyberente.servertest.ServerTestPlugin.eventually;
import static de.datenente.cyberente.servertest.ServerTestPlugin.isTrue;

import de.datenente.cyberente.CyberEnte;
import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.configuration.FileConfig;
import de.datenente.cyberente.features.Feature;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Skull;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/** The head after a death: whose it is, what is in it, who gets it, and when there is none. */
final class DeathSkullChecks {

    static final ItemStack DIAMONDS = ItemStack.of(Material.DIAMOND, 5);
    static final ItemStack HELMET = ItemStack.of(Material.IRON_HELMET);
    static final ItemStack SHIELD = ItemStack.of(Material.SHIELD);
    static final List<ItemStack> ITEMS = List.of(DIAMONDS, HELMET, SHIELD);
    static final int LEVEL = 10;
    /** Another region on Folia. */
    private static final int FAR = 3000;

    private static final int CRATER = 8;

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;

    DeathSkullChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
    }

    /** @param block where he dies, on the ground and free */
    record Stage(TestPlayer owner, TestPlayer finder, Block block) {}

    @FunctionalInterface
    interface Scene {
        void play(Stage stage) throws Exception;
    }

    void run() {
        check("death: the head of the player holds all items and the XP", this::keepsEverything);
        check("death: nobody else can break the head, and nothing blows it up", this::isProtected);
        check("death: whoever opens the head gets items and XP once", this::givesOnce);
        check("death: whoever travels away with the head open leaves the rest there", this::keepsTheRestInPlace);
        check("death: the head goes to the next free block", this::findsAFreeBlock);
        check("death: no head if the items are kept", this::leavesKeptItems);
        check("death: without the feature the items drop", this::dropsWithoutTheFeature);
        new SkullBreakChecks(this.test, this.services, this).run();
    }

    void check(String name, Scene scene) {
        this.test.check(name, () -> {
            this.test.switches(this.services, Feature.DEATH_SKULL, true);
            try (TestPlayer owner = TestPlayer.joined(this.test, "SkullOwner");
                    TestPlayer finder = TestPlayer.joined(this.test, "SkullFinder")) {
                World world = Bukkit.getWorlds().getFirst();
                Block block = this.test.onRegion(
                        new Location(world, -20, 0, 20),
                        () -> world.getHighestBlockAt(-20, 20).getRelative(0, 1, 0));
                Location place = block.getLocation().add(0.5, 0, 0.5);
                owner.teleport(place);
                finder.teleport(place.clone().add(2, 0, 0));
                try {
                    owner.act(() -> {
                        Player player = owner.player();
                        player.getInventory().setItem(3, DIAMONDS.clone());
                        player.getInventory().setHelmet(HELMET.clone());
                        player.getInventory().setItemInOffHand(SHIELD.clone());
                        player.setLevel(LEVEL);
                        return true;
                    });
                    scene.play(new Stage(owner, finder, block));
                } finally {
                    // What is left in an open head falls to the ground
                    owner.act(() -> {
                        owner.player().closeInventory();
                        return true;
                    });
                    finder.act(() -> {
                        finder.player().closeInventory();
                        return true;
                    });
                    cleanUp(block);
                }
            }
        });
    }

    private void cleanUp(Block block) throws Exception {
        this.test.onRegion(block.getLocation(), () -> {
            for (int up = 0; up <= 2; up++) {
                Block one = block.getRelative(0, up, 0);
                FileConfig.deleteDeathSkull(plugin(), one.getLocation());
                one.setType(Material.AIR);
            }
            near(block, Item.class).forEach(Entity::remove);
            near(block, ExperienceOrb.class).forEach(Entity::remove);
            return true;
        });
    }

    // region Checks
    private void keepsEverything(Stage stage) throws Exception {
        stage.owner.die();
        stage.finder.act(() -> {
            isTrue(stage.block.getState() instanceof Skull, "no head, but " + stage.block.getType());
            var profile = ((Skull) stage.block.getState()).getProfile();
            isTrue(
                    profile != null && stage.owner.id().equals(profile.uuid()) && "SkullOwner".equals(profile.name()),
                    "the head of somebody else: " + profile);
            isTrue(onGround(stage.block).isEmpty(), "on the ground: " + onGround(stage.block));
            isTrue(near(stage.block, ExperienceOrb.class).isEmpty(), "XP on the ground");
            return true;
        });
        stage.owner.respawn();
        stage.owner.act(() -> {
            isTrue(stage.owner.player().getInventory().isEmpty(), "he still has items");
            isTrue(stage.owner.player().getLevel() == 0, "he still has XP");
            return true;
        });
        // He gets back what he had
        stage.owner.teleport(stage.block.getLocation().add(1.5, 0, 0.5));
        stage.finder.act(() -> {
            stage.owner.rightClick(stage.block);
            holdsAll(stage.owner.window());
            isTrue(
                    stage.owner.player().getLevel() == LEVEL,
                    "level " + stage.owner.player().getLevel());
            return true;
        });
    }

    private void isProtected(Stage stage) throws Exception {
        stage.owner.die();
        stage.finder.act(() -> {
            isTrue(!stage.finder.player().breakBlock(stage.block), "broken by somebody else");
            Location beside = stage.block.getLocation().add(-0.5, 0.5, 0.5);
            Block victim = stage.block.getRelative(-1, 0, 0);
            victim.setType(Material.DIRT);
            List<BlockState> ground = ground(stage.block);
            stage.block.getWorld().createExplosion(beside.add(-1, 0, 0), 4, false, true);
            isTrue(victim.getType().isAir(), "the explosion does nothing");
            // The next checks need something to stand on
            ground.forEach(state -> state.update(true, false));
            victim.setType(Material.AIR);
            isTrue(stage.block.getType() == Material.PLAYER_HEAD, "blown up");
            stage.finder.rightClick(stage.block);
            holdsAll(stage.finder.window());
            // Also while somebody looks into it
            isTrue(!stage.finder.player().breakBlock(stage.block), "broken while it is open");
            return true;
        });
    }

    /** What the explosion can reach below the head. */
    private static List<BlockState> ground(Block block) {
        List<BlockState> ground = new ArrayList<>();
        for (int x = -CRATER; x <= CRATER; x++) {
            for (int z = -CRATER; z <= CRATER; z++) {
                for (int down = 1; down <= CRATER; down++) {
                    if (block.getY() - down < block.getWorld().getMinHeight()) break;
                    ground.add(block.getRelative(x, -down, z).getState());
                }
            }
        }
        return ground;
    }

    private void givesOnce(Stage stage) throws Exception {
        stage.owner.die();
        stage.owner.respawn();
        stage.owner.teleport(stage.block.getLocation().add(1.5, 0, 0.5));
        stage.finder.act(() -> {
            stage.finder.rightClick(stage.block);
            Inventory opened = stage.finder.window();
            holdsAll(opened);
            isTrue(
                    stage.finder.player().getLevel() == LEVEL,
                    "level " + stage.finder.player().getLevel());
            stage.owner.rightClick(stage.block);
            isTrue(TestPlayer.count(stage.owner.window(), DIAMONDS) == 0, "two look into it at once");
            isTrue(stage.owner.player().getLevel() == 0, "the XP came twice");

            stage.finder.shiftClick(opened.first(Material.DIAMOND));
            stage.finder.player().closeInventory();
            isTrue(stage.finder.count(DIAMONDS) == DIAMONDS.getAmount(), "he did not get the diamonds");
            isTrue(stage.block.getType().isAir(), "the head is still there");
            isTrue(!FileConfig.hasDeathSkull(plugin(), stage.block.getLocation()), "its file is still there");
            return true;
        });
        // What he left is on the ground, and only that
        List<ItemStack> ground = stage.finder.act(() -> onGround(stage.block));
        isTrue(ground.size() == 2 && ground.containsAll(List.of(HELMET, SHIELD)), "on the ground: " + ground);
    }

    private void keepsTheRestInPlace(Stage stage) throws Exception {
        stage.owner.die();
        stage.finder.act(() -> {
            stage.finder.rightClick(stage.block);
            stage.finder.shiftClick(stage.finder.window().first(Material.DIAMOND));
            return true;
        });
        Location place = stage.block.getLocation();
        stage.finder.teleport(place.clone().add(FAR, 0, FAR));
        int taken = stage.finder.act(() -> {
            // Folia did that already
            stage.finder.player().closeInventory();
            return stage.finder.count(DIAMONDS);
        });
        isTrue(taken == DIAMONDS.getAmount(), "he lost the diamonds");
        eventually(() -> this.test.onRegion(place, () -> stage.block.getType().isAir()), "the head is still there");
        List<ItemStack> ground = this.test.onRegion(place, () -> onGround(stage.block));
        isTrue(ground.size() == 2 && ground.containsAll(List.of(HELMET, SHIELD)), "on the ground: " + ground);
        isTrue(!FileConfig.hasDeathSkull(plugin(), place), "its file is still there");
    }

    private void findsAFreeBlock(Stage stage) throws Exception {
        stage.finder.act(() -> {
            stage.block.setType(Material.COBWEB);
            return true;
        });
        stage.owner.die();
        stage.finder.act(() -> {
            isTrue(stage.block.getType() == Material.COBWEB, "replaced a block");
            Block above = stage.block.getRelative(0, 1, 0);
            isTrue(above.getType() == Material.PLAYER_HEAD, "no head above");
            stage.finder.rightClick(above);
            holdsAll(stage.finder.window());
            return true;
        });
    }

    private void leavesKeptItems(Stage stage) throws Exception {
        this.test.onServer(() -> stage.block.getWorld().setGameRule(GameRules.KEEP_INVENTORY, true));
        try {
            stage.owner.die();
            stage.owner.respawn();
        } finally {
            this.test.onServer(() -> stage.block.getWorld().setGameRule(GameRules.KEEP_INVENTORY, false));
        }
        stage.finder.act(() -> {
            isTrue(stage.block.getType().isAir(), "a head without items");
            holdsAll(stage.owner.player().getInventory());
            isTrue(stage.owner.player().getLevel() == LEVEL, "lost the XP");
            return true;
        });
    }

    private void dropsWithoutTheFeature(Stage stage) throws Exception {
        this.test.switches(this.services, Feature.DEATH_SKULL, false);
        try {
            stage.owner.die();
        } finally {
            this.test.switches(this.services, Feature.DEATH_SKULL, true);
        }
        stage.finder.act(() -> {
            isTrue(stage.block.getType().isAir(), "a head without the feature");
            List<ItemStack> ground = onGround(stage.block);
            isTrue(ground.size() == ITEMS.size() && ground.containsAll(ITEMS), "on the ground: " + ground);
            return true;
        });
    }
    // endregion

    static JavaPlugin plugin() {
        return JavaPlugin.getPlugin(CyberEnte.class);
    }

    static <T extends Entity> Collection<T> near(Block block, Class<T> kind) {
        return block.getWorld().getNearbyEntitiesByType(kind, block.getLocation(), 8);
    }

    /** Only what he had: the animals around drop things, too. */
    static List<ItemStack> onGround(Block block) {
        return near(block, Item.class).stream()
                .map(Item::getItemStack)
                .filter(item -> ITEMS.stream().anyMatch(item::isSimilar))
                .toList();
    }

    private static void holdsAll(Inventory inventory) {
        List<ItemStack> found = Arrays.stream(inventory.getContents())
                .filter(item -> item != null && !item.isEmpty())
                .toList();
        isTrue(found.size() == ITEMS.size() && found.containsAll(ITEMS), "only " + found);
    }
}
