package de.consolecrafter.superhologram.hologram;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hologram {

    private final String name;
    private String world;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private HologramType type;
    private String command;
    private String npcType;
    private final List<String> lines;
    private final List<String> messages;

    public Hologram(String name) {
        this.name = name;
        this.world = "world";
        this.type = HologramType.STANDARD;
        this.command = "";
        this.npcType = "VILLAGER";
        this.lines = new ArrayList<String>();
        this.messages = new ArrayList<String>();
    }

    public String getName() {
        return name;
    }

    public String getWorld() {
        return world;
    }

    public void setWorld(String world) {
        this.world = world;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    public float getYaw() {
        return yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPosition(String world, double x, double y, double z, float yaw, float pitch) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public HologramType getType() {
        return type;
    }

    public void setType(HologramType type) {
        this.type = type == null ? HologramType.STANDARD : type;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command == null ? "" : command;
    }

    public String getNpcType() {
        return npcType;
    }

    public void setNpcType(String npcType) {
        this.npcType = npcType == null ? "VILLAGER" : npcType;
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public void setLines(List<String> newLines) {
        lines.clear();
        if (newLines != null) {
            lines.addAll(newLines);
        }
    }

    public void addLine(String line) {
        lines.add(line);
    }

    public int getLineCount() {
        return lines.size();
    }

    public List<String> getMessages() {
        return Collections.unmodifiableList(messages);
    }

    public void setMessages(List<String> newMessages) {
        messages.clear();
        if (newMessages != null) {
            messages.addAll(newMessages);
        }
    }

    public void addMessage(String message) {
        messages.add(message);
    }

    public void clearMessages() {
        messages.clear();
    }

    public boolean isClickable() {
        return type == HologramType.CLICKABLE || !command.isEmpty();
    }

    public boolean isStationary() {
        return type == HologramType.STATIONARY;
    }

    public boolean hasFrame() {
        return type == HologramType.FRAME;
    }

    public int getChunkX() {
        return (int) Math.floor(x) >> 4;
    }

    public int getChunkZ() {
        return (int) Math.floor(z) >> 4;
    }
}
