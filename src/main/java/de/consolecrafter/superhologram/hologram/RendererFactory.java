package de.consolecrafter.superhologram.hologram;

public final class RendererFactory {

    private static final String MODERN_CLASS = "de.consolecrafter.superhologram.hologram.ModernRenderer";

    private RendererFactory() {
    }

    public static HologramRenderer create() {
        if (!classExists("org.bukkit.entity.TextDisplay")) {
            return new LegacyRenderer();
        }
        if (!classExists("org.bukkit.entity.Interaction")) {
            return new LegacyRenderer();
        }
        if (!classExists("net.kyori.adventure.text.Component")) {
            return new LegacyRenderer();
        }

        try {
            Class<?> type = Class.forName(MODERN_CLASS);
            return (HologramRenderer) type.getDeclaredConstructor().newInstance();
        } catch (Throwable error) {
            return new LegacyRenderer();
        }
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (Throwable error) {
            return false;
        }
    }
}
