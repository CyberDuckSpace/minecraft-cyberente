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

import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Container;
import org.bukkit.block.data.type.Barrel;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootTables;

/** Chests while vanished: nobody hears or sees it, and the items are still right. */
final class SilentChestChecks {

    private static final ItemStack DIAMONDS = ItemStack.of(Material.DIAMOND, 10);
    private static final ItemStack GOLD = ItemStack.of(Material.GOLD_INGOT, 7);
    private static final String LID = "ClientboundBlockEventPacket";
    private static final int GOLD_SLOT = 30;
    private static final int OWN_SLOT = 20;
    private static final int NEAR = 16;
    /** Enough for the lid and for a few syncs. */
    private static final long TICKS_MILLIS = 300;

    private final CyberEnteServerTest test;

    SilentChestChecks(CyberEnteServerTest test) {
        this.test = test;
    }

    /**
     * @param staff vanished, with gold
     * @param guest stands beside it and is not vanished
     * @param block a chest with diamonds in the first slot
     */
    private record Stage(TestPlayer staff, TestPlayer guest, Block block) {

        private Inventory chest() {
            return ((Container) this.block.getState(false)).getInventory();
        }
    }

    @FunctionalInterface
    private interface Scene {
        void play(Stage stage) throws Exception;
    }

    void run() {
        for (Material kind : List.of(Material.CHEST, Material.BARREL, Material.SHULKER_BOX)) {
            check("vanished: nobody notices an open " + kind.getKey().value(), kind, this::opensSilently);
        }
        check("vanished: the ender chest is silent as well", Material.ENDER_CHEST, this::opensTheEnderChest);
        check("vanished: taking and putting change the chest", Material.CHEST, this::changesTheChest);
        check("vanished: what others change is shown", Material.CHEST, this::showsChanges);
        check("vanished: two cannot take the same items", Material.CHEST, this::takesNothingTwice);
        check("vanished: a chest broken meanwhile keeps its items", Material.CHEST, this::losesTheChest);
        check("vanished: a chest with new loot opens normally", Material.CHEST, this::rollsLoot);
    }

    private void check(String name, Material kind, Scene scene) {
        this.test.check(name, () -> {
            try (TestPlayer staff = TestPlayer.joined(this.test, "ChestStaff");
                    TestPlayer guest = TestPlayer.joined(this.test, "ChestGuest")) {
                World world = Bukkit.getWorlds().getFirst();
                Location place = new Location(world, 20, 0, 20);
                Stage stage = this.test.onRegion(place, () -> {
                    Block block = world.getHighestBlockAt(20, 20).getRelative(0, 1, 0);
                    block.setType(kind);
                    return new Stage(staff, guest, block);
                });
                Location beside = stage.block.getLocation().add(1.5, 0, 0.5);
                staff.teleport(beside);
                guest.teleport(beside);
                try {
                    staff.act(() -> {
                        staff.player().setOp(true);
                        staff.player().getInventory().setItem(GOLD_SLOT, GOLD.clone());
                        if (kind != Material.ENDER_CHEST) stage.chest().setItem(0, DIAMONDS.clone());
                        return true;
                    });
                    scene.play(stage);
                } finally {
                    this.test.onRegion(place, () -> {
                        if (stage.block.getState(false) instanceof Container container) {
                            container.getInventory().clear();
                        }
                        stage.block.setType(Material.AIR);
                        items(stage).forEach(Item::remove);
                        return true;
                    });
                }
            }
        });
    }

