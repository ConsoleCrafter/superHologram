package de.consolecrafter.superhologram.config;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.util.LegacyData;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class PluginConfig {

    private final SuperHologram plugin;
    private String prefix;
    private String permission;
    private String defaultNpc;
    private boolean shadow;
    private double viewRange;

    public PluginConfig(SuperHologram plugin) {
        this.plugin = plugin;
        this.prefix = "&8[&6SuperHologram&8]&f ";
        this.permission = "hologram.admin";
        this.defaultNpc = "VILLAGER";
        this.shadow = false;
        this.viewRange = 1.0D;
    }

    public void load() {
        File configFile = new File(plugin.getDataFolder(), "config.yml");
        boolean created = !configFile.exists();

        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        if (created) {
            File oldFolder = LegacyData.findOldFolder(plugin);
            if (oldFolder != null) {
                File oldConfig = new File(oldFolder, "config.yml");
                if (oldConfig.isFile()) {
                    copyOldConfig(oldConfig);
                }
            }
        }

        FileConfiguration config = plugin.getConfig();
        config.options().copyDefaults(true);

        if (!config.isSet("format-version")) {
            config.set("format-version", 1);
        }

        prefix = config.getString("prefix", prefix);
        permission = config.getString("permission", permission);
        defaultNpc = config.getString("standard-npc", defaultNpc);
        shadow = config.getBoolean("schatten", shadow);
        viewRange = config.getDouble("sichtweite", viewRange);

        if (viewRange < 0.1D) {
            viewRange = 0.1D;
        }
        if (viewRange > 1.0D) {
            viewRange = 1.0D;
        }

        plugin.saveConfig();
    }

    private void copyOldConfig(File file) {
        YamlConfiguration oldConfig = YamlConfiguration.loadConfiguration(file);
        FileConfiguration newConfig = plugin.getConfig();

        for (String key : oldConfig.getKeys(true)) {
            if (oldConfig.isConfigurationSection(key)) {
                continue;
            }
            newConfig.set(key, oldConfig.get(key));
        }

        plugin.getLogger().info("Copied settings from the old config.yml.");
    }

    public String getPrefix() {
        return prefix;
    }

    public String getPermission() {
        return permission;
    }

    public String getDefaultNpc() {
        return defaultNpc;
    }

    public boolean isShadow() {
        return shadow;
    }

    public double getViewRange() {
        return viewRange;
    }

    public String message(String text) {
        return ChatColor.translateAlternateColorCodes('&', prefix + text);
    }

    public String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
