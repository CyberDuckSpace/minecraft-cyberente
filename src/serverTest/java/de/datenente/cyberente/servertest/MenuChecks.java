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
package de.datenente.cyberente.servertest;

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.menu.MenuStyle;
import java.util.List;
import org.bukkit.command.Command;

/** The quick menu and the switches in all styles, with a player without a client. */
final class MenuChecks {

    private static final String SETTINGS = "Einstellungen";
    private static final String SWITCH = "trash";
    private static final String BLINDNESS = "Kurz blind beim Reisen";

    /** Many switches come in groups. */
    private static final String GROUP = "Spieler";

    private final CyberEnteServerTest test;
    private final CyberEnteServices services;

    MenuChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.services = services;
    }

    void run() {
        this.test.check("the quick menu is a dialog, a chest or in the chat", this::showsTheQuickMenu);
        this.test.check("the homes are a menu and lead back", this::showsTheHomes);
        this.test.check("the settings are in the quick menu and lead back", this::opensTheSettings);
        this.test.check("the blindness of travels can be switched off", this::switchesBlindness);
        this.test.check("the help is a menu and shows what to type", this::showsTheHelp);
        this.test.check("the switches come again after a click in the chat", this::switchesInTheChat);
        this.test.check("the switches come again after a click in a chest", this::switchesInAChest);
    }

    private FakePlayer player(MenuStyle style) throws Exception {
        FakePlayer player = new FakePlayer(this.test);
        style.save(player.player());
        return player;
    }

    private void menu(FakePlayer player) throws Exception {
        this.test.onServer(() -> {
            this.services.getQuickMenu().open(player.player());
            return true;
        });
    }

    private void features(FakePlayer player) throws Exception {
        Command root = this.services.getRootCommand();
        this.test.onServer(() -> root.execute(player.player(), "cyberente", new String[] {"features"}));
    }

    private void showsTheQuickMenu() throws Exception {
        FakePlayer dialog = player(MenuStyle.DIALOG);
        menu(dialog);
        CyberEnteServerTest.isTrue(dialog.dialogs() == 1, "no dialog");
        FakePlayer chest = player(MenuStyle.CHEST);
        menu(chest);
        CyberEnteServerTest.isTrue(chest.chest().contains("Homes") && chest.dialogs() == 0, chest.chest());
        FakePlayer chat = player(MenuStyle.CHAT);
        menu(chat);
        CyberEnteServerTest.isTrue(chat.lastMessage().contains("Homes") && chat.dialogs() == 0, chat.lastMessage());
        chat.click(chat.line("Statistiken"));
        CyberEnteServerTest.eventually(() -> chat.lastMessage().contains("Spielzeit"), "no submenu");
        chat.click(chat.line("Zurück"));
        CyberEnteServerTest.eventually(() -> chat.lastMessage().contains("Homes"), "no way back");
    }

    private void showsTheHomes() throws Exception {
        FakePlayer player = player(MenuStyle.CHAT);
        menu(player);
        player.click(player.line("Homes"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Neues Home hier setzen"), "no homes");
        player.click(player.line("Zurück"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Statistiken"), "no way back");
    }

    private void opensTheSettings() throws Exception {
        FakePlayer player = player(MenuStyle.CHAT);
        menu(player);
        player.click(player.line(SETTINGS));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Art der Menüs: Chat"), "no settings");
        player.click(player.line("Zurück"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Homes"), "no way back");
    }

    /** Only while the admin has it on. */
    private void switchesBlindness() throws Exception {
        FakePlayer player = player(MenuStyle.CHAT);
        openSettings(player);
        CyberEnteServerTest.isTrue(!player.lastMessage().contains(BLINDNESS), "there without the feature");
        this.test.answer("cyberente features enable blindness");
        try {
            openSettings(player);
            CyberEnteServerTest.isTrue(
                    player.lastMessage().contains(BLINDNESS + ": nicht eingestellt"), player.lastMessage());
            for (String choice : List.of("aus", "an")) {
                player.click(player.line(BLINDNESS));
                CyberEnteServerTest.eventually(() -> !player.lastMessage().contains(BLINDNESS + ": "), "no choice");
                // Behind the picture; "an" alone is also in "Standard"
                player.click(player.line("] " + choice));
                CyberEnteServerTest.eventually(
                        () -> player.lastMessage().contains(BLINDNESS + ": " + choice), "not " + choice);
            }
        } finally {
            this.test.answer("cyberente features disable blindness");
        }
    }

    private void openSettings(FakePlayer player) throws Exception {
        menu(player);
        player.click(player.line(SETTINGS));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Art der Menüs: Chat"), "no settings");
    }

    private void showsTheHelp() throws Exception {
        FakePlayer player = player(MenuStyle.CHAT);
        Command root = this.services.getRootCommand();
        this.test.onServer(() -> root.execute(player.player(), "cyberente", new String[] {"help"}));
        CyberEnteServerTest.isTrue(player.lastMessage().contains("Reisen"), player.lastMessage());
        player.click(player.line("Reisen"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("Teleportieren"), "no guides");
        player.click(player.line("Alle Befehle"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains("/home"), "no commands");
        player.click(player.line("/home"));
        CyberEnteServerTest.eventually(() -> player.lastMessage().startsWith("/home"), "not what to type");
    }

    private void switchesInTheChat() throws Exception {
        FakePlayer player = player(MenuStyle.CHAT);
        features(player);
        player.click(player.line(GROUP));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains(SWITCH + ": an"), "not in its group");
        player.click(player.line(SWITCH));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains(SWITCH + ": aus"), "not off");
        player.click(player.line(SWITCH));
        CyberEnteServerTest.eventually(() -> player.lastMessage().contains(SWITCH + ": an"), "not on again");
        CyberEnteServerTest.isTrue(player.dialogs() == 0, "a dialog");
    }

    private void switchesInAChest() throws Exception {
        FakePlayer player = player(MenuStyle.CHEST);
        features(player);
        this.test.onServer(() -> {
            player.clickItem(GROUP);
            return true;
        });
        CyberEnteServerTest.eventually(() -> player.chest().contains(SWITCH + ": an"), "not in its group");
        for (String state : new String[] {": aus", ": an"}) {
            this.test.onServer(() -> {
                player.clickItem(SWITCH);
                return true;
            });
            CyberEnteServerTest.eventually(() -> player.chest().contains(SWITCH + state), "not switched");
        }
    }
}
