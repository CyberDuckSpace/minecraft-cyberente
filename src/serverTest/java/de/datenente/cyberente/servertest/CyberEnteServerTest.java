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

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.Suggestion;
import de.datenente.cyberente.CyberEnte;
import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.places.MainSpawn;
import de.datenente.cyberente.settings.FeatureKeys;
import de.datenente.cyberente.warps.FixedWarp;
import de.datenente.cyberente.warps.Warps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;

/** CyberEnte with the core. */
public final class CyberEnteServerTest extends ServerTestPlugin {

    private static final List<String> COMMANDS =
            List.of("cyberente", "friend", "gm", "home", "menu", "player", "spawn", "tp", "tpa", "vanish", "warp");

    /** Commands of a feature that do no harm from the console; the others only listen. */
    private static final Map<Feature, List<String>> FEATURE_COMMANDS = Map.ofEntries(
            Map.entry(Feature.CLEAR_CHAT, List.of("clearchat")),
            Map.entry(Feature.CHAT_IMAGE, List.of("chatimage")),
            Map.entry(Feature.HOMES, List.of("home")),
            Map.entry(Feature.SPAWN, List.of("spawn", "setspawn")),
            Map.entry(Feature.WARPS, List.of("warp", "setwarp", "delwarp")),
            Map.entry(Feature.BACK_TELEPORT, List.of("back")),
            Map.entry(Feature.BACK_DEATH, List.of("back")),
            Map.entry(Feature.TPA, List.of("tpa", "tpahere", "tpaccept", "tpdeny")),
            Map.entry(Feature.MENU, List.of("menu")),
            Map.entry(Feature.AFK, List.of("afk")),
            Map.entry(Feature.STATS, List.of("playtime", "death", "seen", "info")),
            Map.entry(Feature.PING, List.of("ping")),
            Map.entry(Feature.TRASH, List.of("trash")),
            Map.entry(Feature.SIGNS, List.of("sign")),
            Map.entry(Feature.DEATH_MESSAGES, List.of("deathmessages")),
            Map.entry(Feature.GAME_MODE, List.of("gm")),
            Map.entry(Feature.HEAL, List.of("heal", "feed")),
            Map.entry(Feature.GOD, List.of("god")),
            Map.entry(Feature.VANISH, List.of("vanish")),
            Map.entry(Feature.TELEPORT, List.of("tpo", "tphere")),
            Map.entry(Feature.PLAYER, List.of("player")));

    @Override
    protected void checks() {
        CyberEnteServices services = getPlugin(CyberEnte.class).getServices();
        check("the core runs", () -> isEnabled("CyberEnte-Core"));
        check("CyberEnte runs", () -> isEnabled("CyberEnte"));
        for (String command : COMMANDS) {
            check(
                    "/" + command + " exists",
                    () -> isTrue(
                            onServer(() -> getServer().getCommandMap().getCommand(command)) != null,
                            "command is missing"));
        }
        check(
                "/cyberente help works",
                () -> isTrue(
                        onServer(() -> getServer().dispatchCommand(getServer().getConsoleSender(), "cyberente help")),
                        "command failed"));
        for (String command : List.of("cyberente version", "cyberente restart cancel")) {
            check("/" + command + " works", () -> isTrue(!answer(command).isBlank(), "no answer"));
        }
        check("/cyberente has no short switches and no update", () -> {
            List<String> words = suggestions("cyberente ");
            isTrue(words.containsAll(List.of("features", "help", "restart", "version")), "only " + words);
            isTrue(!words.contains("enable") && !words.contains("update"), "still there: " + words);
        });
        check(
                "/summon and /give of Minecraft are still there",
                () -> isTrue(
                        suggestions("summon ").contains("minecraft:cow")
                                && suggestions("give @a ").contains("minecraft:diamond"),
                        "gone"));
        check(
                "friends and the blindness came from the core",
                () -> isTrue(saved(Feature.FRIENDS, true) && saved(Feature.BLINDNESS, false), config()));
        check(
                "the tab list is on in a file that does not know it",
                () -> isTrue(saved(Feature.TAB_LIST, true), config()));
        for (Feature feature : Feature.values()) {
            check("feature " + feature.id() + " is switched", () -> isSwitched(feature));
        }
        check("without teleport /tp is the command of Minecraft", this::forwardsTeleport);
        check("the bar at the top knows no time in the Nether and the End", () -> showsPlaces(services));
        new MenuChecks(this, services).run();
        new MarkChecks(this, services).run();
        new VanishBarChecks(this, services).run();
        new CommandTextChecks(this, services.getMessages()).run();
        check("the list names every feature", () -> {
            String list = answer("cyberente features");
            isTrue(list.lines().count() > Feature.values().length, list);
        });
        check("/worlds is gone", () -> isTrue(!isUsable("worlds list"), "still there"));
        check("warps are off on a server that does not know them", () -> isTrue(saved(Feature.WARPS, false), config()));
        check("/help shows our plugins, /minecraft:help is still there", this::helpsByPlugin);
        check("/gm takes a selector", () -> {
            // Nobody is online: the command gets the whole selector and says so
            String everybody = "@a[gamemode=survival, limit=2]";
            String answer = answer("gm creative " + everybody);
            isTrue(answer.contains(everybody), answer);
        });
        check("only commands that know @a suggest it", () -> {
            for (String command : List.of("player ", "heal ", "tphere ", "pay ", "coins see ")) {
                List<String> words = suggestions(command);
                isTrue(words.stream().noneMatch(word -> word.startsWith("@")), command + words);
            }
            isTrue(suggestions("tphere ").contains("all"), "no all");
            isTrue(suggestions("gm creative ").contains("@a"), "/gm lost it");
        });
        check("/spawn takes no world", this::spawnTakesNoWorld);
        check("the main spawn is in the home world and moves", () -> movesSpawn(services.getMainSpawn()));
        check("a fixed warp comes and goes and cannot be deleted", () -> fixedWarp(services.getWarps()));
        new InventoryChecks(this, services).run();
        new SilentChestChecks(this).run();
        new DeathSkullChecks(this, services).run();
        if (!DATABASE) {
            check("friends without a database", () -> FriendChecks.failsWithoutDatabase(this, services));
            return;
        }
        check("a home is saved", () -> savesHome(services));
        check("/player suggests players who are offline", () -> {
            await(services.getCore()
                    .getDatabases()
                    .getPlayerDatabase()
                    .createOrUpdate(UUID.randomUUID(), "Offline_Olga"));
            List<String> words = clientSuggestions("player off");
            isTrue(words.equals(List.of("Offline_Olga")), "" + words);
            isTrue(!clientSuggestions("tpa off").contains("Offline_Olga"), "/tpa knows only who is online");
        });
        new PresenceChecks(this, services).run();
        new VanishTimeChecks(this, services).run();
        new PlayerWindowChecks(this).run();
        new ModeChecks(this, services).run();
        new DistanceChecks(this, services).run();
        new FriendChecks(this, services).run();
        new BedrockChecks(this, services).run();
    }

