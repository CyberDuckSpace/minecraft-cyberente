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
package de.datenente.cyberente.commands.stats;

import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.hibernate.database.PlayerStats;
import de.datenente.cyberente.hibernate.mappings.SQLPlayer;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.stats.Presence;
import de.datenente.cyberente.stats.Totals;
import de.datenente.cyberente.stats.VanishTables;
import de.datenente.cyberente.stats.VanishTimes;
import de.datenente.cyberente.utils.TimeFormat;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.bukkit.command.CommandSender;

/** {@code /playtime [spieler|top]}: playtime here, counted every minute by {@code PlayTime}, and on all servers. */
public class PlaytimeCommand extends PlayerStatsCommand {

    public PlaytimeCommand(
            PlayerDatabase database,
            VanishTables vanishTables,
            Presence presence,
            TaskScheduler scheduler,
            Messages messages,
            int topLimit) {
        super(
                "playtime",
                messages.raw("command.playtime.description"),
                messages.raw("command.playtime.usage"),
                List.of(),
                "cyberente.playtime",
                database,
                vanishTables,
                presence,
                scheduler,
                messages,
                topLimit);
    }

    @Override
    void show(CommandSender sender, SQLPlayer player, PlayerStats stats, VanishTimes times) {
        Totals playtime = Totals.playtime(stats);
        this.messages.send(
                sender,
                "playtime.show",
                player.getName(),
                TimeFormat.minutes(playtime.here()),
                TimeFormat.date(player.getFirstJoin()));
        if (playtime.hasOthers()) {
            this.messages.send(sender, "playtime.everywhere", TimeFormat.minutes(playtime.everywhere()));
        }
    }

    @Override
    boolean hasTop() {
        return true;
    }

    @Override
    CompletableFuture<List<SQLPlayer>> loadTop(CommandSender sender) {
        return this.presence.knowsAll(sender)
                ? this.vanishTables.topByWholePlaytime(this.topLimit)
                : this.database.topByPlaytime(this.topLimit);
    }

    @Override
    void showTop(CommandSender sender, List<SQLPlayer> players) {
        this.messages.send(sender, "playtime.top-header");
        for (int i = 0; i < players.size(); i++) {
            SQLPlayer player = players.get(i);
            this.messages.send(
                    sender, "stats.top-entry", i + 1, player.getName(), TimeFormat.minutes(player.getPlaytime()));
        }
    }
}
