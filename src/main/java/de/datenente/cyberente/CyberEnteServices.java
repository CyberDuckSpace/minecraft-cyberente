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
package de.datenente.cyberente;

import de.datenente.cyberente.commands.*;
import de.datenente.cyberente.commands.help.HelpPlugin;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.core.CoreConfig;
import de.datenente.cyberente.core.CoreFeature;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.deathmessages.DeathMessages;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.SwitchedRecipe;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.flags.FlagRegistry;
import de.datenente.cyberente.friends.Friends;
import de.datenente.cyberente.invsee.InvseeListener;
import de.datenente.cyberente.listeners.*;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.network.Network;
import de.datenente.cyberente.places.MainSpawn;
import de.datenente.cyberente.places.PlacesFile;
import de.datenente.cyberente.platform.AfkState;
import de.datenente.cyberente.quickmenu.QuickActionsDatapack;
import de.datenente.cyberente.quickmenu.QuickMenu;
import de.datenente.cyberente.recipes.BreadRecipe;
import de.datenente.cyberente.recipes.PotionRecipe;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.scheduler.PaperFoliaTaskScheduler;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.serverdata.DataKind;
import de.datenente.cyberente.settings.MovedTexts;
import de.datenente.cyberente.settings.PluginConfig;
import de.datenente.cyberente.sitting.StairSittingListener;
import de.datenente.cyberente.special.AFKDetector;
import de.datenente.cyberente.special.DayNight;
import de.datenente.cyberente.special.PlayTime;
import de.datenente.cyberente.special.WorldLoader;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.SilentContainers;
import de.datenente.cyberente.staff.Vanish;
import de.datenente.cyberente.staff.marks.MarkBoards;
import de.datenente.cyberente.staff.marks.MarkLines;
import de.datenente.cyberente.staff.marks.MarkView;
import de.datenente.cyberente.staff.marks.StaffMarks;
import de.datenente.cyberente.tablist.TabList;
import de.datenente.cyberente.travel.TravelBlindness;
import de.datenente.cyberente.travel.TravelFade;
import de.datenente.cyberente.updater.JavaUpdateHttp;
import de.datenente.cyberente.warps.Warps;
import de.datenente.cyberente.welcome.NewestMod;
import de.datenente.cyberente.welcome.WelcomeListener;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Composition root: creates all services in {@link #start()} and hands them to listeners, commands and features via
 * their constructors. What the plugins share comes from {@link CyberEnteCore}. Apart from {@link CyberEnte}, which also
 * runs without the core.
 */
@Getter
public final class CyberEnteServices {

    /** Own worlds are loaded shortly after startup, once the default worlds are ready. */
    static final long WORLD_LOAD_DELAY_TICKS = 2L;

    @Getter(AccessLevel.NONE)
    private final CyberEnte plugin;

    private final CyberEnteCore core;

    Instant startTime;

    TaskScheduler taskScheduler;

    PluginConfig pluginConfig;

    /** What is switched on, see {@code /cyberente features}. */
    private Switches<Feature> features;

    AFKDetector afkDetector;
    DayNight dayNight;
    PlayTime playTime;
    WorldLoader worldLoader;
    private TabList tabList;

    /** Where {@code /spawn} leads; other plugins can name the home world. */
    private MainSpawn mainSpawn;

    /** Other plugins can add fixed ones. */
    private Warps warps;

    /** For Space up to 0.2.10 only. */
    private final FlagRegistry flagRegistry = new FlagRegistry();

    DeathMessages deathMessages;
    Messages messages;
    QuickMenu quickMenu;
    HelpTopics helpTopics;
    HelpSubcommand help;

    /** {@code /cyberente}. */
    private RootCommand rootCommand;

    @Getter(AccessLevel.NONE)
    private @Nullable Friends friends;

    /** For everything that takes a player far away, also of other plugins. */
    private TravelFade travelFade;

    @Getter(AccessLevel.NONE)
    private final InvseeListener invseeListener = new InvseeListener();

    StairSittingListener stairSittingListener;
    DeathSkullListener deathSkullListener;
    SignColorListener signColorListener;
    GodMode godMode;
    SilentContainers silentContainers;
    Vanish vanish;

    CyberEnteServices(CyberEnte plugin, CyberEnteCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    // region Lifecycle
    void start() {
        this.startTime = Instant.now();
        Logger logger = this.plugin.getLogger();
        Path dataDirectory = this.plugin.getDataFolder().toPath();
        // Own scheduler, so the tasks of this plugin stop with it
        this.taskScheduler = new PaperFoliaTaskScheduler(this.plugin);

        // Order matters: config.json takes the settings of storage.json (up to 3.7.0) before the core renames that file
        this.pluginConfig = new PluginConfig(logger, dataDirectory);
        this.core.startInventories();
        takeSwitchesOfCore();
        this.features = new Switches<>(Feature.class, this.pluginConfig);
        MovedTexts.toSpace(dataDirectory, logger);
        this.messages = new Messages(CyberEnte.class, logger, dataDirectory, core.getMessages());
        this.messages.load();

        // Features
        this.afkDetector = new AFKDetector(
                this.taskScheduler,
                this.core.getPlatform(),
                this.messages,
                this.pluginConfig.getAfkTimeoutSeconds(),
                this.features.when(Feature.AFK));
        this.dayNight = new DayNight(this.taskScheduler, this.messages);
        this.playTime = new PlayTime(logger, this.taskScheduler, this.core.getDatabases());
        this.worldLoader = new WorldLoader(
                logger, this.core.getPlatform(), this.core.getWorldsConfig(), this.core.getWorldTypes());

        this.tabList = new TabList(
                this.taskScheduler,
                this.core.getBedrockPlayers(),
                this.core.getNetwork(),
                this.core.getCoreConfig().getServerName(),
                this.messages);

        PlacesFile places = new PlacesFile(logger, dataDirectory, this.taskScheduler::runAsync);
        this.mainSpawn = new MainSpawn(places);
        this.warps = new Warps(places);

        this.deathMessages = new DeathMessages(logger, dataDirectory);
        this.deathMessages.load();

        registerListeners();
        if (this.features.isOn(Feature.FRIENDS)) startFriends();
        CommandSetup.Result commands = new CommandSetup(this.plugin, this).register();
        this.rootCommand = commands.root();
        this.quickMenu = commands.quickMenu();
        this.helpTopics = commands.helpTopics();
        this.help = commands.help();

        connectCore(commands);

        // Special Features
        BiConsumer<String, ItemStack> items =
                (id, item) -> this.core.getExtraItems().addPlain(id, this.features.when(Feature.RECIPES), () -> item);
        BreadRecipe.register(this.plugin, this.messages, items);
        PotionRecipe.register(this.plugin, this.messages, items);
        this.playTime.startPlayTimeTask();
        runWhile(Feature.AFK, this.afkDetector::startAFKCheckTask, this.afkDetector::removeAll);
        runWhile(Feature.DAY_NIGHT, this.dayNight::startDayNightCycleTask, this.dayNight::removeAll);
        runWhile(Feature.TAB_LIST, this.tabList::start, this.tabList::stop);

        this.taskScheduler.runGlobalLater(this.worldLoader::load, WORLD_LOAD_DELAY_TICKS);
        this.taskScheduler.runGlobalLater(this::installQuickActions, WORLD_LOAD_DELAY_TICKS);
    }

    /** Friends and the blindness were in the core before. What is on stays on, what is off stays off. */
    private void takeSwitchesOfCore() {
        CoreConfig config = this.core.getCoreConfig();
        if (config.movedSwitches().isEmpty()) return;
        if (this.pluginConfig.takeSwitches(config.movedSwitches())) config.forgetMovedSwitches();
    }

    private void startFriends() {
        this.friends = new Friends(
                this.plugin,
                this.core.getDatabases(),
                this.core.getCoreConfig().getSharedDatabase(),
                this.core.getNetwork(),
                this.taskScheduler,
                this.messages,
                this.core.getPeopleMenus(),
                this.core.getPlayerSettings(),
                this.core.getBedrockPlayers(),
                this.core.getPlayerNames(),
                this.core.getCoreConfig().getDataScopes().key(DataKind.FRIENDS));
        this.friends.start();
    }

    /** Friends of players on all servers; empty if they are switched off. */
    public Optional<Friends> getFriends() {
        return Optional.ofNullable(this.friends);
    }

    /** Which server of the network this is, for the greeting. */
    private Optional<String> serverPlace() {
        Network network = this.core.getNetwork();
        if (!network.isEnabled()) return Optional.empty();
        String name = network.shownName();
        return Optional.of(name.equals(this.plugin.getName()) ? this.messages.raw("welcome.main-server") : name);
    }

    /** What the core shows and asks: its commands and topics in the help, the servers in the menu, AFK and vanish. */
    private void connectCore(CommandSetup.Result commands) {
        commands.help().addCommands(HelpPlugin.CORE, this.core.getCommands());
        commands.help().addRoot(HelpPlugin.CORE, this.core.getRootCommand());
        HelpTopics topics = commands.helpTopics();
        topics.add(CyberEnteCore.class, this.plugin.getLogger());
        topics.showWhile("money", () -> this.core.getMoney().isPresent());
        topics.feature(
                "bank",
                () -> this.core
                        .getMoney()
                        .filter(money -> money.getSettings().bank())
                        .isPresent());
        topics.showWhile("server", this.core.getNetwork()::isEnabled);
        topics.showWhile("party", () -> this.core.getParties().isPresent());
        // These need a restart, so what counts is how the core has started
        CoreConfig coreConfig = this.core.getCoreConfig();
        boolean names = coreConfig.isEnabled(CoreFeature.NAMES);
        boolean coins = coreConfig.isEnabled(CoreFeature.COINS);
        boolean npc = coreConfig.isEnabled(CoreFeature.NPC);
        topics.feature("names", () -> names);
        topics.feature("coins", () -> coins);
        topics.showWhile("npc", () -> npc);
        boolean whitelist = coreConfig.isEnabled(CoreFeature.WHITELIST);
        topics.showWhile("whitelist", () -> whitelist);
        BooleanSupplier warps = this.features.when(Feature.WARPS);
        topics.feature("warpNpc", () -> npc && warps.getAsBoolean());
        commands.quickMenu().addButton(this.core.getNetwork().menuButton());
        BooleanSupplier afk = this.features.when(Feature.AFK);
        this.core
                .getAfkState()
                .use(player ->
                        afk.getAsBoolean() ? this.afkDetector.status(player.getUniqueId()) : AfkState.isIdle(player));
        this.core.getNetwork().hidePlayers(this.vanish::isVanished);
        connectMarks();
    }

    /** Marks of {@code /god} and {@code /vanish} at the names, and what the other servers see of a vanished player. */
    private void connectMarks() {
        StaffMarks marks = new StaffMarks(this.vanish, this.messages);
        MarkView view;
        if (this.core.getPlatform().supportsScoreboards()) {
            MarkBoards boards = new MarkBoards(
                    this.taskScheduler, this.core.getBedrockPlayers(), this.godMode, marks, Bukkit::getOnlinePlayers);
            listen(boards);
            view = boards;
        } else {
            view = new MarkLines(
                    this.taskScheduler, this.godMode, marks, this.tabList, this.messages, Bukkit::getOnlinePlayers);
        }
        runWhile(Feature.STAFF_MARKS, view::start, view::stop);
        this.godMode.onChange(view::refresh);
        this.vanish.onChange(() -> {
            this.core.getNetwork().refreshPlayers();
            view.refresh();
        });
    }

    /** Starts something now if the feature is on, and starts or stops it with the switch. */
    private void runWhile(Feature feature, Runnable start, Runnable stop) {
        if (this.features.isOn(feature)) start.run();
        this.features.onChange(feature, on -> (on ? start : stop).run());
    }

    void stop() {
        // 1. Stop all tasks first, so nothing touches state that is torn down below
        //    (includes the AFK check and the DayNight cycle)
        if (this.taskScheduler != null) safely("scheduler shutdown", this.taskScheduler::shutdown);

        // 2. Entity / player state cleanup
        if (this.travelFade != null) safely("departures", this.travelFade::stop);
        if (this.friends != null) safely("friends", this.friends::stop);
        if (this.core.getPlatform().supportsWorldEntityIteration()) {
            safely("invsee", this.invseeListener::stop);
        }
        if (this.deathSkullListener != null) {
            safely("death inventory save", this.deathSkullListener::saveOpenInventories);
        }
        if (this.stairSittingListener != null) safely("seat cleanup", this.stairSittingListener::clean);
        if (this.silentContainers != null && this.core.getPlatform().supportsWorldEntityIteration()) {
            // Paper: close the silent container copies after a last sync (Folia: players are on other threads)
            safely("silent container close", this.silentContainers::closeAll);
        }
        if (this.afkDetector != null) safely("AFK cleanup", this.afkDetector::removeAll);
        if (this.dayNight != null) safely("DayNight cleanup", this.dayNight::removeAll);

        // 3. Recipes
        safely("recipe reset", this.plugin.getServer()::resetRecipes);
    }

    /**
     * Writes the quick actions datapack into the main world or removes it, as the menu is on or off (async; active after the
     * next restart).
     */
    void installQuickActions() {
        Path datapacks = this.plugin.getServer().getLevelDirectory().resolve("datapacks");
        this.taskScheduler.runAsync(() -> {
            if (this.features.isOn(Feature.MENU)) {
                QuickActionsDatapack.install(datapacks, this.messages, this.plugin.getLogger());
            } else {
                QuickActionsDatapack.remove(datapacks, this.plugin.getLogger());
            }
        });
    }

    void safely(String step, Runnable runnable) {
        try {
            runnable.run();
        } catch (RuntimeException ex) {
            this.plugin.getLogger().log(Level.WARNING, "Error during " + step + " on disable", ex);
        }
    }

    // endregion

    // region Registration
    void listen(Listener listener) {
        this.plugin.getServer().getPluginManager().registerEvents(listener, this.plugin);
    }

    /** For listeners without state: registered only while the feature is on. */
    private void listenWhile(Feature feature, Listener listener) {
        if (this.features.isOn(feature)) listen(listener);
        this.features.onChange(feature, on -> {
            if (on) listen(listener);
            else HandlerList.unregisterAll(listener);
        });
    }

    void registerListeners() {
        // Base: player data, updater
        listen(new PlayerSessionListener(this.core.getDatabases(), this.afkDetector, this.dayNight));

        listenWhile(Feature.CHAT, new ChatListener(this.taskScheduler, this.messages));
        listenWhile(
                Feature.JOIN_LEAVE,
                new JoinLeaveListener(this.plugin.getLogger(), this.core.getBedrockPlayers(), this.messages));
        listenWhile(
                Feature.WELCOME,
                new WelcomeListener(
                        this.taskScheduler,
                        this.core.getBedrockPlayers(),
                        this.messages,
                        newest("minecraft-cyberente-java-addon"),
                        newest("minecraft-cyberente-bedrock-addon"),
                        this::serverPlace));
        listenWhile(Feature.TAB_LIST, this.tabList);
        listenWhile(
                Feature.DEATH_MESSAGES,
                new DeathMessageListener(this.plugin, this.deathMessages, this.core.getWorldsConfig()));
        listenWhile(Feature.DROP_CHEST, new DropChestListener(this.pluginConfig.getDropChestRange()));
        listenWhile(Feature.REPLANT, new ReplantListener());
        listenWhile(Feature.AFK, new MoveListener(this.afkDetector));
        // It cancels every change to another game mode than survival and all game rules
        listenWhile(Feature.CHEAT_BLOCK, new CheatBlockListener(this.messages));

        // Counts the deaths in any case
        listen(new DeathListener(this.core.getDatabases(), this.messages, this.features.when(Feature.DEATH_LOCATION)));
        this.deathSkullListener =
                new DeathSkullListener(this.plugin, this.messages, this.features.when(Feature.DEATH_SKULL));
        listen(this.deathSkullListener);
        this.stairSittingListener = new StairSittingListener(
                this.plugin, this.core.getPlatform(), this.taskScheduler, this.features.when(Feature.SIT));
        listen(this.stairSittingListener);
        this.features.onChange(Feature.SIT, on -> {
            if (!on) this.stairSittingListener.standAllUp();
        });
        this.signColorListener =
                new SignColorListener(this.plugin, this.taskScheduler, this.features.when(Feature.SIGNS));
        listen(this.signColorListener);
        String recipes = new NamespacedKey(this.plugin, "recipes").getNamespace();
        listen(new SwitchedRecipe(
                recipe -> recipe instanceof Keyed keyed
                        && keyed.getKey().getNamespace().equals(recipes),
                this.features.when(Feature.RECIPES)));
        TravelBlindness blindness = new TravelBlindness(this.features.when(Feature.BLINDNESS));
        blindness.addTo(this.core.getSettingStore(), this.core.getPlayerSettings(), this.messages);
        listen(blindness);
        this.travelFade = new TravelFade(this.taskScheduler, blindness);
        listen(this.travelFade);
        registerStaffListeners();
    }

    private NewestMod newest(String repository) {
        return new NewestMod(repository, this.plugin.getLogger(), this.taskScheduler, new JavaUpdateHttp());
    }

    /** {@code /player}, {@code /god} and {@code /vanish}. */
    private void registerStaffListeners() {
        listen(this.invseeListener);
        this.godMode = new GodMode(this.plugin, this.features.when(Feature.GOD));
        listen(this.godMode);
        this.silentContainers = new SilentContainers(this.taskScheduler, this.plugin.getLogger());
        listen(this.silentContainers);
        this.vanish = new Vanish(
                this.plugin,
                this.taskScheduler,
                new Vanish.Settings(
                        this.pluginConfig.isVanishItemPickup(),
                        this.pluginConfig.isVanishSilentContainers(),
                        this.pluginConfig.isVanishGlow()),
                this.silentContainers,
                this.messages,
                this.features.when(Feature.VANISH));
        listen(this.vanish);
        this.features.onChange(Feature.VANISH, this.vanish::switched);
    }
    // endregion
}
