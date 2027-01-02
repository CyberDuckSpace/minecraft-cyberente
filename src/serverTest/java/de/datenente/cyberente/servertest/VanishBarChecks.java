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
package de.datenente.cyberente.servertest;

import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.staff.Vanish;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.bossbar.BossBar;

/** {@code /vanish} shows a bar as long as it is on, also after a new visit. */
final class VanishBarChecks {

    private static final String NAME = "Unsichtbar";
    private static final List<String> SHOWN = List.of(NAME + " RED");

    private final CyberEnteServerTest test;
    private final Vanish vanish;

    VanishBarChecks(CyberEnteServerTest test, CyberEnteServices services) {
        this.test = test;
        this.vanish = services.getVanish();
    }

    void run() {
        this.test.check("a bar shows /vanish as long as it is on", () -> {
            try (TestPlayer admin = TestPlayer.joined(this.test, "Barbara")) {
                sees(admin, List.of());
                admin.act(() -> this.vanish.toggle(admin.player()));
                sees(admin, SHOWN);
                admin.quit();
                admin.join();
                sees(admin, SHOWN);
                admin.act(() -> this.vanish.toggle(admin.player()));
                sees(admin, List.of());
            }
        });
    }

    private static void sees(TestPlayer admin, List<String> bars) throws Exception {
        CyberEnteServerTest.eventually(
                () -> admin.act(() -> {
                    List<String> shown = new ArrayList<>();
                    for (BossBar bar : admin.player().activeBossBars()) {
                        String name = FakePlayer.plain(bar.name());
                        // There is also the one of day and night
                        if (name.contains(NAME)) shown.add(name + " " + bar.color());
                    }
                    return shown.equals(bars);
                }),
                "the bar: " + bars);
    }
}
