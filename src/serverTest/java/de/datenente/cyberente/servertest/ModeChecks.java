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

import static de.datenente.cyberente.servertest.PlayerWindowChecks.DIAMONDS;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.GOLD;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.click;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.close;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.onCursor;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.open;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.owns;
import static de.datenente.cyberente.servertest.PlayerWindowChecks.shows;
import static de.datenente.cyberente.servertest.ServerTestPlugin.eventually;
import static de.datenente.cyberente.servertest.ServerTestPlugin.isTrue;

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.configuration.WorldsConfig;
import de.datenente.cyberente.modes.PlayMode;
import de.datenente.cyberente.modes.PlayModes;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

/** Two modes on one server: what {@code /player}, the death skull and {@code /spawn} do with the items of each. */
final class ModeChecks {

    private static final String ID = "servertest_mode";
    private static final String NAME = "Testmodus";
    /** In the last row of the window. */
    private static final int MODE_BUTTON = 47;
    /** Below the first row. */
    private static final int ENDER_PLACE = 9;

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;
    private final PlayModes modes;

    private World home;
    private World away;

    ModeChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
        this.modes = services.getCore().getPlayModes();
    }

    @FunctionalInterface
    private interface Scene {
        void play(TestPlayer staff, TestPlayer target) throws Exception;
    }

    void run() {
        this.home = Bukkit.getWorlds().get(0);
        this.away = Bukkit.getWorlds().get(1);
        check("modes: without one /player has no choice of ender chests", "None", this::hasNoChoice);
        WorldsConfig worlds = this.services.getCore().getWorldsConfig();
        try {
            this.test.check(
                    "modes: another world gets one",
                    () -> this.test.onServer(() -> this.modes.register(ID, NAME, List.of(this.away.getName()))));
            check("modes: /player shows and changes the ender chest of each", "Live", this::changesEachEnderChest);
            check("modes: /player changes the ender chest of each offline, too", "Off", this::changesOffline);
            check("modes: an item on the cursor of /player stays in its mode", "Cursor", this::keepsTheCursor);
            check("modes: /spawn leads into the other mode and its items", "Spawn", this::spawnsWithItsItems);
            check("modes: what was in an open death skull stays in its mode", "Skull", this::keepsTheSkull);
        } finally {
            worlds.removeWorldGroup(ID);
            worlds.getModes().clear();
            worlds.save();
            this.modes.start(worlds);
        }
    }

    private void check(String name, String players, Scene scene) {
        this.test.check(name, () -> {
            try (TestPlayer staff = TestPlayer.joined(this.test, "ModeS" + players);
                    TestPlayer target = TestPlayer.joined(this.test, "ModeT" + players)) {
                staff.act(() -> {
                    staff.player().setOp(true);
                    return true;
                });
                go(staff, this.home);
                go(target, this.home);
                scene.play(staff, target);
            }
        });
    }

    // region Checks
    private void hasNoChoice(TestPlayer staff, TestPlayer target) throws Exception {
        enderChest(target, DIAMONDS);
        open(staff, "ModeTNone ender");
        shows(staff, ENDER_PLACE, DIAMONDS);
        isTrue(button(staff).getType() == Material.GRAY_STAINED_GLASS_PANE, "a button: " + button(staff));
        click(staff, MODE_BUTTON);
        shows(staff, ENDER_PLACE, DIAMONDS);
    }

    private void changesEachEnderChest(TestPlayer staff, TestPlayer target) throws Exception {
        enderChest(target, DIAMONDS);
        go(target, this.away);
        owns(target, 0, 0);
        enderChest(target, GOLD);

        open(staff, "ModeTLive ender");
        shows(staff, ENDER_PLACE, GOLD);
        names(staff, NAME);
        click(staff, MODE_BUTTON);
        shows(staff, ENDER_PLACE, DIAMONDS);
        names(staff, this.modes.name(PlayMode.MAIN));

        // Takes the diamonds of the mode he is not in, and puts them into the one he is in
        click(staff, ENDER_PLACE);
        eventually(() -> onCursor(staff).equals(DIAMONDS), "the diamonds are not on the cursor");
        shows(staff, ENDER_PLACE, ItemStack.empty());
        owns(target, 0, GOLD.getAmount());
        click(staff, MODE_BUTTON);
        shows(staff, ENDER_PLACE, GOLD);
        click(staff, ENDER_PLACE + 1);
        shows(staff, ENDER_PLACE + 1, DIAMONDS);
        owns(target, DIAMONDS.getAmount(), GOLD.getAmount());
        owns(staff, 0, 0);

        go(target, this.home);
        owns(target, 0, 0);
        go(target, this.away);
        owns(target, DIAMONDS.getAmount(), GOLD.getAmount());
    }

    private void changesOffline(TestPlayer staff, TestPlayer target) throws Exception {
        go(target, this.away);
        enderChest(target, GOLD);
        go(target, this.home);
        enderChest(target, DIAMONDS);
        target.quit();

        open(staff, "ModeTOff ender");
        shows(staff, ENDER_PLACE, DIAMONDS);
        names(staff, this.modes.name(PlayMode.MAIN));
        click(staff, MODE_BUTTON);
        shows(staff, ENDER_PLACE, GOLD);
        click(staff, ENDER_PLACE);
        eventually(() -> onCursor(staff).equals(GOLD), "the gold is not on the cursor");
        shows(staff, ENDER_PLACE, ItemStack.empty());
        close(staff);
        owns(staff, 0, GOLD.getAmount());
        staff.act(() -> staff.player().performCommand("player ModeTOff log"));
        eventually(
                () -> staff.act(staff::chat).contains("[Endertruhe " + NAME + "]"), "the log does not name the mode");

        target.join();
        go(target, this.home);
        owns(target, DIAMONDS.getAmount(), 0);
        go(target, this.away);
        eventually(() -> target.act(() -> target.count(GOLD)) == 0, "the gold is there twice");
        owns(target, 0, 0);
    }

    private void keepsTheCursor(TestPlayer staff, TestPlayer target) throws Exception {
        enderChest(target, DIAMONDS);
        open(staff, "ModeTCursor ender");
        shows(staff, ENDER_PLACE, DIAMONDS);
        click(staff, ENDER_PLACE);
        eventually(() -> onCursor(staff).equals(DIAMONDS), "the diamonds are not on the cursor");
        go(staff, this.away);
        owns(staff, 0, 0);
        go(staff, this.home);
        owns(staff, DIAMONDS.getAmount(), 0);
        owns(target, 0, 0);
    }

    private void spawnsWithItsItems(TestPlayer staff, TestPlayer target) throws Exception {
        staff.act(() -> staff.player().getInventory().addItem(DIAMONDS.clone()));
        go(staff, this.away);
        owns(staff, 0, 0);
        staff.act(() -> staff.player().getInventory().addItem(GOLD.clone()));
        isTrue(staff.act(() -> staff.player().performCommand("spawn")), "no /spawn");
        arrives(staff, this.home);
        owns(staff, DIAMONDS.getAmount(), 0);
    }

    /** He takes the diamonds and travels while he still looks into it. */
    private void keepsTheSkull(TestPlayer staff, TestPlayer target) throws Exception {
        Block block = this.test.onRegion(
                new Location(this.home, -20, 0, 20),
                () -> this.home.getHighestBlockAt(-20, 20).getRelative(0, 1, 0));
        Location place = block.getLocation().add(0.5, 0, 0.5);
        target.teleport(place);
        staff.teleport(place.clone().add(2, 0, 0));
        target.act(() -> target.player().getInventory().addItem(DIAMONDS.clone(), GOLD.clone()));
        target.die();
        staff.act(() -> {
            staff.rightClick(block);
            staff.shiftClick(staff.window().first(DIAMONDS.getType()));
            return true;
        });
        go(staff, this.away);
        owns(staff, 0, 0);
        eventually(() -> this.test.onRegion(place, () -> block.getType().isAir()), "the head is still there");
        go(staff, this.home);
        // The gold is on the ground at home, where he may pick it up
        isTrue(staff.act(() -> staff.count(DIAMONDS)) == DIAMONDS.getAmount(), "the diamonds are gone");
    }
    // endregion

    // region Helpers
    private void go(TestPlayer player, World world) throws Exception {
        player.teleport(world);
        arrives(player, world);
    }

    private void arrives(TestPlayer player, World world) throws Exception {
        eventually(() -> player.act(() -> player.player().getWorld().equals(world)), "not in " + world.getName());
        PlayMode wanted = this.modes.of(world);
        eventually(() -> this.modes.of(player.id()).equals(wanted), "not in the mode " + wanted);
    }

    private static void enderChest(TestPlayer player, ItemStack item) throws Exception {
        player.act(() -> {
            player.player().getEnderChest().setItem(0, item.clone());
            return true;
        });
    }

    private static ItemStack button(TestPlayer staff) throws Exception {
        return staff.act(() -> staff.window().getItem(MODE_BUTTON));
    }

    private static void names(TestPlayer staff, String mode) throws Exception {
        String name = FakePlayer.plain(button(staff).getItemMeta().displayName());
        isTrue(name.contains(mode), "the button says " + name);
    }
    // endregion
}
