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
package de.datenente.cyberente.staff.marks;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskHandle;
import de.datenente.cyberente.scheduler.TaskScheduler;
import de.datenente.cyberente.staff.GodMode;
import de.datenente.cyberente.tablist.TabList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * The marks on Folia, which has no scoreboards: the names with a mark stand below the tab list, which each player gets for
 * himself. Nothing is shown above the head. Needs the texts of the tab list to be on.
 */
public final class MarkLines implements MarkView {

    private static final long UPDATE_TICKS = 20L;

    private final TaskScheduler scheduler;
    private final GodMode godMode;
    private final StaffMarks marks;
    private final TabList tabList;
    private final Messages messages;
    private final Supplier<? extends Collection<? extends Player>> online;

    /** Read on the thread of each player. */
    private final Set<UUID> gods = ConcurrentHashMap.newKeySet();

    private final Map<UUID, Component> shown = new ConcurrentHashMap<>();
    private volatile @Nullable TaskHandle task;

    /** @param online all players who are here */
    public MarkLines(
            TaskScheduler scheduler,
            GodMode godMode,
            StaffMarks marks,
            TabList tabList,
            Messages messages,
            Supplier<? extends Collection<? extends Player>> online) {
        this.online = online;
        this.scheduler = scheduler;
        this.godMode = godMode;
        this.marks = marks;
        this.tabList = tabList;
        this.messages = messages;
        tabList.addLines(viewer -> this.shown.getOrDefault(viewer.getUniqueId(), Component.empty()));
    }

    @Override
    public void start() {
        if (this.task != null) return;
        this.task = this.scheduler.runGlobalTimer(handle -> refresh(), 1L, UPDATE_TICKS);
    }

    @Override
    public void stop() {
        TaskHandle running = this.task;
        if (running == null) return;
        running.cancel();
        this.task = null;
        this.gods.clear();
        this.shown.clear();
        this.online.get().forEach(player -> onThread(player, () -> this.tabList.show(player)));
    }

    @Override
    public void refresh() {
        if (this.task == null) return;
        Set<UUID> online = ConcurrentHashMap.newKeySet();
        for (Player player : this.online.get()) {
            online.add(player.getUniqueId());
            onThread(player, () -> update(player));
        }
        this.gods.retainAll(online);
        this.shown.keySet().retainAll(online);
    }

    private void onThread(Player player, Runnable action) {
        this.scheduler.runOn(player, action, null);
    }

    private void update(Player viewer) {
        if (this.task == null) return;
        if (this.godMode.isGod(viewer)) this.gods.add(viewer.getUniqueId());
        else this.gods.remove(viewer.getUniqueId());
        Component now = lines(viewer);
        Component before = this.shown.put(viewer.getUniqueId(), now);
        if (!now.equals(before == null ? Component.empty() : before)) this.tabList.show(viewer);
    }

    private Component lines(Player viewer) {
        List<Component> lines = new ArrayList<>();
        for (Player subject : this.online.get()) {
            this.marks
                    .of(viewer, subject, this.gods.contains(subject.getUniqueId()))
                    .ifPresent(mark -> lines.add(this.messages.text("staff.mark.line", subject.getName(), mark)));
        }
        if (lines.isEmpty()) return Component.empty();
        lines.addFirst(this.messages.text("staff.mark.header"));
        return Component.join(JoinConfiguration.newlines(), lines);
    }
}
