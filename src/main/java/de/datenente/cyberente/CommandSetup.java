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

import de.datenente.cyberente.back.BackCommand;
import de.datenente.cyberente.back.Teleports;
import de.datenente.cyberente.commands.*;
import de.datenente.cyberente.commands.brigadier.BrigadierCommands;
import de.datenente.cyberente.commands.help.HelpIndex;
import de.datenente.cyberente.commands.help.HelpPlugin;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.commands.help.PluginHelpCommand;
import de.datenente.cyberente.commands.staff.FeedCommand;
import de.datenente.cyberente.commands.staff.GodCommand;
import de.datenente.cyberente.commands.staff.HealCommand;
import de.datenente.cyberente.commands.staff.VanishCommand;
import de.datenente.cyberente.commands.stats.DeathCommand;
import de.datenente.cyberente.commands.stats.InfoCommand;
import de.datenente.cyberente.commands.stats.PlaytimeCommand;
import de.datenente.cyberente.commands.stats.SeenCommand;
import de.datenente.cyberente.commands.teleport.DirectTeleportCommand;
import de.datenente.cyberente.commands.teleport.SetSpawnCommand;
import de.datenente.cyberente.commands.teleport.SpawnCommand;
import de.datenente.cyberente.commands.teleport.TeleportCommand;
import de.datenente.cyberente.commands.teleport.TeleportWarmup;
import de.datenente.cyberente.commands.teleport.TpaAnswerCommand;
import de.datenente.cyberente.commands.teleport.TpaCommand;
import de.datenente.cyberente.commands.teleport.TpaService;
import de.datenente.cyberente.core.CoreConfig;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.SwitchedCommand;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.invsee.InventoryServers;
import de.datenente.cyberente.invsee.PlayerCommand;
import de.datenente.cyberente.listeners.*;
import de.datenente.cyberente.menu.MenuArea;
import de.datenente.cyberente.menu.MenuButton;
import de.datenente.cyberente.menu.MenuIcon;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.menu.PluginTab;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.Arrival;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.quickmenu.HomesMenu;
import de.datenente.cyberente.quickmenu.MenuItem;
import de.datenente.cyberente.quickmenu.QuickMenu;
import de.datenente.cyberente.restart.RestartSubcommand;
import de.datenente.cyberente.root.FeaturesSubcommand;
import de.datenente.cyberente.root.RootCommand;
import de.datenente.cyberente.root.VersionSubcommand;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.serverdata.DataKind;
import de.datenente.cyberente.settings.PlayerSettings;
import de.datenente.cyberente.settings.PluginConfig;
import de.datenente.cyberente.stats.Presence;
import de.datenente.cyberente.stats.VanishTables;
import de.datenente.cyberente.summon.SummonCommand;
import de.datenente.cyberente.warps.WarpCommand;
import de.datenente.cyberente.warps.WarpCommands;
import de.datenente.cyberente.warps.WarpMenu;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

/** Creates all commands with what belongs to them (menu, help) and registers them; part of {@link CyberEnteServices}. */
final class CommandSetup {

    private static final String ROOT_NAME = "cyberente";
    private static final String ROOT_PERMISSION = HelpSubcommand.PERMISSION;

    /** What other plugins add to. */
    record Result(RootCommand root, QuickMenu quickMenu, HelpTopics helpTopics, HelpSubcommand help) {}

    private final CyberEnte plugin;
    private final CyberEnteServices services;
    private final CyberEnteCore core;
    private final TaskScheduler taskScheduler;
    private final Messages messages;
    private final PluginConfig config;
    private final Switches<Feature> features;

    /** @param services with everything but the commands */
    CommandSetup(CyberEnte plugin, CyberEnteServices services) {
        this.plugin = plugin;
        this.services = services;
        this.core = services.getCore();
        this.taskScheduler = services.getTaskScheduler();
        this.messages = services.getMessages();
        this.config = services.getPluginConfig();
        this.features = services.getFeatures();
    }

