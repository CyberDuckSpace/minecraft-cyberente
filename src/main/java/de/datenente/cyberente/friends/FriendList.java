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
package de.datenente.cyberente.friends;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.network.Person;
import de.datenente.cyberente.network.ServerNames;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.kyori.adventure.text.Component;

/** The friends of a player in order and in words. On the player's thread. */
final class FriendList {

    private final FriendBook book;
    private final FriendView view;
    private final FriendControl control;
    private final Messages messages;

    FriendList(FriendBook book, FriendView view, FriendControl control, Messages messages) {
        this.book = book;
        this.view = view;
        this.control = control;
        this.messages = messages;
    }

    /** Those who are online first, then by name. */
    List<Person> friendsOf(UUID player) {
        return this.book.friendsOf(player).stream()
                .sorted(Comparator.comparing(
                        friend -> this.view.serverOf(friend.id()).isEmpty()))
                .toList();
    }

    /** Name with a mark, and the server or that he is offline. */
    Component describe(Person friend) {
        Component name = this.view.name(friend);
        return this.view
                .serverOf(friend.id())
                .map(server -> this.messages.text("friend.list.online", name, ServerNames.shown(server)))
                .orElseGet(() -> this.messages.text("friend.list.offline", name));
    }

    /** Whether the player can follow him to another server. */
    boolean canJump(Person friend) {
        Optional<String> server = this.view.serverOf(friend.id());
        return server.isPresent() && !this.control.isHere(server.get()) && this.control.allowsJump(friend);
    }
}
