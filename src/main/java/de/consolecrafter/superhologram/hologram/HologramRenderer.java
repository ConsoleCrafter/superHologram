package de.consolecrafter.superhologram.hologram;

import de.consolecrafter.superhologram.SuperHologram;
import org.bukkit.Location;

public interface HologramRenderer {

    void render(SuperHologram plugin, Hologram hologram, Location location);
}
