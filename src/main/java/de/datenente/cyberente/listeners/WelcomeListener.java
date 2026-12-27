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
package de.datenente.cyberente.listeners;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskScheduler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Greets a player with a line, and tells Java players without the CyberEnte mod about it. Bedrock players do not get the
 * hint: their addon only works in own worlds, not through Geyser.
 */
public class WelcomeListener implements Listener {

    /** The mod registers it, only so that servers can see it. */
    static final String MOD_CHANNEL = "cyberente:cars";

    /** The client tells its channels shortly after the join. */
    static final long HINT_DELAY_TICKS = 60L;

    private final TaskScheduler scheduler;
    private final BedrockPlayers bedrockPlayers;
    private final Messages messages;

    public WelcomeListener(TaskScheduler scheduler, BedrockPlayers bedrockPlayers, Messages messages) {
        this.scheduler = scheduler;
        this.bedrockPlayers = bedrockPlayers;
        this.messages = messages;
    }

    /** Before everything else that is told on join. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent joinEvent) {
        Player player = joinEvent.getPlayer();
        this.messages.send(player, "welcome.line");
        this.scheduler.runOnLater(player, () -> suggestMod(player), null, HINT_DELAY_TICKS);
    }

    private void suggestMod(Player player) {
        if (this.bedrockPlayers.isBedrock(player)) return;
        if (player.getListeningPluginChannels().contains(MOD_CHANNEL)) return;
        this.messages.send(player, "welcome.mod");
    }
}
