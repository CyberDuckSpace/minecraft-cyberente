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

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.features.Feature;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

/** Commands between two players who are far away from each other: on Folia each of them has his own thread. */
final class DistanceChecks {

    private static final double NEAR = 5;
    private static final long SETTLE_MILLIS = 500;

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;

    DistanceChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
    }

    /**
     * @param staff an OP
     * @param here where he stands
     * @param guest somebody else
     * @param there where he stands
     */
    private record Stage(TestPlayer staff, Location here, TestPlayer guest, Location there) {}

    @FunctionalInterface
    private interface Scene {
        void play(Stage stage) throws Exception;
    }

    void run() {
        check("far away: /heal, /feed, /god and /gm reach him", this::changesTheOther);
        check("far away: /info, /ping and /player show him", this::showsTheOther);
        check("far away: /vanish hides from him and shows again", this::vanishes);
        check("far away: /tp, /tphere and /tpa meet him", this::meets);
        check("far away: /home, /spawn and /back find their places", this::travels);
        check("far away: /back finds the place of a death", this::returnsAfterADeath);
        check("far away: /home works from a seat on a stair", this::travelsFromASeat);
    }

    private void check(String name, Scene scene) {
        this.test.check(name, () -> {
            try (TestPlayer staff = TestPlayer.joined(this.test, "FarStaff");
                    TestPlayer guest = TestPlayer.joined(this.test, "FarGuest")) {
                World world = Bukkit.getWorlds().getFirst();
                Location here = onTheGround(world, 200);
                Location there = onTheGround(world, 4000);
                staff.teleport(here);
                guest.teleport(there);
                staff.act(() -> {
                    staff.player().setOp(true);
                    return true;
                });
                scene.play(new Stage(staff, here, guest, there));
            }
        });
    }

    private Location onTheGround(World world, int distance) throws Exception {
        Location place = new Location(world, distance, 0, distance);
        return this.test.onRegion(
                place,
                () -> world.getHighestBlockAt(distance, distance).getLocation().add(0.5, 1, 0.5));
    }

    // region Checks
    private void changesTheOther(Stage stage) throws Exception {
        TestPlayer guest = stage.guest;
        guest.act(() -> {
            guest.player().setHealth(3);
            guest.player().setFoodLevel(3);
            return true;
        });
        runs(stage.staff, "heal FarGuest");
        eventually(() -> guest.act(() -> guest.player().getHealth() > 19), "not healed");
        runs(stage.staff, "feed FarGuest");
        eventually(() -> guest.act(() -> guest.player().getFoodLevel() > 19), "not fed");
        runs(stage.staff, "god FarGuest");
        eventually(() -> stage.staff.act(() -> stage.staff.chat().contains("FarGuest")), "no answer of /god");
        runs(stage.staff, "gm creative FarGuest");
        eventually(() -> guest.act(() -> guest.player().getGameMode() == GameMode.CREATIVE), "not creative");
    }

    private void showsTheOther(Stage stage) throws Exception {
        for (String command : new String[] {"info", "ping"}) {
            runs(stage.staff, command + " FarGuest");
            eventually(() -> stage.staff.act(() -> stage.staff.chat().contains("FarGuest")), "/" + command);
        }
        runs(stage.staff, "player FarGuest");
        eventually(() -> stage.staff.act(() -> stage.staff.window().getSize() > 9), "no window of /player");
    }

    private void vanishes(Stage stage) throws Exception {
        for (boolean hidden : new boolean[] {true, false}) {
            runs(stage.staff, "vanish");
            Player staff = stage.staff.player();
            eventually(
                    () -> stage.guest.act(() -> stage.guest.player().canSee(staff)) != hidden,
                    hidden ? "he still sees him" : "still hidden");
        }
    }

    private void meets(Stage stage) throws Exception {
        runs(stage.staff, "tp FarGuest");
        arrives(stage.staff, stage.there, "/tp");
        stage.staff.teleport(stage.here);
        runs(stage.staff, "tphere FarGuest");
        arrives(stage.guest, stage.here, "/tphere");
        stage.guest.teleport(stage.there);
        runs(stage.guest, "tpa FarStaff");
        eventually(() -> stage.staff.act(() -> stage.staff.chat().contains("FarGuest")), "no request");
        runs(stage.staff, "tpaccept");
        arrives(stage.guest, stage.here, "/tpa");
    }

    private void travels(Stage stage) throws Exception {
        this.test.switches(this.services, Feature.BACK_TELEPORT, true);
        TestPlayer guest = stage.guest;
        runs(guest, "home set far");
        eventually(() -> guest.act(() -> guest.chat().contains("far")), "no answer of /home set");
        runs(guest, "spawn");
        arrives(guest, this.test.onServer(() -> this.services.getMainSpawn().location()), "/spawn");
        runs(guest, "back");
        arrives(guest, stage.there, "/back");
        guest.teleport(stage.here);
        runs(guest, "home far");
        arrives(guest, stage.there, "/home");
    }

    private void returnsAfterADeath(Stage stage) throws Exception {
        this.test.switches(this.services, Feature.BACK_DEATH, true);
        stage.guest.die();
        stage.guest.respawn();
        runs(stage.guest, "back");
        arrives(stage.guest, stage.there, "/back");
    }

    private void travelsFromASeat(Stage stage) throws Exception {
        TestPlayer guest = stage.guest;
        runs(guest, "home set seat");
        eventually(() -> guest.act(() -> guest.chat().contains("seat")), "no answer of /home set");
        guest.teleport(stage.here);
        Block stair = stage.here.getBlock();
        try {
            guest.act(() -> {
                stair.setType(Material.OAK_STAIRS);
                stair.getRelative(BlockFace.EAST).setType(Material.OAK_SIGN);
                guest.rightClick(stair);
                isTrue(guest.player().isInsideVehicle(), "he does not sit");
                return true;
            });
            runs(guest, "home seat");
            arrives(guest, stage.there, "/home");
            // Getting up moves him as well, one tick later
            TimeUnit.MILLISECONDS.sleep(SETTLE_MILLIS);
            arrives(guest, stage.there, "getting up");
        } finally {
            this.test.onRegion(stage.here, () -> {
                stair.getRelative(BlockFace.EAST).setType(Material.AIR);
                stair.setType(Material.AIR);
                return true;
            });
        }
    }
    // endregion

    private static void runs(TestPlayer player, String command) throws Exception {
        boolean known = player.act(() -> {
            player.forgetPackets();
            return player.player().performCommand(command);
        });
        isTrue(known, "/" + command + " is unknown");
    }

    private static void arrives(TestPlayer player, Location place, String by) throws Exception {
        eventually(
                () -> player.act(() -> {
                    Location at = player.player().getLocation();
                    return at.getWorld().equals(place.getWorld()) && at.distance(place) < NEAR;
                }),
                by + " does not bring him to " + place);
    }
}