    Result register() {
        List<Command> commands = new ArrayList<>();
        Teleports teleports = new Teleports(this.services.getTravelFade());
        this.services.listen(teleports);
        commands.addAll(chatCommands());
        commands.addAll(statsCommands());
        commands.addAll(staffCommands());
        commands.add(switched(Feature.TRASH, new TrashCommand(this.messages)));
        commands.add(switched(Feature.AFK, new AFKCommand(this.services.getAfkDetector(), this.messages)));
        HomesMenu homes = new HomesMenu(
                this.core.getTravelMenus(),
                this.messages,
                this.core.getDatabases().getHomeDatabase(),
                this.config.getMaxHomes());
        commands.add(switched(
                Feature.HOMES,
                new HomeCommand(
                        this.core.getDatabases(),
                        this.taskScheduler,
                        this.messages,
                        teleports,
                        homes,
                        this.config.getMaxHomes())));
        commands.add(switched(Feature.DEATH_MESSAGES, new DeathMessagesCommand(this.plugin, this.messages)));
        SignCommand signCommand =
                new SignCommand(this.services.getSignColorListener(), this.messages, this.config.getSignRange());
        commands.add(switched(Feature.SIGNS, signCommand));
        this.services.listen(signCommand);

        QuickMenu quickMenu = quickMenu(homes, signCommand);
        quickMenu.setSettings(settingsButton(quickMenu));
        commands.add(menuCommand(quickMenu));
        TeleportWarmup warmup = warmup();
        Arrival arrival = new Arrival(this.taskScheduler, this.messages);
        commands.addAll(teleportCommands(teleports, warmup));
        commands.addAll(warpCommands(quickMenu, teleports, arrival, warmup));
        commands.add(backCommand(teleports, arrival, warmup));

        // Not switched itself: while the feature is off it is the command of vanilla, which it replaces
        TeleportCommand teleport =
                new TeleportCommand(this.taskScheduler, this.messages, teleports, this.features.when(Feature.TELEPORT));
        List<Command> registered = new ArrayList<>(commands);
        registered.add(teleport);
        commands.add(switched(Feature.TELEPORT, teleport));
        for (Command direct : List.of(
                DirectTeleportCommand.to(teleport, this.messages),
                DirectTeleportCommand.here(teleport, this.messages))) {
            Command command = switched(Feature.TELEPORT, direct);
            registered.add(command);
            commands.add(command);
        }

        // Their code is in the core or needs its services, in the game they are ours
        List<Command> ofCore = new ArrayList<>(this.core.getCyberEnteCommands());
        this.services.getFriends().ifPresent(friends -> ofCore.addAll(friends.getCommands()));
        registered.addAll(ofCore);
        commands.addAll(ofCore);
        List<Command> extended = List.of(
                this.core.getGiveCommand(),
                new SummonCommand(this.core.getSummonables(), this.taskScheduler, this.messages));
        commands.addAll(extended);

        // The help lists all commands above, so it is created last
        HelpTopics topics = HelpTopics.bundled(this.plugin.getLogger());
        for (Feature feature : Feature.values()) topics.feature(feature.id(), this.features.when(feature));
        HelpIndex index = new HelpIndex(topics, CommandSetup::isForOperators);
        PluginTab tab = new PluginTab(ROOT_NAME, this.messages.text("plugin.cyberente"), MenuIcon.of(Material.EGG));
        HelpMenu helpMenu = new HelpMenu(helpMenus(tab), this.messages, topics, index);
        HelpSubcommand help = new HelpSubcommand(topics, index, helpMenu, this.messages);
        Command pluginHelp = new PluginHelpCommand(index, helpMenu, this.messages);
        registered.add(pluginHelp);
        commands.add(pluginHelp);
        help.addCommands(HelpPlugin.CYBERENTE, commands);
        RootCommand root = root(tab, help);
        help.addRoot(HelpPlugin.CYBERENTE, root);
        registered.add(root);
        // Brigadier: the client gets the whole command tree (Bedrock via Geyser as choice lists)
        this.plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            BrigadierCommands.register(event.registrar(), registered);
            // Minecraft has these, we only add something
            for (Command command : extended) BrigadierCommands.extend(event.registrar(), command);
        });
        return new Result(root, quickMenu, topics, help);
    }

    /** The help is read more often than clicked, so a player can choose the chat only for it. */
    private Menus helpMenus(PluginTab tab) {
        MenuArea area =
                new MenuArea("help", this.messages.text("settings.area.help"), MenuIcon.of(Material.KNOWLEDGE_BOOK));
        return this.core.getMenus().in(this.core.getMenuAreas().add(tab, area));
    }

    /** {@code /cyberente} with its subcommands. */
    private RootCommand root(PluginTab tab, HelpSubcommand help) {
        return new RootCommand(
                        ROOT_NAME,
                        List.of("ce"),
                        ROOT_PERMISSION,
                        this.messages.raw("command.cyberente.description"),
                        tab.name(),
                        this.messages)
                .addStart(help)
                .add(new FeaturesSubcommand(
                        this.core
                                .getSwitchBoard()
                                .add(
                                        tab,
                                        CyberEnteCore.FEATURES_PERMISSION,
                                        "/cyberente features",
                                        this.features,
                                        this.messages),
                        this.messages))
                .add(new RestartSubcommand(this.core.getServerRestart(), this.messages))
                .add(new VersionSubcommand(ROOT_NAME, ROOT_PERMISSION, this.messages));
    }

    private static boolean isForOperators(String permission) {
        Permission known = Bukkit.getPluginManager().getPermission(permission);
        return known != null && known.getDefault() == PermissionDefault.OP;
    }

    private Command switched(Feature feature, Command command) {
        return new SwitchedCommand(command, this.features.when(feature));
    }

    private List<Command> chatCommands() {
        return List.of(
                switched(Feature.PING, new PingCommand(this.core.getBedrockPlayers(), this.messages)),
                switched(Feature.CLEAR_CHAT, new ClearChatCommand(this.messages)),
                switched(
                        Feature.CHAT_IMAGE,
                        new ChatImageCommand(
                                this.plugin.getLogger(),
                                this.taskScheduler,
                                this.messages,
                                this.config.getChatImageCooldownSeconds(),
                                this.config.getChatImageMaxWidth(),
                                this.config.getChatImageMaxHeight())));
    }

    private List<Command> statsCommands() {
        PlayerDatabase playerDatabase = this.core.getDatabases().getPlayerDatabase();
        int topLimit = this.config.getStatsTopLimit();
        Presence presence = new Presence(this.services.getVanish(), Bukkit::getPlayer);
        VanishTables vanishTables = this.services.getVanishTables();
        return Stream.of(
                        new SeenCommand(
                                playerDatabase,
                                vanishTables,
                                presence,
                                this.taskScheduler,
                                this.services.getAfkDetector(),
                                this.messages),
                        new PlaytimeCommand(
                                playerDatabase, vanishTables, presence, this.taskScheduler, this.messages, topLimit),
                        new DeathCommand(
                                playerDatabase, vanishTables, presence, this.taskScheduler, this.messages, topLimit),
                        new InfoCommand(
                                this.plugin,
                                this.core.getDatabases(),
                                vanishTables,
                                this.taskScheduler,
                                this.core.getPlatform(),
                                this.services.getAfkDetector(),
                                this.core.getBedrockPlayers(),
                                presence,
                                this.messages))
                .map(command -> switched(Feature.STATS, command))
                .toList();
    }

    private List<Command> staffCommands() {
        return List.of(
                switched(Feature.GAME_MODE, new GameModeCommand(this.taskScheduler, this.messages)),
                switched(Feature.HEAL, new HealCommand(this.taskScheduler, this.messages)),
                switched(Feature.HEAL, new FeedCommand(this.taskScheduler, this.messages)),
                switched(Feature.GOD, new GodCommand(this.services.getGodMode(), this.taskScheduler, this.messages)),
                switched(
                        Feature.VANISH,
                        new VanishCommand(this.services.getVanish(), this.taskScheduler, this.messages)),
                switched(
                        Feature.PLAYER,
                        new PlayerCommand(
                                this.core.getDatabases().getPlayerDatabase(),
                                this.core.getGroupInventories(),
                                this.core.getPlayModes(),
                                inventoryServers(),
                                this.taskScheduler,
                                this.messages,
                                this.plugin.getLogger())));
    }

    /** For {@code /player <spieler> [server]}: the network may learn of servers while this one runs. */
    private InventoryServers inventoryServers() {
        CoreConfig config = this.core.getCoreConfig();
        return new InventoryServers(
                config.getServerName(), config.getDataScopes().key(DataKind.INVENTORIES), config::getOtherServers);
    }

    private QuickMenu quickMenu(HomesMenu homes, SignCommand signCommand) {
        return new QuickMenu(this.core.getMenus(), this.messages, homes, signCommand, this.features);
    }

    private MenuButton settingsButton(QuickMenu quickMenu) {
        return new MenuButton(
                this.messages.text("menu.settings"),
                PlayerSettings.PERMISSION,
                () -> true,
                Material.COMPARATOR,
                player -> this.core.getPlayerSettings().open(player, quickMenu::open));
    }

    private Command menuCommand(QuickMenu quickMenu) {
        MenuItem menuItem = new MenuItem(this.plugin, this.messages);
        this.services.listen(
                new QuickMenuListener(this.taskScheduler, quickMenu, menuItem, this.features.when(Feature.MENU)));
        this.features.onChange(Feature.MENU, on -> this.services.installQuickActions());
        return switched(
                Feature.MENU, new MenuCommand(quickMenu, menuItem, this.core.getPlayerSettings(), this.messages));
    }

    /** The countdown all teleports share: a player has only one. */
    private TeleportWarmup warmup() {
        TeleportWarmup warmup = new TeleportWarmup(this.taskScheduler, this.messages);
        this.services.listen(warmup);
        for (Feature feature : List.of(Feature.SPAWN, Feature.WARPS, Feature.BACK_TELEPORT, Feature.BACK_DEATH)) {
            this.features.onChange(feature, on -> {
                if (!on) warmup.cancelPlaces();
            });
        }
        return warmup;
    }

    /** {@code /warp}, {@code /setwarp}, {@code /delwarp} and the button in the quick menu. */
    private List<Command> warpCommands(
            QuickMenu quickMenu, Teleports teleports, Arrival arrival, TeleportWarmup warmup) {
        BooleanSupplier enabled = this.features.when(Feature.WARPS);
        WarpMenu menu = new WarpMenu(this.core.getTravelMenus(), this.messages, this.services.getWarps());
        quickMenu.addButton(new MenuButton(
                this.messages.text("menu.warps"),
                WarpCommand.PERMISSION,
                enabled,
                Material.ENDER_PEARL,
                player -> menu.open(player, quickMenu::open)));
        return WarpCommands.create(
                        this.messages,
                        this.services.getWarps(),
                        menu,
                        teleports,
                        arrival,
                        warmup,
                        this.config.getSpawnWarmupSeconds(),
                        this.core.getNpcs(),
                        enabled)
                .stream()
                .map(command -> switched(Feature.WARPS, command))
                .toList();
    }

    private Command backCommand(Teleports teleports, Arrival arrival, TeleportWarmup warmup) {
        BackCommand back = new BackCommand(
                this.messages, this.features, teleports, arrival, warmup, this.config.getSpawnWarmupSeconds());
        return new SwitchedCommand(back, back::isEnabled);
    }

    /** {@code /spawn}, {@code /setspawn} and the requests between players. */
    private List<Command> teleportCommands(Teleports teleports, TeleportWarmup warmup) {
        TpaService tpaService = new TpaService(
                this.taskScheduler,
                this.messages,
                this.core.getBedrockPlayers(),
                this.core.getTravelMenus(),
                teleports,
                warmup,
                new TpaService.Settings(
                        this.config.getTpaTimeoutSeconds(),
                        this.config.getTpaCooldownSeconds(),
                        this.config.getTpaWarmupSeconds()));
        this.services.listen(tpaService);
        this.features.onChange(Feature.TPA, on -> {
            if (!on) tpaService.clear();
        });
        return List.of(
                switched(
                        Feature.SPAWN,
                        new SpawnCommand(
                                this.taskScheduler,
                                this.messages,
                                this.services.getMainSpawn(),
                                teleports,
                                warmup,
                                this.config.getSpawnWarmupSeconds())),
                switched(
                        Feature.SPAWN,
                        new SetSpawnCommand(this.taskScheduler, this.messages, this.services.getMainSpawn())),
                switched(Feature.TPA, TpaCommand.tpa(tpaService, this.messages)),
                switched(Feature.TPA, TpaCommand.tpaHere(tpaService, this.messages)),
                switched(Feature.TPA, TpaAnswerCommand.accept(tpaService, this.messages)),
                switched(Feature.TPA, TpaAnswerCommand.deny(tpaService, this.messages)));
    }
}
