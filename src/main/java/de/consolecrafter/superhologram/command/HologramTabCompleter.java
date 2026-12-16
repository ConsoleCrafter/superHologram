package de.consolecrafter.superhologram.command;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.hologram.Hologram;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HologramTabCompleter implements TabCompleter {

    private static final List<String> ACTIONS = Arrays.asList(
            "create", "add", "set", "remove", "move", "center", "delete",
            "list", "type", "command", "message", "messages", "npc", "info", "reload");

    private static final List<String> WITH_NAME = Arrays.asList(
            "add", "set", "remove", "move", "center", "delete",
            "type", "command", "message", "messages", "npc", "info");

    private static final List<String> TYPES = Arrays.asList(
            "standard", "frame", "stationary", "clickable", "npc");

    private final SuperHologram plugin;

    public HologramTabCompleter(SuperHologram plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<String>();

        if (args.length == 1) {
            filter(result, ACTIONS, args[0]);
            return result;
        }

        String action = args[0].toLowerCase(Locale.ROOT);

        if (args.length == 2 && WITH_NAME.contains(action)) {
            List<String> names = new ArrayList<String>();
            for (Hologram hologram : plugin.getHologramManager().all()) {
                names.add(hologram.getName());
            }
            filter(result, names, args[1]);
            return result;
        }

        if (args.length == 3 && (action.equals("create") || action.equals("type"))) {
            filter(result, TYPES, args[2]);
            return result;
        }

        if (args.length == 3 && action.equals("npc")) {
            List<String> npcTypes = new ArrayList<String>();
            EntityType[] all = EntityType.values();
            for (int i = 0; i < all.length; i++) {
                EntityType type = all[i];
                if (!type.isSpawnable()) {
                    continue;
                }
                Class<?> entityClass = type.getEntityClass();
                if (entityClass != null && LivingEntity.class.isAssignableFrom(entityClass)) {
                    npcTypes.add(type.name().toLowerCase(Locale.ROOT));
                }
            }
            Collections.sort(npcTypes);
            filter(result, npcTypes, args[2]);
            return result;
        }

        return result;
    }

    private void filter(List<String> result, List<String> options, String start) {
        String lower = start.toLowerCase(Locale.ROOT);
        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            if (option.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(option);
            }
        }
    }
}
