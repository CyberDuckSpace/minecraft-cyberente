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
package de.datenente.cyberente.warps;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

/**
 * A warp of another plugin ({@link Warps#add}): commands can neither delete nor overwrite it.
 *
 * @param id what players type, like a name for {@code /setwarp}: lower case letters, digits, {@code _} and {@code -}
 * @param name shown in the menu
 * @param icon its item for players who see menus as chest
 * @param place asked often and from any thread, so it must answer at once; empty while it is not there. A blocked place is
 *     replaced by a free one beside it
 * @param group the button in the menu behind which it is, null for the menu itself
 * @param audience who can use it, asked as often as the place
 */
public record FixedWarp(
        String id,
        Component name,
        Material icon,
        Supplier<Optional<Location>> place,
        @Nullable WarpGroup group,
        Predicate<Player> audience) {

    public FixedWarp {
        if (!Warps.isValidName(id) || !id.equals(Warps.normalize(id))) {
            throw new IllegalArgumentException("Not a name for a warp: " + id);
        }
    }

    /** Directly in the menu. */
    public FixedWarp(String id, Component name, Material icon, Supplier<Optional<Location>> place) {
        this(id, name, icon, place, null);
    }

    /** For everybody. */
    public FixedWarp(
            String id, Component name, Material icon, Supplier<Optional<Location>> place, @Nullable WarpGroup group) {
        this(id, name, icon, place, group, player -> true);
    }

    public FixedWarp in(WarpGroup group) {
        return new FixedWarp(this.id, this.name, this.icon, this.place, group, this.audience);
    }

    /** All others neither see it nor can they use its name. An NPC leads there nevertheless. */
    public FixedWarp onlyFor(Predicate<Player> audience) {
        return new FixedWarp(this.id, this.name, this.icon, this.place, this.group, audience);
    }

    Warp at(Location now) {
        return new Warp(this.id, this.name, this.icon, now.clone(), this.group, this.audience);
    }
}
