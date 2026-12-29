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

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.preferences.Setting;
import de.datenente.cyberente.preferences.SettingStore;
import de.datenente.cyberente.settings.PlayerSettings;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Makes players blind for a moment when they come into another world, no matter how, and when they travel far in the same
 * one, by a command of any plugin or with a ship. The effect ends on its own, also for somebody who leaves meanwhile. Folia
 * has no event for such teleports: there only what goes through {@link TravelFade} makes blind. That also starts before the
 * way, this one with the arrival.
 */
public final class TravelBlindness implements Listener {

    /** The client lets it fade out in the last second. */
    private static final int DURATION_TICKS = 30;

    /** A shorter way is no travel, e.g. getting out of a vehicle. */
    static final double MIN_DISTANCE = 32;

    private static final NamespacedKey OFF = new NamespacedKey("cyberente", "travel_blindness_off");

    /** Until 4.x the player carried only that it is off. */
    static final Setting<Boolean> SETTING = Setting.flag("travel_blindness", true)
            .takenFrom(player -> player.getPersistentDataContainer().has(OFF) ? Optional.of(false) : Optional.empty());

    private final BooleanSupplier enabled;

    /** @param enabled whether the admin wants it */
    public TravelBlindness(BooleanSupplier enabled) {
        this.enabled = enabled;
    }

    /** Its entry in {@code /settings}. */
    public void addTo(SettingStore store, PlayerSettings settings, Messages messages) {
        store.add(SETTING);
        settings.add(settings.onOff(messages.text("travel.blindness"), Material.INK_SAC, SETTING)
                .onlyFor(player -> this.enabled.getAsBoolean()));
    }

    /** Whether the admin and the player want it. On the player's thread. */
    boolean isOn(Player player) {
        return this.enabled.getAsBoolean() && SETTING.of(player);
    }

    /** Also through portals and after death. */
    @EventHandler
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        blind(event.getPlayer());
    }

    /** The chunks are loaded by now, so it starts right with the change. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        if (isFarTravel(event.getCause(), event.getFrom(), event.getTo())) blind(event.getPlayer());
    }

    /** A longer blindness stays. */
    void blind(Player player) {
        if (!isOn(player)) return;
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, DURATION_TICKS, 0, false, false, false));
    }

    /** Within one world; another one has its own event. */
    static boolean isFarTravel(TeleportCause cause, Location from, Location to) {
        if (cause != TeleportCause.PLUGIN && cause != TeleportCause.COMMAND) return false;
        return from.getWorld().equals(to.getWorld()) && isTravel(from, to);
    }

    /** Into another world or a long way in the same one. */
    static boolean isTravel(Location from, Location to) {
        return !from.getWorld().equals(to.getWorld()) || from.distanceSquared(to) >= MIN_DISTANCE * MIN_DISTANCE;
    }
}
