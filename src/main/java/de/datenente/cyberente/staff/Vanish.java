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
package de.datenente.cyberente.staff;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.scheduler.TaskScheduler;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockReceiveGameEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * {@code /vanish}: hidden from all players who are not vanished themselves (also in the tab list), no join and quit
 * messages, mobs do not target, no pressure plates, tripwires or sculk sensors, no item pickup (switch), containers
 * open silently ({@link SilentContainers}, switch). Vanished players see each other, glowing (switch): the glow flag
 * is set on the vanished player, and only other vanished players can see him at all, so only they see the glow. For
 * {@code /seen} and {@code /info} he looks offline to the same players ({@link #hiddenFrom}).
 *
 * <p>The state is kept in the player's PersistentDataContainer (survives rejoins and restarts); the set of vanished
 * online players is shared between region threads. Hiding a player touches the tracker of the hidden entity, so it
 * runs on the hidden player's thread (Folia), like the Bedrock car bodies.
 */
public class Vanish implements Listener {

    public static final String PERMISSION = "cyberente.vanish";

    /**
     * Switches from config.json ({@code vanish}).
     *
     * @param itemPickup vanished players pick up items
     * @param silentContainers containers open without animation and sound
     * @param glow vanished players see each other glowing
     */
    public record Settings(boolean itemPickup, boolean silentContainers, boolean glow) {}

    /** Told when a player vanishes or becomes visible again while he is online, from any thread. */
    @FunctionalInterface
    public interface Turn {
        void turned(UUID player, boolean vanished, Instant at);
    }

    final Plugin plugin;
    final TaskScheduler scheduler;
    final Settings settings;
    final SilentContainers silentContainers;
    final Messages messages;
    final NamespacedKey key;

    private volatile Runnable changed = () -> {};
    private volatile BiConsumer<Player, Boolean> refreshed = (player, vanished) -> {};
    private volatile Turn turn = (player, vanished, at) -> {};
    final Set<UUID> vanished = ConcurrentHashMap.newKeySet();
    /** When an online player vanished or became visible again; not for those who are as they joined. */
    private final Map<UUID, Instant> turnedAt = new ConcurrentHashMap<>();

    private final BooleanSupplier enabled;

    public Vanish(
            Plugin plugin,
            TaskScheduler scheduler,
            Settings settings,
            SilentContainers silentContainers,
            Messages messages,
            BooleanSupplier enabled) {
        this.enabled = enabled;
        this.messages = messages;
        this.plugin = plugin;
        this.scheduler = scheduler;
        this.settings = settings;
        this.silentContainers = silentContainers;
        this.key = new NamespacedKey(plugin, "vanished");
    }

    /** @param listener called on the thread of a player after he was hidden or shown */
    public void onChange(Runnable listener) {
        this.changed = listener;
    }

    /** @param listener called on the thread of a player whether he is hidden now, also when he joins */
    public void onRefresh(BiConsumer<Player, Boolean> listener) {
        this.refreshed = listener;
    }

    public void onTurn(Turn listener) {
        this.turn = listener;
    }

    public boolean isVanished(Player player) {
        return isVanished(player.getUniqueId());
    }

    /** Thread-safe. */
    public boolean isVanished(UUID player) {
        return this.vanished.contains(player);
    }

    /**
     * Whether {@code subject} is hidden from {@code viewer}: the same rule as for the world and the tab list. The
     * console sees everybody. Thread-safe.
     */
    public boolean hiddenFrom(CommandSender viewer, UUID subject) {
        return isVanished(subject) && !seesVanished(viewer);
    }

    /** Vanished players and the console see vanished players. Thread-safe. */
    public boolean seesVanished(CommandSender viewer) {
        return !(viewer instanceof Player player) || canSee(isVanished(player), true);
    }

    /**
     * When the online player vanished, or became visible if he is not vanished. Empty if that did not change since he
     * joined. Thread-safe.
     */
    public Optional<Instant> turnedAt(UUID player) {
        return Optional.ofNullable(this.turnedAt.get(player));
    }

    /** Switches vanish; returns the new state. On the player's thread. */
    public boolean toggle(Player player) {
        boolean on = !isVanished(player);
        if (on) {
            player.getPersistentDataContainer().set(this.key, PersistentDataType.BOOLEAN, true);
            this.vanished.add(player.getUniqueId());
        } else {
            player.getPersistentDataContainer().remove(this.key);
            this.vanished.remove(player.getUniqueId());
        }
        turned(player.getUniqueId(), on);
        refresh(player);
        this.changed.run();
        return on;
    }

    private void turned(UUID player, boolean on) {
        Instant now = Instant.now();
        this.turnedAt.put(player, now);
        this.turn.turned(player, on, now);
    }

    /**
     * The feature was switched: off shows everybody, on hides those again who had not switched vanish off themselves. On the
     * global region.
     */
    public void switched(boolean on) {
        if (!on) {
            for (UUID player : this.vanished) {
                if (this.vanished.remove(player)) turned(player, false);
            }
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.scheduler.runOn(player, () -> restore(player), null);
        }
    }

    private void restore(Player player) {
        this.silentContainers.close(player);
        boolean hidden = restoreState(player);
        // Everybody saw him while the feature was off
        if (hidden) turned(player.getUniqueId(), true);
        refresh(player);
        this.changed.run();
        if (hidden) this.messages.send(player, "vanish.reminder");
    }

    /** Reads the saved state; whether the player is vanished. */
    private boolean restoreState(Player player) {
        boolean on = this.enabled.getAsBoolean()
                && Boolean.TRUE.equals(player.getPersistentDataContainer().get(this.key, PersistentDataType.BOOLEAN));
        if (on) this.vanished.add(player.getUniqueId());
        return on;
    }

    // region Visibility
    /**
     * Applies the state of {@code subject}: own flags, who sees him, and which vanished players he sees. On the
     * subject's thread.
     */
    void refresh(Player subject) {
        boolean hidden = isVanished(subject);
        subject.setGlowing(hidden && this.settings.glow());
        subject.setCollidable(!hidden);
        subject.setAffectsSpawning(!hidden);
        subject.setSleepingIgnored(hidden);
        this.refreshed.accept(subject, hidden);
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.equals(subject)) continue;
            show(viewer, subject);
            if (isVanished(viewer)) {
                // The other vanished player is the hidden entity here: on his thread
                this.scheduler.runOn(viewer, () -> show(subject, viewer), null);
            }
        }
    }

    /** Shows or hides {@code subject} for {@code viewer}; on the subject's thread. */
    void show(Player viewer, Player subject) {
        if (!viewer.isOnline() || !subject.isOnline()) return;
        if (canSee(isVanished(viewer), isVanished(subject))) {
            viewer.showPlayer(this.plugin, subject);
        } else {
            viewer.hidePlayer(this.plugin, subject);
        }
    }

    /** Vanished players are only seen by vanished players. */
    static boolean canSee(boolean viewerVanished, boolean subjectVanished) {
        return !subjectVanished || viewerVanished;
    }
    // endregion

    // region Join and quit
    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoinState(PlayerJoinEvent joinEvent) {
        Player player = joinEvent.getPlayer();
        restoreState(player);
        // Also for players who are not vanished: they must not see the vanished ones
        refresh(player);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onJoinMessage(PlayerJoinEvent joinEvent) {
        if (!isVanished(joinEvent.getPlayer())) return;
        joinEvent.joinMessage(null);
        this.messages.send(joinEvent.getPlayer(), "vanish.reminder");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent quitEvent) {
        UUID player = quitEvent.getPlayer().getUniqueId();
        this.turnedAt.remove(player);
        if (this.vanished.remove(player)) quitEvent.quitMessage(null);
    }
    // endregion

    // region Restrictions
    @EventHandler(ignoreCancelled = true)
    public void onTarget(EntityTargetLivingEntityEvent targetEvent) {
        if (targetEvent.getTarget() instanceof Player player && isVanished(player)) targetEvent.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent pickupEvent) {
        if (this.settings.itemPickup()) return;
        if (pickupEvent.getEntity() instanceof Player player && isVanished(player)) pickupEvent.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onSculk(BlockReceiveGameEvent gameEvent) {
        if (gameEvent.getEntity() instanceof Player player && isVanished(player)) gameEvent.setCancelled(true);
    }

    /** Pressure plates, tripwires, farmland; containers open silently. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent interactEvent) {
        Player player = interactEvent.getPlayer();
        if (!isVanished(player)) return;
        if (interactEvent.getAction() == Action.PHYSICAL) {
            interactEvent.setUseInteractedBlock(Event.Result.DENY);
            return;
        }
        if (!this.settings.silentContainers()
                || interactEvent.getAction() != Action.RIGHT_CLICK_BLOCK
                || interactEvent.getHand() != EquipmentSlot.HAND
                || interactEvent.useInteractedBlock() == Event.Result.DENY
                || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        // Sneaking with an item places it instead of opening the container
        boolean emptyHands = player.getInventory().getItemInMainHand().isEmpty()
                && player.getInventory().getItemInOffHand().isEmpty();
        if (player.isSneaking() && !emptyHands) return;
        Block block = interactEvent.getClickedBlock();
        if (block != null && this.silentContainers.open(player, block)) {
            interactEvent.setUseInteractedBlock(Event.Result.DENY);
            interactEvent.setUseItemInHand(Event.Result.DENY);
        }
    }
    // endregion
}
