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

import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.deathskull.DeathSkulls;
import de.datenente.cyberente.deathskull.SkullGuard;
import de.datenente.cyberente.deathskull.SkullListener;
import de.datenente.cyberente.deathskull.SkullSharing;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.features.Switches;
import de.datenente.cyberente.invsee.InvseeListener;
import de.datenente.cyberente.listeners.*;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.network.Network;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.settings.PluginConfig;
import de.datenente.cyberente.sitting.StairSittingListener;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.staff.SilentContainers;
import de.datenente.cyberente.staff.Vanish;
import de.datenente.cyberente.travel.TravelBlindness;
import de.datenente.cyberente.travel.TravelFade;
import de.datenente.cyberente.updater.JavaUpdateHttp;
import de.datenente.cyberente.welcome.NewestMod;
import de.datenente.cyberente.welcome.WelcomeListener;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

/** Creates all listeners outside the commands and registers them; part of {@link CyberEnteServices}. */
final class ListenerSetup {

    /** What commands, other plugins and the shutdown need again. */
    record Result(
            DeathSkulls deathSkulls,
            StairSittingListener stairSitting,
            SignColorListener signColors,
            TravelFade travelFade,
            Staff staff) {}

    /** Behind {@code /player}, {@code /god} and {@code /vanish}. */
    record Staff(InvseeListener invsee, GodMode godMode, SilentContainers silentContainers, Vanish vanish) {}

    private final CyberEnte plugin;
    private final CyberEnteServices services;
    private final CyberEnteCore core;
    private final TaskScheduler taskScheduler;
    private final Messages messages;
    private final PluginConfig config;
    private final Switches<Feature> features;

    /** @param services with everything but the listeners and the commands */
    ListenerSetup(CyberEnte plugin, CyberEnteServices services) {
        this.plugin = plugin;
        this.services = services;
        this.core = services.getCore();
        this.taskScheduler = services.getTaskScheduler();
        this.messages = services.getMessages();
        this.config = services.getPluginConfig();
        this.features = services.getFeatures();
    }

    /** The order of the registrations is the order in which listeners of the same priority get an event. */
    Result register() {
        registerStateless();

        // Counts the deaths in any case
        this.services.listen(
                new DeathListener(this.core.getDatabases(), this.messages, this.features.when(Feature.DEATH_LOCATION)));
        DeathSkulls deathSkulls = deathSkulls();
        StairSittingListener stairSitting = stairSitting();
        SignColorListener signColors =
                new SignColorListener(this.plugin, this.taskScheduler, this.features.when(Feature.SIGNS));
        this.services.listen(signColors);
        TravelFade travelFade = travelFade();
        return new Result(deathSkulls, stairSitting, signColors, travelFade, staff());
    }

    /** All but the first are registered only while their feature is on. */
    private void registerStateless() {
        // Base: player data, updater
        this.services.listen(new PlayerSessionListener(
                this.core.getDatabases(), this.services.getAfkDetector(), this.services.getDayNight()));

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
        listenWhile(Feature.TAB_LIST, this.services.getTabList());
        listenWhile(
                Feature.DEATH_MESSAGES,
                new DeathMessageListener(this.plugin, this.services.getDeathMessages(), this.core.getWorldsConfig()));
        listenWhile(Feature.DROP_CHEST, new DropChestListener(this.config.getDropChestRange()));
        listenWhile(Feature.REPLANT, new ReplantListener());
        listenWhile(Feature.AFK, new MoveListener(this.services.getAfkDetector()));
        // It cancels every change to another game mode than survival and all game rules
        listenWhile(Feature.CHEAT_BLOCK, new CheatBlockListener(this.messages));
    }

    private DeathSkulls deathSkulls() {
        BooleanSupplier enabled = this.features.when(Feature.DEATH_SKULL);
        SkullSharing sharing = new SkullSharing(this.core::getParties);
        sharing.addTo(this.core.getSettingStore(), this.core.getPlayerSettings(), this.messages, enabled);
        DeathSkulls skulls =
                new DeathSkulls(this.plugin.getDataFolder().toPath(), this.plugin.getLogger(), this.messages, sharing);
        skulls.recover();
        this.services.listen(sharing);
        this.services.listen(new SkullGuard(skulls));
        this.services.listen(new SkullListener(skulls, enabled));
        return skulls;
    }

    private StairSittingListener stairSitting() {
        StairSittingListener stairSitting = new StairSittingListener(
                this.plugin, this.core.getPlatform(), this.taskScheduler, this.features.when(Feature.SIT));
        this.services.listen(stairSitting);
        this.features.onChange(Feature.SIT, on -> {
            if (!on) stairSitting.standAllUp();
        });
        return stairSitting;
    }

    private TravelFade travelFade() {
        TravelBlindness blindness = new TravelBlindness(this.features.when(Feature.BLINDNESS));
        blindness.addTo(this.core.getSettingStore(), this.core.getPlayerSettings(), this.messages);
        this.services.listen(blindness);
        TravelFade travelFade = new TravelFade(this.taskScheduler, blindness);
        this.services.listen(travelFade);
        return travelFade;
    }

    /** For listeners without state: registered only while the feature is on. */
    private void listenWhile(Feature feature, Listener listener) {
        if (this.features.isOn(feature)) this.services.listen(listener);
        this.features.onChange(feature, on -> {
            if (on) this.services.listen(listener);
            else HandlerList.unregisterAll(listener);
        });
    }

    private NewestMod newest(String repository) {
        return new NewestMod(repository, this.plugin.getLogger(), this.taskScheduler, new JavaUpdateHttp());
    }

    private Staff staff() {
        InvseeListener invsee = new InvseeListener();
        this.services.listen(invsee);
        GodMode godMode = new GodMode(this.plugin, this.features.when(Feature.GOD));
        this.services.listen(godMode);
        SilentContainers silentContainers = new SilentContainers(this.taskScheduler, this.plugin.getLogger());
        this.services.listen(silentContainers);
        Vanish vanish = new Vanish(
                this.plugin,
                this.taskScheduler,
                new Vanish.Settings(
                        this.config.isVanishItemPickup(),
                        this.config.isVanishSilentContainers(),
                        this.config.isVanishGlow()),
                silentContainers,
                this.messages,
                this.features.when(Feature.VANISH));
        this.services.listen(vanish);
        this.features.onChange(Feature.VANISH, vanish::switched);
        return new Staff(invsee, godMode, silentContainers, vanish);
    }

    /** Which server of the network this is, for the greeting. */
    private Optional<String> serverPlace() {
        Network network = this.core.getNetwork();
        if (!network.isEnabled()) return Optional.empty();
        String name = network.shownName();
        return Optional.of(name.equals(this.plugin.getName()) ? this.messages.raw("welcome.main-server") : name);
    }
}
