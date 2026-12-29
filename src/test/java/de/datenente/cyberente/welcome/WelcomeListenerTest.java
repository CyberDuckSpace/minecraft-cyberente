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
package de.datenente.cyberente.welcome;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.platform.BedrockPlayers;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.updater.Version;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;
import org.junit.jupiter.api.Test;

class WelcomeListenerTest {

    private final Player player = mock();
    private final TaskScheduler scheduler = mock();
    private final BedrockPlayers bedrockPlayers = mock();
    private final Messages messages = mock();
    private final NewestMod newestMod = mock();
    private final NewestMod newestAddon = mock();
    private Optional<String> place = Optional.empty();

    @Test
    void withoutTheModThereIsAHint() {
        join(false, Set.of("minecraft:brand"));
        verify(this.messages).send(this.player, "welcome.line");
        verify(this.messages).send(this.player, "welcome.mod-missing");
    }

    @Test
    void inANetworkTheServerIsNamed() {
        this.place = Optional.of("Space");
        join(true, Set.of());
        verify(this.messages).send(this.player, "welcome.line-server", "Space");
        verify(this.messages, never()).send(this.player, "welcome.line");
    }

    @Test
    void withTheModThereIsNone() {
        join(false, Set.of("minecraft:brand", WelcomeListener.MOD_CHANNEL));
        verify(this.messages).send(this.player, "welcome.line");
        verify(this.messages, never()).send(this.player, "welcome.mod-missing");
    }

    @Test
    void anOldModIsNamed() {
        newest("1.0.6");
        join(false, Set.of(WelcomeListener.MOD_CHANNEL, WelcomeListener.VERSION_CHANNEL + "1.0.5"));
        verify(this.messages).send(this.player, "welcome.mod-update", Version.of(1, 0, 6));
    }

    @Test
    void aModThatDoesNotTellItsVersionIsOld() {
        newest("1.0.6");
        join(false, Set.of(WelcomeListener.MOD_CHANNEL));
        verify(this.messages).send(this.player, "welcome.mod-update", Version.of(1, 0, 6));
    }

    @Test
    void theNewestModIsFine() {
        newest("1.0.6");
        join(false, Set.of(WelcomeListener.MOD_CHANNEL, WelcomeListener.VERSION_CHANNEL + "1.0.6"));
        verify(this.messages, never()).send(eq(this.player), eq("welcome.mod-update"), any());
    }

    @Test
    void draftsAndPreReleasesDoNotCount() {
        assertEquals(
                Version.of(1, 0, 10),
                NewestMod.newestOf("[" + release("v1.0.9", false) + "," + release("v1.0.10", false) + ","
                                + release("v2.0.0", true) + "]")
                        .orElseThrow());
    }

    private static String release(String tag, boolean preRelease) {
        return """
                {"tag_name": "%s", "draft": false, "prerelease": %s, "html_url": "https://github.com/x", "body": "",
                "assets": []}""".formatted(tag, preRelease);
    }

    private void newest(String version) {
        newest(this.newestMod, version);
    }

    private void newest(NewestMod mod, String version) {
        doAnswer(call -> {
                    call.<Consumer<Version>>getArgument(0)
                            .accept(Version.parse(version).orElseThrow());
                    return null;
                })
                .when(mod)
                .find(any());
        when(this.scheduler.runOn(eq(this.player), any(), any())).thenAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        });
    }

    @Test
    void bedrockPlayersHearOfTheAddon() {
        newest(this.newestAddon, "0.1.6");
        join(true, Set.of());
        verify(this.messages).send(this.player, "welcome.line");
        verify(this.messages, never()).send(this.player, "welcome.mod-missing");
        verify(this.messages).send(this.player, "welcome.addon-short", Version.of(0, 1, 6));
    }

    private void join(boolean bedrock, Set<String> channels) {
        when(this.bedrockPlayers.isBedrock(this.player)).thenReturn(bedrock);
        when(this.player.getListeningPluginChannels()).thenReturn(channels);
        when(this.scheduler.runOnLater(eq(this.player), any(), any(), anyLong()))
                .thenAnswer(call -> {
                    call.<Runnable>getArgument(1).run();
                    return null;
                });
        PlayerJoinEvent event = mock();
        when(event.getPlayer()).thenReturn(this.player);
        new WelcomeListener(
                        this.scheduler,
                        this.bedrockPlayers,
                        this.messages,
                        this.newestMod,
                        this.newestAddon,
                        () -> this.place)
                .onPlayerJoin(event);
    }
}
