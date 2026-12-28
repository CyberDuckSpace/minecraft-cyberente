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

import de.datenente.cyberente.back.Teleports;
import de.datenente.cyberente.commands.teleport.TeleportWarmup;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.npc.Npcs;
import de.datenente.cyberente.places.Arrival;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.bukkit.command.Command;

/** Puts the commands and the NPC of the warps together. */
public final class WarpCommands {

    private WarpCommands() {}

    /**
     * @param warmupSeconds the countdown of {@code /spawn}
     * @param npcs gets the kind that leads to a warp
     * @param enabled whether warps are switched on
     */
    public static List<Command> create(
            Messages messages,
            Warps warps,
            WarpMenu menu,
            Teleports teleports,
            Arrival arrival,
            TeleportWarmup warmup,
            int warmupSeconds,
            Npcs npcs,
            BooleanSupplier enabled) {
        WarpTravel travel = new WarpTravel(messages, warps, teleports, arrival, warmup, warmupSeconds);
        npcs.register(new WarpNpc(messages, warps, travel, enabled));
        return List.of(
                new WarpCommand(messages, warps, travel, menu),
                new SetWarpCommand(messages, warps),
                new DeleteWarpCommand(messages, warps));
    }
}
