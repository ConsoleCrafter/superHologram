package de.consolecrafter.superhologram.hologram;

import de.consolecrafter.superhologram.SuperHologram;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class HologramManager {

    private final SuperHologram plugin;
    private final HologramRenderer renderer;
    private final NpcRenderer npcRenderer;
    private final Map<String, Hologram> holograms;

    public HologramManager(SuperHologram plugin) {
        this.plugin = plugin;
        this.renderer = RendererFactory.create();
        this.npcRenderer = new NpcRenderer();
        this.holograms = new LinkedHashMap<String, Hologram>();
    }

    public void add(Hologram hologram) {
        holograms.put(hologram.getName().toLowerCase(Locale.ROOT), hologram);
    }

    public Hologram get(String name) {
        if (name == null) {
            return null;
        }
        return holograms.get(name.toLowerCase(Locale.ROOT));
    }

    public boolean exists(String name) {
        return get(name) != null;
    }

    public Collection<Hologram> all() {
        return holograms.values();
    }

    public int size() {
        return holograms.size();
    }

    public void clear() {
        holograms.clear();
    }

    public void remove(String name) {
        if (name != null) {
            holograms.remove(name.toLowerCase(Locale.ROOT));
        }
    }

    public Location getLocation(Hologram hologram) {
        World world = Bukkit.getWorld(hologram.getWorld());
        if (world == null) {
            return null;
        }
        return new Location(world, hologram.getX(), hologram.getY(), hologram.getZ(), hologram.getYaw(), hologram.getPitch());
    }

    public void renderAll() {
        for (Hologram hologram : holograms.values()) {
            render(hologram);
        }
    }

    public void render(Hologram hologram) {
        Location location = getLocation(hologram);
        if (location == null) {
            plugin.getLogger().warning("World '" + hologram.getWorld() + "' for hologram '" + hologram.getName() + "' not found.");
            return;
        }

        removeEntities(hologram.getName());
        if (!location.getChunk().isLoaded()) {
            return;
        }

        if (hologram.getType() == HologramType.NPC) {
            npcRenderer.render(plugin, hologram, location);
        } else if (hologram.getLineCount() > 0) {
            renderer.render(plugin, hologram, location);
        }
    }

    public void renderChunk(Chunk chunk) {
        for (Hologram hologram : holograms.values()) {
            if (!isInChunk(hologram, chunk)) {
                continue;
            }

            Location location = getLocation(hologram);
            if (location == null) {
                continue;
            }

            removeEntitiesInChunk(chunk, hologram.getName());

            if (hologram.getType() == HologramType.NPC) {
                npcRenderer.render(plugin, hologram, location);
            } else if (hologram.getLineCount() > 0) {
                renderer.render(plugin, hologram, location);
            }
        }
    }

    public void removeEntities(String name) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                String owner = HologramMarker.nameOf(plugin, entity);
                if (owner != null && owner.equalsIgnoreCase(name)) {
                    entity.remove();
                }
            }
        }
    }

    public void removeEntitiesInChunk(Chunk chunk, String name) {
        Entity[] entities = chunk.getEntities();
        for (int i = 0; i < entities.length; i++) {
            String owner = HologramMarker.nameOf(plugin, entities[i]);
            if (owner != null && owner.equalsIgnoreCase(name)) {
                entities[i].remove();
            }
        }
    }

    public void removeAllEntities() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
                if (HologramMarker.isHologram(plugin, entity)) {
                    entity.remove();
                }
            }
        }
    }

    private boolean isInChunk(Hologram hologram, Chunk chunk) {
        return hologram.getWorld() != null
                && hologram.getWorld().equals(chunk.getWorld().getName())
                && hologram.getChunkX() == chunk.getX()
                && hologram.getChunkZ() == chunk.getZ();
    }
}
