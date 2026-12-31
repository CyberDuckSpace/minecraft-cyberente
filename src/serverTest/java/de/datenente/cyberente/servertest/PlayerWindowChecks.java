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

import java.util.concurrent.TimeUnit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachment;

/** The window of {@code /player}: what one takes out or puts in, the other one loses or gets. Needs a database. */
final class PlayerWindowChecks {

    private static final ItemStack DIAMONDS = ItemStack.of(Material.DIAMOND, 5);
    private static final ItemStack GOLD = ItemStack.of(Material.GOLD_INGOT, 7);

    /** Where the window shows the slots of the hotbar; the backpack has its own numbers. */
    private static final int HOTBAR_PLACE = 36;

    private static final int DIAMOND_SLOT = 3;
    private static final int BACKPACK_SLOT = 20;
    private static final int GOLD_SLOT = 30;
    /** The window refreshes every second. */
    private static final long LATER_MILLIS = 1500;

    private final CyberEnteServerTest test;

    PlayerWindowChecks(CyberEnteServerTest test) {
        this.test = test;
    }

    /** Whoever looks has gold, the other one diamonds. */
    @FunctionalInterface
    private interface Scene {
        void play(TestPlayer staff, TestPlayer target) throws Exception;
    }

    void run() {
        check("/player window: takes out and puts in, both sides are right", "Move", this::movesItems);
        check("/player window: a slot that changed meanwhile stays as it is", "Race", this::refusesOldItems);
        check("/player window: without the permission it only shows", "View", this::onlyShows);
        check("/player window: the ender chest", "Ender", this::changesTheEnderChest);
        check("/player window: changes of somebody offline follow on the join", "Off", this::changesOffline);
    }

    private void check(String name, String players, Scene scene) {
        this.test.check(name, () -> {
            try (TestPlayer staff = TestPlayer.joined(this.test, "Staff" + players);
                    TestPlayer target = TestPlayer.joined(this.test, "Target" + players)) {
                this.test.onServer(() -> {
                    staff.player().setOp(true);
                    staff.player().getInventory().setItem(GOLD_SLOT, GOLD.clone());
                    target.player().getInventory().setItem(DIAMOND_SLOT, DIAMONDS.clone());
                    target.player().getEnderChest().setItem(DIAMOND_SLOT, DIAMONDS.clone());
                    return true;
                });
                scene.play(staff, target);
            }
        });
    }

