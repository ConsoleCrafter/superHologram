package de.consolecrafter.superhologram.hologram;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.util.EntityOptions;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;

import java.util.List;

public class LegacyRenderer implements HologramRenderer {

    @Override
    public void render(SuperHologram plugin, Hologram hologram, Location location) {
        World world = location.getWorld();
        if (world == null) {
            return;
        }

        List<String> lines = hologram.getLines();
        for (int i = 0; i < lines.size(); i++) {
            Location lineLocation = location.clone().add(0.0D, -i * 0.25D, 0.0D);
            ArmorStand stand = (ArmorStand) world.spawnEntity(lineLocation, EntityType.ARMOR_STAND);
            stand.setGravity(false);
            stand.setVisible(false);
            stand.setMarker(true);
            stand.setSmall(true);
            stand.setBasePlate(false);
            stand.setArms(false);
            EntityOptions.setSilent(stand, true);
            EntityOptions.setInvulnerable(stand, true);
            EntityOptions.setPersistent(stand, false);
            stand.setCustomName(ChatColor.translateAlternateColorCodes('&', lines.get(i)));
            stand.setCustomNameVisible(true);
            HologramMarker.mark(plugin, stand, hologram.getName());
        }

        if (hologram.isClickable()) {
            ArmorStand click = (ArmorStand) world.spawnEntity(location, EntityType.ARMOR_STAND);
            click.setGravity(false);
            click.setVisible(false);
            click.setMarker(false);
            click.setSmall(true);
            click.setBasePlate(false);
            click.setArms(false);
            EntityOptions.setSilent(click, true);
            EntityOptions.setInvulnerable(click, true);
            EntityOptions.setPersistent(click, false);
            click.setCustomNameVisible(false);
            HologramMarker.mark(plugin, click, hologram.getName());
        }
    }
}
