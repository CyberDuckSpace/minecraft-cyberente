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
package de.datenente.cyberente.welcome;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.updater.Version;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Greets a player with a line, and tells Java players without the CyberEnte mod about it. Bedrock players hear of their
 * addon for own worlds: Geyser only sends resource packs, and it does not tell who has the addon.
 */
public class WelcomeListener implements Listener {

    /** The mod registers it, only so that servers can see it. */
    static final String MOD_CHANNEL = "cyberente:cars";

    /** The mod registers a channel with its version behind this since 1.0.5. */
    static final String VERSION_CHANNEL = "cyberente:mod/";

    /** The client tells its channels shortly after the join. */
    static final long HINT_DELAY_TICKS = 60L;

    private final TaskScheduler scheduler;
    private final BedrockPlayers bedrockPlayers;
    private final Messages messages;
    private final NewestMod newestMod;
    private final NewestMod newestAddon;
    private final Supplier<Optional<String>> place;

    /** @param place where the player is, for example Space; empty without a network */
    public WelcomeListener(
            TaskScheduler scheduler,
            BedrockPlayers bedrockPlayers,
            Messages messages,
            NewestMod newestMod,
            NewestMod newestAddon,
            Supplier<Optional<String>> place) {
        this.scheduler = scheduler;
        this.bedrockPlayers = bedrockPlayers;
        this.messages = messages;
        this.newestMod = newestMod;
        this.newestAddon = newestAddon;
        this.place = place;
    }

    /** Before everything else that is told on join. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent joinEvent) {
        Player player = joinEvent.getPlayer();
        this.place
                .get()
                .ifPresentOrElse(
                        name -> this.messages.send(player, "welcome.line-server", name),
                        () -> this.messages.send(player, "welcome.line"));
        this.scheduler.runOnLater(player, () -> suggestMod(player), null, HINT_DELAY_TICKS);
    }

    private void suggestMod(Player player) {
        if (this.bedrockPlayers.isBedrock(player)) {
            this.newestAddon.find(newest -> this.scheduler.runOn(
                    player, () -> this.messages.send(player, "welcome.addon-short", newest), null));
            return;
        }
        Set<String> channels = player.getListeningPluginChannels();
        if (!channels.contains(MOD_CHANNEL)) {
            this.messages.send(player, "welcome.mod-missing");
            return;
        }
        Optional<Version> installed = versionOf(channels);
        this.newestMod.find(newest -> {
            // Mods that do not tell their version are older than the first one that does
            if (installed.isPresent() && !newest.isNewerThan(installed.get())) return;
            this.scheduler.runOn(player, () -> this.messages.send(player, "welcome.mod-update", newest), null);
        });
    }

    private static Optional<Version> versionOf(Set<String> channels) {
        return channels.stream()
                .filter(channel -> channel.startsWith(VERSION_CHANNEL))
                .findFirst()
                .flatMap(channel -> Version.parse(channel.substring(VERSION_CHANNEL.length())));
    }
}
