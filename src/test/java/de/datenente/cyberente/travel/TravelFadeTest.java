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
package de.datenente.cyberente.travel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.datenente.cyberente.scheduler.TaskHandle;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TravelFadeTest {

    private final World world = mock(World.class);

    /** A place holds its world only weakly, so somebody else has to keep it. */
    private final World otherWorld = mock(World.class);

    private final Location far = new Location(this.otherWorld, 0, 64, 0);
    private final Player player = mock(Player.class);
    private final TaskScheduler scheduler = mock(TaskScheduler.class);
    private final TravelBlindness blindness = mock(TravelBlindness.class);
    private final TravelFade fade = new TravelFade(this.scheduler, this.blindness);

    /** What happened, in order. */
    private final List<String> log = new ArrayList<>();

    private final List<Runnable> later = new ArrayList<>();
    private final List<Runnable> gone = new ArrayList<>();
    private final List<Consumer<TaskHandle>> timers = new ArrayList<>();
    private final CompletableFuture<Boolean> moved = new CompletableFuture<>();

    @BeforeEach
    void setUp() {
        when(this.player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(this.player.getLocation()).thenReturn(new Location(this.world, 0, 64, 0));
        when(this.player.isConnected()).thenReturn(true);
        when(this.blindness.isOn(this.player)).thenReturn(true);
        doAnswer(call -> this.log.add("blind")).when(this.blindness).blind(this.player);
        when(this.scheduler.runOnLater(any(), any(), any(), eq(TravelFade.LEAD_TICKS)))
                .thenAnswer(call -> {
                    this.later.add(call.getArgument(1));
                    this.gone.add(call.getArgument(2));
                    return mock(TaskHandle.class);
                });
        when(this.scheduler.runOnTimer(any(), any(), any(), anyLong(), anyLong()))
                .thenAnswer(call -> {
                    this.timers.add(call.getArgument(1));
                    return mock(TaskHandle.class);
                });
        when(this.scheduler.runOn(any(), any(), any())).thenAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return mock(TaskHandle.class);
        });
    }

    private CompletableFuture<Boolean> depart(String name, Location target) {
        return this.fade.depart(this.player, target, () -> {
            this.log.add(name);
            return this.moved;
        });
    }

    private void assertStays(CompletableFuture<Boolean> arrived) {
        assertFalse(arrived.join());
        this.later.forEach(Runnable::run);
        assertEquals(List.of("blind"), this.log, "he travelled");
    }

    @Test
    void itIsDarkBeforeTheWayAndUntilAfterTheArrival() {
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        assertEquals(List.of("blind"), this.log);
        this.later.getFirst().run();
        assertEquals(List.of("blind", "blind", "go"), this.log);
        // The chunks take a while
        this.timers.getFirst().accept(mock(TaskHandle.class));
        assertFalse(arrived.isDone());
        this.moved.complete(true);
        assertTrue(arrived.join());
        this.timers.getFirst().accept(mock(TaskHandle.class));
        assertEquals(List.of("blind", "blind", "go", "blind", "blind"), this.log, "the timer ends with the arrival");
    }

    @Test
    void aShortWayOrSwitchedOffStartsAtOnce() {
        depart("near", new Location(this.world, 5, 64, 0));
        when(this.blindness.isOn(this.player)).thenReturn(false);
        depart("off", this.far);
        assertEquals(List.of("near", "off"), this.log);
    }

    @Test
    void onlyTheLastDepartureCounts() {
        CompletableFuture<Boolean> first = depart("first", this.far);
        CompletableFuture<Boolean> second = depart("second", this.far);
        assertFalse(first.join());
        this.later.forEach(Runnable::run);
        this.moved.complete(true);
        assertTrue(second.join());
        assertFalse(this.log.contains("first"));
    }

    @Test
    void whoLeavesStays() {
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        PlayerQuitEvent quit = mock(PlayerQuitEvent.class);
        when(quit.getPlayer()).thenReturn(this.player);
        this.fade.onQuit(quit);
        assertStays(arrived);
    }

    @Test
    void whoIsRemovedStays() {
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        this.gone.getFirst().run();
        assertStays(arrived);
    }

    @Test
    void whoDiesStaysAlsoIfHeIsAliveAgain() {
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        PlayerDeathEvent death = mock(PlayerDeathEvent.class);
        when(death.getEntity()).thenReturn(this.player);
        this.fade.onDeath(death);
        assertStays(arrived);
    }

    @Test
    void whoGetsIntoAVehicleStaysButAPassengerMayTravel() {
        when(this.player.getVehicle()).thenReturn(mock(Entity.class));
        depart("ship", this.far);
        this.later.getFirst().run();
        assertTrue(this.log.contains("ship"));

        this.log.clear();
        this.later.clear();
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        when(this.player.getVehicle()).thenReturn(mock(Entity.class));
        this.later.getFirst().run();
        assertStays(arrived);
    }

    @Test
    void aStopEndsAllDepartures() {
        CompletableFuture<Boolean> arrived = depart("go", this.far);
        this.fade.stop();
        assertStays(arrived);
    }

    @Test
    void aFailedJourneyEndsToo() {
        CompletableFuture<Boolean> arrived = this.fade.depart(this.player, this.far, () -> {
            throw new IllegalStateException("no world");
        });
        this.later.getFirst().run();
        assertTrue(arrived.isCompletedExceptionally());
    }
}
