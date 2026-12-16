package de.consolecrafter.superhologram.hologram;

import org.bukkit.entity.Entity;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

import java.util.List;

public final class HologramMarker {

    private static final String KEY = "superhologram";

    private HologramMarker() {
    }

    public static void mark(Plugin plugin, Entity entity, String name) {
        entity.setMetadata(KEY, new FixedMetadataValue(plugin, name));
    }

    public static boolean isHologram(Plugin plugin, Entity entity) {
        return nameOf(plugin, entity) != null;
    }

    public static String nameOf(Plugin plugin, Entity entity) {
        if (!entity.hasMetadata(KEY)) {
            return null;
        }

        List<MetadataValue> values = entity.getMetadata(KEY);
        for (int i = 0; i < values.size(); i++) {
            MetadataValue value = values.get(i);
            if (value.getOwningPlugin() != plugin) {
                continue;
            }
            Object raw = value.value();
            return raw == null ? "" : raw.toString();
        }
        return null;
    }
}
