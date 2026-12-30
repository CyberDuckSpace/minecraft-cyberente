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

import de.datenente.cyberente.hibernate.DataOf;
import de.datenente.cyberente.hibernate.Scoped;
import de.datenente.cyberente.hibernate.SharedColumns;
import de.datenente.cyberente.serverdata.DataKind;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDateTime;

/** A player and what he decided. Only describes the table, {@link FriendTables} reads and writes it; the row is his lock. */
@Entity
@DataOf(DataKind.FRIENDS)
@Table(name = "friend_players")
@IdClass(SQLFriendPlayer.Key.class)
public class SQLFriendPlayer implements Scoped {

    /** {@link Scoped}: server or group the friends belong to (ADR-074). */
    @Id
    @Column(length = Scoped.LENGTH)
    String scope;

    @Id
    @Column(columnDefinition = SharedColumns.UUID)
    String playerUuid;

    @Column(nullable = false, length = SharedColumns.NAME_LENGTH)
    String name;

    /** Since when he has the name. */
    @Column(nullable = false, columnDefinition = SharedColumns.TIME)
    LocalDateTime named;

    /** Names of every {@link FriendSetting} that is off. */
    @Column(nullable = false)
    String switchedOff;

    /** Where his friends think he is; empty = offline. */
    @Column(nullable = false, length = SharedColumns.NAME_LENGTH)
    String server;

    /** When he last left a server; he has seen all requests from before. */
    @Column(columnDefinition = SharedColumns.TIME)
    LocalDateTime leftAt;

    /** Both columns together. */
    public record Key(String scope, String playerUuid) implements Serializable {}
}