    // region Checks
    private void opensSilently(Stage stage) throws Exception {
        // First as everybody, so it is certain that the guest would notice
        open(stage);
        stage.staff.act(() -> {
            isTrue(!stage.chest().getViewers().isEmpty(), "does not open at all");
            return true;
        });
        eventually(() -> stage.staff.act(() -> hearsIt(stage)), "the guest hears nothing before");
        eventually(() -> stage.staff.act(() -> seesLid(stage)), "the guest sees no lid before");
        close(stage);
        // The lid closes and sounds later
        eventually(() -> stage.staff.act(() -> hearsIt(stage)), "does not close");

        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            isTrue(DIAMONDS.equals(stage.staff.window().getItem(0)), "he does not see the items");
            return true;
        });
        noticesNothing(stage);
        close(stage);
        noticesNothing(stage);
    }

    private void noticesNothing(Stage stage) throws Exception {
        TimeUnit.MILLISECONDS.sleep(TICKS_MILLIS);
        stage.staff.act(() -> {
            isTrue(!hearsIt(stage), "the guest hears it");
            isTrue(!seesLid(stage), "the guest sees the lid");
            isTrue(
                    stage.block.getType() == Material.ENDER_CHEST
                            || stage.chest().getViewers().isEmpty(),
                    "open");
            return true;
        });
    }

    /** Not the animals around. */
    private static boolean hearsIt(Stage stage) throws ReflectiveOperationException {
        String sounds = "minecraft:block." + stage.block.getType().getKey().value() + ".";
        return stage.guest.sounds().stream().anyMatch(sound -> sound.startsWith(sounds));
    }

    /** The lid of a barrel belongs to the block, the others move it with a packet. */
    private static boolean seesLid(Stage stage) throws ReflectiveOperationException {
        if (stage.block.getBlockData() instanceof Barrel barrel) return barrel.isOpen();
        return stage.guest.got(LID);
    }

    private void opensTheEnderChest(Stage stage) throws Exception {
        stage.staff.act(() -> {
            stage.staff.player().getEnderChest().setItem(0, DIAMONDS.clone());
            return true;
        });
        vanish(stage);
        open(stage);
        noticesNothing(stage);
        stage.staff.act(() -> {
            isTrue(DIAMONDS.equals(stage.staff.window().getItem(0)), "not his ender chest");
            stage.staff.shiftClick(0);
            isTrue(stage.staff.player().getEnderChest().isEmpty(), "took nothing out");
            isTrue(stage.staff.count(DIAMONDS) == DIAMONDS.getAmount(), "the diamonds are gone");
            return true;
        });
    }

    private void changesTheChest(Stage stage) throws Exception {
        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            stage.staff.click(0);
            stage.staff.click(stage.staff.ownSlot(OWN_SLOT));
            return true;
        });
        eventually(() -> stage.staff.act(() -> stage.chest().isEmpty()), "the chest still has the diamonds");
        stage.staff.act(() -> {
            stage.staff.shiftClick(stage.staff.ownSlot(GOLD_SLOT));
            // Right away: the last change must not wait for the next tick
            stage.staff.player().closeInventory();
            isTrue(TestPlayer.count(stage.chest(), GOLD) == GOLD.getAmount(), "the gold is not in the chest");
            return true;
        });
        TimeUnit.MILLISECONDS.sleep(TICKS_MILLIS);
        has(stage, DIAMONDS.getAmount(), 0, 0);
        isTrue(stage.staff.act(() -> stage.staff.count(GOLD)) == 0, "the gold is there twice");
    }

    private void showsChanges(Stage stage) throws Exception {
        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            stage.chest().setItem(0, null);
            stage.chest().setItem(5, GOLD.clone());
            return true;
        });
        eventually(
                () -> stage.staff.act(() -> stage.staff.window().getItem(0) == null
                        && GOLD.equals(stage.staff.window().getItem(5))),
                "still shows the old items");
    }

    /** Both in the same tick: the world was faster. */
    private void takesNothingTwice(Stage stage) throws Exception {
        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            stage.chest().setItem(0, DIAMONDS.asQuantity(4));
            stage.staff.click(0);
            isTrue(stage.staff.count(DIAMONDS) == DIAMONDS.getAmount(), "took nothing");
            return true;
        });
        TimeUnit.MILLISECONDS.sleep(TICKS_MILLIS);
        // Six went elsewhere, four are left for him
        has(stage, 4, 0, 0);
    }

    private void losesTheChest(Stage stage) throws Exception {
        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            stage.staff.click(0);
            stage.staff.click(stage.staff.ownSlot(OWN_SLOT));
            isTrue(stage.guest.player().breakBlock(stage.block), "not broken");
            return true;
        });
        TimeUnit.MILLISECONDS.sleep(TICKS_MILLIS);
        stage.staff.act(() -> {
            isTrue(!stage.staff.window().contains(Material.DIAMOND), "the window is still open");
            isTrue(stage.staff.count(DIAMONDS) == 0, "he has them, too");
            return true;
        });
        int left = stage.staff.act(() -> stage.guest.count(DIAMONDS) + onGround(stage));
        isTrue(left == DIAMONDS.getAmount(), left + " diamonds are left");
    }

    private void rollsLoot(Stage stage) throws Exception {
        stage.staff.act(() -> {
            stage.chest().clear();
            Chest chest = (Chest) stage.block.getState();
            chest.setLootTable(LootTables.SIMPLE_DUNGEON.getLootTable());
            return chest.update();
        });
        vanish(stage);
        open(stage);
        stage.staff.act(() -> {
            isTrue(!stage.chest().getViewers().isEmpty(), "not the chest itself");
            isTrue(!((Chest) stage.block.getState(false)).hasLootTable(), "no loot");
            return true;
        });
    }
    // endregion

    // region Players
    private void vanish(Stage stage) throws Exception {
        isTrue(stage.staff.act(() -> stage.staff.player().performCommand("vanish")), "no /vanish");
        eventually(() -> stage.staff.act(() -> !stage.guest.player().canSee(stage.staff.player())), "not vanished");
    }

    private void open(Stage stage) throws Exception {
        stage.staff.act(() -> {
            stage.guest.forgetPackets();
            stage.staff.rightClick(stage.block);
            return true;
        });
        // The lid follows in the next tick
        TimeUnit.MILLISECONDS.sleep(TICKS_MILLIS);
    }

    private void close(Stage stage) throws Exception {
        stage.staff.act(() -> {
            stage.guest.forgetPackets();
            stage.staff.player().closeInventory();
            return true;
        });
    }

    private static Collection<Item> items(Stage stage) {
        return stage.block.getWorld().getNearbyEntitiesByType(Item.class, stage.block.getLocation(), NEAR);
    }

    private static int onGround(Stage stage) {
        return items(stage).stream()
                .map(Item::getItemStack)
                .filter(DIAMONDS::isSimilar)
                .mapToInt(ItemStack::getAmount)
                .sum();
    }

    private void has(Stage stage, int staff, int chest, int ground) throws Exception {
        stage.staff.act(() -> {
            int inChest = TestPlayer.count(stage.chest(), DIAMONDS);
            int onGround = onGround(stage);
            int withStaff = stage.staff.count(DIAMONDS);
            isTrue(
                    withStaff == staff && inChest == chest && onGround == ground,
                    withStaff + " diamonds with him, " + inChest + " in the chest, " + onGround + " on the ground");
            return true;
        });
    }
    // endregion
}
