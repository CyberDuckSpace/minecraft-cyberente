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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.hibernate.database.HomeDatabase;
import de.datenente.cyberente.menu.Menu;
import de.datenente.cyberente.menu.MenuAnswers;
import de.datenente.cyberente.menu.Menus;
import de.datenente.cyberente.messages.Messages;
import java.util.List;
import java.util.function.Consumer;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class HomesMenuTest {

    private static final int MAX_HOMES = 5;

    private final Menus menus = mock(Menus.class);
    private final Messages messages = mock(Messages.class);
    private final HomeDatabase database = mock(HomeDatabase.class);
    private final Player player = mock(Player.class);
    private final HomesMenu menu = new HomesMenu(this.menus, this.messages, this.database, MAX_HOMES);

    @BeforeEach
    void setUp() {
        when(this.messages.text(any(), any(Object[].class))).thenReturn(Component.empty());
        when(this.database.getCachedHomeNames(any())).thenReturn(List.of("base", "farm"));
    }

    private Menu shown() {
        ArgumentCaptor<Menu> shown = ArgumentCaptor.forClass(Menu.class);
        verify(this.menus, atLeastOnce()).show(eq(this.player), shown.capture());
        return shown.getValue();
    }

    private void click(int button) {
        this.shown().buttons().get(button).onClick().accept(this.player, MenuAnswers.NONE);
    }

    @Test
    void aHomeTeleportsWithTheCommand() {
        this.menu.open(this.player, null);
        assertNull(this.shown().back());
        assertEquals(4, this.shown().buttons().size());
        verify(this.messages).text("menu.homes.count", 2, MAX_HOMES);
        this.click(1);
        verify(this.player).performCommand("home farm");
    }

    @Test
    void theWayBackStaysBehindTheOtherPages() {
        Consumer<Player> back = viewer -> {};
        this.menu.open(this.player, back);
        this.click(3);
        Consumer<Player> toHomes = this.shown().back();
        assertNotNull(toHomes);
        toHomes.accept(this.player);
        assertEquals(back, this.shown().back());
    }
}
