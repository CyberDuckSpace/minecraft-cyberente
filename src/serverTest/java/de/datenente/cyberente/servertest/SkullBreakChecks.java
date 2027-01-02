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

import static de.datenente.cyberente.servertest.DeathSkullChecks.DIAMONDS;
import static de.datenente.cyberente.servertest.DeathSkullChecks.HELMET;
import static de.datenente.cyberente.servertest.DeathSkullChecks.ITEMS;
import static de.datenente.cyberente.servertest.DeathSkullChecks.LEVEL;
import static de.datenente.cyberente.servertest.DeathSkullChecks.SHIELD;
import static de.datenente.cyberente.servertest.DeathSkullChecks.near;
import static de.datenente.cyberente.servertest.DeathSkullChecks.onGround;
import static de.datenente.cyberente.servertest.DeathSkullChecks.plugin;
import static de.datenente.cyberente.servertest.ServerTestPlugin.DATABASE;
import static de.datenente.cyberente.servertest.ServerTestPlugin.eventually;
import static de.datenente.cyberente.servertest.ServerTestPlugin.isTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.configuration.FileConfig;
import de.datenente.cyberente.network.Person;
import de.datenente.cyberente.party.Parties;
import de.datenente.cyberente.preferences.Setting;
import de.datenente.cyberente.servertest.DeathSkullChecks.Scene;
import de.datenente.cyberente.servertest.DeathSkullChecks.Stage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Directional;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

/** Breaking the head of a dead player: who may, what he gets, and that nothing is there twice or gone afterwards. */
final class SkullBreakChecks {

    private static final ItemStack STONE = ItemStack.of(Material.STONE, 64);
    private static final int DIAMOND_SLOT = 3;
    private static final int STORAGE = 36;
    private static final int WINDOW = 54;
    private static final String PROTECTED = "nur der Besitzer";
    private static final NamespacedKey CLAIM = new NamespacedKey("cyberente", "death_skull_claim");

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;
    private final DeathSkullChecks skulls;

    SkullBreakChecks(CyberEnteServerTest test, CyberEnteServices services, DeathSkullChecks skulls) {
        this.test = test;
        this.services = services;
        this.skulls = skulls;
    }

    void run() {
        check("breaking gives everything back in its old place", this::givesBack);
        check("the creative mode breaks it at once", this::breaksInCreativeMode);
        check("only what has dropped comes back", this::returnsOnlyDrops);
        check("what he has by now stays", this::keepsNewItems);
        check("what has no room lies next to him", this::dropsTheRest);
        check("others can break it after 30 minutes", this::waitsForOthers);
        check("a head from before belongs to everybody", this::breaksOldHeads);
        check("nobody breaks it while somebody looks into it", this::waitsForTheWindow);
        check("more than fits into the window is not lost", this::showsTooMuch);
        check("after a stop with the window open everything has its place", this::savesTheWindow);
        check("the owner breaks it where nobody may break anything", this::breaksInProtectedPlaces);
        check("one hit is enough in the adventure mode", this::hitsInAdventureMode);
        check("one hit is enough in the spawn protection", this::hitsInSpawnProtection);
        check("nobody gets things he would lose again", this::waitsForOwnThings);
        check("water and pistons do not destroy it", this::resistsTheWorld);
        check("a crash on the way keeps the items once", this::survivesCrash);
        if (!DATABASE) return;
        check("the party of the owner only if he wants it", this::sharesWithTheParty);
        this.test.check("Bedrock: the owner shares and breaks his head", this::worksOnBedrock);
    }

    private void check(String name, Scene scene) {
        this.skulls.check("death: " + name, scene);
    }

