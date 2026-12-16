package de.consolecrafter.superhologram.storage;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.hologram.Hologram;
import de.consolecrafter.superhologram.hologram.HologramType;
import de.consolecrafter.superhologram.util.LegacyData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class HologramStorage {

    private final SuperHologram plugin;
    private final File file;

    public HologramStorage(SuperHologram plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "holograms.yml");
    }

    public List<Hologram> load() {
        migrateOldData();
        return loadFromFile();
    }

    public void saveAll(Collection<Hologram> holograms) {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().header("SuperHologram - holograms and NPCs\n\n"
                + "This file is written by the plugin. You can edit it by hand.\n"
                + "Run /hologram reload after changes.");
        yaml.set("format-version", 1);

        for (Hologram hologram : holograms) {
            String path = "holograms." + hologram.getName();
            yaml.set(path + ".world", hologram.getWorld());
            yaml.set(path + ".x", hologram.getX());
            yaml.set(path + ".y", hologram.getY());
            yaml.set(path + ".z", hologram.getZ());
            yaml.set(path + ".yaw", hologram.getYaw());
            yaml.set(path + ".pitch", hologram.getPitch());
            yaml.set(path + ".type", hologram.getType().name());
            yaml.set(path + ".npc-type", hologram.getNpcType());
            yaml.set(path + ".lines", hologram.getLines());

            if (!hologram.getCommand().isEmpty()) {
                yaml.set(path + ".command", hologram.getCommand());
            }
            if (!hologram.getMessages().isEmpty()) {
                yaml.set(path + ".messages", hologram.getMessages());
            }
        }

        try {
            yaml.save(file);
        } catch (Exception error) {
            plugin.getLogger().warning("Could not save holograms.yml: " + error.getMessage());
        }
    }

    private void migrateOldData() {
        List<Hologram> oldHolograms = new ArrayList<Hologram>();
        File oldFolder = LegacyData.findOldFolder(plugin);

        oldHolograms.addAll(importTextFolder(new File(plugin.getDataFolder(), "hologram")));
        if (oldFolder != null) {
            oldHolograms.addAll(importTextFolder(new File(oldFolder, "hologram")));

            File oldYaml = new File(oldFolder, "holograms.yml");
            if (oldYaml.isFile()) {
                oldHolograms.addAll(readYaml(oldYaml));
                backupFile(oldYaml);
            }
        }

        if (file.isFile() && isOldFormat(YamlConfiguration.loadConfiguration(file))) {
            oldHolograms.addAll(readYaml(file));
            backupFile(file);
        }

        if (oldHolograms.isEmpty()) {
            return;
        }

        Map<String, Hologram> existing = new LinkedHashMap<String, Hologram>();
        for (Hologram hologram : loadFromFile()) {
            existing.put(hologram.getName().toLowerCase(Locale.ROOT), hologram);
        }

        int added = 0;
        for (Hologram hologram : oldHolograms) {
            String key = hologram.getName().toLowerCase(Locale.ROOT);
            if (existing.containsKey(key)) {
                continue;
            }
            existing.put(key, hologram);
            added++;
        }

        if (added > 0) {
            saveAll(existing.values());
            plugin.getLogger().info("Imported " + added + " old holograms.");
        }
    }

    private boolean isOldFormat(YamlConfiguration yaml) {
        ConfigurationSection root = yaml.getConfigurationSection("holograms");
        if (root == null) {
            return false;
        }

        for (String name : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(name);
            if (section != null && (section.isConfigurationSection("location") || section.isConfigurationSection("ort"))) {
                return true;
            }
        }
        return false;
    }

    private List<Hologram> loadFromFile() {
        List<Hologram> list = new ArrayList<Hologram>();
        if (!file.isFile()) {
            return list;
        }

        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("holograms");
        if (root == null) {
            root = yaml.getConfigurationSection("hologramme");
        }
        if (root == null) {
            return list;
        }

        for (String name : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(name);
            if (section != null) {
                list.add(readHologram(name, section));
            }
        }
        return list;
    }

    private Hologram readHologram(String name, ConfigurationSection section) {
        Hologram hologram = new Hologram(cleanName(name));

        ConfigurationSection location = section.getConfigurationSection("location");
        if (location == null) {
            location = section.getConfigurationSection("ort");
        }

        if (location != null) {
            hologram.setPosition(
                    location.getString("world", location.getString("welt", "world")),
                    location.getDouble("x"),
                    location.getDouble("y"),
                    location.getDouble("z"),
                    (float) location.getDouble("yaw"),
                    (float) location.getDouble("pitch"));
        } else {
            hologram.setPosition(
                    section.getString("world", section.getString("welt", "world")),
                    section.getDouble("x"),
                    section.getDouble("y"),
                    section.getDouble("z"),
                    (float) section.getDouble("yaw"),
                    (float) section.getDouble("pitch"));
        }

        hologram.setType(HologramType.from(section.getString("type", section.getString("art", "STANDARD"))));
        hologram.setCommand(section.getString("command", section.getString("befehl", "")));
        hologram.setNpcType(section.getString("npc-type", section.getString("npc-typ", "VILLAGER")));

        List<String> lines = section.getStringList("lines");
        if (lines.isEmpty()) {
            lines = section.getStringList("zeilen");
        }
        if (lines.isEmpty() && section.isString("text")) {
            lines = new ArrayList<String>();
            lines.add(section.getString("text"));
        }
        hologram.setLines(lines);

        List<String> messages = section.getStringList("messages");
        if (messages.isEmpty()) {
            messages = section.getStringList("nachrichten");
        }
        hologram.setMessages(messages);
        return hologram;
    }

    private List<Hologram> importTextFolder(File folder) {
        List<Hologram> list = new ArrayList<Hologram>();
        if (!folder.isDirectory()) {
            return list;
        }

        File[] files = folder.listFiles();
        if (files == null) {
            return list;
        }

        for (File textFile : files) {
            if (!textFile.isFile() || !textFile.getName().toLowerCase(Locale.ROOT).endsWith(".txt")) {
                continue;
            }

            Hologram hologram = readOldTextFile(textFile);
            if (hologram != null) {
                list.add(hologram);
            }
        }

        if (!list.isEmpty()) {
            File target = new File(folder.getParentFile(), folder.getName() + "-old");
            if (!target.exists()) {
                folder.renameTo(target);
            }
        }
        return list;
    }

    private Hologram readOldTextFile(File textFile) {
        String name = textFile.getName().substring(0, textFile.getName().length() - 4);
        Hologram hologram = new Hologram(cleanName(name));
        List<String> lines = new ArrayList<String>();
        boolean inText = false;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(textFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!inText) {
                    if (line.trim().equals("---")) {
                        inText = true;
                        continue;
                    }

                    int colon = line.indexOf(':');
                    if (colon < 0) {
                        continue;
                    }

                    String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
                    String value = line.substring(colon + 1).trim();

                    if (key.equals("world") || key.equals("welt")) {
                        hologram.setWorld(value);
                    } else if (key.equals("x")) {
                        hologram.setPosition(hologram.getWorld(), number(value), hologram.getY(), hologram.getZ(), 0.0F, 0.0F);
                    } else if (key.equals("y")) {
                        hologram.setPosition(hologram.getWorld(), hologram.getX(), number(value), hologram.getZ(), 0.0F, 0.0F);
                    } else if (key.equals("z")) {
                        hologram.setPosition(hologram.getWorld(), hologram.getX(), hologram.getY(), number(value), 0.0F, 0.0F);
                    }
                } else {
                    lines.add(line);
                }
            }
        } catch (Exception error) {
            plugin.getLogger().warning("Could not read old hologram file " + textFile.getName() + ": " + error.getMessage());
            return null;
        }

        hologram.setLines(lines);
        return hologram;
    }

    private List<Hologram> readYaml(File source) {
        List<Hologram> list = new ArrayList<Hologram>();
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(source);
        ConfigurationSection root = yaml.getConfigurationSection("holograms");
        if (root == null) {
            root = yaml.getConfigurationSection("hologramme");
        }
        if (root == null) {
            return list;
        }

        for (String name : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(name);
            if (section != null) {
                list.add(readHologram(name, section));
            }
        }
        return list;
    }

    private void backupFile(File source) {
        File target = new File(source.getParentFile(), "holograms-old.yml");
        if (!target.exists()) {
            source.renameTo(target);
        }
    }

    private double number(String text) {
        try {
            return Double.parseDouble(text);
        } catch (Exception error) {
            return 0.0D;
        }
    }

    private String cleanName(String name) {
        String clean = name.replaceAll("[^A-Za-z0-9_-]", "_");
        if (clean.isEmpty()) {
            clean = "hologram";
        }
        return clean;
    }
}