    // region Checks
    private void movesItems(TestPlayer staff, TestPlayer target) throws Exception {
        open(staff, "TargetMove");
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, DIAMONDS);
        // Out: over the cursor into the own inventory
        click(staff, HOTBAR_PLACE + DIAMOND_SLOT);
        eventually(() -> onCursor(staff).equals(DIAMONDS), "the diamonds are not on the cursor");
        isTrue(slot(target, DIAMOND_SLOT).isEmpty(), "the other one still has them");
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, ItemStack.empty());
        click(staff, ownSlot(staff, BACKPACK_SLOT));
        isTrue(slot(staff, BACKPACK_SLOT).equals(DIAMONDS), "not in the own inventory");

        // In: with a shift click, into the first free slot
        this.test.onServer(() -> {
            staff.shiftClick(staff.ownSlot(GOLD_SLOT));
            return true;
        });
        eventually(() -> slot(target, 0).equals(GOLD), "the gold did not arrive");
        isTrue(count(staff, GOLD) == 0, "the gold is there twice");
        shows(staff, HOTBAR_PLACE, GOLD);

        // Back: from the cursor into a slot of the backpack
        click(staff, ownSlot(staff, BACKPACK_SLOT));
        click(staff, BACKPACK_SLOT);
        eventually(() -> slot(target, BACKPACK_SLOT).equals(DIAMONDS), "the diamonds did not come back");
        isTrue(count(staff, DIAMONDS) == 0, "the diamonds are there twice");
        close(staff);
        TimeUnit.MILLISECONDS.sleep(LATER_MILLIS);
        owns(staff, 0, 0);
        // And those in the ender chest
        owns(target, 2 * DIAMONDS.getAmount(), GOLD.getAmount());
    }

    /** The window still shows the diamonds when the click comes. */
    private void refusesOldItems(TestPlayer staff, TestPlayer target) throws Exception {
        open(staff, "TargetRace");
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, DIAMONDS);
        ItemStack fewer = DIAMONDS.asQuantity(1);
        this.test.onServer(() -> {
            target.player().getInventory().setItem(DIAMOND_SLOT, fewer.clone());
            staff.click(HOTBAR_PLACE + DIAMOND_SLOT);
            return true;
        });
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, fewer);
        owns(staff, 0, GOLD.getAmount());
        isTrue(slot(target, DIAMOND_SLOT).equals(fewer), "took what was no longer there");

        // Somebody else fills the slot he puts something into
        ItemStack dirt = ItemStack.of(Material.DIRT);
        click(staff, ownSlot(staff, GOLD_SLOT));
        this.test.onServer(() -> {
            target.player().getInventory().setItem(BACKPACK_SLOT, dirt.clone());
            staff.click(BACKPACK_SLOT);
            return true;
        });
        shows(staff, BACKPACK_SLOT, dirt);
        isTrue(slot(target, BACKPACK_SLOT).equals(dirt), "replaced the new item");
        owns(staff, 0, GOLD.getAmount());
    }

    private void onlyShows(TestPlayer staff, TestPlayer target) throws Exception {
        PermissionAttachment denied =
                this.test.onServer(() -> staff.player().addAttachment(this.test, "cyberente.invsee.modify", false));
        open(staff, "TargetView");
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, DIAMONDS);
        click(staff, HOTBAR_PLACE + DIAMOND_SLOT);
        this.test.onServer(() -> {
            staff.shiftClick(staff.ownSlot(GOLD_SLOT));
            return true;
        });
        TimeUnit.MILLISECONDS.sleep(LATER_MILLIS);
        owns(staff, 0, GOLD.getAmount());
        owns(target, 2 * DIAMONDS.getAmount(), 0);
        this.test.onServer(denied::remove);
    }

    private void changesTheEnderChest(TestPlayer staff, TestPlayer target) throws Exception {
        open(staff, "TargetEnder ender");
        // Below the first row
        int place = 9 + DIAMOND_SLOT;
        shows(staff, place, DIAMONDS);
        click(staff, place);
        eventually(() -> onCursor(staff).equals(DIAMONDS), "the diamonds are not on the cursor");
        owns(target, DIAMONDS.getAmount(), 0);
        isTrue(slot(target, DIAMOND_SLOT).equals(DIAMONDS), "took them from the inventory");
        // Items on the cursor stay with him when the window closes
        close(staff);
        owns(staff, DIAMONDS.getAmount(), GOLD.getAmount());
    }

    private void changesOffline(TestPlayer staff, TestPlayer target) throws Exception {
        target.quit();
        open(staff, "TargetOff");
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, DIAMONDS);
        click(staff, HOTBAR_PLACE + DIAMOND_SLOT);
        eventually(() -> onCursor(staff).equals(DIAMONDS), "the diamonds are not on the cursor");
        click(staff, ownSlot(staff, BACKPACK_SLOT));
        shows(staff, HOTBAR_PLACE + DIAMOND_SLOT, ItemStack.empty());
        this.test.onServer(() -> {
            staff.shiftClick(staff.ownSlot(GOLD_SLOT));
            return true;
        });
        shows(staff, HOTBAR_PLACE, GOLD);
        owns(staff, DIAMONDS.getAmount(), 0);

        target.join();
        eventually(() -> slot(target, 0).equals(GOLD), "the gold did not follow");
        owns(target, DIAMONDS.getAmount(), GOLD.getAmount());
        isTrue(slot(target, DIAMOND_SLOT).isEmpty(), "still has the diamonds");
        // The open window goes on with the player himself
        this.test.onServer(() -> {
            target.player().getInventory().setItem(BACKPACK_SLOT, ItemStack.of(Material.DIRT));
            return true;
        });
        shows(staff, BACKPACK_SLOT, ItemStack.of(Material.DIRT));
        // Once: not again on the next join
        target.quit();
        target.join();
        TimeUnit.MILLISECONDS.sleep(LATER_MILLIS);
        owns(target, DIAMONDS.getAmount(), GOLD.getAmount());
    }
    // endregion

    // region Players
    private void open(TestPlayer staff, String arguments) throws Exception {
        isTrue(this.test.onServer(() -> staff.player().performCommand("player " + arguments)), "no /player");
        eventually(
                () -> this.test.onServer(() -> {
                    Object holder = staff.window().getHolder(false);
                    return holder != null && holder.getClass().getSimpleName().equals("InvseeWindow");
                }),
                "no window");
    }

    private void close(TestPlayer staff) throws Exception {
        this.test.onServer(() -> {
            staff.player().closeInventory();
            return true;
        });
    }

    private void click(TestPlayer player, int place) throws Exception {
        this.test.onServer(() -> {
            player.click(place);
            return true;
        });
    }

    private int ownSlot(TestPlayer player, int slot) throws Exception {
        return this.test.onServer(() -> player.ownSlot(slot));
    }

    private void shows(TestPlayer staff, int place, ItemStack item) throws Exception {
        eventually(
                () -> this.test.onServer(
                        () -> orEmpty(staff.window().getItem(place)).equals(item)),
                "the window does not show " + item + " at " + place);
    }

    private ItemStack slot(TestPlayer player, int slot) throws Exception {
        return this.test.onServer(
                () -> orEmpty(player.player().getInventory().getItem(slot)).clone());
    }

    private ItemStack onCursor(TestPlayer player) throws Exception {
        return this.test.onServer(() -> player.player().getItemOnCursor().clone());
    }

    private static ItemStack orEmpty(ItemStack item) {
        return item == null ? ItemStack.empty() : item;
    }

    private int count(TestPlayer player, ItemStack item) throws Exception {
        return this.test.onServer(() -> player.count(item));
    }

    private void owns(TestPlayer player, int diamonds, int gold) throws Exception {
        String name = this.test.onServer(player::player).getName();
        int foundDiamonds = count(player, DIAMONDS);
        int foundGold = count(player, GOLD);
        isTrue(
                foundDiamonds == diamonds && foundGold == gold,
                name + " has " + foundDiamonds + " diamonds and " + foundGold + " gold");
    }
    // endregion
}
