package de.consolecrafter.superhologram;

import de.consolecrafter.superhologram.command.HologramCommand;
import de.consolecrafter.superhologram.command.HologramTabCompleter;
import de.consolecrafter.superhologram.config.PluginConfig;
import de.consolecrafter.superhologram.hologram.Hologram;
import de.consolecrafter.superhologram.hologram.HologramManager;
import de.consolecrafter.superhologram.listener.HologramListener;
import de.consolecrafter.superhologram.storage.HologramStorage;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class SuperHologram extends JavaPlugin {

    public static final String VERSION = "0.0.1";

    private PluginConfig config;
    private HologramStorage storage;
    private HologramManager manager;

    @Override
    public void onEnable() {
        config = new PluginConfig(this);
        config.load();

        storage = new HologramStorage(this);
        manager = new HologramManager(this);

        loadHolograms();

        PluginCommand command = getCommand("hologram");
        if (command != null) {
            command.setExecutor(new HologramCommand(this));
            command.setTabCompleter(new HologramTabCompleter(this));
        }

        getServer().getPluginManager().registerEvents(new HologramListener(this), this);
        getLogger().info("SuperHologram " + VERSION + " enabled (" + manager.size() + " holograms).");
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.removeAllEntities();
        }
    }

    public void loadHolograms() {
        manager.removeAllEntities();
        manager.clear();
        for (Hologram hologram : storage.load()) {
            manager.add(hologram);
        }
        manager.renderAll();
    }

    public void saveHolograms() {
        storage.saveAll(manager.all());
    }

    public PluginConfig getPluginConfig() {
        return config;
    }

    public HologramStorage getHologramStorage() {
        return storage;
    }

    public HologramManager getHologramManager() {
        return manager;
    }
}
