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
package de.datenente.cyberente;

import de.datenente.cyberente.core.CyberEnteCore;
import de.datenente.cyberente.install.PluginInstaller;
import de.datenente.cyberente.utils.worlds.WorldType;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.Nullable;

/**
 * The plugin. Everything it does is in {@link CyberEnteServices}, which needs CyberEnte-Core. Without the core this class
 * only downloads it: so no field or constructor here may have a type of the core.
 */
public final class CyberEnte extends JavaPlugin {

    private static final String CORE = "CyberEnte-Core";
    private static final String CORE_REPOSITORY = "keksgauner/minecraft-cyberente-core";
    private static final String SPACE = "CyberEnte-Space";
    private static final String SPACE_REPOSITORY = "keksgauner/minecraft-cyberente-space";

    private @Nullable CyberEnteServices services;

    @Override
    public void onEnable() {
        if (!getServer().getPluginManager().isPluginEnabled(CORE)) {
            getLogger().severe(CORE + " is missing or did not start, CyberEnte stays off until it is there");
            install(CORE, CORE_REPOSITORY);
            return;
        }
        this.services = new CyberEnteServices(this, getPlugin(CyberEnteCore.class));
        this.services.start();
        if (this.services.getPluginConfig().isInstallSpace()) install(SPACE, SPACE_REPOSITORY);
    }

    @Override
    public void onDisable() {
        if (this.services != null) this.services.stop();
    }

    /** Downloads a plugin that is not on the server; it starts with the next restart, which is left to the admin. */
    private void install(String plugin, String repository) {
        if (getServer().getPluginManager().getPlugin(plugin) != null) return;
        PluginInstaller installer = new PluginInstaller(
                getLogger(), getFile().toPath().toAbsolutePath().getParent());
        getServer().getAsyncScheduler().runNow(this, task -> installer.install(plugin, repository));
    }

    /**
     * For plugins that build on this one, in their {@code onEnable}.
     *
     * @throws IllegalStateException without CyberEnte-Core
     */
    public CyberEnteServices getServices() {
        if (this.services == null) throw new IllegalStateException(CORE + " is missing");
        return this.services;
    }

    @Override
    public @Nullable ChunkGenerator getDefaultWorldGenerator(@NotNull String worldName, @Nullable String id) {
        if (id == null || this.services == null) return null;
        WorldType type = this.services.getCore().getWorldTypes().find(id).orElse(null);
        if (type == null) {
            getLogger()
                    .severe("Unknown generator id '" + id + "' for world " + worldName
                            + ": new chunks get vanilla terrain, for good. Is the plugin that brings it installed?");
            return null;
        }
        return type.generator();
    }
}