    /** Off and on again through the command: at once and in the file. */
    private void isSwitched(Feature feature) throws Exception {
        List<String> commands = FEATURE_COMMANDS.getOrDefault(feature, List.of());
        boolean before = saved(feature, true);
        for (boolean on : new boolean[] {!before, before}) {
            String answer = answer("cyberente features " + (on ? "enable " : "disable ") + feature.word());
            eventually(() -> saved(feature, on), "not saved: " + answer);
            for (String command : commands) {
                isTrue(isUsable(command) == on, "/" + command + " with the feature " + (on ? "on" : "off"));
                String help = answer("help cyberente");
                boolean listed =
                        Pattern.compile("/" + command + "\\b").matcher(help).find();
                isTrue(listed == on, "/" + command + " in the help with the feature " + (on ? "on" : "off"));
            }
        }
    }

    /** Through the command, and waits until it works: on Folia that is not in the same tick. */
    void switches(CyberEnteServices services, Feature feature, boolean on) throws Exception {
        String answer = answer("cyberente features " + (on ? "enable " : "disable ") + feature.word());
        eventually(() -> services.getFeatures().isOn(feature) == on, "not switched: " + answer);
    }

    private List<String> suggestions(String line) throws Exception {
        List<String> words = onServer(
                () -> getServer().getCommandMap().tabComplete(getServer().getConsoleSender(), line));
        return words == null ? List.of() : words;
    }

    /** What a client gets, also what comes later from the database; {@link #suggestions} does not wait. No API for it. */
    @SuppressWarnings("unchecked")
    private List<String> clientSuggestions(String line) throws Exception {
        Object server = call(getServer(), "getServer");
        CommandDispatcher<Object> dispatcher =
                (CommandDispatcher<Object>) call(call(server, "getCommands"), "getDispatcher");
        Object source = call(server, "createCommandSourceStack");
        return await(onServer(() -> dispatcher.getCompletionSuggestions(dispatcher.parse(line, source))))
                .getList()
                .stream()
                .map(Suggestion::getText)
                .toList();
    }

    private static Object call(Object object, String method) throws ReflectiveOperationException {
        return object.getClass().getMethod(method).invoke(object);
    }

