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
package de.datenente.cyberente.staff.marks;

import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskHandle;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.scoreboard.ObjectiveCopy;
import de.datenente.cyberente.scoreboard.TeamCopy;
import de.datenente.cyberente.staff.GodMode;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Scoreboard;
import org.jspecify.annotations.Nullable;

/**
 * The marks at the names, above the head and in the tab list. The game sends a scoreboard only to the players who have it, so
 * the marks are on the own scoreboard of each viewer: that of the sidebar of CyberEnte-Space if he has it, else a copy of the
 * main one, which he keeps only while there is something to see. The main scoreboard never changes. Not on Folia.
 * Everything runs on the main thread.
 */
public final class MarkBoards implements MarkView, Listener {

    /** Also notices new permissions, names, teams and scoreboards. */
    private static final long UPDATE_TICKS = 10L;

    /** The sidebar only comes to players with the main scoreboard, so it goes first after a join. */
    private static final long JOIN_WAIT_TICKS = 20L;

    /** The command of CyberEnte-Space for its sidebar. */
    private static final String SIDEBAR_COMMAND = "sidebar";

    private final TaskScheduler scheduler;
    private final BedrockPlayers bedrockPlayers;
    private final GodMode godMode;
    private final StaffMarks marks;
    private final Supplier<? extends Collection<? extends Player>> online;

    private final Map<UUID, OwnBoard> ownBoards = new HashMap<>();
    private final Map<UUID, MarkLayer> layers = new HashMap<>();
    private final Set<UUID> waiting = new HashSet<>();
    private @Nullable TaskHandle task;

    /** @param online all players who are here */
    public MarkBoards(
            TaskScheduler scheduler,
            BedrockPlayers bedrockPlayers,
            GodMode godMode,
            StaffMarks marks,
            Supplier<? extends Collection<? extends Player>> online) {
        this.online = online;
        this.scheduler = scheduler;
        this.bedrockPlayers = bedrockPlayers;
        this.godMode = godMode;
        this.marks = marks;
    }

    // region Lifecycle
    @Override
    public void start() {
        if (this.task != null) return;
        this.task = this.scheduler.runGlobalTimer(handle -> refresh(), 1L, UPDATE_TICKS);
    }

    @Override
    public void stop() {
        if (this.task == null) return;
        this.task.cancel();
        this.task = null;
        TeamCopy teams = TeamCopy.of(main());
        this.online.get().forEach(viewer -> release(viewer, teams));
        this.ownBoards.clear();
        this.layers.clear();
        this.waiting.clear();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        if (this.task == null) return;
        UUID id = event.getPlayer().getUniqueId();
        this.waiting.add(id);
        this.scheduler.runGlobalLater(
                () -> {
                    this.waiting.remove(id);
                    refresh();
                },
                JOIN_WAIT_TICKS);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        this.ownBoards.remove(id);
        this.layers.remove(id);
        this.waiting.remove(id);
    }

    /** Whoever switches his sidebar on needs the main scoreboard at that moment. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String label = event.getMessage().substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
        if (!label.substring(label.indexOf(':') + 1).equals(SIDEBAR_COMMAND)) return;
        giveBack(event.getPlayer());
        this.scheduler.runGlobalLater(this::refresh, 1L);
    }
    // endregion

    // region Update
    @Override
    public void refresh() {
        if (this.task == null) return;
        Collection<? extends Player> players = this.online.get();
        List<? extends Player> gods =
                players.stream().filter(this.godMode::isGod).toList();
        Scoreboard main = main();
        TeamCopy teams = TeamCopy.of(main);
        for (Player viewer : players) {
            Map<Player, Component> seen = new LinkedHashMap<>();
            for (Player subject : players) {
                this.marks.of(viewer, subject, gods.contains(subject)).ifPresent(mark -> seen.put(subject, mark));
            }
            if (seen.isEmpty()) release(viewer, teams);
            else show(viewer, seen, main, teams);
        }
    }

    private void show(Player viewer, Map<Player, Component> seen, Scoreboard main, TeamCopy teams) {
        UUID id = viewer.getUniqueId();
        OwnBoard own = this.ownBoards.get(id);
        Scoreboard current = viewer.getScoreboard();
        if ((own != null || current.equals(main)) && usesSidebar(main)) {
            release(viewer, teams);
            return;
        }
        if (current.equals(main)) {
            if (this.waiting.contains(id)) return;
            own = new OwnBoard();
            this.ownBoards.put(id, own);
        } else if (own != null && !own.board().equals(current)) {
            // Another plugin has given him one
            this.ownBoards.remove(id);
            own = null;
        }
        Scoreboard board = own == null ? current : own.board();
        if (own == null && isShared(board, viewer)) {
            release(viewer, teams);
            return;
        }
        if (own != null) {
            List<String> names = this.online.get().stream().map(Player::getName).toList();
            own.copy(teams, ObjectiveCopy.of(main, names));
        }
        MarkLayer layer = this.layers.get(id);
        if (layer == null || !layer.isOn(board)) {
            if (layer != null) layer.clear(teams);
            layer = new MarkLayer(board, !this.bedrockPlayers.isBedrock(viewer));
            this.layers.put(id, layer);
        }
        layer.show(seen, teams);
        if (!current.equals(board)) viewer.setScoreboard(board);
    }

    /** Others would see the marks too. */
    private boolean isShared(Scoreboard board, Player viewer) {
        return this.online.get().stream()
                .anyMatch(
                        other -> !other.equals(viewer) && other.getScoreboard().equals(board));
    }

    /** What the main scoreboard shows at the side is not copied, so nobody is taken away from it. */
    private static boolean usesSidebar(Scoreboard main) {
        return Arrays.stream(DisplaySlot.values())
                .filter(slot -> slot != DisplaySlot.PLAYER_LIST && slot != DisplaySlot.BELOW_NAME)
                .anyMatch(slot -> main.getObjective(slot) != null);
    }

    private void release(Player viewer, TeamCopy teams) {
        MarkLayer layer = this.layers.remove(viewer.getUniqueId());
        if (layer != null) layer.clear(teams);
        giveBack(viewer);
    }

    private void giveBack(Player viewer) {
        OwnBoard own = this.ownBoards.remove(viewer.getUniqueId());
        if (own != null && own.board().equals(viewer.getScoreboard())) viewer.setScoreboard(main());
    }

    private static Scoreboard main() {
        return Bukkit.getScoreboardManager().getMainScoreboard();
    }
    // endregion
}
