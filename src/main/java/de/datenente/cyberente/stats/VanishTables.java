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
package de.datenente.cyberente.stats;

import de.datenente.cyberente.hibernate.PluginDatabase;
import de.datenente.cyberente.hibernate.mappings.SQLPlayer;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.hibernate.Session;

/**
 * The tables {@code vanish_…}: since when a player is hidden or visible again, and his playtime while vanished. The
 * database threads may change the order of two writes, so an older one never replaces a newer one. Every write can be
 * repeated. Asynchronous, failures are logged.
 */
public final class VanishTables implements AutoCloseable {

    public static final Class<?>[] ENTITIES = {SQLVanishState.class, SQLVanishPlaytime.class};

    private static final String PLAYER = "player";
    private static final String SCOPE = "scope";

    private final PluginDatabase database;
    private final String scope;

    /**
     * @param database with {@link #ENTITIES}, the one of {@code players} and {@code player_stats}
     * @param scope key of the playtime of this server, from {@code DataScopes} (ADR-074)
     */
    public VanishTables(PluginDatabase database, String scope) {
        this.database = database;
        this.scope = scope;
    }

    // region State
    /** He vanished or became visible again while he was here. */
    CompletableFuture<Integer> turned(UUID player, boolean vanished, Instant at) {
        return this.database.supplyAsync(
                "save the vanish state",
                session -> session.createNativeMutationQuery(
                                "INSERT INTO vanish_state (playerUuid, vanished, since) VALUES (:player, :vanished, :at)"
                                        + " ON DUPLICATE KEY UPDATE"
                                        + " vanished = IF(since > VALUES(since), vanished, VALUES(vanished)),"
                                        + " since = IF(since > VALUES(since), since, VALUES(since))")
                        .setParameter(PLAYER, player.toString())
                        .setParameter("vanished", vanished)
                        .setParameter("at", at)
                        .executeUpdate());
    }

    /**
     * He joined vanished: the others saw him last when he vanished, or left visibly before this join. Quits after
     * {@code joined} are the one nobody may know about.
     */
    CompletableFuture<Integer> joinedVanished(UUID player, Instant joined) {
        return this.database.supplyAsync(
                "save the vanished join",
                session -> session.createNativeMutationQuery(
                                "INSERT INTO vanish_state (playerUuid, vanished, since) VALUES (:player, TRUE,"
                                        + " (SELECT p.lastLeave FROM players p"
                                        + " WHERE p.uuid = :player AND p.lastLeave < :joined))"
                                        + " ON DUPLICATE KEY UPDATE since = IF(vanished OR since > :joined, since,"
                                        + " GREATEST(since, COALESCE(VALUES(since), since))),"
                                        + " vanished = IF(since > :joined, vanished, TRUE)")
                        .setParameter(PLAYER, player.toString())
                        .setParameter("joined", joined)
                        .executeUpdate());
    }

    /** He joined visibly; nothing to do for those who were never vanished. */
    CompletableFuture<Integer> joinedVisibly(UUID player, Instant joined) {
        return this.database.supplyAsync(
                "save the visible join",
                session -> session.createNativeMutationQuery("UPDATE vanish_state SET vanished = FALSE, since = :joined"
                                + " WHERE playerUuid = :player AND vanished AND (since IS NULL OR since <= :joined)")
                        .setParameter(PLAYER, player.toString())
                        .setParameter("joined", joined)
                        .executeUpdate());
    }
    // endregion

    // region Playtime
    /** Like {@code PlayerDatabase#addPlaytime}, for players who are vanished. */
    public CompletableFuture<Integer> addPlaytime(Collection<UUID> players, long minutes) {
        if (players.isEmpty()) return CompletableFuture.completedFuture(0);
        return this.database.supplyAsync("add playtime of vanished players", session -> {
            for (UUID player : players) {
                session.createNativeMutationQuery("INSERT INTO vanish_playtime (scope, playerUuid, minutes)"
                                + " VALUES (:scope, :player, :minutes)"
                                + " ON DUPLICATE KEY UPDATE minutes = minutes + VALUES(minutes)")
                        .setParameter(SCOPE, this.scope)
                        .setParameter(PLAYER, player.toString())
                        .setParameter("minutes", minutes)
                        .executeUpdate();
            }
            return players.size();
        });
    }

    /** Like {@code PlayerDatabase#topByPlaytime}, with the time the players were vanished. */
    public CompletableFuture<List<SQLPlayer>> topByWholePlaytime(int limit) {
        return this.database.supplyAsync(
                "load the top list with vanished playtime",
                session -> session
                        .createNativeQuery(
                                "SELECT p.uuid, p.name, SUM(t.minutes) AS whole FROM ("
                                        + "SELECT playerUuid, playtime AS minutes FROM player_stats WHERE scope = :scope"
                                        + " UNION ALL SELECT playerUuid, minutes FROM vanish_playtime WHERE scope = :scope"
                                        + ") t JOIN players p ON p.uuid = t.playerUuid"
                                        + " GROUP BY p.uuid, p.name HAVING whole > 0 ORDER BY whole DESC, p.name",
                                Object[].class)
                        .setParameter(SCOPE, this.scope)
                        .setMaxResults(limit)
                        .getResultList()
                        .stream()
                        .map(row -> {
                            SQLPlayer player = new SQLPlayer((String) row[0], (String) row[1]);
                            player.setPlaytime(number(row[2]));
                            return player;
                        })
                        .toList());
    }
    // endregion

    /** Everything about one player. */
    public CompletableFuture<VanishTimes> of(UUID player) {
        return this.database.supplyAsync("load the vanish times", session -> {
            SQLVanishState state = session.find(SQLVanishState.class, player.toString());
            Object[] minutes = minutes(session, player);
            return new VanishTimes(
                    state == null ? null : new VanishState(state.vanished, state.since),
                    number(minutes[0]),
                    number(minutes[1]));
        });
    }

    private Object[] minutes(Session session, UUID player) {
        return session.createNativeQuery(
                        "SELECT COALESCE(SUM(IF(scope = :scope, minutes, 0)), 0), COALESCE(SUM(minutes), 0)"
                                + " FROM vanish_playtime WHERE playerUuid = :player",
                        Object[].class)
                .setParameter(SCOPE, this.scope)
                .setParameter(PLAYER, player.toString())
                .getSingleResult();
    }

    private static long number(Object value) {
        return ((Number) value).longValue();
    }

    /** Lets queued work finish. */
    @Override
    public void close() {
        this.database.close();
    }
}
