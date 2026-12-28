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
package de.datenente.cyberente.switches;

import de.datenente.cyberente.menu.MenuDialogs;
import de.datenente.cyberente.menu.MenuStyle;
import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskScheduler;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * The switches as a window: one button each, and it stays open while the player clicks. Bedrock players get the same as a
 * form, others as chest or in the chat if they chose so ({@link MenuStyle}); there it comes again after each click.
 */
public final class SwitchMenu {

    /** So all switches fit on the screen without scrolling. */
    private static final int COLUMNS = 4;

    /** Pixels of a button. */
    private static final int WIDTH = 100;

    /** After this time the buttons do nothing. */
    private static final Duration LIFETIME = Duration.ofMinutes(10);

    /** What the button of a switch shows. */
    enum State {
        ON("switches.menu.on", Material.LIME_DYE),
        OFF("switches.menu.off", Material.GRAY_DYE),
        /** Switched on, but it needs another one. */
        WAITING("switches.menu.waiting", Material.ORANGE_DYE);

        private final String key;
        private final Material icon;

        State(String key, Material icon) {
            this.key = key;
            this.icon = icon;
        }
    }

    /** One switch. */
    record Item(String word, Component description, State state, Consumer<Player> onClick) {}

    private final TaskScheduler scheduler;
    private final Messages messages;
    private final BedrockPlayers bedrockPlayers;
    private final MenuDialogs dialogs;

    public SwitchMenu(TaskScheduler scheduler, Messages messages, BedrockPlayers bedrockPlayers) {
        this.scheduler = scheduler;
        this.messages = messages;
        this.bedrockPlayers = bedrockPlayers;
        this.dialogs = new MenuDialogs(scheduler, messages);
    }

    /**
     * On the player's thread.
     *
     * @param news what the last click did
     * @param others the lists of the other plugins
     */
    void show(Player player, Component title, List<Component> news, List<Item> items, List<SwitchLinks.Link> others) {
        MenuStyle style = MenuStyle.of(player);
        String hint = style == MenuStyle.CHAT ? "switches.menu.hint-chat" : "switches.menu.hint";
        List<DialogBody> body = (news.isEmpty() ? List.of(this.messages.text(hint)) : news)
                .stream().<DialogBody>map(DialogBody::plainMessage).toList();
        if (style != MenuStyle.DIALOG || this.bedrockPlayers.isBedrock(player)) {
            showSimple(player, title, body, items, others);
            return;
        }
        List<ActionButton> buttons = new ArrayList<>();
        for (Item item : items) {
            buttons.add(button(this.messages.text(item.state().key, item.word()), item.description(), item.onClick()));
        }
        for (SwitchLinks.Link other : others) {
            buttons.add(button(other(other), null, clicker -> this.dialogs.run(clicker, other.command())));
        }
        // The window stays until the next one replaces it. Closing it in between would move the mouse to the middle
        DialogBase base = DialogBase.builder(title)
                .body(body)
                .pause(false)
                .afterAction(DialogBase.DialogAfterAction.NONE)
                .build();
        DialogType type = DialogType.multiAction(buttons)
                .columns(COLUMNS)
                .exitAction(button(this.messages.text("menu.close"), null, Player::closeDialog))
                .build();
        this.dialogs.showDialog(player, base, type);
    }

    /** With the descriptions on the buttons: only the window has tooltips. */
    private void showSimple(
            Player player, Component title, List<DialogBody> body, List<Item> items, List<SwitchLinks.Link> others) {
        List<ActionButton> buttons = new ArrayList<>();
        for (Item item : items) {
            Component label = this.messages
                    .text(item.state().key, item.word())
                    .append(Component.text(" \u2013 "))
                    .append(item.description());
            buttons.add(this.dialogs.button(
                    label, item.state().icon, (clicker, view) -> item.onClick().accept(clicker)));
        }
        for (SwitchLinks.Link other : others) {
            buttons.add(this.dialogs.button(
                    other(other), Material.ARROW, (clicker, view) -> this.dialogs.run(clicker, other.command())));
        }
        this.dialogs.show(player, title, body, List.of(), buttons, MenuDialogs.COLUMNS, null);
    }

    private Component other(SwitchLinks.Link other) {
        return this.messages.text("switches.menu.other", other.title());
    }

    private ActionButton button(Component label, @Nullable Component tooltip, Consumer<Player> onClick) {
        ClickCallback.Options options =
                ClickCallback.Options.builder().uses(1).lifetime(LIFETIME).build();
        DialogAction action = DialogAction.customClick(
                (view, audience) -> {
                    if (audience instanceof Player player) {
                        this.scheduler.runOn(player, () -> onClick.accept(player), null);
                    }
                },
                options);
        return ActionButton.builder(label)
                .tooltip(tooltip)
                .width(WIDTH)
                .action(action)
                .build();
    }
}
