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

import de.datenente.cyberente.utils.serialization.NbtInventory;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What is in a head, as it is saved. The first three are all that older heads have: those belong to
 * nobody any more, and their items have no place.
 *
 * @param base64 the items, see {@link NbtInventory}
 * @param level of the XP
 * @param xp the progress to the next level, 0 to 1
 * @param owner who died
 * @param diedAt milliseconds since 1970
 * @param slots for each item where its owner had it, see {@link DropSlots}
 * @param shared whether the party of the owner may take it, as he had chosen when he died
 * @param claim who is just getting it; only seen after a crash, see {@link DeathSkulls#recover}
 */
record StoredSkull(
        @Nullable String base64,
        @Nullable Integer level,
        @Nullable Float xp,
        @Nullable UUID owner,
        @Nullable Long diedAt,
        @Nullable List<Integer> slots,
        @Nullable Boolean shared,
        @Nullable Claim claim) {

    /** How long only the owner may break the head. */
    static final Duration PROTECTION = Duration.ofMinutes(30);

    /** @param id also at the player, as soon as he has the items */
    record Claim(UUID player, UUID id) {}

    /** How long it still belongs to its owner only; zero or less if everybody may break it. */
    Duration protection(long now) {
        if (this.owner == null || this.diedAt == null) return Duration.ZERO;
        // The clock of the server may have been wrong
        long age = Math.max(now - this.diedAt, 0);
        return PROTECTION.minusMillis(age);
    }

    boolean isShared() {
        return Boolean.TRUE.equals(this.shared);
    }

    // region Content
    /** @throws IOException if they cannot be read; then they must stay where they are */
    @Nullable ItemStack[] items() throws IOException {
        return NbtInventory.itemStackArrayFromBase64(this.base64);
    }

    /** Where the item with this number was, {@link DropSlots#NONE} if nobody knows. */
    int slot(int item) {
        return this.slots == null || item >= this.slots.size() ? DropSlots.NONE : this.slots.get(item);
    }

    int levels() {
        return this.level == null ? 0 : this.level;
    }

    float progress() {
        return this.xp == null ? 0 : this.xp;
    }

    boolean hasXp() {
        return levels() > 0 || progress() > 0;
    }
    // endregion

    // region Changes
    StoredSkull withoutXp() {
        return new StoredSkull(this.base64, 0, 0f, this.owner, this.diedAt, this.slots, this.shared, this.claim);
    }

    StoredSkull withItems(ItemStack[] items, List<Integer> places) {
        return new StoredSkull(
                NbtInventory.itemStackArrayToBase64(items),
                this.level,
                this.xp,
                this.owner,
                this.diedAt,
                places,
                this.shared,
                this.claim);
    }

    StoredSkull claimedBy(@Nullable Claim claim) {
        return new StoredSkull(
                this.base64, this.level, this.xp, this.owner, this.diedAt, this.slots, this.shared, claim);
    }
    // endregion
}
