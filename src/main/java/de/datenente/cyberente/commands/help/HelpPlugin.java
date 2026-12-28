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
package de.datenente.cyberente.commands.help;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Whose commands {@code /help} lists. */
public enum HelpPlugin {
    CYBERENTE("CyberEnte"),
    SPACE("Space"),
    CORE("Core");

    private final String title;

    HelpPlugin(String title) {
        this.title = title;
    }

    public String title() {
        return this.title;
    }

    /** The word in the command. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    static Optional<HelpPlugin> find(String word) {
        return Arrays.stream(values())
                .filter(plugin -> plugin.id().equals(word.toLowerCase(Locale.ROOT)))
                .findFirst();
    }
}
