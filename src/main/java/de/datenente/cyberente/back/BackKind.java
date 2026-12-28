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
package de.datenente.cyberente.back;

import de.datenente.cyberente.features.Feature;

/** Where {@code /back} can lead; each has an own switch and an own permission. */
public enum BackKind {
    /** Before the last teleport. */
    TELEPORT(Feature.BACK_TELEPORT, "cyberente.back.teleport", "back.arrived-teleport"),
    /** Where the player died. */
    DEATH(Feature.BACK_DEATH, "cyberente.back.death", "back.arrived-death");

    private final Feature feature;
    private final String permission;
    private final String arrivedKey;

    BackKind(Feature feature, String permission, String arrivedKey) {
        this.feature = feature;
        this.permission = permission;
        this.arrivedKey = arrivedKey;
    }

    public Feature feature() {
        return this.feature;
    }

    String permission() {
        return this.permission;
    }

    String arrivedKey() {
        return this.arrivedKey;
    }
}
