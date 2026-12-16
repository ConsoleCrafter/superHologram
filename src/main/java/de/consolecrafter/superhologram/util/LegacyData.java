package de.consolecrafter.superhologram.util;

import de.consolecrafter.superhologram.SuperHologram;

import java.io.File;

public final class LegacyData {

    private LegacyData() {
    }

    public static File findOldFolder(SuperHologram plugin) {
        File parent = plugin.getDataFolder().getParentFile();
        if (parent == null) {
            return null;
        }

        String[] names = {"superHologram", "superhologram", "Superhologram"};
        for (int i = 0; i < names.length; i++) {
            File folder = new File(parent, names[i]);
            if (!folder.isDirectory()) {
                continue;
            }

            try {
                if (folder.getCanonicalFile().equals(plugin.getDataFolder().getCanonicalFile())) {
                    continue;
                }
            } catch (Exception ignored) {
            }

            return folder;
        }
        return null;
    }
}
