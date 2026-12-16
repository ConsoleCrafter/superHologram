package de.consolecrafter.superhologram.util;

import java.util.ArrayList;
import java.util.List;

public final class Frame {

    private Frame() {
    }

    public static List<String> wrap(List<String> lines) {
        int width = 0;
        for (int i = 0; i < lines.size(); i++) {
            width = Math.max(width, visibleWidth(lines.get(i)));
        }

        List<String> result = new ArrayList<String>();
        result.add("&8▛" + repeat("▀", width + 2) + "▜");

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int spaces = width - visibleWidth(line);
            result.add("&8▌ &r" + line + repeat(" ", spaces) + " &8▐");
        }

        result.add("&8▙" + repeat("▄", width + 2) + "▟");
        return result;
    }

    public static int visibleWidth(String text) {
        if (text == null) {
            return 0;
        }

        String clean = text.replaceAll("(?i)&x(&[0-9a-f]){6}|&#[0-9a-f]{6}|&[0-9a-fk-or]|§x(§[0-9a-f]){6}|§[0-9a-fk-or]", "");
        return clean.codePointCount(0, clean.length());
    }

    private static String repeat(String text, int amount) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < amount; i++) {
            builder.append(text);
        }
        return builder.toString();
    }
}
