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

import de.datenente.cyberente.commands.HelpSubcommand;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.core.CoreConfig;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.deathmessages.DeathMessages;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.flags.FlagRegistry;
import de.datenente.cyberente.friends.Friends;
import de.datenente.cyberente.invsee.InvseeListener;
import de.datenente.cyberente.listeners.DeathSkullListener;
import de.datenente.cyberente.listeners.SignColorListener;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.MainSpawn;
import de.datenente.cyberente.places.PlacesFile;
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
import de.datenente.cyberente.stats.VanishLog;
import de.datenente.cyberente.stats.VanishTables;
import de.datenente.cyberente.tablist.TabList;
import de.datenente.cyberente.travel.TravelFade;
import de.datenente.cyberente.warps.Warps;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.AccessLevel;
import lombok.Getter;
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
    private @Nullable InvseeListener invseeListener;

    StairSittingListener stairSittingListener;
    DeathSkullListener deathSkullListener;
    SignColorListener signColorListener;
    GodMode godMode;
    SilentContainers silentContainers;
    Vanish vanish;
    private VanishTables vanishTables;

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

        startListeners();
        startStats(logger);
        if (this.features.isOn(Feature.FRIENDS)) startFriends();
        CommandSetup.Result commands = new CommandSetup(this.plugin, this).register();
        this.rootCommand = commands.root();
        this.quickMenu = commands.quickMenu();
        this.helpTopics = commands.helpTopics();
        this.help = commands.help();

        new CoreConnection(this, this.plugin.getLogger()).connect(commands);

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

    private void startListeners() {
        ListenerSetup.Result listeners = new ListenerSetup(this.plugin, this).register();
        this.deathSkullListener = listeners.deathSkulls();
        this.stairSittingListener = listeners.stairSitting();
        this.signColorListener = listeners.signColors();
        this.travelFade = listeners.travelFade();
        ListenerSetup.Staff staff = listeners.staff();
        this.invseeListener = staff.invsee();
        this.godMode = staff.godMode();
        this.silentContainers = staff.silentContainers();
        this.vanish = staff.vanish();
    }

    /** What a player did while vanished is kept apart, and only shown to those who see him. */
    private void startStats(Logger logger) {
        this.vanishTables = new VanishTables(
                this.core.getDatabases().openFor(this.plugin, VanishTables.ENTITIES),
                this.core.getCoreConfig().getDataScopes().key(DataKind.STATS));
        listen(new VanishLog(this.vanish, this.vanishTables));
        this.playTime =
                new PlayTime(logger, this.taskScheduler, this.core.getDatabases(), this.vanish, this.vanishTables);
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

    /** Starts something now if the feature is on, and starts or stops it with the switch. */
    void runWhile(Feature feature, Runnable start, Runnable stop) {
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
        if (this.vanishTables != null) safely("vanish times", this.vanishTables::close);
        if (this.invseeListener != null && this.core.getPlatform().supportsWorldEntityIteration()) {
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

        // 3. Recipes, for a reload of the plugin; Folia can neither do that nor reload its data
        if (!this.core.getPlatform().isFolia()) {
            safely("recipe reset", this.plugin.getServer()::resetRecipes);
        }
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
    // endregion
}
