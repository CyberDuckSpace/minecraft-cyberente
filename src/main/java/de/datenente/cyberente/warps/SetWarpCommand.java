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
package de.datenente.cyberente.warps;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.places.SafePlace;
import de.datenente.cyberente.utils.Message;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** {@code /setwarp <name> [item]}: creates a warp at the position of the sender or moves it there. */
public final class SetWarpCommand extends Command {

    /** Also for {@code /delwarp}. */
    static final String PERMISSION = "cyberente.warp.manage";

    private final Messages messages;
    private final Warps warps;

    SetWarpCommand(Messages messages, Warps warps) {
        super("setwarp", messages.raw("command.setwarp.description"), messages.raw("command.setwarp.usage"), List.of());
        this.setPermission(PERMISSION);
        this.messages = messages;
        this.warps = warps;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (!(sender instanceof Player player)) {
            this.messages.send(sender, "common.player-only");
            return true;
        }
        if (args.length < 1 || args.length > 2) {
            this.messages.send(sender, "common.usage", this.getUsage());
            return true;
        }
        String name = args[0];
        Material icon = args.length == 2 ? Warps.icon(args[1]).orElse(null) : null;
        if (args.length == 2 && icon == null) this.messages.send(player, "warp.unknown-item", args[1]);
        else set(player, name, icon);
        return true;
    }

    private void set(Player player, String name, Material icon) {
        Location place = player.getLocation();
        if (!Warps.isValidName(name)) {
            this.messages.send(player, "warp.invalid-name");
        } else if (this.warps.isFixed(name)) {
            this.messages.send(player, "warp.fixed", name);
        } else if (!SafePlace.isSafe(place)) {
            this.messages.send(player, "warp.unsafe");
        } else {
            this.warps.set(name, place, icon);
            this.messages.send(player, "warp.saved", Warps.normalize(name));
        }
    }

    @Override
    public @NotNull List<String> tabComplete(
            @NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        return switch (args.length) {
            case 1 -> Message.filter(this.warps.ownNames(), args[0]);
            case 2 -> Message.filter(Items.NAMES, args[1]);
            default -> List.of();
        };
    }

    /** Collected with the first suggestion. */
    private static final class Items {
        static final List<String> NAMES = Arrays.stream(Material.values())
                .filter(material -> !material.isLegacy() && material.isItem() && !material.isAir())
                .map(material -> material.getKey().getKey())
                .sorted()
                .toList();
    }
}
