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
import de.datenente.cyberente.staff.marks.MarkBoards;
import de.datenente.cyberente.staff.marks.MarkLines;
import de.datenente.cyberente.staff.marks.MarkView;
import de.datenente.cyberente.staff.marks.StaffMarks;
import de.datenente.cyberente.tablist.TabList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/** The marks of {@code /god} and {@code /vanish}: what is on the scoreboard of each player, or on Folia below the tab list. */
final class MarkChecks {

    private static final String GOD = "[God]";
    private static final String VANISH = "[Vanish]";

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;
    private final StaffMarks marks;

    /** One of the staff, a player and somebody who is marked. */
    private final Marked staff;

    private final Marked guest;
    private final Marked subject;

    MarkChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
        this.marks = new StaffMarks(services.getVanish(), services.getMessages());
        this.staff = new Marked("Staff", true);
        this.guest = new Marked("Guest", false);
        this.subject = new Marked("Subject", false);
    }

    /** A player with a scoreboard and what stands below his tab list. */
    private final class Marked {

        private final String name;
        private final FakePlayer fake = new FakePlayer(MarkChecks.this.test);
        private final AtomicReference<Scoreboard> board = new AtomicReference<>();
        private final AtomicReference<Component> footer = new AtomicReference<>(Component.empty());

        private Marked(String name, boolean staff) {
            this.name = name;
            this.fake.answer("getName", args -> name);
            this.fake.answer("hasPermission", args -> staff);
            this.fake.answer("setFireTicks", args -> null);
            this.fake.answer("playerListName", args -> {
                Component own = this.fake.listName();
                return own == null ? Component.text(name) : own;
            });
            this.fake.answer("getScoreboard", args -> this.board.get());
            this.fake.answer("setScoreboard", args -> {
                this.board.set((Scoreboard) args[0]);
                return null;
            });
            this.fake.answer("sendPlayerListHeaderAndFooter", args -> {
                this.footer.set((Component) args[1]);
                return null;
            });
        }

        /** What this player reads at a name because of the team. */
        private String reads(Marked other) {
            Team team = this.board.get().getEntryTeam(other.name);
            if (team == null) return other.name;
            return FakePlayer.plain(team.prefix()) + other.name + FakePlayer.plain(team.suffix());
        }

        private String below() {
            return FakePlayer.plain(this.footer.get());
        }
    }

    void run() {
        if (this.services.getCore().getPlatform().supportsScoreboards()) {
            this.test.check("marks: only staff sees who is a god", () -> onBoards(this::showsGods));
            this.test.check("marks: AFK and colors stay", () -> onBoards(this::keepsTheTeam));
            this.test.check("marks: names with a style have them too", () -> onBoards(this::marksStyledNames));
            this.test.check("marks: a scoreboard of a plugin is used", () -> onBoards(this::usesTheSidebar));
            this.test.check("marks: a shared scoreboard shows nothing", () -> onBoards(this::sparesSharedBoards));
            this.test.check("marks: vanished players see each other", () -> onBoards(this::showsVanished));
        } else {
            this.test.skip("marks: above the head and in the tab list", "Folia has no scoreboard teams");
            this.test.check("marks: below the tab list on Folia", this::showsLines);
        }
    }

    // region Scoreboards
    @FunctionalInterface
    private interface BoardCheck {
        void run(MarkBoards view);
    }

    private void onBoards(BoardCheck check) throws Exception {
        this.test.onServer(() -> {
            for (Marked player : List.of(this.staff, this.guest, this.subject)) player.board.set(main());
            MarkBoards view = new MarkBoards(
                    this.services.getTaskScheduler(),
                    this.services.getCore().getBedrockPlayers(),
                    this.services.getGodMode(),
                    this.marks,
                    () -> List.of(this.staff.fake.player(), this.guest.fake.player(), this.subject.fake.player()));
            view.start();
            try {
                this.services.getGodMode().toggle(this.subject.fake.player());
                view.refresh();
                check.run(view);
                view.stop();
                CyberEnteServerTest.isTrue(
                        !this.staff.reads(this.subject).contains(GOD), "marks are left after the stop");
            } finally {
                view.stop();
                if (this.services.getGodMode().isGod(this.subject.fake.player())) {
                    this.services.getGodMode().toggle(this.subject.fake.player());
                }
                for (Team team : main().getTeams()) team.unregister();
            }
            return true;
        });
    }

    private void showsGods(MarkBoards view) {
        reads(this.staff, this.subject, "Subject " + GOD);
        reads(this.staff, this.guest, "Guest");
        for (Marked other : List.of(this.guest, this.subject)) {
            reads(other, this.subject, "Subject");
            CyberEnteServerTest.isTrue(other.board.get().equals(main()), "a scoreboard of his own");
        }
        this.services.getGodMode().toggle(this.subject.fake.player());
        view.refresh();
        reads(this.staff, this.subject, "Subject");
        CyberEnteServerTest.isTrue(this.staff.board.get().equals(main()), "keeps his scoreboard");
    }

    private void keepsTheTeam(MarkBoards view) {
        Team afk = main().registerNewTeam("afk");
        afk.prefix(Component.text("[AFK] "));
        afk.color(NamedTextColor.GRAY);
        afk.addEntry("Subject");
        afk.addEntry("Guest");
        view.refresh();
        reads(this.staff, this.subject, "[AFK] Subject " + GOD);
        reads(this.staff, this.guest, "[AFK] Guest");
        reads(this.guest, this.subject, "[AFK] Subject");
        CyberEnteServerTest.isTrue(
                NamedTextColor.GRAY.equals(
                        this.staff.board.get().getEntryTeam("Subject").color()),
                "lost the color");
        afk.removeEntry("Subject");
        view.refresh();
        reads(this.staff, this.subject, "Subject " + GOD);
        afk.addEntry("Subject");
        view.refresh();
        this.services.getGodMode().toggle(this.subject.fake.player());
        view.refresh();
        reads(this.staff, this.subject, "[AFK] Subject");
    }

    private void marksStyledNames(MarkBoards view) {
        CyberEnteServerTest.isTrue(column(this.staff) == null, "a mark in two places");
        this.subject.fake.player().playerListName(Component.text("Subject", NamedTextColor.RED));
        this.subject.fake.answer("playerListName", args -> Component.text("Subject", NamedTextColor.RED));
        view.refresh();
        Objective column = column(this.staff);
        CyberEnteServerTest.isTrue(
                column != null && column.getScore("Subject").isScoreSet(), "no mark in the tab list");
        CyberEnteServerTest.isTrue(!column.getScore("Guest").isScoreSet(), "a mark for somebody else");
        CyberEnteServerTest.isTrue(column(this.guest) == null, "a guest sees it");
        this.subject.fake.answer("playerListName", args -> Component.text("Subject"));
        view.refresh();
        CyberEnteServerTest.isTrue(column(this.staff) == null, "still in two places");
    }

    private void usesTheSidebar(MarkBoards view) {
        Scoreboard sidebar = sidebar();
        this.staff.board.set(sidebar);
        view.refresh();
        CyberEnteServerTest.isTrue(this.staff.board.get().equals(sidebar), "took the sidebar away");
        reads(this.staff, this.subject, "Subject " + GOD);
        sidebar.registerNewTeam("red").addEntry("Subject");
        view.refresh();
        reads(this.staff, this.subject, "Subject");
        sidebar.getTeam("red").unregister();
        view.refresh();
        reads(this.staff, this.subject, "Subject " + GOD);
        view.stop();
        CyberEnteServerTest.isTrue(sidebar.getTeams().isEmpty(), "teams are left");
        CyberEnteServerTest.isTrue(sidebar.getObjective(DisplaySlot.SIDEBAR) != null, "no sidebar");
    }

    private void sparesSharedBoards(MarkBoards view) {
        Scoreboard shared = sidebar();
        this.staff.board.set(shared);
        this.guest.board.set(shared);
        view.refresh();
        reads(this.guest, this.subject, "Subject");
    }

    private void showsVanished(MarkBoards view) {
        for (Marked player : List.of(this.staff, this.subject)) {
            for (String method : List.of("setGlowing", "setCollidable", "setAffectsSpawning", "setSleepingIgnored")) {
                player.fake.answer(method, args -> null);
            }
        }
        this.services.getVanish().toggle(this.subject.fake.player());
        try {
            view.refresh();
            reads(this.staff, this.subject, "Subject");
            reads(this.guest, this.subject, "Subject");
            reads(this.subject, this.subject, "Subject " + VANISH);
            this.services.getVanish().toggle(this.staff.fake.player());
            view.refresh();
            reads(this.staff, this.subject, "Subject " + GOD + " " + VANISH);
            reads(this.subject, this.staff, "Staff " + VANISH);
            this.services.getVanish().toggle(this.staff.fake.player());
            view.refresh();
            reads(this.staff, this.subject, "Subject");
        } finally {
            this.services.getVanish().toggle(this.subject.fake.player());
        }
        view.refresh();
        reads(this.staff, this.subject, "Subject " + GOD);
    }

    private static Scoreboard sidebar() {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        board.registerNewObjective("side", Criteria.DUMMY, Component.text("side"))
                .setDisplaySlot(DisplaySlot.SIDEBAR);
        return board;
    }

    private static Objective column(Marked viewer) {
        return viewer.board.get().getObjective(DisplaySlot.PLAYER_LIST);
    }

    private static Scoreboard main() {
        return Bukkit.getScoreboardManager().getMainScoreboard();
    }

    private static void reads(Marked viewer, Marked other, String expected) {
        String text = viewer.reads(other);
        CyberEnteServerTest.isTrue(text.equals(expected), viewer.name + " reads " + text + ", not " + expected);
    }
    // endregion

    private void showsLines() throws Exception {
        TabList tabList = this.services.getTabList();
        MarkView view = new MarkLines(
                this.services.getTaskScheduler(),
                this.services.getGodMode(),
                this.marks,
                tabList,
                this.services.getMessages(),
                () -> List.of(this.staff.fake.player(), this.guest.fake.player(), this.subject.fake.player()));
        this.test.onServer(() -> this.services.getGodMode().toggle(this.subject.fake.player()));
        view.start();
        CyberEnteServerTest.eventually(
                () -> this.staff.below().contains("Subject " + GOD), "nothing below the tab list");
        CyberEnteServerTest.isTrue(!this.guest.below().contains(GOD), "a guest sees it");
        CyberEnteServerTest.isTrue(!this.subject.below().contains(GOD), "the god is no staff and sees it");
        this.test.onServer(() -> this.services.getGodMode().toggle(this.subject.fake.player()));
        CyberEnteServerTest.eventually(() -> !this.staff.below().contains(GOD), "still there");
        view.stop();
    }
}