    // region What he gets
    private void givesBack(Stage stage) throws Exception {
        ItemStack worn = damaged(Material.DIAMOND_BOOTS);
        stage.owner().act(() -> {
            PlayerInventory inventory = stage.owner().player().getInventory();
            inventory.setBoots(worn.clone());
            inventory.setItem(20, DIAMONDS.clone());
            stage.owner().player().setExp(0.5f);
            return true;
        });
        diesAndReturns(stage);
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            hasAll(stage.owner());
            PlayerInventory inventory = stage.owner().player().getInventory();
            isTrue(worn.equals(inventory.getBoots()), "boots: " + inventory.getBoots());
            isTrue(DIAMONDS.equals(inventory.getItem(20)), "slot 20: " + inventory.getItem(20));
            isTrue(stage.owner().count(DIAMONDS) == 2 * DIAMONDS.getAmount(), "more or less diamonds");
            float progress = stage.owner().player().getExp();
            isTrue(Math.abs(progress - 0.5f) < 0.05f, "XP: " + progress);
            nothingLeft(stage.block());
            return true;
        });
    }

    private void breaksInCreativeMode(Stage stage) throws Exception {
        diesAndReturns(stage);
        stage.owner().act(() -> {
            stage.owner().player().setGameMode(GameMode.CREATIVE);
            stage.owner().hit(stage.block());
            hasAll(stage.owner());
            nothingLeft(stage.block());
            // There is nothing to get a second time
            stage.owner().hit(stage.block());
            isTrue(stage.owner().count(DIAMONDS) == DIAMONDS.getAmount(), "the diamonds twice");
            stage.owner().player().setGameMode(GameMode.SURVIVAL);
            return true;
        });
    }

    private void returnsOnlyDrops(Stage stage) throws Exception {
        ItemStack vanishing = ItemStack.of(Material.GOLDEN_SWORD);
        vanishing.addEnchantment(Enchantment.VANISHING_CURSE, 1);
        ItemStack bound = ItemStack.of(Material.EMERALD, 7);
        ItemStack added = ItemStack.of(Material.BREAD, 2);
        stage.owner().act(() -> {
            PlayerInventory inventory = stage.owner().player().getInventory();
            inventory.setItem(0, vanishing.clone());
            inventory.setItem(1, bound.clone());
            return true;
        });
        // As a plugin for bound items does it, and one that adds something
        during(
                PlayerDeathEvent.class,
                EventPriority.HIGH,
                event -> {
                    event.getDrops().removeIf(bound::isSimilar);
                    event.getItemsToKeep().add(bound.clone());
                    event.getDrops().addFirst(added.clone());
                },
                () -> diesAndReturns(stage));
        stage.owner().act(() -> {
            isTrue(stage.owner().count(bound) == bound.getAmount(), "he did not keep it");
            return true;
        });
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            hasAll(stage.owner());
            isTrue(stage.owner().count(vanishing) == 0, "the curse of vanishing did nothing");
            isTrue(
                    stage.owner().count(bound) == bound.getAmount(),
                    "twice: " + stage.owner().count(bound));
            isTrue(stage.owner().count(added) == added.getAmount(), "the added bread is gone");
            return true;
        });
    }

    private void keepsNewItems(Stage stage) throws Exception {
        ItemStack hat = ItemStack.of(Material.GOLDEN_HELMET);
        diesAndReturns(stage);
        stage.owner().act(() -> {
            PlayerInventory inventory = stage.owner().player().getInventory();
            inventory.setHelmet(hat.clone());
            inventory.setItem(DIAMOND_SLOT, STONE.clone());
            return true;
        });
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            PlayerInventory inventory = stage.owner().player().getInventory();
            isTrue(hat.equals(inventory.getHelmet()), "helmet: " + inventory.getHelmet());
            isTrue(STONE.equals(inventory.getItem(DIAMOND_SLOT)), "slot: " + inventory.getItem(DIAMOND_SLOT));
            isTrue(SHIELD.equals(inventory.getItemInOffHand()), "offhand: " + inventory.getItemInOffHand());
            hasEverythingOnce(stage.owner());
            nothingLeft(stage.block());
            return true;
        });
    }

    private void dropsTheRest(Stage stage) throws Exception {
        diesAndReturns(stage);
        stage.owner().act(() -> {
            for (int slot = 0; slot < STORAGE; slot++) {
                stage.owner().player().getInventory().setItem(slot, STONE.clone());
            }
            return true;
        });
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            isTrue(stage.owner().count(STONE) == STORAGE * STONE.getAmount(), "stones are gone");
            isTrue(HELMET.equals(stage.owner().player().getInventory().getHelmet()), "no helmet");
            List<ItemStack> ground = onGround(stage.block());
            isTrue(ground.equals(List.of(DIAMONDS)), "on the ground: " + ground);
            return true;
        });
        // Packets of a tick come after it
        eventually(() -> stage.owner().act(stage.owner()::chat).contains("neben dir"), "nobody tells him");
    }
    // endregion

    // region Who may
    private void waitsForOthers(Stage stage) throws Exception {
        stage.owner().die();
        refused(stage.finder(), stage.block(), PROTECTED);
        change(stage.block(), file -> file.addProperty("diedAt", minutesAgo(29)));
        refused(stage.finder(), stage.block(), "noch 1 Min.");
        change(stage.block(), file -> file.addProperty("diedAt", minutesAgo(30)));
        dig(stage.finder(), stage.block());
        stage.finder().act(() -> {
            hasEverythingOnce(stage.finder());
            // It could be cursed
            isTrue(isNothing(stage.finder().player().getInventory().getHelmet()), "he wears the helmet");
            nothingLeft(stage.block());
            return true;
        });
    }

    private void breaksOldHeads(Stage stage) throws Exception {
        stage.owner().die();
        change(
                stage.block(),
                file -> List.of("owner", "diedAt", "slots", "shared").forEach(file::remove));
        dig(stage.finder(), stage.block());
        stage.finder().act(() -> {
            hasEverythingOnce(stage.finder());
            nothingLeft(stage.block());
            return true;
        });
    }

    private void sharesWithTheParty(Stage stage) throws Exception {
        Parties parties = this.services.getCore().getParties().orElseThrow();
        Person owner = new Person(stage.owner().id(), "SkullOwner");
        Person finder = new Person(stage.finder().id(), "SkullFinder");
        parties.actions().invite(owner, finder).join();
        parties.actions()
                .accept(finder, parties.of(owner.id()).orElseThrow().id())
                .join();
        try {
            isTrue(parties.of(owner.id()).orElseThrow().contains(finder.id()), "no party");
            stage.owner().die();
            refused(stage.finder(), stage.block(), PROTECTED);
            stage.owner().respawn();
            share(stage.owner(), true);
            share(stage.owner(), false);
            refused(stage.finder(), stage.block(), PROTECTED);
            share(stage.owner(), true);
            // Also when he has left
            stage.owner().quit();
            dig(stage.finder(), stage.block());
            stage.finder().act(() -> {
                hasEverythingOnce(stage.finder());
                return true;
            });
            stage.owner().join();
        } finally {
            parties.actions().leave(finder).join();
            parties.actions().leave(owner).join();
        }
    }

    private void share(TestPlayer player, boolean isOn) throws Exception {
        Setting<Boolean> setting = Setting.flag("death_skull_party", false);
        player.act(() -> {
            this.services.getCore().getSettingStore().choose(player.player(), setting, isOn);
            return true;
        });
    }

    private void worksOnBedrock() throws Exception {
        Block block = this.test.onRegion(
                new Location(Bukkit.getWorlds().getFirst(), -20, 0, 20),
                () -> Bukkit.getWorlds().getFirst().getHighestBlockAt(-20, 20).getRelative(0, 1, 0));
        try (BedrockPlayer player = BedrockPlayer.joined(this.test, "BedSkull")) {
            String setting = "Party darf meinen Kopf";
            player.command("settings");
            player.form(setting).press(setting);
            // The standard comes first, then on and off
            player.form("Standard (aus)").press(1);
            eventually(
                    () -> player.client()
                            .act(() -> Setting.flag("death_skull_party", false).of(player.player())),
                    "not chosen");
            player.command("settings");
            player.form(setting).close();
            TestPlayer client = player.client();
            client.teleport(block.getLocation().add(0.5, 0, 0.5));
            client.act(() -> {
                client.player().getInventory().setItem(DIAMOND_SLOT, DIAMONDS.clone());
                client.player().getInventory().setHelmet(HELMET.clone());
                client.player().getInventory().setItemInOffHand(SHIELD.clone());
                client.player().setLevel(LEVEL);
                return true;
            });
            client.die();
            client.respawn();
            client.teleport(block.getLocation().add(1.5, 0, 0.5));
            dig(client, block);
            client.act(() -> {
                hasAll(client);
                return true;
            });
        }
    }
    // endregion

    // region Window
    private void waitsForTheWindow(Stage stage) throws Exception {
        diesAndReturns(stage);
        stage.finder().act(() -> {
            stage.finder().rightClick(stage.block());
            return true;
        });
        refused(stage.owner(), stage.block(), "Gerade sieht jemand hinein");
        stage.finder().act(() -> {
            stage.finder().player().closeInventory();
            nothingLeft(stage.block());
            return true;
        });
        stage.owner().act(() -> {
            stage.owner().hit(stage.block());
            return true;
        });
        int found = this.test.onRegion(
                stage.block().getLocation(), () -> onGround(stage.block()).size());
        isTrue(found == ITEMS.size(), "on the ground: " + found);
        isTrue(stage.owner().act(() -> stage.owner().count(DIAMONDS)) == 0, "the diamonds twice");
    }

    private void showsTooMuch(Stage stage) throws Exception {
        // Nothing of it can be put together
        during(
                PlayerDeathEvent.class,
                EventPriority.LOW,
                event -> {
                    for (int i = 0; i < WINDOW; i++) event.getDrops().addFirst(ItemStack.of(Material.IRON_SWORD));
                },
                stage.owner()::die);
        stage.finder().act(() -> {
            stage.finder().rightClick(stage.block());
            isTrue(stage.finder().window().firstEmpty() < 0, "not full");
            stage.finder().player().closeInventory();
            List<ItemStack> ground = onGround(stage.block());
            isTrue(ground.size() == ITEMS.size() && ground.containsAll(ITEMS), "on the ground: " + ground);
            long swords = near(stage.block(), Item.class).stream()
                    .filter(item -> item.getItemStack().getType() == Material.IRON_SWORD)
                    .count();
            isTrue(swords == WINDOW, swords + " swords");
            return true;
        });
    }

    private void savesTheWindow(Stage stage) throws Exception {
        diesAndReturns(stage);
        stage.finder().act(() -> {
            stage.finder().rightClick(stage.block());
            stage.finder().shiftClick(stage.finder().window().first(Material.DIAMOND));
            // As the plugin does it when the server stops
            this.services.getDeathSkulls().saveOpen();
            stage.finder().player().closeInventory();
            return true;
        });
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            PlayerInventory inventory = stage.owner().player().getInventory();
            isTrue(HELMET.equals(inventory.getHelmet()), "helmet: " + inventory.getHelmet());
            isTrue(SHIELD.equals(inventory.getItemInOffHand()), "offhand: " + inventory.getItemInOffHand());
            isTrue(stage.owner().count(DIAMONDS) == 0, "the diamonds twice");
            isTrue(stage.owner().player().getLevel() == 0, "the XP twice");
            return true;
        });
    }
    // endregion

    // region Places
    private void breaksInProtectedPlaces(Stage stage) throws Exception {
        diesAndReturns(stage);
        int[] asked = {0};
        during(
                BlockBreakEvent.class,
                EventPriority.LOW,
                event -> {
                    if (!event.isCancelled()) asked[0]++;
                    event.setCancelled(true);
                },
                () -> dig(stage.owner(), stage.block()));
        stage.owner().act(() -> {
            hasAll(stage.owner());
            nothingLeft(stage.block());
            return true;
        });
        isTrue(asked[0] == 0, "the protection tells him that he may not");
    }

    private void hitsInAdventureMode(Stage stage) throws Exception {
        diesAndReturns(stage);
        mode(stage.owner(), GameMode.ADVENTURE);
        mode(stage.finder(), GameMode.ADVENTURE);
        // Nobody in between
        stage.finder().teleport(stage.block().getLocation().add(0.5, 0, 2.5));
        looksAndSwings(stage.finder(), stage.block());
        eventually(() -> actionBar(stage.finder()).contains(PROTECTED), "nobody tells the finder");
        isTrue(
                this.test.onRegion(
                        stage.block().getLocation(), () -> !stage.block().isEmpty()),
                "gone");
        looksAndSwings(stage.owner(), stage.block());
        stage.owner().act(() -> {
            hasAll(stage.owner());
            nothingLeft(stage.block());
            return true;
        });
    }

    private void hitsInSpawnProtection(Stage stage) throws Exception {
        Location spawn = Bukkit.getWorlds().getFirst().getSpawnLocation();
        isTrue(Bukkit.getSpawnRadius() > 0, "this server has no spawn protection");
        Block block = this.test.onRegion(
                spawn, () -> spawn.toHighestLocation().getBlock().getRelative(0, 1, 0));
        // Without an operator the game protects nothing
        UUID admin = UUID.randomUUID();
        this.test.onServer(() -> {
            Bukkit.getOfflinePlayer(admin).setOp(true);
            return true;
        });
        try {
            stage.owner().teleport(block.getLocation().add(0.5, 0, 0.5));
            diesAndReturns(new Stage(stage.owner(), stage.finder(), block));
            stage.owner().act(() -> {
                stage.owner().hit(block);
                isTrue(!block.isEmpty(), "this place is not protected");
                return true;
            });
            looksAndSwings(stage.owner(), block);
            stage.owner().act(() -> {
                hasAll(stage.owner());
                nothingLeft(block);
                return true;
            });
        } finally {
            this.test.onServer(() -> {
                Bukkit.getOfflinePlayer(admin).setOp(false);
                return true;
            });
            this.test.onRegion(block.getLocation(), () -> {
                FileConfig.deleteDeathSkull(plugin(), block.getLocation());
                block.setType(Material.AIR);
                return true;
            });
        }
    }

    /** As Space keeps the own things of an admin who builds. */
    private void waitsForOwnThings(Stage stage) throws Exception {
        NamespacedKey things = new NamespacedKey("cyberente", "put_away");
        diesAndReturns(stage);
        stage.owner().act(() -> {
            var data = stage.owner().player().getPersistentDataContainer();
            data.set(
                    things,
                    PersistentDataType.TAG_CONTAINER,
                    data.getAdapterContext().newPersistentDataContainer());
            return true;
        });
        refused(stage.owner(), stage.block(), "Beende zuerst");
        stage.owner().act(() -> {
            stage.owner().player().getPersistentDataContainer().remove(things);
            return true;
        });
        dig(stage.owner(), stage.block());
        stage.owner().act(() -> {
            hasAll(stage.owner());
            return true;
        });
    }

    private void resistsTheWorld(Stage stage) throws Exception {
        Block block = stage.block();
        stage.owner().die();
        Block water = block.getRelative(0, 0, 1);
        // So the water can only go to the head
        List<Block> walls =
                List.of(water.getRelative(1, 0, 0), water.getRelative(-1, 0, 0), water.getRelative(0, 0, 1));
        Block piston = block.getRelative(-1, 0, 0);
        Block power = piston.getRelative(0, 0, -1);
        Set<Class<?>> stopped = ConcurrentHashMap.newKeySet();
        try {
            during(
                    BlockFromToEvent.class,
                    EventPriority.MONITOR,
                    event -> {
                        if (event.isCancelled() && event.getToBlock().equals(block)) stopped.add(event.getClass());
                    },
                    () -> during(
                            BlockPistonExtendEvent.class,
                            EventPriority.MONITOR,
                            event -> {
                                if (event.isCancelled() && event.getBlock().equals(piston)) {
                                    stopped.add(event.getClass());
                                }
                            },
                            () -> {
                                this.test.onRegion(block.getLocation(), () -> {
                                    Directional facing = (Directional) Material.PISTON.createBlockData();
                                    facing.setFacing(BlockFace.EAST);
                                    piston.setBlockData(facing);
                                    power.setType(Material.REDSTONE_BLOCK);
                                    walls.forEach(wall -> wall.setType(Material.STONE));
                                    water.setType(Material.WATER);
                                    return true;
                                });
                                eventually(() -> stopped.size() == 2, "only tried: " + stopped);
                            }));
            this.test.onRegion(block.getLocation(), () -> {
                isTrue(block.getType() == Material.PLAYER_HEAD, "destroyed: " + block.getType());
                isTrue(onGround(block).isEmpty(), "on the ground: " + onGround(block));
                return true;
            });
        } finally {
            this.test.onRegion(block.getLocation(), () -> {
                List.of(water, piston, power).forEach(one -> one.setType(Material.AIR));
                walls.forEach(one -> one.setType(Material.AIR));
                return true;
            });
        }
    }
    // endregion

    /** The server starts again with what was saved when it crashed. */
    private void survivesCrash(Stage stage) throws Exception {
        stage.owner().die();
        stage.owner().respawn();
        String claim = UUID.randomUUID().toString();
        stage.owner().quit();
        Consumer<JsonObject> claimed = file -> {
            JsonObject by = new JsonObject();
            by.addProperty("player", stage.owner().id().toString());
            by.addProperty("id", claim);
            file.add("claim", by);
        };
        change(stage.block(), claimed);
        // Before his inventory was saved: everything is still in the head
        this.services.getDeathSkulls().recover();
        isTrue(FileConfig.hasDeathSkull(plugin(), stage.block().getLocation()), "the items are lost");
        isTrue(!Files.readString(file(stage.block())).contains(claim), "the claim is still there");

        stage.owner().join();
        stage.owner().act(() -> {
            stage.owner().player().getPersistentDataContainer().set(CLAIM, PersistentDataType.STRING, claim);
            return true;
        });
        stage.owner().quit();
        change(stage.block(), claimed);
        // After it: he has them
        this.services.getDeathSkulls().recover();
        isTrue(!FileConfig.hasDeathSkull(plugin(), stage.block().getLocation()), "the items are there twice");
        stage.owner().join();
    }

    // region Helpers
    private void diesAndReturns(Stage stage) throws Exception {
        stage.owner().die();
        stage.owner().respawn();
        stage.owner().teleport(stage.block().getLocation().add(1.5, 0, 0.5));
    }

    /** Until the block is gone. */
    private void dig(TestPlayer player, Block block) throws Exception {
        player.act(() -> {
            isTrue(block.getType() == Material.PLAYER_HEAD, "no head, but " + block.getType());
            player.hit(block);
            isTrue(!block.isEmpty(), "broken with one hit");
            player.finish(block);
            return true;
        });
        eventually(() -> player.act(block::isEmpty), "not broken");
    }

    private void refused(TestPlayer player, Block block, String reason) throws Exception {
        player.act(() -> {
            player.forgetPackets();
            player.hit(block);
            player.finish(block);
            // What the tools of other plugins do
            isTrue(!player.player().breakBlock(block), "broken");
            return true;
        });
        eventually(() -> actionBar(player).contains(reason), "he does not read: " + reason);
        // As long as digging would take
        Thread.sleep(2000);
        this.test.onRegion(block.getLocation(), () -> {
            isTrue(block.getType() == Material.PLAYER_HEAD, "broken");
            return true;
        });
        isTrue(FileConfig.hasDeathSkull(plugin(), block.getLocation()), "its file is gone");
    }

    private static String actionBar(TestPlayer player) throws Exception {
        return player.act(() -> {
            StringBuilder text = new StringBuilder();
            for (Object sent : player.packets().toList()) {
                if (!sent.getClass().getSimpleName().equals("ClientboundSetActionBarTextPacket")) continue;
                text.append(TestPlayer.call(TestPlayer.call(sent, "text"), "getString"));
            }
            return text.toString();
        });
    }

    private static void mode(TestPlayer player, GameMode mode) throws Exception {
        player.act(() -> {
            player.player().setGameMode(mode);
            return true;
        });
    }

    private static void looksAndSwings(TestPlayer player, Block block) throws Exception {
        Location place = player.act(() -> {
            Location eyes = player.player().getEyeLocation();
            Location feet = player.player().getLocation();
            return feet.setDirection(
                    block.getLocation().add(0.5, 0.25, 0.5).subtract(eyes).toVector());
        });
        player.teleport(place);
        player.act(() -> {
            // An animal in between would be hit instead
            near(block, LivingEntity.class).stream()
                    .filter(entity -> !(entity instanceof Player))
                    .forEach(Entity::remove);
            BedrockPlayer.swing(player);
            return true;
        });
    }

    @FunctionalInterface
    private interface Action {
        void run() throws Exception;
    }

    /** With another plugin that listens. */
    private <E extends Event> void during(Class<E> type, EventPriority priority, Consumer<E> listener, Action action)
            throws Exception {
        Listener owner = new Listener() {};
        this.test.onServer(() -> {
            Bukkit.getPluginManager()
                    .registerEvent(
                            type,
                            owner,
                            priority,
                            (self, event) -> {
                                // Subclasses share the handler list: a dying mob arrives here too
                                if (type.isInstance(event)) listener.accept(type.cast(event));
                            },
                            this.test);
            return true;
        });
        try {
            action.run();
        } finally {
            this.test.onServer(() -> {
                HandlerList.unregisterAll(owner);
                return true;
            });
        }
    }

    private static Path file(Block block) {
        return plugin().getDataFolder()
                .toPath()
                .resolve("deathskulls/" + block.getWorld().getName() + "_" + block.getX() + "_" + block.getY() + "_"
                        + block.getZ() + ".json");
    }

    private static void change(Block block, Consumer<JsonObject> change) throws Exception {
        JsonObject content =
                JsonParser.parseString(Files.readString(file(block))).getAsJsonObject();
        change.accept(content);
        Files.writeString(file(block), content.toString());
    }

    private static long minutesAgo(int minutes) {
        // Still the same minute when the check reads it
        return System.currentTimeMillis() - Duration.ofMinutes(minutes).toMillis();
    }

    private static ItemStack damaged(Material type) {
        ItemStack item = ItemStack.of(type);
        item.setData(io.papermc.paper.datacomponent.DataComponentTypes.DAMAGE, 5);
        return item;
    }

    private static boolean isNothing(ItemStack item) {
        return item == null || item.isEmpty();
    }

    /** Everything where it was. On his thread. */
    private static void hasAll(TestPlayer player) {
        PlayerInventory inventory = player.player().getInventory();
        isTrue(DIAMONDS.equals(inventory.getItem(DIAMOND_SLOT)), "slot 3: " + inventory.getItem(DIAMOND_SLOT));
        isTrue(HELMET.equals(inventory.getHelmet()), "helmet: " + inventory.getHelmet());
        isTrue(SHIELD.equals(inventory.getItemInOffHand()), "offhand: " + inventory.getItemInOffHand());
        isTrue(player.player().getLevel() == LEVEL, "level " + player.player().getLevel());
    }

    private static void hasEverythingOnce(TestPlayer player) {
        for (ItemStack item : ITEMS) {
            isTrue(player.count(item) == item.getAmount(), player.count(item) + " of " + item);
        }
        isTrue(player.player().getLevel() == LEVEL, "level " + player.player().getLevel());
    }

    private static void nothingLeft(Block block) {
        isTrue(block.isEmpty(), "still there: " + block.getType());
        isTrue(!FileConfig.hasDeathSkull(plugin(), block.getLocation()), "its file is still there");
    }
    // endregion
}
