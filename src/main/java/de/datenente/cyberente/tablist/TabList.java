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
package de.datenente.cyberente.tablist;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.network.Network;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskHandle;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jspecify.annotations.Nullable;

/**
 * Header and footer of the tab list: the logo, which server this is and who is on the others. The names in between are
 * those of Minecraft.
 */
public final class TabList implements Listener {

    /** How often the other servers are compared with what is shown. They are in memory, nothing is asked. */
    private static final long CHECK_TICKS = 40L;

    private final TaskScheduler scheduler;
    private final BedrockPlayers bedrockPlayers;
    private final Network network;
    private final TabListTexts texts;

    private volatile @Nullable TaskHandle check;
    private volatile List<OtherServer> others = List.of();
    private volatile Function<Player, Component> ownLines = player -> Component.empty();

    /** @param server name of this server, see {@code network.server} in the {@code config.json} of the core */
    public TabList(
            TaskScheduler scheduler, BedrockPlayers bedrockPlayers, Network network, String server, Messages messages) {
        this.scheduler = scheduler;
        this.bedrockPlayers = bedrockPlayers;
        this.network = network;
        this.texts = new TabListTexts(messages, server);
    }

    /** @param lines what only this player sees at the end; empty for nothing. Asked on his thread */
    public void addLines(Function<Player, Component> lines) {
        this.ownLines = lines;
    }

    // region Lifecycle
    /** Shows it to everybody and keeps it up to date. On the global region. */
    public void start() {
        if (this.check != null) return;
        this.others = readOthers();
        this.check = this.scheduler.runGlobalTimer(handle -> update(), CHECK_TICKS, CHECK_TICKS);
        forEveryone(this::show);
    }

    /** Takes it away from everybody. On the global region. */
    public void stop() {
        if (this.check == null) return;
        this.check.cancel();
        this.check = null;
        forEveryone(player -> player.sendPlayerListHeaderAndFooter(Component.empty(), Component.empty()));
    }
    // endregion

    @EventHandler
    public void onJoin(PlayerJoinEvent joinEvent) {
        show(joinEvent.getPlayer());
    }

    /** Sends something only if the other servers have changed. */
    private void update() {
        List<OtherServer> now = readOthers();
        if (now.equals(this.others)) return;
        this.others = now;
        forEveryone(this::show);
    }

    private List<OtherServer> readOthers() {
        return OtherServer.of(this.network.servers(), this.network.serverName());
    }

    /** Sends everything again, unless the tab list is off. On the player's thread. */
    public void show(Player player) {
        if (this.check == null) return;
        player.sendPlayerListHeaderAndFooter(
                this.texts.header(this.bedrockPlayers.isBedrock(player)),
                this.texts.footer(this.others).append(this.ownLines.apply(player)));
    }

    private void forEveryone(Consumer<Player> action) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.scheduler.runOn(player, () -> action.accept(player), null);
        }
    }
}
