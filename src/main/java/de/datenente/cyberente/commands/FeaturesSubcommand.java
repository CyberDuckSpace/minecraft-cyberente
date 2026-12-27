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
import de.datenente.cyberente.root.RootPart;
import de.datenente.cyberente.switches.SwitchCommands;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;

/** {@code /cyberente features [enable|disable <feature>]}: lists the {@link Feature}s and switches them. */
public final class FeaturesSubcommand implements RootPart {

    public static final String NAME = "features";
    public static final String PERMISSION = "cyberente.features";

    private final SwitchCommands<Feature> switches;
    private final Messages messages;

    public FeaturesSubcommand(SwitchCommands<Feature> switches, Messages messages) {
        this.switches = switches;
        this.messages = messages;
    }

    @Override
    public List<String> names() {
        return List.of(NAME);
    }

    @Override
    public List<Entry> entries() {
        return List.of(new Entry(
                "cyberente features",
                PERMISSION,
                this.messages.raw("command.cyberente.features.description"),
                this.messages.raw("command.cyberente.features.usage")));
    }

    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!sender.hasPermission(PERMISSION)) {
            this.messages.send(sender, "common.no-permission");
            return;
        }
        this.switches.execute(sender, Arrays.asList(args).subList(1, args.length));
    }

    @Override
    public List<LiteralArgumentBuilder<CommandSourceStack>> nodes(Nodes nodes) {
        LiteralArgumentBuilder<CommandSourceStack> node = nodes.literal(NAME, PERMISSION);
        this.switches.arguments(node, nodes);
        return List.of(node);
    }
}
