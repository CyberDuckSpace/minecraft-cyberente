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

import de.datenente.cyberente.CyberEnte;
import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.friends.FriendActions;
import de.datenente.cyberente.friends.FriendAnswer;
import de.datenente.cyberente.friends.FriendListener;
import de.datenente.cyberente.friends.FriendSetting;
import de.datenente.cyberente.friends.Friends;
import de.datenente.cyberente.hibernate.PluginDatabase;
import de.datenente.cyberente.menu.MenuStyle;
import de.datenente.cyberente.network.Network;
import de.datenente.cyberente.network.NetworkSettings;
import de.datenente.cyberente.network.Person;
import de.datenente.cyberente.network.ServerAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import org.bukkit.command.Command;

/** Friends of players who are not there, on two servers: the second one is a second {@link Friends} on the same database. */
final class FriendChecks {

    private static final int ROUNDS = 10;

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;
    private final CyberEnteCore core;
    private final Friends friends;
    private final FriendActions actions;
    private final PluginDatabase database;
    private final Command command;
    private final List<String> heard = new CopyOnWriteArrayList<>();
    private Friends second;

    FriendChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
        this.core = services.getCore();
        this.friends = services.getFriends().orElseThrow();
        this.actions = this.friends.actions();
        this.database =
                this.core.getDatabases().openShared(this.core.getCoreConfig().getSharedDatabase(), test);
        this.command = this.friends.getCommands().getFirst();
        this.friends.addListener(new FriendListener() {
            @Override
            public void added(Person one, Person other) {
                FriendChecks.this.heard.add("added " + names(one, other));
            }

            @Override
            public void removed(Person one, Person other) {
                FriendChecks.this.heard.add("removed " + names(one, other));
            }
        });
    }

    private static String names(Person one, Person other) {
        return String.join(
                " ", List.of(one.name(), other.name()).stream().sorted().toList());
    }

    static void failsWithoutDatabase(CyberEnteServerTest test, CyberEnteServices services) throws Exception {
        Friends friends = services.getFriends().orElseThrow();
        CyberEnteServerTest.isTrue(!friends.isReady(), "ready without a database");
        FakePlayer player = new FakePlayer(test);
        for (String[] args : List.of(new String[0], new String[] {"list"}, new String[] {"add", "Lea"})) {
            test.onServer(() -> friends.getCommands().getFirst().execute(player.player(), "friend", args));
            CyberEnteServerTest.isTrue(player.lastMessage().contains("Datenbank"), player.lastMessage());
        }
    }

    void run() {
        this.test.check("friends are ready", () -> CyberEnteServerTest.eventually(this.friends::isReady, "not ready"));
        this.test.check("/friend and /friends are there", () -> {
            for (String name : List.of("friend", "friends")) {
                CyberEnteServerTest.isTrue(
                        this.test.getServer().getCommandMap().getCommand(name) != null, "no /" + name);
            }
        });
        this.second = server("second");
        this.test.check("ask, accept, deny, cancel and remove", this::livesItsLife);
        this.test.check("friends hear of the other server", this::hearsTheOtherServer);
        this.test.check("two servers that ask at once make one friendship", this::asksAtOnce);
        this.test.check("only one of accept and cancel works", this::acceptsOrCancels);
        this.test.check("settings of friends count on both servers", this::keepsSettings);
        this.test.check("old requests are forgotten", this::forgetsOldRequests);
        new FriendPlayerChecks(this.test, this.core, this).run();
        this.second.stop();
    }

    /** Without its own timer: it reads after everything it does. */
    private Friends server(String name) {
        ServerAddress nowhere = new ServerAddress("", 0);
        NetworkSettings settings =
                new NetworkSettings(false, name, nowhere, nowhere, false, false, false, false, false);
        String shared = this.core.getCoreConfig().getSharedDatabase();
        Network network = new Network(
                this.core,
                settings,
                this.core.getDatabases(),
                shared,
                this.core.getTaskScheduler(),
                this.core.getMessages(),
                this.core.getMenus(),
                this.core.getBedrockPlayers(),
                this.core.getPlayerNames());
        return new Friends(
                CyberEnteServerTest.getPlugin(CyberEnte.class),
                this.core.getDatabases(),
                shared,
                network,
                this.core.getTaskScheduler(),
                this.services.getMessages(),
                this.core.getMenus(),
                this.core.getPlayerSettings(),
                this.core.getBedrockPlayers(),
                this.core.getPlayerNames());
    }

    private void livesItsLife() throws Exception {
        Person lea = person("Lea");
        Person mia = person("Mia");
        gives(FriendAnswer.SELF, this.actions.add(lea, lea));
        gives(FriendAnswer.REQUESTED, this.actions.add(lea, mia));
        gives(FriendAnswer.ALREADY_REQUESTED, this.actions.add(lea, mia));
        CyberEnteServerTest.isTrue(!this.friends.areFriends(lea.id(), mia.id()), "friends without asking");
        gives(FriendAnswer.NO_REQUEST, this.actions.accept(lea, mia.id()));
        gives(FriendAnswer.FRIENDS, this.actions.accept(mia, lea.id()));
        areFriends(this.friends, lea, mia);
        gives(FriendAnswer.ALREADY_FRIENDS, this.actions.add(mia, lea));
        CyberEnteServerTest.eventually(() -> this.heard.contains("added Lea Mia"), "heard " + this.heard);
        gives(FriendAnswer.REMOVED, this.actions.remove(mia, lea.id()));
        gives(FriendAnswer.NOT_FRIENDS, this.actions.remove(lea, mia.id()));
        CyberEnteServerTest.isTrue(
                this.friends.of(lea.id()).isEmpty() && this.friends.of(mia.id()).isEmpty(), "left over");
        CyberEnteServerTest.eventually(() -> this.heard.contains("removed Lea Mia"), "heard " + this.heard);

        gives(FriendAnswer.REQUESTED, this.actions.add(lea, mia));
        gives(FriendAnswer.DENIED, this.actions.deny(mia, lea.id()));
        gives(FriendAnswer.DENIED_BEFORE, this.actions.add(lea, mia));
        // The one who said no can change his mind
        gives(FriendAnswer.REQUESTED, this.actions.add(mia, lea));
        gives(FriendAnswer.NO_REQUEST, this.actions.cancel(lea, mia.id()));
        gives(FriendAnswer.WITHDRAWN, this.actions.cancel(mia, lea.id()));
        gives(FriendAnswer.TOO_FAST, this.actions.add(mia, lea));
        gives(FriendAnswer.NO_REQUEST, this.actions.accept(lea, mia.id()));
    }

    private void hearsTheOtherServer() throws Exception {
        Person anna = person("Anna");
        Person ben = person("Ben");
        gives(FriendAnswer.REQUESTED, this.second.actions().add(anna, ben));
        gives(FriendAnswer.FRIENDS, this.actions.accept(ben, anna.id()));
        gives(FriendAnswer.REMOVED, this.second.actions().remove(anna, ben.id()));
        CyberEnteServerTest.eventually(() -> !this.friends.areFriends(anna.id(), ben.id()), "still friends here");
        CyberEnteServerTest.eventually(() -> this.heard.contains("removed Anna Ben"), "heard " + this.heard);
        // A newer version may tell what this one does not know
        sql("INSERT INTO friend_events (kind, actorUuid, created) VALUES ('FROM_THE_FUTURE', '" + anna.id()
                + "', UTC_TIMESTAMP(3))");
        gives(FriendAnswer.REQUESTED, this.actions.add(anna, ben));
        CyberEnteServerTest.isTrue(this.friends.isReady(), "an unknown event broke the friends");
    }

    private void asksAtOnce() throws Exception {
        for (int i = 0; i < ROUNDS; i++) {
            Person lea = person("Lea");
            Person tom = person("Tom");
            CompletableFuture<FriendAnswer> first = this.actions.add(lea, tom);
            CompletableFuture<FriendAnswer> other = this.second.actions().add(tom, lea);
            List<FriendAnswer> answers = List.of(CyberEnteServerTest.await(first), CyberEnteServerTest.await(other));
            CyberEnteServerTest.isTrue(
                    answers.containsAll(List.of(FriendAnswer.REQUESTED, FriendAnswer.FRIENDS)), "got " + answers);
            areFriends(this.friends, lea, tom);
            CyberEnteServerTest.isTrue(
                    number("SELECT COUNT(*) FROM friend_relations WHERE '" + lea.id() + "' IN (firstUuid, secondUuid)")
                            == 1,
                    "not one line");
        }
    }

    private void acceptsOrCancels() throws Exception {
        for (int i = 0; i < ROUNDS; i++) {
            Person lea = person("Lea");
            Person tom = person("Tom");
            gives(FriendAnswer.REQUESTED, this.actions.add(lea, tom));
            CompletableFuture<FriendAnswer> cancelled = this.actions.cancel(lea, tom.id());
            CompletableFuture<FriendAnswer> accepted = this.second.actions().accept(tom, lea.id());
            boolean isCancelled = CyberEnteServerTest.await(cancelled).worked();
            boolean isAccepted = CyberEnteServerTest.await(accepted).worked();
            CyberEnteServerTest.isTrue(isCancelled != isAccepted, "both or none worked");
            CyberEnteServerTest.eventually(
                    () -> this.friends.areFriends(lea.id(), tom.id()) == isAccepted, "the servers do not agree");
        }
    }

    private void keepsSettings() throws Exception {
        Person lea = person("Lea");
        Person tom = person("Tom");
        CyberEnteServerTest.await(this.second.actions().set(lea, FriendSetting.REQUESTS, false));
        CyberEnteServerTest.await(this.second.actions().set(lea, FriendSetting.JUMP, false));
        gives(FriendAnswer.NOT_WANTED, this.actions.add(tom, lea));
        gives(FriendAnswer.REQUESTED, this.actions.add(lea, tom));
        CyberEnteServerTest.await(this.actions.set(lea, FriendSetting.REQUESTS, true));
        String off = text("SELECT switchedOff FROM friend_players WHERE playerUuid = '" + lea.id() + "'");
        CyberEnteServerTest.isTrue(off.equals("JUMP"), "off is " + off);
    }

    private void forgetsOldRequests() throws Exception {
        Person lea = person("Lea");
        Person tom = person("Tom");
        gives(FriendAnswer.REQUESTED, this.actions.add(lea, tom));
        sql("UPDATE friend_relations SET changed = changed - INTERVAL 31 DAY WHERE requesterUuid = '" + lea.id() + "'");
        // Tidies up when it starts
        Friends third = server("third");
        gives(FriendAnswer.REQUESTED, third.actions().add(person("Anna"), tom));
        third.stop();
        CyberEnteServerTest.isTrue(
                number("SELECT COUNT(*) FROM friend_relations WHERE requesterUuid = '" + lea.id() + "'") == 0,
                "still there");
        gives(FriendAnswer.NO_REQUEST, this.actions.accept(tom, lea.id()));
    }

    // region Helpers
    Friends friends() {
        return this.friends;
    }

    static Person person(String name) {
        return new Person(UUID.randomUUID(), name);
    }

    void befriend(Person one, Person other) throws Exception {
        gives(FriendAnswer.REQUESTED, this.actions.add(one, other));
        gives(FriendAnswer.FRIENDS, this.actions.add(other, one));
    }

    /** {@code /friend} of somebody who sees menus in the chat. */
    void execute(FakePlayer player, String... args) throws Exception {
        this.test.onServer(() -> {
            MenuStyle.CHAT.save(player.player());
            return this.command.execute(player.player(), "friend", args);
        });
    }

    static void gives(FriendAnswer expected, CompletableFuture<FriendAnswer> coming) throws Exception {
        FriendAnswer answer = CyberEnteServerTest.await(coming);
        CyberEnteServerTest.isTrue(answer == expected, "expected " + expected + ", got " + answer);
    }

    private static void areFriends(Friends friends, Person one, Person other) throws Exception {
        CyberEnteServerTest.eventually(
                () -> friends.areFriends(one.id(), other.id())
                        && friends.of(one.id()).contains(other)
                        && friends.of(other.id()).contains(one),
                "not friends in both directions");
    }

    /** All in one transaction. */
    void sql(String... statements) throws Exception {
        CyberEnteServerTest.await(this.database.supplyAsync("prepare the check", session -> {
            for (String statement : statements) {
                session.createNativeMutationQuery(statement).executeUpdate();
            }
            return null;
        }));
    }

    List<String> texts(String query) throws Exception {
        return new ArrayList<>(CyberEnteServerTest.await(this.database.supplyAsync(
                "read",
                session -> session.createNativeQuery(query, String.class).getResultList())));
    }

    private String text(String query) throws Exception {
        return texts(query).getFirst();
    }

    private long number(String query) throws Exception {
        return CyberEnteServerTest.await(this.database.supplyAsync(
                "count",
                session ->
                        ((Number) session.createNativeQuery(query, Object.class).getSingleResult()).longValue()));
    }
    // endregion
}
