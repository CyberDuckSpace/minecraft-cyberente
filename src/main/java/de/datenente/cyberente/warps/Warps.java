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

import de.datenente.cyberente.places.PlacesFile;
import de.datenente.cyberente.places.PlacesObject.SavedWarp;
import de.datenente.cyberente.places.SavedPlace;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

/**
 * The warps of this server: the fixed ones of other plugins and those set with {@code /setwarp}. Usable from any thread.
 */
public final class Warps {

    /** Symbol of a warp without an own one. */
    static final Material DEFAULT_ICON = Material.ENDER_PEARL;

    /** The same as for homes. */
    private static final Pattern NAME = Pattern.compile("[\\p{L}\\p{N}_-]{1,32}");

    private final PlacesFile file;
    private final List<FixedWarp> fixed = new CopyOnWriteArrayList<>();

    public Warps(PlacesFile file) {
        this.file = file;
    }

    static boolean isValidName(String name) {
        return NAME.matcher(name).matches();
    }

    /** Names differ in more than upper and lower case. */
    static String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    /** Adds a warp of another plugin, below those added before. It hides one of the same name from {@code /setwarp}. */
    public void add(FixedWarp warp) {
        this.fixed.add(warp);
    }

    boolean isFixed(String name) {
        String id = normalize(name);
        return this.fixed.stream().anyMatch(warp -> warp.id().equals(id));
    }

    /** All that can be used now: the fixed ones first, then the others by name. */
    public List<Warp> all() {
        List<Warp> all = new ArrayList<>();
        for (FixedWarp warp : this.fixed) {
            warp.place().get().ifPresent(place -> all.add(warp.at(place)));
        }
        this.file.warps().forEach((name, warp) -> {
            if (isFixed(name)) return;
            Optional.ofNullable(warp.place())
                    .flatMap(SavedPlace::location)
                    .ifPresent(place -> all.add(new Warp(name, Component.text(name), icon(warp), place)));
        });
        return all;
    }

    /** Those of {@link #all} that this player can use. */
    public List<Warp> allFor(Player player) {
        return all().stream().filter(warp -> warp.audience().test(player)).toList();
    }

    public Optional<Warp> find(String name) {
        return named(all(), name);
    }

    /** Nothing if it is none for this player, as if it did not exist. */
    public Optional<Warp> findFor(Player player, String name) {
        return named(allFor(player), name);
    }

    private static Optional<Warp> named(List<Warp> warps, String name) {
        String id = normalize(name);
        return warps.stream().filter(warp -> warp.id().equals(id)).findFirst();
    }

    /** What {@code /delwarp} can delete, also in worlds that are not loaded. */
    List<String> ownNames() {
        return List.copyOf(this.file.warps().keySet());
    }

    /** @param icon null keeps the one it has */
    void set(String name, Location place, @Nullable Material icon) {
        String id = normalize(name);
        SavedWarp before = this.file.warps().get(id);
        String saved = icon != null ? icon.getKey().toString() : before == null ? null : before.icon();
        this.file.putWarp(id, new SavedWarp(SavedPlace.of(place), saved));
    }

    /** @return false if there is none with this name */
    boolean delete(String name) {
        return this.file.removeWarp(normalize(name));
    }

    /** The item of this name, empty if there is none that can be shown. */
    static Optional<Material> icon(String name) {
        return Optional.ofNullable(Material.matchMaterial(name))
                .filter(material -> material.isItem() && !material.isAir());
    }

    private static Material icon(SavedWarp warp) {
        return Optional.ofNullable(warp.icon()).flatMap(Warps::icon).orElse(DEFAULT_ICON);
    }
}
