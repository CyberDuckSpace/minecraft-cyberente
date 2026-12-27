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
import de.datenente.cyberente.commands.brigadier.BrigadierCommands;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.commands.staff.FeedCommand;
import de.datenente.cyberente.commands.staff.GodCommand;
import de.datenente.cyberente.commands.staff.HealCommand;
import de.datenente.cyberente.commands.staff.VanishCommand;
import de.datenente.cyberente.commands.stats.DeathCommand;
import de.datenente.cyberente.commands.stats.InfoCommand;
import de.datenente.cyberente.commands.stats.PlaytimeCommand;
import de.datenente.cyberente.commands.stats.SeenCommand;
import de.datenente.cyberente.commands.teleport.SetSpawnCommand;
import de.datenente.cyberente.commands.teleport.SpawnCommand;
import de.datenente.cyberente.commands.teleport.TeleportCommand;
import de.datenente.cyberente.commands.teleport.TeleportWarmup;
import de.datenente.cyberente.commands.teleport.TpaAnswerCommand;
import de.datenente.cyberente.commands.teleport.TpaCommand;
import de.datenente.cyberente.commands.teleport.TpaService;
import de.datenente.cyberente.commands.worlds.WorldsCommand;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.deathmessages.DeathMessages;
import de.datenente.cyberente.flags.BedrockFlagModel;
import de.datenente.cyberente.flags.FlagDatabase;
import de.datenente.cyberente.flags.FlagDesigns;
import de.datenente.cyberente.flags.FlagItem;
import de.datenente.cyberente.flags.FlagRegistry;
import de.datenente.cyberente.flags.SQLFlag;
import de.datenente.cyberente.hibernate.PluginDatabase;
import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.listeners.*;
import de.datenente.cyberente.menu.MenuDialogs;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.quickmenu.MenuItem;
import de.datenente.cyberente.quickmenu.QuickActionsDatapack;
import de.datenente.cyberente.quickmenu.QuickMenu;
import de.datenente.cyberente.recipes.BreadRecipe;
import de.datenente.cyberente.recipes.PotionRecipe;
import de.datenente.cyberente.scheduler.PaperFoliaTaskScheduler;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.settings.PluginConfig;
import de.datenente.cyberente.sitting.StairSittingListener;
import de.datenente.cyberente.special.AFKDetector;
import de.datenente.cyberente.special.DayNight;
import de.datenente.cyberente.special.PlayTime;
import de.datenente.cyberente.special.WorldLoader;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.SilentContainers;
import de.datenente.cyberente.staff.Vanish;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import lombok.AccessLevel;
import lombok.Getter;
import org.bukkit.command.Command;
import org.bukkit.plugin.PluginManager;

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
    private PluginDatabase flagConnection;

    PluginConfig pluginConfig;

    AFKDetector afkDetector;
    DayNight dayNight;
    PlayTime playTime;
    WorldLoader worldLoader;

    FlagDesigns flagDesigns;
    FlagItem flagItem;
    FlagRegistry flagRegistry;
    DeathMessages deathMessages;
    Messages messages;
    QuickMenu quickMenu;
    HelpTopics helpTopics;
    CyberEnteCommand cyberEnteCommand;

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
        this.messages = new Messages(CyberEnte.class, logger, dataDirectory);
        this.messages.load();

        // Features
        this.afkDetector = new AFKDetector(
                this.taskScheduler, this.core.getPlatform(), this.messages, this.pluginConfig.getAfkTimeoutSeconds());
        this.dayNight = new DayNight(this.taskScheduler, this.messages);
        this.playTime = new PlayTime(logger, this.taskScheduler, this.core.getDatabases());
        this.worldLoader = new WorldLoader(
                logger, this.core.getPlatform(), this.core.getWorldsConfig(), this.core.getWorldTypes());

        // Flags
        this.flagDesigns = new FlagDesigns(
                logger,
                dataDirectory,
                this.pluginConfig.getFlagMaxDisplays(),
                this.pluginConfig.getFlagMaxDesignSize());
        this.flagDesigns.load();
        this.flagConnection = this.core.getDatabases().openFor(this.plugin, SQLFlag.class);
        this.flagItem = new FlagItem(this.plugin, this.messages);
        this.flagRegistry = new FlagRegistry(
                logger,
                this.taskScheduler,
                new FlagDatabase(this.flagConnection.getHibernateConnection(), this.flagConnection.getExecutor()),
                this.flagDesigns,
                this.flagItem,
                new BedrockFlagModel(this.plugin, this.core.getBedrockPlayers()),
                this.pluginConfig.getFlagMaxPerChunk(),
                this.pluginConfig.getFlagUpdatePeriod(),
                this.messages);

        this.deathMessages = new DeathMessages(logger, dataDirectory);
        this.deathMessages.load();

        registerListeners();
        registerCommands();

        // Special Features
        BreadRecipe.register(this.plugin, this.messages);
        PotionRecipe.register(this.plugin, this.messages);
        this.playTime.startPlayTimeTask();
        this.afkDetector.startAFKCheckTask();
        this.dayNight.startDayNightCycleTask();

        this.taskScheduler.runGlobalLater(this.worldLoader::load, WORLD_LOAD_DELAY_TICKS);
        this.taskScheduler.runGlobalLater(this::installQuickActions, WORLD_LOAD_DELAY_TICKS);
        this.flagRegistry.load();
    }

    void stop() {
        // 1. Stop all tasks first, so nothing touches state that is torn down below
        //    (includes the AFK check and the DayNight cycle)
        if (this.taskScheduler != null) safely("scheduler shutdown", this.taskScheduler::shutdown);

        // 2. Entity / player state cleanup
        if (this.deathSkullListener != null) {
            safely("death inventory save", this.deathSkullListener::saveOpenInventories);
        }
        if (this.stairSittingListener != null) safely("seat cleanup", this.stairSittingListener::clean);
        if (this.flagRegistry != null && this.core.getPlatform().supportsWorldEntityIteration()) {
            // Folia: flags belong to different regions; they are not persistent and vanish with their chunks
            safely("flag cleanup", this.flagRegistry::despawnAll);
        }
        if (this.silentContainers != null && this.core.getPlatform().supportsWorldEntityIteration()) {
            // Paper: close the silent container copies after a last sync (Folia: players are on other threads)
            safely("silent container close", this.silentContainers::closeAll);
        }
        if (this.afkDetector != null) safely("AFK cleanup", this.afkDetector::removeAll);
        if (this.dayNight != null) safely("DayNight cleanup", this.dayNight::removeAll);

        // 3. Database
        if (this.flagConnection != null) safely("database close", this.flagConnection::close);

        // 4. Recipes
        safely("recipe reset", this.plugin.getServer()::resetRecipes);
    }

    /** Writes the quick actions datapack into the main world (async; active after the next restart). */
    void installQuickActions() {
        Path datapacks = this.plugin.getServer().getLevelDirectory().resolve("datapacks");
        this.taskScheduler.runAsync(
                () -> QuickActionsDatapack.install(datapacks, this.messages, this.plugin.getLogger()));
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
    void registerListeners() {
        PluginManager pluginManager = this.plugin.getServer().getPluginManager();

        this.stairSittingListener = new StairSittingListener(this.plugin, this.core.getPlatform(), this.taskScheduler);
        this.deathSkullListener = new DeathSkullListener(this.plugin, this.messages);

        pluginManager.registerEvents(new ChatListener(this.taskScheduler, this.messages), this.plugin);
        pluginManager.registerEvents(new DeathListener(this.core.getDatabases(), this.messages), this.plugin);
        pluginManager.registerEvents(this.deathSkullListener, this.plugin);
        pluginManager.registerEvents(
                new DeathMessageListener(
                        this.plugin,
                        this.deathMessages,
                        this.core.getWorldsConfig(),
                        this.pluginConfig.isDeathMessagesEnabled()),
                this.plugin);
        pluginManager.registerEvents(new DropChestListener(this.pluginConfig.getDropChestRange()), this.plugin);
        // Off by default (config.json features.cheatBlock): it cancels every non-survival game mode
        // change, which breaks creative worlds and /gm, and blocks all game rules.
        if (this.pluginConfig.isCheatBlockEnabled()) {
            pluginManager.registerEvents(new CheatBlockListener(this.messages), this.plugin);
        }
        pluginManager.registerEvents(
                new JoinLeaveListener(this.plugin.getLogger(), this.core.getBedrockPlayers(), this.messages),
                this.plugin);
        pluginManager.registerEvents(new UpdateNotifyListener(this.core.getUpdaterModule()), this.plugin);
        pluginManager.registerEvents(new ResourcePackListener(this.core.getUpdaterModule()), this.plugin);
        pluginManager.registerEvents(
                new PlayerSessionListener(this.core.getDatabases(), this.afkDetector, this.dayNight), this.plugin);
        pluginManager.registerEvents(new MoveListener(this.afkDetector), this.plugin);
        pluginManager.registerEvents(new ReplantListener(), this.plugin);
        pluginManager.registerEvents(this.stairSittingListener, this.plugin);
        this.signColorListener = new SignColorListener(this.plugin, this.taskScheduler);
        pluginManager.registerEvents(this.signColorListener, this.plugin);
        pluginManager.registerEvents(
                new FlagListener(this.flagRegistry, this.flagDesigns, this.flagItem, this.messages), this.plugin);

        // Staff tools (/god, /vanish)
        this.godMode = new GodMode(this.plugin);
        pluginManager.registerEvents(this.godMode, this.plugin);
        this.silentContainers = new SilentContainers(this.taskScheduler, this.plugin.getLogger());
        pluginManager.registerEvents(this.silentContainers, this.plugin);
        this.vanish = new Vanish(
                this.plugin,
                this.taskScheduler,
                new Vanish.Settings(
                        this.pluginConfig.isVanishItemPickup(),
                        this.pluginConfig.isVanishSilentContainers(),
                        this.pluginConfig.isVanishGlow()),
                this.silentContainers,
                this.messages);
        pluginManager.registerEvents(this.vanish, this.plugin);
    }

    void registerCommands() {
        List<Command> commands = new ArrayList<>();

        commands.add(new PingCommand(this.core.getBedrockPlayers(), this.messages));
        commands.add(new ClearChatCommand(this.messages));
        commands.add(new ChatImageCommand(
                this.plugin.getLogger(),
                this.taskScheduler,
                this.messages,
                this.pluginConfig.getChatImageCooldownSeconds(),
                this.pluginConfig.getChatImageMaxWidth(),
                this.pluginConfig.getChatImageMaxHeight()));
        commands.add(new WorldsCommand(
                this.plugin.getLogger(),
                this.core.getWorldsConfig(),
                this.core.getWorldTypes(),
                this.core.getPlatform(),
                this.taskScheduler,
                this.flagRegistry,
                this.core.getCriticalWork(),
                this.messages));
        commands.add(new TrashCommand(this.messages));
        commands.add(new GameModeCommand(this.taskScheduler, this.messages));
        commands.add(new AFKCommand(this.afkDetector, this.messages));
        commands.add(new HomeCommand(
                this.core.getDatabases(), this.taskScheduler, this.messages, this.pluginConfig.getMaxHomes()));
        PlayerDatabase playerDatabase = this.core.getDatabases().getPlayerDatabase();
        commands.add(new SeenCommand(playerDatabase, this.taskScheduler, this.afkDetector, this.messages));
        commands.add(new PlaytimeCommand(
                playerDatabase, this.taskScheduler, this.messages, this.pluginConfig.getStatsTopLimit()));
        commands.add(new DeathCommand(
                playerDatabase, this.taskScheduler, this.messages, this.pluginConfig.getStatsTopLimit()));
        commands.add(new InfoCommand(
                this.plugin,
                this.core.getDatabases(),
                this.taskScheduler,
                this.core.getPlatform(),
                this.afkDetector,
                this.core.getBedrockPlayers(),
                this.messages));
        commands.add(new DeathMessagesCommand(this.plugin, this.messages));
        // Registered here: the core creates it too late for its own registration
        commands.add(this.core.getInvseeCommand());

        SignCommand signCommand =
                new SignCommand(this.signColorListener, this.messages, this.pluginConfig.getSignRange());
        commands.add(signCommand);
        this.plugin.getServer().getPluginManager().registerEvents(signCommand, this.plugin);
        commands.add(new FlagCommand(
                this.flagRegistry,
                this.flagDesigns,
                this.flagItem,
                this.taskScheduler,
                this.messages,
                new FlagItem.Limits(this.pluginConfig.getFlagMaxLength(), this.pluginConfig.getFlagMaxHeight())));

        MenuDialogs dialogs = new MenuDialogs(this.taskScheduler, this.messages);
        this.quickMenu = new QuickMenu(
                dialogs, this.messages, this.core.getDatabases().getHomeDatabase(), this.flagDesigns, signCommand);
        MenuItem menuItem = new MenuItem(this.plugin, this.messages);
        commands.add(new MenuCommand(this.quickMenu, menuItem, this.messages));
        this.plugin
                .getServer()
                .getPluginManager()
                .registerEvents(new QuickMenuListener(this.taskScheduler, this.quickMenu, menuItem), this.plugin);

        // Teleports and staff tools
        TeleportWarmup teleportWarmup = new TeleportWarmup(this.taskScheduler, this.messages);
        this.plugin.getServer().getPluginManager().registerEvents(teleportWarmup, this.plugin);
        commands.add(new SpawnCommand(
                this.taskScheduler, this.messages, teleportWarmup, this.pluginConfig.getSpawnWarmupSeconds()));
        commands.add(new SetSpawnCommand(this.taskScheduler, this.messages));
        commands.add(new TeleportCommand(this.taskScheduler, this.messages));
        TpaService tpaService = new TpaService(
                this.taskScheduler,
                this.messages,
                this.core.getBedrockPlayers(),
                dialogs,
                teleportWarmup,
                new TpaService.Settings(
                        this.pluginConfig.getTpaTimeoutSeconds(),
                        this.pluginConfig.getTpaCooldownSeconds(),
                        this.pluginConfig.getTpaWarmupSeconds()));
        this.plugin.getServer().getPluginManager().registerEvents(tpaService, this.plugin);
        commands.add(TpaCommand.tpa(tpaService, this.messages));
        commands.add(TpaCommand.tpaHere(tpaService, this.messages));
        commands.add(TpaAnswerCommand.accept(tpaService, this.messages));
        commands.add(TpaAnswerCommand.deny(tpaService, this.messages));
        commands.add(new HealCommand(this.taskScheduler, this.messages));
        commands.add(new FeedCommand(this.taskScheduler, this.messages));
        commands.add(new GodCommand(this.godMode, this.taskScheduler, this.messages));
        commands.add(new VanishCommand(this.vanish, this.taskScheduler, this.messages));

        // The help lists all commands above, so it is created last
        this.helpTopics = HelpTopics.bundled(this.plugin.getLogger());
        HelpMenu helpMenu = new HelpMenu(dialogs, this.messages, this.helpTopics);
        this.cyberEnteCommand = new CyberEnteCommand(
                commands,
                this.helpTopics,
                helpMenu,
                this.core.getBedrockPlayers(),
                this.core.getUpdaterModule(),
                this.core.getServerRestart(),
                this.messages);
        commands.add(this.cyberEnteCommand);
        // Brigadier: the client gets the whole command tree (Bedrock via Geyser as choice lists)
        this.plugin
                .getLifecycleManager()
                .registerEventHandler(
                        LifecycleEvents.COMMANDS, event -> BrigadierCommands.register(event.registrar(), commands));
    }
    // endregion
}
