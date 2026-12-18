# ShaCore

A lightweight core plugin for Spigot servers. ShaCore gives your plugins and modules one shared foundation for menus, configs, messages and commands, so every new feature only contains the code that makes it different.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spigot 1.21.11](https://img.shields.io/badge/Spigot-1.21.11-yellow)
![License: MIT](https://img.shields.io/badge/License-MIT-blue)

## Features

- **Modules.** Drop module jars into `plugins/ShaCore/modules/` and the core loads, starts and stops them. Listeners, commands and configs a module registers are cleaned up for it.
- **Commands.** One class per command, with typed arguments, tab completion, subcommands, generated help, permissions, aliases, cooldowns and player-only commands.
- **Menus.** A base `Menu` class for hand-written GUIs, plus menus built entirely from YAML files with click actions.
- **Configs.** A base `Config` class that creates the file, copies defaults from the jar and reads values into fields. Works for the core, other plugins and modules.
- **Messages.** Every message lives in an editable `messages.yml`, with `&` colour codes and `&#RRGGBB` hex colours.
- **Utilities.** `ItemBuilder` for building items in one chain, and `ColorUtil` for colouring text.

## Requirements

| | Version |
|---|---|
| Server | Spigot 1.21.11 or a fork such as Paper |
| Java | 21 or newer |

## Installation

1. Download `shacore-1.0.0.jar`, or build it yourself (see [Building](#building)).
2. Put it in your server's `plugins` folder.
3. Start the server. ShaCore creates `plugins/ShaCore/` with `messages.yml` and a `modules` folder.
4. Add any module jars to `plugins/ShaCore/modules/` and restart.

## Commands and permissions

| Command | Alias | Permission | Description |
|---|---|---|---|
| `/shacore` | `/sc` | `shacore.admin` | Shows the help list |
| `/shacore reload` | `/sc rl` | `shacore.admin.reload` | Reloads configs, messages and modules |
| `/shacore modules` | `/sc modules` | `shacore.admin.modules` | Lists loaded modules |

| Permission | Description |
|---|---|
| `shacore.cooldown.bypass` | Skips every command cooldown |

All permissions default to server operators.

## Files

```
plugins/ShaCore/
├── messages.yml          every message and the chat prefix
├── menus/                YAML menus registered through MenuRegistry
└── modules/
    ├── Warps.jar         a module
    └── Warps/            that module's own data and configs
```

## Building

ShaCore uses Maven.

```bash
mvn package
```

The plugin jar is created at `target/shacore-1.0.0.jar`.

To build modules against your local copy, install it into your local Maven repository:

```bash
mvn install
```

## Writing a module

A module is a small jar that ShaCore loads at startup. It needs a `module.yml` and one class that extends `Module`.

### 1. Add ShaCore as a dependency

```xml
<dependency>
    <groupId>org.spigotmc</groupId>
    <artifactId>spigot-api</artifactId>
    <version>1.21.11-R0.1-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>

<dependency>
    <groupId>dev.sha256</groupId>
    <artifactId>shacore</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

Both must use the `provided` scope. The server already has these classes, and bundling them into your module stops ShaCore from recognising it.

### 2. Add `src/main/resources/module.yml`

```yaml
name: Warps
main: dev.example.warps.WarpsModule
version: 1.0.0
```

`main` is the full package and class name of your module class.

### 3. Write the module class

```java
public final class WarpsModule extends Module {

    private WarpsConfig settings;

    @Override
    protected void onStart() {
        settings = registerConfig(new WarpsConfig(this));
        registerListener(new WarpSignListener());
        registerCommand(new WarpCommand());
    }

    @Override
    protected void onStop() {
    }
}
```

Anything registered through `registerConfig`, `registerListener` or `registerCommand` is removed automatically when the module stops or reloads. Do your setup in `onStart()`, not in the constructor.

### 4. Build and install

Run `mvn package` and copy the jar from `target/` into `plugins/ShaCore/modules/`.

## Commands

```java
public class GiveCommand extends BaseCommand {

    public GiveCommand() {
        super("give");
        aliases("g");
        permission("shacore.give");
        description("Give a player an item");
        cooldown(5);
        arg("target", Args.player());
        arg("item", Args.enumOf(Material.class));
        optionalArg("amount", Args.integer(1, 64));
    }

    @Override
    protected void execute(CommandContext ctx) {
        Player target = ctx.get("target");
        Material item = ctx.get("item");
        int amount = ctx.getOrDefault("amount", 1);
        target.getInventory().addItem(new ItemStack(item, amount));
        ctx.reply("&aGave " + amount + " " + item + " to " + target.getName());
    }
}
```

Arguments are checked, converted and tab-completed for you. Wrong input shows a clear message from `messages.yml`, and a missing argument shows the usage line.

| Argument | Accepts |
|---|---|
| `Args.word()` | One word |
| `Args.text()` | The rest of the line |
| `Args.integer(min, max)` | A whole number within limits |
| `Args.decimal(min, max)` | A decimal number within limits |
| `Args.bool()` | `true` or `false` |
| `Args.player()` | An online player |
| `Args.world()` | A world name |
| `Args.choice("a", "b")` | One of a fixed list |
| `Args.choice(() -> list)` | One of a list that changes |
| `Args.enumOf(Type.class)` | Any value of an enum |

Group commands with `sub(new SomeCommand())`. A command with subcommands shows a generated help list when used on its own.

## Menus from YAML

```yaml
title: "&8Shop"
rows: 3
items:
  sword:
    slot: 11
    material: DIAMOND_SWORD
    name: "&bDiamond Sword"
    lore:
      - "&7Click to buy"
    action: "command:shop buy sword"
  close:
    slot: 22
    material: BARRIER
    name: "&cClose"
    action: "close"
```

Register it with `menuRegistry.register("shop")` and open it with `menuRegistry.open("shop", player)`.

| Action | Effect |
|---|---|
| `close` | Closes the menu |
| `command:<command>` | Runs a command as the player |
| `open:<menu>` | Opens another registered menu |

## Utilities

```java
ItemStack sword = new ItemBuilder(Material.DIAMOND_SWORD)
        .name("&bLegendary Sword")
        .lore("&7A very sharp blade", "&#ff7a1aRare")
        .enchant(Enchantment.SHARPNESS, 5)
        .glow()
        .build();

String text = ColorUtil.color("&aGreen and &#ff7a1aorange");
```

## Project structure

```
dev.sha256.shaCore
├── command      command system, arguments and registration
├── config       base config classes
├── core         the core plugin's own classes and commands
├── menu         menu system and YAML menus
├── message      messages.yml
├── module       module loader and base Module class
└── util         ItemBuilder and ColorUtil
```

## Contributing

Bug reports and pull requests are welcome. Please open an issue first for larger changes, so the idea can be discussed before you spend time on it.

## License

ShaCore is released under the [MIT License](LICENSE).

You may use, copy, modify, merge, publish, distribute, sublicense and sell copies of this software, including in commercial and closed-source projects, as long as the copyright notice and the license text are included with it. The software is provided as is, without warranty of any kind.
