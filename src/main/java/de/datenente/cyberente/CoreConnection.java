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

import de.datenente.cyberente.adminmodes.AdminMode;
import de.datenente.cyberente.adminmodes.ModeColor;
import de.datenente.cyberente.commands.help.HelpPlugin;
import de.datenente.cyberente.commands.help.HelpTopics;
import de.datenente.cyberente.core.CoreConfig;
import de.datenente.cyberente.core.CoreFeature;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.platform.AfkState;
import de.datenente.cyberente.special.AFKDetector;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.Vanish;
import de.datenente.cyberente.staff.marks.MarkBoards;
import de.datenente.cyberente.staff.marks.MarkLines;
import de.datenente.cyberente.staff.marks.MarkView;
import de.datenente.cyberente.staff.marks.StaffMarks;
import java.util.function.BooleanSupplier;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

/**
 * Tells the core what it shows and asks: its commands and topics in the help, the servers in the menu, AFK and vanish;
 * part of {@link CyberEnteServices}.
 */
final class CoreConnection {

    private final CyberEnteServices services;
    private final Plugin plugin;
    private final CyberEnteCore core;
    private final Switches<Feature> features;
    private final GodMode godMode;
    private final Vanish vanish;

    /** @param services with the listeners already registered */
    CoreConnection(CyberEnteServices services, Plugin plugin) {
        this.services = services;
        this.plugin = plugin;
        this.core = services.getCore();
        this.features = services.getFeatures();
        this.godMode = services.getGodMode();
        this.vanish = services.getVanish();
    }

    void connect(CommandSetup.Result commands) {
        connectHelp(commands);
        commands.quickMenu().addButton(this.core.getNetwork().menuButton());
        AFKDetector afkDetector = this.services.getAfkDetector();
        BooleanSupplier afk = this.features.when(Feature.AFK);
        this.core
                .getAfkState()
                .use(player -> afk.getAsBoolean() ? afkDetector.status(player.getUniqueId()) : AfkState.isIdle(player));
        this.core.getNetwork().hidePlayers(this.vanish::isVanished);
        connectMarks();
        AdminMode vanished = new AdminMode(this.services.getMessages().text("vanish.mode"), ModeColor.ADMIN);
        this.vanish.onRefresh(this.core.getAdminModes().add(this.plugin, vanished)::show);
    }

    private void connectHelp(CommandSetup.Result commands) {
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
    }

    /** Marks of {@code /god} and {@code /vanish} at the names, and what the other servers see of a vanished player. */
    private void connectMarks() {
        StaffMarks marks = new StaffMarks(this.vanish, this.services.getMessages());
        MarkView view;
        if (this.core.getPlatform().supportsScoreboards()) {
            MarkBoards boards = new MarkBoards(
                    this.services.getTaskScheduler(),
                    this.core.getBedrockPlayers(),
                    this.godMode,
                    marks,
                    Bukkit::getOnlinePlayers);
            this.services.listen(boards);
            view = boards;
        } else {
            view = new MarkLines(
                    this.services.getTaskScheduler(),
                    this.godMode,
                    marks,
                    this.services.getTabList(),
                    this.services.getMessages(),
                    Bukkit::getOnlinePlayers);
        }
        this.services.runWhile(Feature.STAFF_MARKS, view::start, view::stop);
        this.godMode.onChange(view::refresh);
        this.vanish.onChange(() -> {
            this.core.getNetwork().refreshPlayers();
            view.refresh();
        });
    }
}
