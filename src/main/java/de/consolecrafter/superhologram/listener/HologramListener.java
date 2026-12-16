package de.consolecrafter.superhologram.listener;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.hologram.Hologram;
import de.consolecrafter.superhologram.hologram.HologramMarker;
import de.consolecrafter.superhologram.hologram.HologramType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HologramListener implements Listener {

    private final SuperHologram plugin;
    private final Map<UUID, Long> lastClick;

    public HologramListener(SuperHologram plugin) {
        this.plugin = plugin;
        this.lastClick = new HashMap<UUID, Long>();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (HologramMarker.isHologram(plugin, event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent event) {
        if (HologramMarker.isHologram(plugin, event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        handleClick(event.getPlayer(), event.getRightClicked(), event);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInteractAt(PlayerInteractAtEntityEvent event) {
        handleClick(event.getPlayer(), event.getRightClicked(), event);
    }

    private void handleClick(Player player, Entity entity, PlayerInteractEntityEvent event) {
        String name = HologramMarker.nameOf(plugin, entity);
        if (name == null) {
            return;
        }

        Hologram hologram = plugin.getHologramManager().get(name);
        if (hologram == null) {
            return;
        }

        if (hologram.getType() != HologramType.NPC && !hologram.isClickable()) {
            return;
        }

        if (tooFast(player)) {
            return;
        }

        event.setCancelled(true);

        String command = hologram.getCommand().replace("%player%", player.getName());
        if (!command.isEmpty()) {
            if (command.toLowerCase().startsWith("console:")) {
                command = command.substring("console:".length()).trim();
                plugin.getServer().dispatchCommand(plugin.getServer().getConsoleSender(), command);
            } else {
                if (command.startsWith("/")) {
                    command = command.substring(1);
                }
                plugin.getServer().dispatchCommand(player, command);
            }
        }

        for (int i = 0; i < hologram.getMessages().size(); i++) {
            String message = hologram.getMessages().get(i).replace("%player%", player.getName());
            player.sendMessage(plugin.getPluginConfig().color(message));
        }
    }

    private boolean tooFast(Player player) {
        long now = System.currentTimeMillis();
        Long last = lastClick.get(player.getUniqueId());

        if (last != null && now - last < 250L) {
            return true;
        }

        lastClick.put(player.getUniqueId(), now);
        return false;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastClick.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkLoad(ChunkLoadEvent event) {
        plugin.getHologramManager().renderChunk(event.getChunk());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onChunkUnload(ChunkUnloadEvent event) {
        Entity[] entities = event.getChunk().getEntities();
        for (int i = 0; i < entities.length; i++) {
            if (HologramMarker.isHologram(plugin, entities[i])) {
                entities[i].remove();
            }
        }
    }
}
