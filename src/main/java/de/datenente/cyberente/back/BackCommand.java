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
package de.datenente.cyberente.back;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.back.LastPlaces.LastPlace;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.commands.teleport.TeleportWarmup;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.Arrival;
import de.datenente.cyberente.switches.Switches;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * {@code /back}: to the place before the last teleport or to that of the last death, whichever was later, after a countdown
 * ({@link TeleportWarmup}).
 */
public final class BackCommand extends Command implements TreeCommand {

    private final Messages messages;
    private final Switches<Feature> features;
    private final Teleports teleports;
    private final Arrival arrival;
    private final TeleportWarmup warmup;
    private final int warmupSeconds;

    /** @param warmupSeconds the countdown of {@code /spawn} */
    public BackCommand(
            Messages messages,
            Switches<Feature> features,
            Teleports teleports,
            Arrival arrival,
            TeleportWarmup warmup,
            int warmupSeconds) {
        super("back", messages.raw("command.back.description"), messages.raw("command.back.usage"), List.of());
        // One of them is enough
        this.setPermission(
                Arrays.stream(BackKind.values()).map(BackKind::permission).collect(Collectors.joining(";")));
        this.messages = messages;
        this.features = features;
        this.teleports = teleports;
        this.arrival = arrival;
        this.warmup = warmup;
        this.warmupSeconds = warmupSeconds;
    }

    /** Whether there is the command: one kind is enough. */
    public boolean isEnabled() {
        return Arrays.stream(BackKind.values()).anyMatch(kind -> this.features.isOn(kind.feature()));
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (!(sender instanceof Player player)) {
            this.messages.send(sender, "common.player-only");
            return true;
        }
        if (place(player).isEmpty()) {
            this.messages.send(player, "back.none");
            return true;
        }
        this.warmup.start(player, TeleportWarmup.secondsFor(player, this.warmupSeconds), null, this::depart);
        return true;
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {}

    private Optional<LastPlace> place(Player player) {
        return this.teleports
                .places()
                .latest(
                        player.getUniqueId(),
                        kind -> this.features.isOn(kind.feature()) && player.hasPermission(kind.permission()));
    }

    private void depart(Player player) {
        Optional<LastPlace> last = place(player);
        Optional<Location> place = last.flatMap(found -> found.place().location());
        // Its world may be gone meanwhile
        if (place.isEmpty()) {
            this.messages.send(player, "back.none");
            return;
        }
        this.arrival.find(
                player, place.get(), Arrival.Search.ALSO_BELOW, free -> arrive(player, last.orElseThrow(), free));
    }

    private void arrive(Player player, LastPlace last, Optional<Location> free) {
        if (free.isEmpty()) {
            this.messages.send(player, "back.blocked");
            return;
        }
        this.teleports.start(player, free.get()).thenAccept(moved -> {
            if (!moved) return;
            this.teleports.places().used(player.getUniqueId(), last);
            this.arrival.tell(player, last.kind().arrivedKey());
        });
    }
}
