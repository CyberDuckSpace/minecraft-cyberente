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

import de.datenente.cyberente.staff.Vanish;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * Who is online as a viewer may know it: a vanished player looks offline to everybody who does not see him in the world
 * ({@link Vanish#hiddenFrom}). Thread-safe.
 */
public final class Presence {

    private final Vanish vanish;
    private final Function<UUID, @Nullable Player> online;

    /** @param online the online player with this id, or null ({@code Bukkit::getPlayer}) */
    public Presence(Vanish vanish, Function<UUID, @Nullable Player> online) {
        this.vanish = vanish;
        this.online = online;
    }

    /** The subject if he is online and the viewer may know it. */
    public Optional<Player> online(CommandSender viewer, UUID subject) {
        Player player = this.online.apply(subject);
        if (player == null || this.vanish.hiddenFrom(viewer, subject)) return Optional.empty();
        return Optional.of(player);
    }

    /** Whether the subject is vanished; only worth a mark for viewers who see him. */
    public boolean isVanished(UUID subject) {
        return this.vanish.isVanished(subject);
    }

    /** When a subject who is offline for the viewer was last seen; for a vanished one, when he vanished. */
    public Optional<LastSeen> lastSeen(UUID subject, @Nullable Instant lastJoin, @Nullable Instant lastLeave) {
        if (this.online.apply(subject) != null && this.vanish.isVanished(subject)) {
            return LastSeen.vanished(this.vanish.vanishedAt(subject).orElse(null), lastLeave);
        }
        return LastSeen.offline(lastJoin, lastLeave);
    }

    /** How many of the players the viewer may know as online. */
    public long count(CommandSender viewer, Collection<? extends Player> players) {
        return players.stream()
                .filter(player -> !this.vanish.hiddenFrom(viewer, player.getUniqueId()))
                .count();
    }
}