    private void showsPlaces(CyberEnteServices services) throws Exception {
        for (World.Environment place :
                List.of(World.Environment.NORMAL, World.Environment.NETHER, World.Environment.THE_END)) {
            World world = getServer().getWorlds().stream()
                    .filter(one -> one.getEnvironment() == place)
                    .findFirst()
                    .orElseThrow(() -> new AssertionError("no world for " + place));
            AtomicReference<String> bar = new AtomicReference<>();
            FakePlayer player = new FakePlayer(this);
            player.answer("getLocation", args -> world.getSpawnLocation());
            player.answer("hideBossBar", args -> null);
            player.answer("showBossBar", args -> {
                bar.set(FakePlayer.plain(((BossBar) args[0]).name()));
                return null;
            });
            onServer(() -> {
                services.getDayNight().addPlayer(player.player());
                return null;
            });
            eventually(() -> bar.get() != null, "no bar for " + place);
            isTrue(bar.get().contains("Uhr") == (place == World.Environment.NORMAL), place + ": " + bar);
            services.getDayNight().removePlayer(player.player());
        }
    }

    private void forwardsTeleport() throws Exception {
        String on = answer("tp Nobody 0 64 0");
        answer("cyberente features disable teleport");
        String off = answer("tp Nobody 0 64 0");
        answer("cyberente features enable teleport");
        isTrue(off.equals(answer("minecraft:tp Nobody 0 64 0")), off);
        isTrue(!on.isBlank(), "no answer");
    }

    private void helpsByPlugin() throws Exception {
        String plugins = answer("help");
        isTrue(plugins.contains("CyberEnte"), plugins);
        String commands = answer("help cyberente");
        isTrue(commands.contains("/tpa"), commands);
        isTrue(getServer().getCommandMap().getCommand("minecraft:help") != null, "/minecraft:help is gone");
    }

    private void spawnTakesNoWorld() throws Exception {
        String world = onServer(() -> getServer().getWorlds().getFirst().getName());
        // The game rejects the argument itself, with its own message to the player
        String problem = "";
        try {
            isUsable("spawn " + world);
        } catch (ExecutionException failure) {
            Throwable cause = failure;
            while (cause.getCause() != null) cause = cause.getCause();
            problem = cause.toString();
        }
        isTrue(problem.contains("Incorrect argument"), "/spawn " + world + " exists: " + problem);
        isTrue(isUsable("spawn"), "/spawn is gone");
    }

    private void movesSpawn(MainSpawn spawn) throws Exception {
        World main = onServer(() -> getServer().getWorlds().getFirst());
        World other = onServer(() -> getServer().getWorlds().getLast());
        isTrue(onServer(spawn::location).getWorld().equals(main), "not in the main world");
        spawn.homeIn(() -> Optional.of(other));
        isTrue(onServer(spawn::location).getWorld().equals(other), "not in the home world");
        spawn.homeIn(Optional::empty);
        Location place = new Location(other, 1.5, 70, 2.5, 90, 0);
        onServer(() -> {
            spawn.move(place);
            return true;
        });
        isTrue(place.equals(onServer(spawn::location)), "not moved");
        eventually(() -> places().contains(other.getName()), "not saved");
        onServer(() -> {
            spawn.move(main.getSpawnLocation());
            return true;
        });
    }

    private void fixedWarp(Warps warps) throws Exception {
        AtomicReference<Location> place = new AtomicReference<>();
        warps.add(new FixedWarp(
                "station", Component.text("Station"), Material.BEACON, () -> Optional.ofNullable(place.get())));
        isTrue(warps.find("station").isEmpty(), "there without a place");
        place.set(onServer(() -> getServer().getWorlds().getFirst().getSpawnLocation()));
        isTrue(warps.find("Station").isPresent(), "missing");
        answer("cyberente features enable warps");
        eventually(() -> isUsable("delwarp station"), "/delwarp is off");
        isTrue(!answer("delwarp station").isBlank(), "no answer");
        isTrue(warps.find("station").isPresent(), "deleted");
        answer("cyberente features disable warps");
    }

    private static String places() throws IOException {
        return Files.readString(Path.of("plugins", "CyberEnte", "places.json"));
    }

    /** Whether the switch has this value in the file. */
    private static boolean saved(Feature feature, boolean on) throws Exception {
        return FeatureKeys.read(configTree(), feature).equals(Optional.of(on));
    }

    /** The file as JSON; waits while the plugin is still writing it (a Core before 6.0.1 empties it first). */
    private static JsonObject configTree() throws Exception {
        JsonObject[] root = new JsonObject[1];
        eventually(
                () -> {
                    try {
                        JsonElement read = JsonParser.parseString(config());
                        root[0] = read.isJsonObject() ? read.getAsJsonObject() : null;
                    } catch (JsonParseException ex) {
                        root[0] = null;
                    }
                    return root[0] != null;
                },
                "config.json is not readable");
        return root[0];
    }

    private static String config() throws IOException {
        return Files.readString(Path.of("plugins", "CyberEnte", "config.json"));
    }

    private static void savesHome(CyberEnteServices services) throws Exception {
        UUID id = UUID.randomUUID();
        HomeDatabase homes = services.getCore().getDatabases().getHomeDatabase();
        await(homes.createOrUpdate(id, "test", "world", 1, 64, 1, 0, 0, 1));
        isTrue(await(homes.getHomes(id)).size() == 1, "home is missing");
    }
}
