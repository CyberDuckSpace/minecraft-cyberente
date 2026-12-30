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

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.inventories.GroupInventories;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/** {@code /player all clear}: asks first, then empties who is there and who comes later. */
final class InventoryChecks {

    private static final Path WIPES = Path.of("plugins", "CyberEnte-Core", "inventory", "wipes.json");

    private final CyberEnteServerTest test;
    private final GroupInventories inventories;
    private final String serverName;

    InventoryChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.inventories = services.getCore().getGroupInventories();
        this.serverName = services.getCore().getCoreConfig().getServerName();
    }

    /** A player with items, an ender chest and levels. */
    private final class Carrier {

        private final FakePlayer fake = new FakePlayer(InventoryChecks.this.test);
        private final Inventory items = Bukkit.createInventory(null, 45);
        private final Inventory enderChest = Bukkit.createInventory(null, 27);
        private final AtomicInteger level = new AtomicInteger();
        private final AtomicBoolean dead = new AtomicBoolean();

        private Carrier() {
            PlayerInventory inventory = (PlayerInventory) Proxy.newProxyInstance(
                    InventoryChecks.class.getClassLoader(),
                    new Class<?>[] {PlayerInventory.class},
                    (proxy, method, args) -> method.invoke(this.items, args));
            this.fake.answer("getInventory", args -> inventory);
            this.fake.answer("getEnderChest", args -> this.enderChest);
            this.fake.answer("getWorld", args -> Bukkit.getWorlds().getFirst());
            this.fake.answer("isConnected", args -> true);
            this.fake.answer("isDead", args -> this.dead.get());
            this.fake.answer("hasPlayedBefore", args -> true);
            this.fake.answer("getLevel", args -> this.level.get());
            this.fake.answer("setLevel", args -> {
                this.level.set((int) args[0]);
                return null;
            });
            this.fake.answer("getExp", args -> 0f);
            for (String method : new String[] {"setExp", "setTotalExperience", "saveData"}) {
                this.fake.answer(method, args -> null);
            }
        }

        private void fill() {
            this.items.setItem(3, ItemStack.of(Material.DIAMOND, 5));
            // Off hand
            this.items.setItem(40, ItemStack.of(Material.SHIELD));
            this.enderChest.setItem(0, ItemStack.of(Material.EMERALD));
            this.level.set(30);
        }

        private boolean isEmpty() {
            return this.items.isEmpty() && this.enderChest.isEmpty() && this.level.get() == 0;
        }

        private boolean isFull() {
            return this.items.contains(Material.DIAMOND)
                    && this.items.contains(Material.SHIELD)
                    && this.enderChest.contains(Material.EMERALD)
                    && this.level.get() == 30;
        }

        /** The events of a join and a quit would reach every other listener as well. */
        private void event(String name) throws Exception {
            Method method = GroupInventories.class.getDeclaredMethod(name, Player.class);
            method.setAccessible(true);
            InventoryChecks.this.test.onServer(
                    () -> method.invoke(InventoryChecks.this.inventories, this.fake.player()));
        }
    }

    void run() {
        this.test.check("/player all clear asks first", this::asksFirst);
        this.test.check("/player all clear empties everybody, once", this::emptiesAll);
        this.test.check("emptying one player leaves the others alone", this::emptiesOne);
        this.test.check("/player knows the servers", this::knowsTheServers);
    }

    /** ADR-074: this server by its name is the same as none, an unknown one is named. */
    private void knowsTheServers() throws Exception {
        String own = this.serverName;
        // Asking comes right away; a player would be looked up in the database first
        String question = this.test.answer("player all " + own + " clear");
        CyberEnteServerTest.isTrue(question.contains("/player all clear confirm"), question);
        String unknown = this.test.answer("player Nobody no_such_server");
        CyberEnteServerTest.isTrue(unknown.contains("no_such_server") && unknown.contains(own), unknown);
    }

    private void asksFirst() throws Exception {
        String question = this.test.answer("player all clear");
        CyberEnteServerTest.isTrue(question.contains("/player all clear confirm"), question);
        CyberEnteServerTest.isTrue(Files.notExists(WIPES), "emptied without a second word");
        String wrong = this.test.answer("player");
        CyberEnteServerTest.isTrue(!wrong.isBlank() && Files.notExists(WIPES), wrong);
    }

    private void emptiesAll() throws Exception {
        Carrier player = this.test.onServer(Carrier::new);
        this.test.onServer(() -> {
            player.fill();
            return true;
        });
        player.event("join");
        CyberEnteServerTest.isTrue(player.isFull(), "emptied by a join");
        player.event("quit");

        String done = this.test.answer("player all clear confirm");
        CyberEnteServerTest.isTrue(Files.exists(WIPES), done);
        // Back while dead: the items follow after the respawn
        player.dead.set(true);
        player.event("join");
        CyberEnteServerTest.isTrue(player.isFull(), "emptied while dead");
        player.event("quit");
        player.dead.set(false);
        player.event("join");
        CyberEnteServerTest.isTrue(player.isEmpty(), "still has something");
        CyberEnteServerTest.isTrue(player.fake.messages() == 1, "was not told once");
        player.event("quit");

        this.test.onServer(() -> {
            player.fill();
            return true;
        });
        player.event("join");
        CyberEnteServerTest.isTrue(player.isFull(), "emptied twice");
        player.event("quit");
    }

    private void emptiesOne() throws Exception {
        Carrier one = this.test.onServer(Carrier::new);
        Carrier other = this.test.onServer(Carrier::new);
        for (Carrier player : new Carrier[] {one, other}) {
            // Takes the mark of the check before
            player.event("join");
            player.event("quit");
            this.test.onServer(() -> {
                player.fill();
                return true;
            });
        }
        this.inventories.empty(one.fake.player().getUniqueId(), "test");
        one.event("join");
        other.event("join");
        CyberEnteServerTest.isTrue(one.isEmpty(), "still has something");
        CyberEnteServerTest.isTrue(other.isFull(), "somebody else was emptied");
        one.event("quit");
        other.event("quit");
    }
}
