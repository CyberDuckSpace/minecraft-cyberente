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
package de.datenente.cyberente.commands.help;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import de.datenente.cyberente.commands.brigadier.Nodes;
import de.datenente.cyberente.commands.brigadier.TreeCommand;
import de.datenente.cyberente.messages.ChatList;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.quickmenu.HelpMenu;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** {@code /help [plugin]}: the commands of our plugins, by plugin. The list of Minecraft is {@code /minecraft:help}. */
public final class PluginHelpCommand extends Command implements TreeCommand {

    private final HelpIndex index;
    private final HelpMenu menu;
    private final Messages messages;
    private final CommandList list;

    public PluginHelpCommand(HelpIndex index, HelpMenu menu, Messages messages) {
        super("help", messages.raw("command.help.description"), messages.raw("command.help.plugin-usage"), List.of());
        this.setPermission("cyberente.help");
        this.index = index;
        this.menu = menu;
        this.messages = messages;
        this.list = new CommandList(messages);
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        Optional<HelpPlugin> plugin = args.length == 0 ? Optional.empty() : HelpPlugin.find(args[0]);
        if (args.length > 1 || args.length > 0 && plugin.isEmpty()) {
            this.messages.send(sender, "common.usage", this.getUsage());
        } else if (sender instanceof Player player) {
            plugin.ifPresentOrElse(chosen -> this.menu.plugin(player, chosen), () -> this.menu.plugins(player));
        } else {
            plugin.ifPresentOrElse(
                    chosen -> this.list.send(sender, chosen.title(), this.index.lines(chosen, sender)),
                    () -> overview(sender));
        }
        return true;
    }

    private void overview(CommandSender sender) {
        sender.sendMessage(new ChatList(this.messages).title(this.messages.text("help.plugins-title")));
        for (HelpPlugin plugin : HelpPlugin.values()) {
            int commands = this.index.lines(plugin, sender).size();
            if (commands > 0) this.messages.send(sender, "help.console.plugin", plugin.id(), commands);
        }
        this.messages.send(sender, "help.console.guides");
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {
        nodes.choices(
                root, Arrays.stream(HelpPlugin.values()).map(HelpPlugin::id).toList(), null);
    }
}
