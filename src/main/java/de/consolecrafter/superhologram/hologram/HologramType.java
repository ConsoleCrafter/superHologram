package de.consolecrafter.superhologram.hologram;

import java.util.Locale;

public enum HologramType {

    STANDARD("Standard"),
    FRAME("Frame"),
    STATIONARY("Stationary"),
    CLICKABLE("Clickable"),
    NPC("NPC");

    private final String displayName;

    HologramType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static HologramType from(String text) {
        if (text == null) {
            return null;
        }

        String value = text.trim().toUpperCase(Locale.ROOT);
        if (value.equals("STANDARD") || value.equals("NORMAL")) {
            return STANDARD;
        }
        if (value.equals("FRAME") || value.equals("RAHMEN") || value.equals("FILLED")) {
            return FRAME;
        }
        if (value.equals("STATIONARY") || value.equals("STATIONAER") || value.equals("FIX")) {
            return STATIONARY;
        }
        if (value.equals("CLICKABLE") || value.equals("KLICKBAR") || value.equals("CLICK")) {
            return CLICKABLE;
        }
        if (value.equals("NPC")) {
            return NPC;
        }
        return null;
    }
}
