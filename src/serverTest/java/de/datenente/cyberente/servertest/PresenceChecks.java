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
import de.datenente.cyberente.commands.stats.InfoCommand;
import de.datenente.cyberente.commands.stats.SeenCommand;
import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.staff.Vanish;
import de.datenente.cyberente.stats.Presence;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.kyori.adventure.text.Component;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/** {@code /seen} and {@code /info} with a vanished player: offline for others, the truth for vanished players. */
final class PresenceChecks {

    private static final String HIDDEN = "Hidden_Hugo";

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;

    PresenceChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
    }

    /** A player online for the commands, with everything he is told. */
    private final class Online {

        private final FakePlayer fake = new FakePlayer(PresenceChecks.this.test);
        private final List<String> told = new CopyOnWriteArrayList<>();

        private Online(String name, World world) {
            this.fake.answer("getName", args -> name);
            this.fake.answer("sendMessage", args -> {
                if (args[0] instanceof Component text) this.told.add(FakePlayer.plain(text));
                return null;
            });
            this.fake.answer("getWorld", args -> world);
            this.fake.answer("getLocation", args -> world.getSpawnLocation());
            this.fake.answer("getPing", args -> 0);
            for (String method : List.of("setGlowing", "setCollidable", "setAffectsSpawning", "setSleepingIgnored")) {
                this.fake.answer(method, args -> null);
            }
        }

        private UUID id() {
            return this.fake.player().getUniqueId();
        }

        /** Runs the command and waits for the answer; all lines in one text. */
        private String asks(Command command, int lines) throws Exception {
            this.told.clear();
            PresenceChecks.this.test.onServer(
                    () -> command.execute(this.fake.player(), command.getName(), new String[] {HIDDEN}));
            CyberEnteServerTest.eventually(() -> this.told.size() >= lines, "no answer to /" + command.getName());
            return String.join("\n", this.told);
        }
    }

    void run() {
        this.test.check("/seen and /info: a vanished player looks offline to others", this::hidesVanished);
    }

    private void hidesVanished() throws Exception {
        World world = this.test.onServer(() -> this.test.getServer().getWorlds().getFirst());
        Online hidden = new Online(HIDDEN, world);
        Online guest = new Online("Guest_Gina", world);
        Online staff = new Online("Staff_Stan", world);
        CyberEnteCore core = this.services.getCore();
        CyberEnteServerTest.await(core.getDatabases().getPlayerDatabase().createOrUpdate(hidden.id(), HIDDEN));

        Map<UUID, Player> online = Map.of(
                hidden.id(), hidden.fake.player(),
                guest.id(), guest.fake.player(),
                staff.id(), staff.fake.player());
        Vanish vanish = this.services.getVanish();
        Presence presence = new Presence(vanish, online::get);
        SeenCommand seen = seen(this.services, presence);
        InfoCommand info = info(this.services, presence);

        String visible = guest.asks(seen, 1);
        CyberEnteServerTest.isTrue(visible.contains("ist gerade online"), "not online before: " + visible);
        toggle(vanish, hidden, staff);
        try {
            String guestSeen = guest.asks(seen, 1);
            CyberEnteServerTest.isTrue(guestSeen.contains("war zuletzt"), "the guest sees: " + guestSeen);
            String guestInfo = guest.asks(info, 4);
            CyberEnteServerTest.isTrue(
                    guestInfo.contains("(offline)")
                            && guestInfo.contains("Zuletzt online")
                            && !guestInfo.contains("Welt"),
                    "the guest sees: " + guestInfo);
            String staffSeen = staff.asks(seen, 1);
            CyberEnteServerTest.isTrue(
                    staffSeen.contains("ist gerade online") && staffSeen.contains("unsichtbar"),
                    "the vanished staff sees: " + staffSeen);
            String staffInfo = staff.asks(info, 6);
            CyberEnteServerTest.isTrue(
                    staffInfo.contains("(online)") && staffInfo.contains("unsichtbar"),
                    "the vanished staff sees: " + staffInfo);
        } finally {
            toggle(vanish, hidden, staff);
        }
    }

    static SeenCommand seen(CyberEnteServices services, Presence presence) {
        return new SeenCommand(
                services.getCore().getDatabases().getPlayerDatabase(),
                services.getVanishTables(),
                presence,
                services.getTaskScheduler(),
                services.getAfkDetector(),
                services.getMessages());
    }

    static InfoCommand info(CyberEnteServices services, Presence presence) {
        CyberEnteCore core = services.getCore();
        return new InfoCommand(
                JavaPlugin.getPlugin(CyberEnte.class),
                core.getDatabases(),
                services.getVanishTables(),
                services.getTaskScheduler(),
                core.getPlatform(),
                services.getAfkDetector(),
                core.getBedrockPlayers(),
                presence,
                services.getMessages());
    }

    private void toggle(Vanish vanish, Online... players) throws Exception {
        this.test.onServer(() -> {
            for (Online player : players) vanish.toggle(player.fake.player());
            return null;
        });
    }
}
