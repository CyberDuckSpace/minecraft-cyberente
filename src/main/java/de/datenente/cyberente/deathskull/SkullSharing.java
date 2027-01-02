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
package de.datenente.cyberente.deathskull;

import de.datenente.cyberente.messages.Messages;
import de.datenente.cyberente.party.Parties;
import de.datenente.cyberente.preferences.Setting;
import de.datenente.cyberente.preferences.SettingStore;
import de.datenente.cyberente.settings.PlayerSettings;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Whether the party of a player may break his head, his choice in {@code /settings}. What he chose is also known while he is
 * in another region or has left: then his last choice here counts, after a restart the one from his death.
 */
public final class SkullSharing implements Listener {

    static final Setting<Boolean> SETTING = Setting.flag("death_skull_party", false);

    private final Supplier<Optional<Parties>> parties;

    private final Map<UUID, Boolean> choices = new ConcurrentHashMap<>();

    /** @param parties empty while they are switched off */
    public SkullSharing(Supplier<Optional<Parties>> parties) {
        this.parties = parties;
    }

    /**
     * Its entry in {@code /settings}.
     *
     * @param enabled whether there are new heads
     */
    public void addTo(SettingStore store, PlayerSettings settings, Messages messages, BooleanSupplier enabled) {
        store.add(SETTING, this::remember);
        settings.add(settings.onOff(messages.text("deathskull.party"), Material.PLAYER_HEAD, SETTING)
                .onlyFor(player -> enabled.getAsBoolean()
                        && this.parties.get().isPresent()
                        && player.hasPermission(Parties.PERMISSION)));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        remember(event.getPlayer());
    }

    private void remember(Player player) {
        this.choices.put(player.getUniqueId(), SETTING.of(player));
    }

    /**
     * Whether this player may because of his party. From any thread.
     *
     * @param atDeath what the owner had chosen then
     */
    boolean allows(UUID owner, UUID player, boolean atDeath) {
        return this.choices.getOrDefault(owner, atDeath)
                && this.parties
                        .get()
                        .flatMap(all -> all.of(owner))
                        .filter(party -> party.contains(player))
                        .isPresent();
    }
}
