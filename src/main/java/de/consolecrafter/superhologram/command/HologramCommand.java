package de.consolecrafter.superhologram.command;

import de.consolecrafter.superhologram.SuperHologram;
import de.consolecrafter.superhologram.hologram.Hologram;
import de.consolecrafter.superhologram.hologram.HologramType;
import de.consolecrafter.superhologram.hologram.HologramManager;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HologramCommand implements CommandExecutor {

    private final SuperHologram plugin;

    public HologramCommand(SuperHologram plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(plugin.getPluginConfig().getPermission())) {
            sender.sendMessage(plugin.getPluginConfig().message("&cDazu hast du keine Rechte."));
            return true;
        }

        if (args.length == 0) {
            help(sender);
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);

        if (action.equals("create") || action.equals("erstellen")) {
            create(sender, args);
        } else if (action.equals("add") || action.equals("hinzufuegen")) {
            addLine(sender, args);
        } else if (action.equals("set") || action.equals("setzen")) {
            setLine(sender, args);
        } else if (action.equals("remove") || action.equals("entfernen")) {
            removeLine(sender, args);
        } else if (action.equals("move") || action.equals("verschieben")) {
            move(sender, args);
        } else if (action.equals("center") || action.equals("zentrieren")) {
            center(sender, args);
        } else if (action.equals("delete") || action.equals("loeschen")) {
            delete(sender, args);
        } else if (action.equals("list") || action.equals("liste")) {
            list(sender);
        } else if (action.equals("typ") || action.equals("type")) {
            type(sender, args);
        } else if (action.equals("befehl") || action.equals("command")) {
            command(sender, args);
        } else if (action.equals("nachricht") || action.equals("message")) {
            message(sender, args);
        } else if (action.equals("nachrichten") || action.equals("messages")) {
            messages(sender, args);
        } else if (action.equals("npc")) {
            npc(sender, args);
        } else if (action.equals("info")) {
            info(sender, args);
        } else if (action.equals("reload") || action.equals("neuladen")) {
            reload(sender);
        } else {
            help(sender);
        }

        return true;
    }

    private void create(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram create <Name> [Art]"));
            return;
        }

        String name = args[1];
        if (!name.matches("[A-Za-z0-9_-]{1,32}")) {
            sender.sendMessage(plugin.getPluginConfig().message("&cDer Name darf nur Buchstaben, Zahlen, _ und - enthalten."));
            return;
        }

        HologramManager manager = plugin.getHologramManager();
        if (manager.exists(name)) {
            sender.sendMessage(plugin.getPluginConfig().message("&cEin Hologramm mit dem Namen '" + name + "' gibt es schon."));
            return;
        }

        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }

        HologramType type = HologramType.STANDARD;
        if (args.length >= 3) {
            type = HologramType.from(args[2]);
            if (type == null) {
                sender.sendMessage(plugin.getPluginConfig().message("&cUnbekannte Art. Moeglich: " + types()));
                return;
            }
        }

        Location location = player.getLocation();
        Hologram hologram = new Hologram(name);
        hologram.setPosition(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        hologram.setType(type);
        hologram.setNpcType(plugin.getPluginConfig().getDefaultNpc());
        hologram.addLine("&e" + name);

        manager.add(hologram);
        plugin.saveHolograms();
        manager.render(hologram);

        sender.sendMessage(plugin.getPluginConfig().message("&aHologramm '&e" + name + "&a' erstellt (&e" + type.getDisplayName() + "&a)."));
        sender.sendMessage(plugin.getPluginConfig().message("&7Zeilen: &e/hologram add " + name + " <Text>"));
    }

    private void addLine(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram add <Name> <Text>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        hologram.addLine(join(args, 2));
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aZeile hinzugefuegt. Das Hologramm hat jetzt &e" + hologram.getLineCount() + "&a Zeile(n)."));
    }

    private void setLine(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram set <Name> <Zeile> <Text>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        Integer index = lineIndex(sender, args[2], hologram);
        if (index == null) {
            return;
        }

        List<String> lines = new ArrayList<String>(hologram.getLines());
        lines.set(index.intValue(), join(args, 3));
        hologram.setLines(lines);
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aZeile &e" + (index.intValue() + 1) + "&a geaendert."));
    }

    private void removeLine(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram remove <Name> <Zeile>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        Integer index = lineIndex(sender, args[2], hologram);
        if (index == null) {
            return;
        }

        List<String> lines = new ArrayList<String>(hologram.getLines());
        lines.remove(index.intValue());
        hologram.setLines(lines);
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aZeile &e" + (index.intValue() + 1) + "&a geloescht."));
    }

    private void move(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram move <Name>"));
            return;
        }

        Player player = asPlayer(sender);
        if (player == null) {
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        Location location = player.getLocation();
        hologram.setPosition(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aHologramm '" + hologram.getName() + "' verschoben."));
    }

    private void center(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram center <Name>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        double x = Math.floor(hologram.getX()) + 0.5D;
        double z = Math.floor(hologram.getZ()) + 0.5D;
        hologram.setPosition(hologram.getWorld(), x, hologram.getY(), z, hologram.getYaw(), hologram.getPitch());
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aHologramm '" + hologram.getName() + "' mittig gesetzt."));
    }

    private void delete(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram delete <Name>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        plugin.getHologramManager().removeEntities(hologram.getName());
        plugin.getHologramManager().remove(hologram.getName());
        plugin.saveHolograms();
        sender.sendMessage(plugin.getPluginConfig().message("&aHologramm '" + hologram.getName() + "' geloescht."));
    }

    private void list(CommandSender sender) {
        HologramManager manager = plugin.getHologramManager();
        if (manager.size() == 0) {
            sender.sendMessage(plugin.getPluginConfig().message("&7Es gibt noch keine Hologramme."));
            return;
        }

        sender.sendMessage(plugin.getPluginConfig().message("&7Hologramme (&e" + manager.size() + "&7):"));
        for (Hologram hologram : manager.all()) {
            sender.sendMessage(plugin.getPluginConfig().message("&e - " + hologram.getName() + " &7(" + hologram.getType().getDisplayName()
                    + ", " + hologram.getLineCount() + " Zeilen, " + hologram.getWorld() + " " + format(hologram.getX())
                    + " " + format(hologram.getY()) + " " + format(hologram.getZ()) + ")"));
        }
    }

    private void type(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram typ <Name> <Art>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        HologramType type = HologramType.from(args[2]);
        if (type == null) {
            sender.sendMessage(plugin.getPluginConfig().message("&cUnbekannte Art. Moeglich: " + types()));
            return;
        }

        hologram.setType(type);
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aArt von '" + hologram.getName() + "' ist jetzt " + type.getDisplayName() + "."));
    }

    private void command(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram befehl <Name> [Befehl]"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        if (args.length < 3) {
            sender.sendMessage(plugin.getPluginConfig().message("&7Befehl: &e" + (hologram.getCommand().isEmpty() ? "-" : hologram.getCommand())));
            return;
        }

        hologram.setCommand(join(args, 2));
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aKlick-Befehl gesetzt. Platzhalter: %player%"));
    }

    private void message(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram nachricht <Name> [Text]"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        if (args.length < 3) {
            hologram.clearMessages();
            plugin.saveHolograms();
            sender.sendMessage(plugin.getPluginConfig().message("&aAlle Nachrichten entfernt."));
            return;
        }

        hologram.addMessage(join(args, 2));
        plugin.saveHolograms();
        sender.sendMessage(plugin.getPluginConfig().message("&aNachricht hinzugefuegt (&e" + hologram.getMessages().size() + "&a)."));
    }

    private void messages(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram nachrichten <Name>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        if (hologram.getMessages().isEmpty()) {
            sender.sendMessage(plugin.getPluginConfig().message("&7Es sind noch keine Nachrichten gesetzt."));
            return;
        }

        for (int i = 0; i < hologram.getMessages().size(); i++) {
            sender.sendMessage(plugin.getPluginConfig().message("&e" + (i + 1) + ". &f" + hologram.getMessages().get(i)));
        }
    }

    private void npc(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram npc <Name> [Typ]"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        if (args.length < 3) {
            sender.sendMessage(plugin.getPluginConfig().message("&7NPC-Typ von '&e" + hologram.getName() + "&7': &e" + hologram.getNpcType()));
            return;
        }

        String npcType = args[2].toUpperCase(Locale.ROOT);
        if (!isNpcType(npcType)) {
            sender.sendMessage(plugin.getPluginConfig().message("&cUnbekannter NPC-Typ: " + args[2]));
            return;
        }

        hologram.setNpcType(npcType);
        hologram.setType(HologramType.NPC);
        saveAndRender(hologram);
        sender.sendMessage(plugin.getPluginConfig().message("&aNPC '&e" + hologram.getName() + "&a' ist jetzt ein &e" + npcType + "&a."));
    }

    private void info(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(plugin.getPluginConfig().message("&cNutzung: /hologram info <Name>"));
            return;
        }

        Hologram hologram = getHologram(sender, args[1]);
        if (hologram == null) {
            return;
        }

        sender.sendMessage(plugin.getPluginConfig().message("&7Name: &e" + hologram.getName()));
        sender.sendMessage(plugin.getPluginConfig().message("&7Art: &e" + hologram.getType().getDisplayName()));
        sender.sendMessage(plugin.getPluginConfig().message("&7Ort: &e" + hologram.getWorld() + " " + format(hologram.getX())
                + " " + format(hologram.getY()) + " " + format(hologram.getZ())));
        sender.sendMessage(plugin.getPluginConfig().message("&7Zeilen: &e" + hologram.getLineCount()));
        sender.sendMessage(plugin.getPluginConfig().message("&7Befehl: &e" + (hologram.getCommand().isEmpty() ? "-" : hologram.getCommand())));
        sender.sendMessage(plugin.getPluginConfig().message("&7Nachrichten: &e" + hologram.getMessages().size()));
        if (hologram.getType() == HologramType.NPC) {
            sender.sendMessage(plugin.getPluginConfig().message("&7NPC-Typ: &e" + hologram.getNpcType()));
        }
    }

    private void reload(CommandSender sender) {
        plugin.getPluginConfig().load();
        plugin.loadHolograms();
        sender.sendMessage(plugin.getPluginConfig().message("&aKonfiguration und Hologramme neu geladen."));
    }

    private void help(CommandSender sender) {
        sender.sendMessage(plugin.getPluginConfig().message("&7Befehle:"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram create <Name> [Art] &7- Hologramm oder NPC anlegen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram add <Name> <Text> &7- Zeile hinzufuegen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram set <Name> <Zeile> <Text> &7- Zeile aendern"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram remove <Name> <Zeile> &7- Zeile loeschen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram move <Name> &7- zu dir verschieben"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram center <Name> &7- mittig setzen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram type <Name> <Art> &7- Art aendern"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram command <Name> <Befehl> &7- Klick-Befehl setzen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram message <Name> <Text> &7- NPC-Nachricht hinzufuegen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram npc <Name> [Typ] &7- NPC-Typ aendern"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram delete <Name> &7- loeschen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram list &7- alle anzeigen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram info <Name> &7- Details anzeigen"));
        sender.sendMessage(plugin.getPluginConfig().message("&e/hologram reload &7- neu laden"));
    }

    private Hologram getHologram(CommandSender sender, String name) {
        Hologram hologram = plugin.getHologramManager().get(name);
        if (hologram == null) {
            sender.sendMessage(plugin.getPluginConfig().message("&cEs gibt kein Hologramm namens '" + name + "'."));
        }
        return hologram;
    }

    private Integer lineIndex(CommandSender sender, String raw, Hologram hologram) {
        int number;
        try {
            number = Integer.parseInt(raw);
        } catch (NumberFormatException error) {
            sender.sendMessage(plugin.getPluginConfig().message("&c'" + raw + "' ist keine Zeilennummer."));
            return null;
        }

        int index = number - 1;
        if (index < 0 || index >= hologram.getLineCount()) {
            sender.sendMessage(plugin.getPluginConfig().message("&cEs gibt keine Zeile " + number + "."));
            return null;
        }
        return Integer.valueOf(index);
    }

    private void saveAndRender(Hologram hologram) {
        plugin.saveHolograms();
        plugin.getHologramManager().render(hologram);
    }

    private Player asPlayer(CommandSender sender) {
        if (sender instanceof Player) {
            return (Player) sender;
        }
        sender.sendMessage(plugin.getPluginConfig().message("&cDas geht nur als Spieler."));
        return null;
    }

    private boolean isNpcType(String name) {
        try {
            EntityType type = EntityType.valueOf(name);
            if (!type.isSpawnable()) {
                return false;
            }
            Class<?> entityClass = type.getEntityClass();
            return entityClass != null && LivingEntity.class.isAssignableFrom(entityClass);
        } catch (Exception error) {
            return false;
        }
    }

    private String join(String[] args, int start) {
        StringBuilder builder = new StringBuilder();
        for (int i = start; i < args.length; i++) {
            if (i > start) {
                builder.append(' ');
            }
            builder.append(args[i]);
        }
        return builder.toString();
    }

    private String format(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private String types() {
        StringBuilder builder = new StringBuilder();
        for (HologramType type : HologramType.values()) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(type.name());
        }
        return builder.toString();
    }
}
