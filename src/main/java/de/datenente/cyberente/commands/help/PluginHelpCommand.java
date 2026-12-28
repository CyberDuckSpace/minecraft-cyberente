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
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.quickmenu.HelpMenu;
import de.datenente.cyberente.utils.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/** {@code /help [plugin] [page]}: the commands of our plugins, by plugin. The list of Minecraft is {@code /minecraft:help}. */
public final class PluginHelpCommand extends Command implements TreeCommand {

    private static final int MAX_WORDS = 2;

    private final HelpIndex index;
    private final HelpMenu menu;
    private final BedrockPlayers bedrockPlayers;
    private final Messages messages;
    private final CommandList list;

    public PluginHelpCommand(HelpIndex index, HelpMenu menu, BedrockPlayers bedrockPlayers, Messages messages) {
        super("help", messages.raw("command.help.description"), messages.raw("command.help.usage"), List.of());
        this.setPermission("cyberente.help");
        this.index = index;
        this.menu = menu;
        this.bedrockPlayers = bedrockPlayers;
        this.messages = messages;
        this.list = new CommandList(messages, "/help");
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String @NotNull [] args) {
        if (!this.testPermission(sender)) return true;
        Player bedrockPlayer = sender instanceof Player player && this.bedrockPlayers.isBedrock(player) ? player : null;
        Optional<HelpPlugin> plugin = args.length == 0 ? Optional.empty() : HelpPlugin.find(args[0]);
        if (args.length > MAX_WORDS || args.length > 0 && plugin.isEmpty()) {
            this.messages.send(sender, "common.usage", this.getUsage());
        } else if (bedrockPlayer != null) {
            plugin.ifPresentOrElse(
                    chosen -> this.menu.plugin(bedrockPlayer, chosen), () -> this.menu.plugins(bedrockPlayer));
        } else if (plugin.isEmpty()) {
            overview(sender);
        } else {
            this.list.send(
                    sender,
                    plugin.get().id(),
                    plugin.get().title(),
                    this.index.lines(plugin.get(), sender),
                    args.length == MAX_WORDS ? CommandList.page(args[1]).orElse(1) : 1);
            this.messages.send(sender, "help.back-to-plugins");
        }
        return true;
    }

    private void overview(CommandSender sender) {
        ChatList look = new ChatList(this.messages);
        sender.sendMessage(look.title(this.messages.text("help.plugins-title")));
        String template = this.messages.raw("help.plugin-line");
        for (HelpPlugin plugin : HelpPlugin.values()) {
            int commands = this.index.lines(plugin, sender).size();
            if (commands == 0) continue;
            // Ids are fixed words, so they may go into the raw click argument
            sender.sendMessage(look.row(
                    Message.text(template.replace(CommandList.PART_TOKEN, plugin.id()), plugin.title(), commands)));
        }
        this.messages.send(sender, "help.to-guides");
    }

    @Override
    public void arguments(LiteralArgumentBuilder<CommandSourceStack> root, Nodes nodes) {
        nodes.choices(
                root,
                Arrays.stream(HelpPlugin.values()).map(HelpPlugin::id).toList(),
                nodes.integer("seite", 1, Integer.MAX_VALUE));
    }
}
