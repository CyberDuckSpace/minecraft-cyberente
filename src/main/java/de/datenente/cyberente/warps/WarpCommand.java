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
import de.datenente.cyberente.utils.Message;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** {@code /warp}: the menu with all warps, {@code /warp <name>}: directly there. */
public final class WarpCommand extends Command {

    public static final String PERMISSION = "cyberente.warp";

    private final Messages messages;
    private final Warps warps;
    private final WarpTravel travel;
    private final WarpMenu menu;

    WarpCommand(Messages messages, Warps warps, WarpTravel travel, WarpMenu menu) {
        super("warp", messages.raw("command.warp.description"), messages.raw("command.warp.usage"), List.of());
        this.setPermission(PERMISSION);
        this.messages = messages;
        this.warps = warps;
        this.travel = travel;
        this.menu = menu;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (!(sender instanceof Player player)) {
            this.messages.send(sender, "common.player-only");
            return true;
        }
        switch (args.length) {
            case 0 -> this.menu.open(player);
            case 1 -> start(player, args[0]);
            default -> this.messages.send(sender, "common.usage", this.getUsage());
        }
        return true;
    }

    /** Hidden ones sound like those that do not exist. */
    private void start(Player player, String name) {
        if (this.warps.find(name).isPresent()
                && this.warps.findFor(player, name).isEmpty()) {
            this.messages.send(player, "warp.unknown", name);
        } else {
            this.travel.start(player, name);
        }
    }

    @Override
    public @NotNull List<String> tabComplete(
            @NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length != 1) return List.of();
        List<Warp> warps = sender instanceof Player player ? this.warps.allFor(player) : this.warps.all();
        return Message.filter(warps.stream().map(Warp::id).toList(), args[0]);
    }
}
