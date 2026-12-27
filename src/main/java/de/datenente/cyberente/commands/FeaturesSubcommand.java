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
package de.datenente.cyberente.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.features.Feature;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.switches.SwitchCommands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import org.bukkit.command.CommandSender;

/** {@code /cyberente features [enable|disable <feature>]}: lists the {@link Feature}s and switches them. */
final class FeaturesSubcommand {

    static final String NAME = "features";
    static final String PERMISSION = "cyberente.features";

    private final SwitchCommands<Feature> switches;
    private final Messages messages;

    FeaturesSubcommand(SwitchCommands<Feature> switches, Messages messages) {
        this.switches = switches;
        this.messages = messages;
    }

    /** @param args all arguments of {@code /cyberente}, the first is {@link #NAME} */
    void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            this.messages.send(sender, "common.no-permission");
            return;
        }
        this.switches.execute(sender, Arrays.asList(args).subList(1, args.length));
    }

    LiteralArgumentBuilder<CommandSourceStack> node(Nodes nodes) {
        LiteralArgumentBuilder<CommandSourceStack> node = nodes.literal(NAME, PERMISSION);
        this.switches.arguments(node, nodes);
        return node;
    }
}
