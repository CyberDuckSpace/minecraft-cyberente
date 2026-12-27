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

import de.datenente.cyberente.CyberEnte;
import de.datenente.cyberente.CyberEnteServices;
import de.datenente.cyberente.hibernate.database.HomeDatabase;
import java.util.List;
import java.util.UUID;

/** CyberEnte with the core. */
public final class CyberEnteServerTest extends ServerTestPlugin {

    private static final List<String> COMMANDS =
            List.of("cyberente", "gm", "home", "menu", "flag", "invsee", "spawn", "tpa", "vanish");

    @Override
    protected void checks() {
        CyberEnteServices services = getPlugin(CyberEnte.class).getServices();
        check("the core runs", () -> isEnabled("CyberEnte-Core"));
        check("CyberEnte runs", () -> isEnabled("CyberEnte"));
        for (String command : COMMANDS) {
            check(
                    "/" + command + " exists",
                    () -> isTrue(
                            onServer(() -> getServer().getCommandMap().getCommand(command)) != null,
                            "command is missing"));
        }
        check(
                "flag designs are loaded",
                () -> isTrue(!services.getFlagDesigns().all().isEmpty(), "no designs"));
        check(
                "/cyberente help works",
                () -> isTrue(
                        onServer(() -> getServer().dispatchCommand(getServer().getConsoleSender(), "cyberente help")),
                        "command failed"));
        if (DATABASE) check("a home is saved", () -> savesHome(services));
    }

    private static void savesHome(CyberEnteServices services) throws Exception {
        UUID id = UUID.randomUUID();
        HomeDatabase homes = services.getCore().getDatabases().getHomeDatabase();
        await(homes.createOrUpdate(id, "test", "world", 1, 64, 1, 0, 0, 1));
        isTrue(await(homes.getHomes(id)).size() == 1, "home is missing");
    }
}
