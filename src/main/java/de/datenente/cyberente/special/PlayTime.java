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
package de.datenente.cyberente.special;

import de.datenente.cyberente.hibernate.Databases;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.staff.Vanish;
import de.datenente.cyberente.stats.VanishTables;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Counts the playtime of everybody online. Minutes while vanished go into a table of their own, so that nobody sees the
 * known playtime grow while its player looks offline.
 */
public class PlayTime {

    final Logger logger;
    final TaskScheduler scheduler;
    final Databases databases;
    private final Vanish vanish;
    private final VanishTables vanishTables;

    public PlayTime(
            Logger logger, TaskScheduler scheduler, Databases databases, Vanish vanish, VanishTables vanishTables) {
        this.logger = logger;
        this.scheduler = scheduler;
        this.databases = databases;
        this.vanish = vanish;
        this.vanishTables = vanishTables;
    }

    static final long MINUTE_TICKS = 20L * 60L;

    public void startPlayTimeTask() {
        // The online player snapshot is taken on the global region (not on an async thread);
        // the database update itself runs on the DB executor (addPlaytime is async).
        this.scheduler.runGlobalTimer(
                handle -> {
                    try {
                        count(Bukkit.getOnlinePlayers().stream()
                                .map(Player::getUniqueId)
                                .toList());
                    } catch (RuntimeException ex) {
                        this.logger.log(Level.WARNING, "Error in PlayTime task: " + ex.getMessage(), ex);
                    }
                },
                1L,
                MINUTE_TICKS);
    }

    /** One more minute for all of them. */
    public void count(List<UUID> players) {
        Map<Boolean, List<UUID>> byVanish =
                players.stream().collect(Collectors.partitioningBy(this.vanish::isVanished));
        this.databases.getPlayerDatabase().addPlaytime(byVanish.get(false), 1);
        this.vanishTables.addPlaytime(byVanish.get(true), 1);
    }
}
