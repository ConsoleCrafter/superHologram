# SuperHologram

Floating text, framed displays, clickable holograms and NPCs for Spigot and Paper.

SuperHologram is a small, lightweight plugin for servers that want clean holograms without a huge setup. Create a hologram where you stand, add lines, pick a style and you are done. Old holograms from the original SuperHologram plugin are imported automatically.

## Features

- Five hologram types: standard, frame, stationary, clickable and NPC
- Clean floating text with optional shadow and custom view range
- Frames with filled corners for menus, shops and info boards
- Clickable displays with player commands, console commands and chat messages
- NPCs that use the first hologram line as their name tag
- Tab completion for commands, names, types and entity types
- Automatic import of old `hologram/*.txt` files and old `holograms.yml` files
- Old `config.yml` settings are copied on the first start
- Simple YAML storage in `plugins/SuperHologram/holograms.yml`
- Works from Minecraft 1.8.8 to 26.4 with one jar
- Modern text displays on Paper 1.19.4+ and armor stand fallback on older servers
- No dependencies, no database, no setup wizard

## Requirements

- Spigot or Paper 1.8.8 - 26.4
- Java 8 or newer (the server version decides the required Java runtime)

## Installation

1. Download the latest `SuperHologram-0.0.1.jar`.
2. Put the jar into your server's `plugins` folder.
3. Start the server.
4. Run `/hologram` to see all commands.

## Commands

| Command | Description |
| --- | --- |
| `/hologram create <name> [type]` | Create a hologram where you stand |
| `/hologram add <name> <text>` | Add a line |
| `/hologram set <name> <line> <text>` | Change a line |
| `/hologram remove <name> <line>` | Remove a line |
| `/hologram move <name>` | Move a hologram to your position |
| `/hologram center <name>` | Center a hologram on its block |
| `/hologram type <name> <type>` | Change the type |
| `/hologram command <name> <command>` | Set a click command |
| `/hologram message <name> <text>` | Add a click message |
| `/hologram message <name>` | Clear all click messages |
| `/hologram messages <name>` | List all click messages |
| `/hologram npc <name> [entity]` | Turn a hologram into an NPC or change its entity |
| `/hologram info <name>` | Show details |
| `/hologram list` | List all holograms |
| `/hologram delete <name>` | Delete a hologram |
| `/hologram reload` | Reload config and holograms |

Aliases: `/holo`, `/holograms`, `/sh`.

German command names such as `typ`, `befehl`, `nachricht` and `nachrichten` still work.

## Types

| Type | Description |
| --- | --- |
| `standard` | Normal floating text |
| `frame` | Text inside a dark frame with filled corners |
| `stationary` | Text that keeps its direction on Paper 1.19.4+; older servers use normal armor stand text |
| `clickable` | Floating text with a click area |
| `npc` | A living entity with the first line as its name tag |

Old names `rahmen`, `stationaer` and `klickbar` are still accepted.

## Click actions

Set a command with `/hologram command <name> <command>`.

- `%player%` is replaced with the player name.
- A command without a prefix runs as the player.
- A command starting with `console:` runs from the console.

Examples:

```text
/hologram command shop say Welcome %player%
/hologram command shop console: give %player% diamond 1
/hologram message shop &aThanks for visiting!
```

## NPCs

```text
/hologram npc guide VILLAGER
/hologram npc guard ZOMBIE
```

The first hologram line becomes the NPC name. NPCs have no AI, do not move, are silent, cannot be pushed and cannot be damaged. Right-clicking an NPC runs its command and messages.

On 1.8 the plugin disables NPC AI through the server internals. On newer servers it uses the normal Bukkit API.

## Configuration

`plugins/SuperHologram/config.yml`

```yaml
prefix: '&8[&6SuperHologram&8]&f '
permission: 'hologram.admin'
standard-npc: 'VILLAGER'
schatten: false
sichtweite: 1.0
format-version: 1
```

- `prefix` is added to every plugin message.
- `permission` is the permission used by `/hologram`.
- `standard-npc` is the entity type used for new NPCs.
- `schatten` enables text shadows.
- `sichtweite` controls the display view range. `1.0` is the normal value.

## Permissions

| Permission | Default | Description |
| --- | --- | --- |
| `hologram.admin` | op | Allows managing holograms and NPCs |

## Old data

On the first start, SuperHologram looks for the old plugin folder `plugins/superHologram` and imports:

- `hologram/*.txt`
- `holograms.yml`
- `config.yml`

Old text and YAML files are renamed with `-old` so nothing is lost. The old config is copied. New data is written to `plugins/SuperHologram/holograms.yml`.

## Build

Build with Java 21 or newer. The finished jar still runs on Java 8.

```bash
./gradlew build
```

The jar is created in `build/libs/SuperHologram-0.0.1.jar`.

The version is read from `VERSION` in `src/main/java/de/consolecrafter/superhologram/SuperHologram.java`. Change that string and the jar name, `plugin.yml` version and build version change with it.

The main plugin is compiled for Java 8. The modern text display renderer in `src/modern/java` is compiled for Java 17 and is only loaded on Paper 1.19.4 or newer. Older servers use the armor stand renderer.
