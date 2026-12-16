package de.consolecrafter.superhologram.hologram;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.util.Frame;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.TextDisplay;

import java.util.List;

public class ModernRenderer implements HologramRenderer {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    @Override
    public void render(SuperHologram plugin, Hologram hologram, Location location) {
        World world = location.getWorld();
        if (world == null) {
            return;
        }

        List<String> lines = hologram.getLines();
        if (hologram.hasFrame()) {
            lines = Frame.wrap(lines);
        }

        TextDisplay display = (TextDisplay) world.spawnEntity(location, EntityType.TEXT_DISPLAY);
        display.text(buildText(lines));
        display.setBillboard(hologram.isStationary() ? Display.Billboard.FIXED : Display.Billboard.CENTER);
        display.setAlignment(TextDisplay.TextAlignment.CENTER);
        display.setShadowed(plugin.getPluginConfig().isShadow());
        display.setSeeThrough(false);
        display.setLineWidth(200);
        display.setViewRange((float) plugin.getPluginConfig().getViewRange());
        display.setGravity(false);
        display.setPersistent(false);
        display.setInvulnerable(true);
        display.setDefaultBackground(false);

        if (hologram.hasFrame()) {
            display.setBackgroundColor(Color.fromARGB(150, 0, 0, 0));
        } else {
            display.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
        }

        HologramMarker.mark(plugin, display, hologram.getName());

        if (hologram.isClickable()) {
            createClickArea(plugin, hologram, location, lines);
        }
    }

    private Component buildText(List<String> lines) {
        Component text = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                text = text.append(Component.newline());
            }
            text = text.append(LEGACY.deserialize(lines.get(i)));
        }
        return text;
    }

    private void createClickArea(SuperHologram plugin, Hologram hologram, Location location, List<String> lines) {
        int width = 0;
        for (int i = 0; i < lines.size(); i++) {
            int length = Frame.visibleWidth(lines.get(i));
            if (length > width) {
                width = length;
            }
        }

        Interaction click = (Interaction) location.getWorld().spawnEntity(location, EntityType.INTERACTION);
        click.setInteractionWidth(Math.max(1.0F, width * 0.15F));
        click.setInteractionHeight(Math.max(0.6F, lines.size() * 0.3F + 0.3F));
        click.setResponsive(true);
        click.setGravity(false);
        click.setPersistent(false);
        click.setInvulnerable(true);
        HologramMarker.mark(plugin, click, hologram.getName());
    }
}
