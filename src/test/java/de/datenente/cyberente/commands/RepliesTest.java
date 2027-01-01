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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

class RepliesTest {

    private final TaskScheduler scheduler = mock();
    private final Messages messages = mock();
    private final Player player = mock();
    private final CommandSender console = mock();

    @Test
    void aPlayerIsAnsweredInTheOwnRegionAndTheConsoleInTheGlobalOne() {
        Runnable task = () -> {};
        Replies.run(this.scheduler, this.player, task);
        verify(this.scheduler).runOn(this.player, task, null);
        verify(this.scheduler, never()).runGlobal(any());
        Replies.run(this.scheduler, this.console, task);
        verify(this.scheduler).runGlobal(task);
    }

    /** RCON reads only what comes while the command runs. */
    @Test
    void theConsoleGetsATextAtOnce() {
        Replies.send(this.scheduler, this.messages, this.console, "common.player-left", "Ben");
        verify(this.messages).send(this.console, "common.player-left", "Ben");
        verify(this.scheduler, never()).runGlobal(any());
    }
}
