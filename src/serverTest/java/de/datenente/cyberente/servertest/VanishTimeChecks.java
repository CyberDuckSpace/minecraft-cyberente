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
package de.datenente.cyberente.servertest;

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.commands.stats.PlaytimeCommand;
import de.datenente.cyberente.hibernate.database.PlayerDatabase;
import de.datenente.cyberente.hibernate.mappings.SQLPlayer;
import de.datenente.cyberente.stats.Presence;
import de.datenente.cyberente.stats.VanishState;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

/**
 * What {@code /seen}, {@code /info} and {@code /playtime} tell about a real player who comes, vanishes and leaves: nothing
 * of the time while he was vanished, except to the console, which sees everybody.
 */
final class VanishTimeChecks {

    private static final String NAME = "Secret_Sam";
    private static final int VANISHED_MINUTES = 90;
    private static final String VANISHED_HOURS = "1 Std";
    private static final int TOP_LIMIT = 50;
    private static final long SETTLE_MILLIS = 500L;

    private static final int SETTLE_ATTEMPTS = 10;

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;
    private final PlayerDatabase players;
    private final Map<String, Command> commands;
    private final Viewer guest;
    private final Viewer console;

    VanishTimeChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
        this.players = services.getCore().getDatabases().getPlayerDatabase();
        Presence presence = new Presence(services.getVanish(), Bukkit::getPlayer);
        this.commands = Map.of(
                "seen",
                PresenceChecks.seen(services, presence),
                "info",
                PresenceChecks.info(services, presence),
                "playtime",
                new PlaytimeCommand(
                        this.players,
                        services.getVanishTables(),
                        presence,
                        services.getTaskScheduler(),
                        services.getMessages(),
                        TOP_LIMIT));
        this.guest = new Viewer();
        FakePlayer fake = new FakePlayer(test);
        fake.answer("sendMessage", args -> {
            if (args[0] instanceof Component text) this.guest.told.add(FakePlayer.plain(text));
            return null;
        });
        this.guest.sender = fake.player();
        this.console = new Viewer();
        this.console.sender =
                test.getServer().createCommandSender(text -> this.console.told.add(FakePlayer.plain(text)));
    }

    /** Somebody who asks. */
    private final class Viewer {

        private final List<String> told = new CopyOnWriteArrayList<>();
        private CommandSender sender;

        /** The answer, once a line with the word is there. */
        private String asks(String command, String argument, String last) throws Exception {
            this.told.clear();
            VanishTimeChecks.this.test.onServer(() ->
                    VanishTimeChecks.this.commands.get(command).execute(this.sender, command, new String[] {argument}));
            CyberEnteServerTest.eventually(
                    () -> this.told.stream().anyMatch(line -> line.contains(last)),
                    "/" + command + " " + argument + " without " + last + ": " + this.told);
            // The rest of a list comes in the same tick; it must not end up in the next answer
            VanishTimeChecks.this.test.onServer(() -> true);
            return String.join("\n", this.told);
        }

        private String seen() throws Exception {
            return asks("seen", NAME, NAME);
        }

        /** Everything with the playtime in it. */
        private String playtime() throws Exception {
            String top = asks("playtime", "top", "1.");
            String ownLine =
                    top.lines().filter(line -> line.contains(NAME)).findFirst().orElse("not in the list");
            return asks("playtime", NAME, NAME) + "\n" + ownLine + "\n"
                    + asks("info", NAME, "Spielzeit")
                            .lines()
                            .filter(line -> line.contains("Spielzeit"))
                            .findFirst()
                            .orElseThrow();
        }
    }

    void run() {
        this.test.check("time while vanished stays hidden, also after the quit", this::hidesTime);
    }

    private void hidesTime() throws Exception {
        try (TestPlayer player = TestPlayer.joined(this.test, NAME)) {
            CyberEnteServerTest.eventually(() -> stored(player).getLastJoin() != null, "the join is not stored");
            // One minute everybody may know, so he is in the list
            CyberEnteServerTest.await(this.players.addPlaytime(List.of(player.id()), 1));

            vanishes(player);
            CyberEnteServerTest.eventually(
                    () -> state(player) != null && state(player).vanished(),
                    "not stored at once, a stop of the server fires no quit");
            String before = this.guest.playtime();
            for (int minute = 0; minute < VANISHED_MINUTES; minute++) {
                this.test.onServer(() -> {
                    this.services.getPlayTime().count(List.of(player.id()));
                    return true;
                });
            }
            CyberEnteServerTest.eventually(
                    () -> this.console.playtime().split(VANISHED_HOURS, -1).length == 4,
                    "the console does not see the whole playtime: " + this.console.told);
            isSame(before, this.guest.playtime());

            quits(player);
            isSame(before, this.guest.playtime());
            changes("UPDATE vanish_state SET since = since - INTERVAL 3 HOUR WHERE playerUuid = :player", player);
            tells(this.guest, "war zuletzt vor 3 Stunden");
            tells(this.console, "war zuletzt gerade eben");

            // He comes back as he left
            player.join();
            CyberEnteServerTest.isTrue(
                    this.services.getVanish().isVanished(player.id()), "not vanished after coming back");
            tells(this.guest, "war zuletzt vor 3 Stunden");
            quits(player);
            tells(this.guest, "war zuletzt vor 3 Stunden");

            // Vanished since before the update: only the last quit is known
            changes("DELETE FROM vanish_state WHERE playerUuid = :player", player);
            changes("UPDATE players SET lastLeave = lastLeave - INTERVAL 4 HOUR WHERE uuid = :player", player);
            player.join();
            CyberEnteServerTest.eventually(() -> state(player) != null, "the vanished join is not stored");
            tells(this.guest, "war zuletzt vor 4 Stunden");
            quits(player);
            tells(this.guest, "war zuletzt vor 4 Stunden");

            player.join();
            joinedStored(player);
            changes("UPDATE players SET lastJoin = lastJoin - INTERVAL 2 HOUR WHERE uuid = :player", player);
            tells(this.console, "ist gerade online (seit 2 Std)");
            vanishes(player);
            tells(this.guest, "ist gerade online (seit 0 Min)");
            tells(this.console, "ist gerade online (seit 2 Std)");
            // He could be seen for a moment, and a minute of that counts for everybody
            String seen = settledPlaytime();

            quits(player);
            tells(this.guest, "war zuletzt gerade eben");
            isSame(seen, this.guest.playtime());
        }
    }

    /** What the guest sees once a minute that was just counted is stored. */
    private String settledPlaytime() throws Exception {
        String seen = this.guest.playtime();
        for (int attempt = 0; attempt < SETTLE_ATTEMPTS; attempt++) {
            TimeUnit.MILLISECONDS.sleep(2 * SETTLE_MILLIS);
            String now = this.guest.playtime();
            if (now.equals(seen)) return now;
            seen = now;
        }
        return seen;
    }

    private void vanishes(TestPlayer player) throws Exception {
        player.act(() -> this.services.getVanish().toggle(player.player()));
    }

    private void joinedStored(TestPlayer player) throws Exception {
        CyberEnteServerTest.eventually(
                () -> stored(player).getLastJoin().isAfter(stored(player).getLastLeave()), "the join is not stored");
    }

    private void quits(TestPlayer player) throws Exception {
        Instant now = Instant.now().minusMillis(1);
        player.quit();
        CyberEnteServerTest.eventually(
                () -> {
                    Instant left = stored(player).getLastLeave();
                    return left != null && left.isAfter(now);
                },
                "the quit is not stored");
        // The other writes of the quit are on their way at the same time
        TimeUnit.MILLISECONDS.sleep(SETTLE_MILLIS);
    }

    private SQLPlayer stored(TestPlayer player) throws Exception {
        return CyberEnteServerTest.await(this.players.getPlayer(player.id()))
                .orElseGet(() -> new SQLPlayer(player.id().toString(), NAME));
    }

    private VanishState state(TestPlayer player) throws Exception {
        return CyberEnteServerTest.await(this.services.getVanishTables().of(player.id()))
                .state();
    }

    /** Moves times into the past, so that a wrong one is not "just now" as well. */
    private void changes(String sql, TestPlayer player) throws Exception {
        int changed = CyberEnteServerTest.await(this.players.supplyAsync(
                "change a time",
                session -> session.createNativeMutationQuery(sql)
                        .setParameter("player", player.id().toString())
                        .executeUpdate()));
        CyberEnteServerTest.isTrue(changed == 1, changed + " lines changed");
    }

    private static void tells(Viewer viewer, String expected) throws Exception {
        String seen = viewer.seen();
        CyberEnteServerTest.isTrue(seen.contains(expected), "\"" + seen + "\" instead of " + expected);
    }

    private static void isSame(String before, String after) {
        CyberEnteServerTest.isTrue(
                before.equals(after), "the guest sees that he played: " + before + " and later " + after);
    }
}
