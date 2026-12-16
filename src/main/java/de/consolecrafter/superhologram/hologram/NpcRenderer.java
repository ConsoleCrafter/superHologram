package de.consolecrafter.superhologram.hologram;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.util.EntityOptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.List;
import java.util.Locale;

public class NpcRenderer {

    public void render(SuperHologram plugin, Hologram hologram, Location location) {
        World world = location.getWorld();
        if (world == null) {
            return;
        }

        EntityType type = findType(hologram.getNpcType());
        if (type == null) {
            plugin.getLogger().warning("Unknown NPC type '" + hologram.getNpcType() + "' for " + hologram.getName() + ". Using VILLAGER.");
            type = EntityType.VILLAGER;
        }

        Entity entity = world.spawnEntity(location, type);
        if (!(entity instanceof LivingEntity)) {
            entity.remove();
            plugin.getLogger().warning("NPC type " + type.name() + " is not a living entity. " + hologram.getName() + " was not shown.");
            return;
        }

        LivingEntity living = (LivingEntity) entity;
        EntityOptions.setAI(living, false);
        EntityOptions.setGravity(living, false);
        EntityOptions.setSilent(living, true);
        EntityOptions.setInvulnerable(living, true);
        EntityOptions.setCollidable(living, false);
        EntityOptions.setPersistent(living, false);
        living.setRemoveWhenFarAway(false);
        living.setCustomName(ChatColor.translateAlternateColorCodes('&', displayName(hologram)));
        living.setCustomNameVisible(true);

        HologramMarker.mark(plugin, living, hologram.getName());
    }

    private String displayName(Hologram hologram) {
        List<String> lines = hologram.getLines();
        if (lines.isEmpty()) {
            return hologram.getName();
        }
        return lines.get(0);
    }

    private EntityType findType(String name) {
        if (name == null) {
            return null;
        }

        try {
            EntityType type = EntityType.valueOf(name.trim().toUpperCase(Locale.ROOT));
            if (!type.isSpawnable()) {
                return null;
            }
            Class<? extends Entity> entityClass = type.getEntityClass();
            if (entityClass == null || !LivingEntity.class.isAssignableFrom(entityClass)) {
                return null;
            }
            return type;
        } catch (Exception error) {
            return null;
        }
    }
}
