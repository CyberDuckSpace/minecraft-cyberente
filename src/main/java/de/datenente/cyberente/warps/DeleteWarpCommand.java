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
import org.jetbrains.annotations.NotNull;

/** {@code /delwarp <name>}, also from the console. */
public final class DeleteWarpCommand extends Command {

    private final Messages messages;
    private final Warps warps;

    DeleteWarpCommand(Messages messages, Warps warps) {
        super("delwarp", messages.raw("command.delwarp.description"), messages.raw("command.delwarp.usage"), List.of());
        this.setPermission(SetWarpCommand.PERMISSION);
        this.messages = messages;
        this.warps = warps;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        if (args.length != 1) {
            this.messages.send(sender, "common.usage", this.getUsage());
            return true;
        }
        String name = args[0];
        if (this.warps.delete(name)) this.messages.send(sender, "warp.deleted", name);
        else this.messages.send(sender, this.warps.isFixed(name) ? "warp.fixed" : "warp.unknown", name);
        return true;
    }

    @Override
    public @NotNull List<String> tabComplete(
            @NotNull CommandSender sender, @NotNull String alias, @NotNull String @NotNull [] args) {
        return args.length == 1 ? Message.filter(this.warps.ownNames(), args[0]) : List.of();
    }
}
