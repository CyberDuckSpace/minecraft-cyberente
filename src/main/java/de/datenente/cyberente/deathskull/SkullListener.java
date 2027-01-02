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

import io.papermc.paper.event.player.PlayerArmSwingEvent;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import net.kyori.adventure.text.Component;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.RayTraceResult;

/** What players do with the heads of the dead, see {@link DeathSkulls}. */
public final class SkullListener implements Listener {

    private final DeathSkulls skulls;

    /** Whether new heads appear; those in the world hold items and always work. */
    private final BooleanSupplier enabled;

    public SkullListener(DeathSkulls skulls, BooleanSupplier enabled) {
        this.skulls = skulls;
        this.enabled = enabled;
    }

    /** Late: what other plugins take out of the drops must not be in the head as well. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDeath(PlayerDeathEvent event) {
        // The player keeps the items, there is nothing to put into a head
        if (!this.enabled.getAsBoolean() || event.getKeepInventory()) return;
        this.skulls.place(event);
    }

    // region Window
    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || !this.skulls.isSkull(block)) return;
        event.setCancelled(true);
        this.skulls.open(event.getPlayer(), block);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) this.skulls.close(player, event.getInventory());
    }
    // endregion

    // region Breaking
    /** Says at once why it does not work. Where the game lets nobody dig, the hit is enough. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onHit(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        // Denied: by another plugin, or by Core while he has the items of other worlds
        if (event.getAction() != Action.LEFT_CLICK_BLOCK
                || block == null
                || event.useInteractedBlock() == Event.Result.DENY) {
            return;
        }
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SPECTATOR || !this.skulls.isSkull(block)) return;
        if (isRefused(player, block)) {
            event.setCancelled(true);
        } else if (DiggingRules.refuses(player, block)) {
            event.setCancelled(true);
            this.skulls.take(player, block);
        }
    }

    /**
     * First, and no matter who is against it: nobody may break anything in a station, but everybody gets his things there. For
     * all others the event is cancelled then, the head itself drops nothing.
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!this.skulls.isSkull(block)) return;
        event.setCancelled(true);
        if (!isRefused(event.getPlayer(), block)) this.skulls.take(event.getPlayer(), block);
    }

    /** In the spawn protection the game tells nobody what he hits, only that he moves his arm. */
    @EventHandler(ignoreCancelled = true)
    public void onSwing(PlayerArmSwingEvent event) {
        Player player = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || player.getGameMode() == GameMode.ADVENTURE) return;
        if (!DiggingRules.isAtSpawnProtection(player)) return;
        RayTraceResult seen = player.rayTraceBlocks(reach(player), FluidCollisionMode.NEVER);
        Block block = seen == null ? null : seen.getHitBlock();
        if (block == null || !DiggingRules.isSpawnProtected(player, block.getLocation())) return;
        if (!this.skulls.isSkull(block)) return;
        BlockFace face = seen.getHitBlockFace() == null ? BlockFace.UP : seen.getHitBlockFace();
        // As everywhere else: others can still be against it
        new PlayerInteractEvent(
                        player,
                        Action.LEFT_CLICK_BLOCK,
                        player.getInventory().getItemInMainHand(),
                        block,
                        face,
                        EquipmentSlot.HAND)
                .callEvent();
    }

    private static double reach(Player player) {
        return Optional.ofNullable(player.getAttribute(Attribute.BLOCK_INTERACTION_RANGE))
                .map(AttributeInstance::getValue)
                .orElse(0.0);
    }

    private boolean isRefused(Player player, Block block) {
        Optional<Component> reason = this.skulls.refusal(player, block);
        reason.ifPresent(player::sendActionBar);
        return reason.isPresent();
    }
    // endregion
}
