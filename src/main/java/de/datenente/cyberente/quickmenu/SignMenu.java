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
package de.datenente.cyberente.quickmenu;

import de.datenente.cyberente.commands.SignCommand;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuAnswers;
import de.datenente.cyberente.menu.MenuEntry;
import de.datenente.cyberente.menu.MenuInput;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

/** The sign part of the {@link QuickMenu}: edits the looked-at sign. Call on the player's thread. */
final class SignMenu {

    /** Number of sign lines. */
    static final int SIGN_LINES = 4;

    private static final String LINE = "line";
    private static final String FROM = "from";
    private static final String TO = "to";

    private final Menus menus;
    private final Messages messages;
    private final SignCommand signCommand;

    /** Opens the main menu. */
    private final Consumer<Player> back;

    SignMenu(Menus menus, Messages messages, SignCommand signCommand, Consumer<Player> back) {
        this.menus = menus;
        this.messages = messages;
        this.signCommand = signCommand;
        this.back = back;
    }

    void signMenu(Player player) {
        // Reads the looked-at sign here, on the player's thread; null = message already sent
        List<String> lines = this.signCommand.editableLines(player);
        if (lines == null) return;
        Menu.Builder menu = Menu.list(this.messages.text("menu.sign.title"))
                .text(this.messages.text("menu.sign.hint"))
                .back(this.back);
        for (int i = 0; i < SIGN_LINES; i++) {
            menu.input(new MenuInput.Text(
                    LINE + i,
                    this.messages.text("menu.sign.line", i + 1),
                    i < lines.size() ? lines.get(i) : "",
                    SignCommand.MAX_LINE_LENGTH));
        }
        // Every button but paste takes over the typed text first: on Bedrock the buttons are a choice
        // in the same form as the inputs, the text would otherwise be lost
        menu.button(button(
                        "menu.sign.save",
                        Material.LIME_DYE,
                        (clicker, answers) -> this.signCommand.setLines(clicker, typedLines(answers))))
                .button(button(
                        "menu.sign.gradient",
                        Material.MAGENTA_DYE,
                        (clicker, answers) -> gradientMenu(clicker, typedLines(answers))))
                .button(button(
                        "menu.sign.clear",
                        Material.SHEARS,
                        (clicker, answers) -> typedThen(clicker, typedLines(answers), "sign clear")))
                .button(button(
                        "menu.sign.copy",
                        Material.WRITABLE_BOOK,
                        (clicker, answers) -> typedThen(clicker, typedLines(answers), "sign copy")))
                .button(button(
                        "menu.sign.paste", Material.BOOK, (clicker, answers) -> clicker.performCommand("sign paste")));
        this.menus.show(player, menu.build());
    }

    private MenuEntry button(String key, Material icon, BiConsumer<Player, MenuAnswers> onClick) {
        return MenuEntry.withAnswers(this.messages.text(key), icon, onClick);
    }

    /** The four sign lines as typed in the sign menu. */
    static List<String> typedLines(MenuAnswers answers) {
        return IntStream.range(0, SIGN_LINES)
                .mapToObj(line -> answers.text(LINE + line).orElse(""))
                .toList();
    }

    /** Writes the typed lines to the sign, then runs the command on it. */
    private void typedThen(Player player, List<String> lines, String command) {
        if (this.signCommand.prepareLines(player, lines)) player.performCommand(command);
    }

    /** @param lines the text typed in the sign menu, the gradient goes over it */
    private void gradientMenu(Player player, List<String> lines) {
        this.menus.show(
                player,
                Menu.list(this.messages.text("menu.sign.gradient"))
                        .input(colorInput(FROM, this.messages.text("menu.sign.from")))
                        .input(colorInput(TO, this.messages.text("menu.sign.to")))
                        .button(button("menu.sign.apply", Material.LIME_DYE, (clicker, answers) -> {
                            Optional<String> from = answers.text(FROM);
                            Optional<String> to = answers.text(TO);
                            if (from.isEmpty() || to.isEmpty()) return;
                            typedThen(clicker, lines, "sign gradient " + from.get() + " " + to.get());
                        }))
                        .back(this.back)
                        .build());
    }

    private static MenuInput colorInput(String key, Component label) {
        List<MenuInput.Option> colors = NamedTextColor.NAMES.keys().stream()
                .sorted()
                .map(color -> new MenuInput.Option(color, Component.text(color, NamedTextColor.NAMES.value(color))))
                .toList();
        return new MenuInput.Choice(key, label, colors, colors.getFirst().id());
    }
}
