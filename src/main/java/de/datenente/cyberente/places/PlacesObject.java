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
package de.datenente.cyberente.places;

import java.util.Map;
import java.util.TreeMap;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.Nullable;

/** The content of {@code places.json}, see {@link PlacesFile}. */
@Getter
@Setter
public class PlacesObject {

    /** Where {@code /spawn} leads; missing until somebody uses {@code /setspawn}. */
    @Nullable SavedPlace spawn;

    /** By name. */
    Map<String, SavedWarp> warps = new TreeMap<>();

    /** @param icon a Minecraft item, missing for the default one */
    public record SavedWarp(
            @Nullable SavedPlace place, @Nullable String icon) {}
}
