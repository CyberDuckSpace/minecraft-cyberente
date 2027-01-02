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

import static de.datenente.cyberente.servertest.ServerTestPlugin.await;
import static de.datenente.cyberente.servertest.ServerTestPlugin.eventually;
import static de.datenente.cyberente.servertest.ServerTestPlugin.isTrue;

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.warps.FixedWarp;
import de.datenente.cyberente.warps.WarpGroup;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

/**
 * What is different on Bedrock: menus are forms, the X in their corner is the way out, and nothing in the chat can be clicked.
 * With real players and a database.
 */
final class BedrockChecks {

    private static final String NAME = "name";

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;

    BedrockChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
    }

    private interface Scene {
        void play(BedrockPlayer player) throws Exception;
    }

    void run() {
        check("a player is known by his UUID or by Geyser", "Known", this::isKnown);
        check("the quick menu leads into all menus and back", "Menu", this::walksThroughTheMenu);
        check("every form of the menus can be read and used", "Walk", this::readsEveryForm);
        check("somebody who asks for a teleport is answered in a form", "Asked", this::answersRequests);
        check("a friend answers with a command", "Friend", this::answersFriends);
        check("the warps are a form", "Warps", this::travels);
        check("warps of a group are behind one button", "WarpGroup", this::travelsInGroup);
        check("homes are set once and only deleted after a yes", "Homes", this::keepsHomes);
        check("a tap with the menu item opens the menu", "Item", this::tapsMenuItem);
        check("a sign is written in a form", "Sign", this::writesSign);
        check("the tab list has nothing only Java can show", "Tab", this::readsTabList);
    }

    /** As an admin, so nothing is hidden. */
    private void check(String name, String player, Scene scene) {
        this.test.check("Bedrock: " + name, () -> {
            try (BedrockPlayer bedrock = BedrockPlayer.joined(this.test, "Bed" + player)) {
                bedrock.client().act(() -> {
                    bedrock.player().setOp(true);
                    return true;
                });
                scene.play(bedrock);
            }
        });
    }

    private void isKnown(BedrockPlayer player) throws Exception {
        player.command("info BedKnown");
        player.reads("Bedrock");
        try (BedrockPlayer linked = BedrockPlayer.linked(this.test, "BedLinked");
                TestPlayer java = TestPlayer.joined(this.test, "JavaKnown")) {
            isTrue(linked.client().act(() -> isBedrock(linked.player())), "not with a linked account");
            isTrue(!java.act(() -> isBedrock(java.player())), "also on Java");
        }
    }

    private boolean isBedrock(Player player) {
        return this.services.getCore().getBedrockPlayers().isBedrock(player);
    }

    // region Menus
    private void walksThroughTheMenu(BedrockPlayer player) throws Exception {
        player.command("menu");
        BedrockForm menu = player.form("Statistiken");
        menu.press("Statistiken");
        BedrockForm stats = player.form("Spielzeit");
        // The X does the same as the button at the bottom
        stats.close();
        player.form("Einstellungen").press("Statistiken");
        player.form("Spielzeit").press("Zurück");
        player.form("Einstellungen").close();
        player.noForm();
        // An old answer does nothing
        stats.close();
        menu.press("Statistiken");
        player.noForm();
        isTrue(player.chat().isBlank(), player.chat());
        player.command("menu");
        player.form("Mülleimer").press("Mülleimer");
        eventually(() -> opened(player) == InventoryType.CHEST, "no trash");
    }

    private void tapsMenuItem(BedrockPlayer player) throws Exception {
        player.command("menu item");
        ItemStack clock = player.client()
                .act(() -> Arrays.stream(player.player().getInventory().getContents())
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElseThrow());
        player.client().act(() -> {
            player.player().getInventory().clear();
            player.player().getInventory().setItemInMainHand(clock);
            player.client().forgetPackets();
            player.tap();
            return true;
        });
        player.form("Mülleimer").close();
        player.noForm();
    }

    private void writesSign(BedrockPlayer player) throws Exception {
        Location floor = ground(20);
        floor.setYaw(-90);
        player.client().teleport(floor);
        Block block = floor.getBlock().getRelative(2, 1, 0);
        player.client().act(() -> {
            block.setType(Material.OAK_SIGN, false);
            return true;
        });
        player.command("menu");
        player.form("Schild").press("Schild");
        BedrockForm form = player.form("Zeile 1").type("line0", "Quak").type("line2", "Ente");
        form.press("Speichern");
        eventually(() -> line(block, 0).equals("Quak") && line(block, 2).equals("Ente"), "not written");
        player.command("menu");
        player.form("Schild").press("Schild");
        // What is typed is not taken over by the X
        player.form("Zeile 1").type("line0", "Nein").close();
        player.form("Mülleimer");
        isTrue(line(block, 0).equals("Quak"), "written by closing");
        player.client().act(() -> {
            block.setType(Material.AIR);
            return true;
        });
    }

    private String line(Block block, int line) throws Exception {
        return this.test.onRegion(
                block.getLocation(),
                () -> PlainTextComponentSerializer.plainText()
                        .serialize(((Sign) block.getState()).getSide(Side.FRONT).line(line)));
    }

    private void readsTabList(BedrockPlayer player) throws Exception {
        String list = player.client().act(() -> {
            StringBuilder headers = new StringBuilder();
            for (Object sent : player.client().packets().toList()) {
                if (!sent.getClass().getSimpleName().equals("ClientboundTabListPacket")) continue;
                headers.append(TestPlayer.call(TestPlayer.call(sent, "header"), "getString"));
            }
            return headers.toString();
        });
        isTrue(list.contains("Server: "), "no header: " + list);
        isTrue(!list.contains("\uE000"), "the logo of the pack in the tab list: " + list);
    }

    private InventoryType opened(BedrockPlayer player) throws Exception {
        return player.client().act(() -> player.player().getOpenInventory().getType());
    }

    private void readsEveryForm(BedrockPlayer player) throws Exception {
        FormWalk walk = new FormWalk(player, "AFK", "Mülleimer", "Spielmodus", "Inventar");
        for (String command : List.of("menu", "settings", "friend", "cyberente help", "help")) {
            walk.from(command);
        }
        this.test.getLogger().info("Forms on Bedrock: " + walk.seen());
        isTrue(walk.seen().size() > 20, "only " + walk.seen());
        isTrue(walk.problems().isEmpty(), String.join("\n", walk.problems()));
    }
    // endregion

    // region Homes
    private int homes(BedrockPlayer player) throws Exception {
        HomeDatabase homes = this.services.getCore().getDatabases().getHomeDatabase();
        return await(homes.getHomes(player.client().id())).size();
    }

    private void keepsHomes(BedrockPlayer player) throws Exception {
        player.command("home list");
        player.form("noch keine Homes").press("Neues Home hier setzen");
        BedrockForm name = player.form("aktuellen Position");
        // Nothing typed: back to the list
        name.close();
        player.form("noch keine Homes").press("Neues Home hier setzen");
        name = player.form("aktuellen Position").type(NAME, "nest");
        name.press("Hier setzen");
        eventually(() -> homes(player) == 1, "no home");
        player.reads("gespeichert");
        name.press("Hier setzen");
        name.close();
        Thread.sleep(500);
        isTrue(homes(player) == 1, "more than one");

        player.command("home list");
        player.form("1 von").press("Home löschen");
        BedrockForm all = player.form("nest");
        all.press("nest");
        // The X means no
        player.form("wirklich löschen").close();
        player.form("Home löschen").press("nest");
        BedrockForm sure = player.form("wirklich löschen");
        isTrue(homes(player) == 1, "gone without a yes");
        sure.press("Ja, löschen");
        eventually(() -> homes(player) == 0, "still there");
        sure.press("Ja, löschen");
        player.noForm();
        player.command("home list");
        player.form("noch keine Homes");
    }
    // endregion

    // region Others
    /** So far away from the spawn, and on something solid. */
    private Location ground(int distance) throws Exception {
        Location place = Bukkit.getWorlds().getFirst().getSpawnLocation().add(distance, 0, 0);
        return this.test.onRegion(place, () -> place.toHighestLocation().add(0.5, 1, 0.5));
    }

    private void travels(BedrockPlayer player) throws Exception {
        this.test.switches(this.services, Feature.WARPS, true);
        try {
            Location far = ground(40);
            player.client().teleport(far);
            player.command("setwarp teich");
            player.reads("gespeichert");
            player.client().teleport(far.clone().add(-30, 0, 0));
            player.command("warp");
            BedrockForm warps = player.form("teich");
            warps.close();
            player.noForm();
            player.command("warp");
            player.form("teich").press("teich");
            player.reads("Du bist jetzt hier");
            isTrue(
                    player.client().act(() -> player.player().getLocation().distance(far)) < 2,
                    "somewhere else than " + far);
            player.command("warp");
            BedrockForm old = player.form("teich");
            player.command("delwarp teich");
            old.press("teich");
            player.reads("gibt es nicht");
        } finally {
            this.test.switches(this.services, Feature.WARPS, false);
        }
    }

    /** Ordinary ones stay beside the group, and the name alone is still enough. */
    private void travelsInGroup(BedrockPlayer player) throws Exception {
        Location far = ground(60);
        AtomicReference<Location> place = new AtomicReference<>(far);
        WarpGroup group = new WarpGroup("berge", Component.text("Berge"), Material.STONE);
        for (String id : List.of("gipfel", "tal")) {
            FixedWarp warp = new FixedWarp(
                    id,
                    Component.text(id),
                    Material.STONE,
                    () -> Optional.ofNullable(place.get()).map(Location::clone));
            this.services.getWarps().add(warp.in(group));
        }
        this.test.switches(this.services, Feature.WARPS, true);
        try {
            player.client().teleport(far.clone().add(-30, 0, 0));
            player.command("setwarp wiese");
            player.reads("gespeichert");
            player.command("warp");
            BedrockForm all = player.form("wiese");
            isTrue(!all.has("gipfel"), "the group is open: " + all.buttons());
            all.press("Berge (2)");
            player.form("gipfel").press("tal");
            player.reads("Du bist jetzt hier");
            isTrue(
                    player.client().act(() -> player.player().getLocation().distance(far)) < 2,
                    "somewhere else than " + far);
            isTrue(this.test.isUsable("warp gipfel"), "no warp by name");
            player.command("delwarp wiese");
            player.reads("gelöscht");
        } finally {
            place.set(null);
            this.test.switches(this.services, Feature.WARPS, false);
        }
    }

    /** In both directions; the answer counts for exactly this request. */
    private void answersRequests(BedrockPlayer player) throws Exception {
        try (TestPlayer friend = TestPlayer.joined(this.test, "JavaAsks");
                TestPlayer other = TestPlayer.joined(this.test, "JavaFetches")) {
            ask(friend, player, "tpa");
            BedrockForm first = player.form("möchte sich zu dir teleportieren");
            isTrue(!player.chat().contains("Annehmen"), "buttons in the chat: " + player.chat());
            // The X means no
            first.close();
            player.reads("abgelehnt");
            first.press("Annehmen");
            player.reads("Keine offene Anfrage");

            ask(other, player, "tpahere");
            BedrockForm here = player.form("möchte dich zu sich holen");
            Location place = ground(30);
            other.teleport(place);
            here.press("Annehmen");
            player.reads("angenommen");
            player.reads("Du bist jetzt bei");
            isTrue(
                    player.client().act(() -> player.player().getLocation().distance(place)) < 3,
                    "not at the one who asked");
        }
    }

    private void ask(TestPlayer asks, BedrockPlayer asked, String command) throws Exception {
        asked.forget();
        asks.act(() -> {
            asks.player().setOp(true);
            return asks.player().performCommand(command + " " + asked.player().getName());
        });
    }

    private void answersFriends(BedrockPlayer player) throws Exception {
        try (TestPlayer friend = TestPlayer.joined(this.test, "JavaFriend")) {
            friend.act(() -> {
                friend.player().setOp(true);
                return true;
            });
            player.forget();
            friend.act(() -> friend.player().performCommand("friend add BedFriend"));
            player.reads("/friend accept JavaFriend");
            player.command("friend");
            player.form("Anfragen (1 an dich)").press("Anfragen (1 an dich)");
            BedrockForm requests = player.form("Annehmen: JavaFriend");
            requests.press("Annehmen: JavaFriend");
            player.form("JavaFriend").press("JavaFriend");
            // Answered before in the other form
            requests.press("Ablehnen: JavaFriend");
            player.command("friend");
            player.form("JavaFriend").press("JavaFriend");
            player.form("Freundschaft beenden").press("Freundschaft beenden");
            player.form("wirklich beenden").close();
            player.form("Freundschaft beenden").press("Zurück");
            player.form("JavaFriend");
        }
    }
    // endregion
}
