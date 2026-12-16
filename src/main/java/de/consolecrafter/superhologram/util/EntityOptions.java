package de.consolecrafter.superhologram.util;

import org.bukkit.entity.Entity;

public final class EntityOptions {

    private EntityOptions() {
    }

    public static void setAI(Entity entity, boolean value) {
        if (invoke(entity, "setAI", value)) {
            return;
        }

        try {
            Object handle = entity.getClass().getMethod("getHandle").invoke(entity);
            handle.getClass().getMethod("setNoAI", boolean.class).invoke(handle, Boolean.valueOf(!value));
        } catch (Exception error) {
        }
    }

    public static void setSilent(Entity entity, boolean value) {
        invoke(entity, "setSilent", value);
    }

    public static void setPersistent(Entity entity, boolean value) {
        invoke(entity, "setPersistent", value);
    }

    public static void setInvulnerable(Entity entity, boolean value) {
        invoke(entity, "setInvulnerable", value);
    }

    public static void setCollidable(Entity entity, boolean value) {
        invoke(entity, "setCollidable", value);
    }

    public static void setGravity(Entity entity, boolean value) {
        invoke(entity, "setGravity", value);
    }

    private static boolean invoke(Entity entity, String method, boolean value) {
        try {
            entity.getClass().getMethod(method, boolean.class).invoke(entity, Boolean.valueOf(value));
            return true;
        } catch (Exception error) {
            return false;
        }
    }
}
