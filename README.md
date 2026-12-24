# ShaCore

A lightweight core plugin for Spigot servers. ShaCore gives your plugins and modules one shared foundation for menus, configs, messages and commands, so every new feature only contains the code that makes it different.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spigot 1.21.11](https://img.shields.io/badge/Spigot-1.21.11-yellow)
![License: MIT](https://img.shields.io/badge/License-MIT-blue)

## Features

- **Modules.** Drop module jars into `plugins/ShaCore/modules/` and the core loads, starts and stops them. Listeners, commands and configs a module registers are cleaned up for it.
- **Commands.** One class per command, with typed arguments, tab completion, subcommands, generated help, permissions, aliases, cooldowns and player-only commands.
- **Menus.** Build menus in game with a drag-and-drop editor, or write them in YAML or Java. Chest, hopper, furnace, brewing and other layouts are supported, plus anvil menus for text input. Items can run several actions, react differently to each click type, need a permission and show placeholders. Give a menu its own command, such as `/shop`, so players can open it. `PaginatedMenu` handles long lists. Each menu is its own file.
- **Player data.** Every player gets their own file, loaded when they join and saved when they leave. Modules get their own section of it, with a first-join event and offline player loading.
- **Economy.** Optional [Vault](https://www.spigotmc.org/resources/vault.34315/) support, with menu actions to charge, pay and check money, so menus can work as shops.
- **Regions.** Mark out areas with a wand, see their outline in game, and react when players walk in or out.
- **Configs.** A base `Config` class that creates the file, copies defaults from the jar and reads values into fields. Works for the core, other plugins and modules.
- **Messages.** Every message lives in an editable `messages.yml`, with `&` colour codes and `&#RRGGBB` hex colours.
- **Utilities.** `ItemBuilder` for building items in one chain, `ColorUtil` for colouring text, and `Placeholders` for `%player%`-style text with [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) support.

## Requirements

| | Version |
|---|---|
| Server | Spigot 1.21.11 or a fork such as Paper |
| Java | 21 or newer |
| PlaceholderAPI | Optional |
| Vault and an economy plugin | Optional, for money in menus |

## Installation

1. Download `shacore-1.3.2.jar`, or build it yourself (see [Building](#building)).
2. Put it in your server's `plugins` folder.
3. Start the server. ShaCore creates `plugins/ShaCore/` with `messages.yml` and a `modules` folder.
4. Add any module jars to `plugins/ShaCore/modules/` and restart.

## Commands and permissions

| Command | Alias | Permission | Description |
|---|---|---|---|
| `/shacore` | `/sc` | `shacore.admin` | Shows the help list |
| `/shacore reload` | `/sc rl` | `shacore.admin.reload` | Reloads configs, messages and modules |
| `/shacore modules` | `/sc modules` | `shacore.admin.modules` | Lists loaded modules |
| `/shacore menu` | `/sc gui` | `shacore.admin.menu` | Shows the menu commands |
| `/shacore menu create <name> <type> [rows]` | | `shacore.admin.menu.create` | Creates a menu and opens the editor |
| `/shacore menu edit <name>` | | `shacore.admin.menu.edit` | Opens the editor for a menu |
| `/shacore menu title <name> <title>` | | `shacore.admin.menu.edit` | Changes a menu's title |
| `/shacore menu command <name> <command\|none>` | `/sc menu cmd` | `shacore.admin.menu.edit` | Sets the command players use to open a menu, or `none` to remove it |
| `/shacore menu require <name> [requirements\|none]` | | `shacore.admin.menu.edit` | Sets what players need to open a menu, or shows it |
| `/shacore menu open <name> [player]` | | `shacore.admin.menu.open` | Opens a menu for you or another player |
| `/shacore menu delete <name>` | | `shacore.admin.menu.delete` | Deletes a menu and its file |
| `/shacore menu list` | | `shacore.admin.menu` | Lists every menu |
| `/shacore player <name>` | `/sc p` | `shacore.admin.player` | Shows a player's saved data, even if they're offline |
| `/shacore item` | `/sc i` | `shacore.admin.item` | Opens the item editor for the item in your hand |
| `/shacore item name <name>` | | `shacore.admin.item` | Renames the held item, or `none` to reset it |
| `/shacore item lore <add\|set\|remove\|clear>` | | `shacore.admin.item` | Edits the held item's lore |
| `/shacore item enchant <enchantment> <level>` | | `shacore.admin.item` | Sets an enchantment, `0` removes it |
| `/shacore item glow`, `/shacore item unbreakable` | | `shacore.admin.item` | Toggles the glow or unbreakable |
| `/shacore region wand` | `/sc rg` | `shacore.admin.region` | Gives the wand: left click for corner 1, right click for corner 2 |
| `/shacore region create <name> [selected\|full]` | | `shacore.admin.region.create` | Saves your selection. `full` stretches it from the bottom of the world to the top |
| `/shacore region redefine <name> [selected\|full]` | | `shacore.admin.region.redefine` | Moves or resizes a region to your selection, keeping its settings |
| `/shacore region edit [name]` | | `shacore.admin.region.edit` | Opens the region editor, or a list of every region |
| `/shacore region enter <name> [actions\|none]` | | `shacore.admin.region.actions` | Sets what happens when players walk in, or shows it |
| `/shacore region leave <name> [actions\|none]` | | `shacore.admin.region.actions` | The same for when they walk out |
| `/shacore region show [name] [seconds]` | | `shacore.admin.region` | Shows a region's outline, or the one you're in |
| `/shacore region hide` | | `shacore.admin.region` | Hides the outlines you can see |
| `/shacore region delete <name>` | | `shacore.admin.region.delete` | Deletes a region |
| `/shacore region list` | | `shacore.admin.region` | Lists every region |
| `/shacore debug` | | `shacore.admin.debug` | Shows modules, commands, menus, loaded player data, hooks, memory and versions |

| Permission | Description |
|---|---|
| `shacore.cooldown.bypass` | Skips every command cooldown |

Menu commands such as `/shop` need no ShaCore permission. A menu can set its own `permission:` instead, see [Opening menus with a command](#opening-menus-with-a-command).

Each subcommand also needs the permissions of the commands above it, so `/sc menu create` needs `shacore.admin`, `shacore.admin.menu` and `shacore.admin.menu.create`.

All permissions default to server operators.

## Files

```
plugins/ShaCore/
├── config.yml            settings, such as the autosave interval
├── messages.yml          every message and the chat prefix
├── regions.yml           saved regions
├── menus/                one file per menu, built in game or by hand
├── players/              one <uuid>.yml per player
└── modules/
    ├── Warps.jar         a module
    └── Warps/            that module's own data and configs
```

### config.yml

| Setting | Default | Meaning |
|---|---|---|
| `player-data.autosave-minutes` | `5` | How often everyone online is saved |
| `modules.disabled` | `[]` | Modules to skip at startup, by the name in `/sc modules`. Their jars and data stay where they are |
| `regions.show-on-enter` | `true` | Shows a region's outline to players who walk into it |
| `regions.show-seconds` | `10` | How long that outline stays |
| `regions.color` | `#55ff55` | The outline's colour |

The `regions` settings change on `/sc reload`. The others need a restart.

### messages.yml

Messages are grouped by what they're for, with a comment explaining each group. Missing messages are added back with their default text on `/sc reload`, and messages you've changed are never overwritten.

## Building

ShaCore uses Maven.

```bash
mvn package
```

The plugin jar is created at `target/shacore-1.3.2.jar`. This also runs the unit tests in `src/test/java`. Run them on their own with `mvn test`.

Every push to `main` is also built on GitHub, where the tests run and the jar can be downloaded from the run's **Artifacts**. Pushing a tag such as `v1.0.0` publishes a GitHub release with the jar attached:

```bash
git tag v1.0.0
git push origin v1.0.0
```

To build modules against your local copy, install it into your local Maven repository:

```bash
mvn install
```

## Writing a module

A module is a small jar that ShaCore loads at startup. It needs a `module.yml` and one class that extends `Module`.

### 1. Add ShaCore as a dependency

The quickest start is the [module template](https://github.com/brandonlea/ShaCore-Module-Template), which has all of this set up. To do it by hand, add the repositories and dependencies to your module's `pom.xml`. ShaCore is built by [JitPack](https://jitpack.io/#brandonlea/ShaCore) from its GitHub releases:

```xml
<repositories>
    <repository>
        <id>spigotmc-repo</id>
        <url>https://hub.spigotmc.org/nexus/content/repositories/snapshots/</url>
    </repository>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>org.spigotmc</groupId>
        <artifactId>spigot-api</artifactId>
        <version>1.21.11-R0.1-SNAPSHOT</version>
        <scope>provided</scope>
    </dependency>
    <dependency>
        <groupId>com.github.brandonlea</groupId>
        <artifactId>ShaCore</artifactId>
        <version>v1.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

The version is a release tag such as `v1.0.0`. Use `main-SNAPSHOT` for the latest unreleased code.

Both dependencies must use the `provided` scope. The server already has these classes, and bundling them into your module stops ShaCore from recognising it.

To build against your own local copy of ShaCore instead, run `mvn install` in the ShaCore folder and use this dependency:

```xml
<dependency>
    <groupId>dev.sha256</groupId>
    <artifactId>shacore</artifactId>
    <version>1.3.2</version>
    <scope>provided</scope>
</dependency>
```

### 2. Add `src/main/resources/module.yml`

```yaml
name: Warps
main: dev.example.warps.WarpsModule
version: 1.0.0
core-version: 1.0.0
description: Warps with a menu
author: YourName
```

| Key | Required | Meaning |
|---|---|---|
| `name` | Yes | The module's name. Also used for its data folder and command prefix |
| `main` | Yes | The full package and class name of your module class |
| `version` | No | Your module's version, shown in `/sc modules` |
| `core-version` | No | The oldest ShaCore version your module works with. Older ShaCore versions refuse to load it, with a message telling the server owner to update |
| `description`, `author` | No | Shown to server owners |

Set `core-version` to the ShaCore version you built against. That way, server owners get a clear message instead of a crash when their ShaCore is too old.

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

Anything registered through `registerConfig`, `registerListener`, `registerCommand` or `registerPlaceholder` is removed automatically when the module stops or reloads. Do your setup in `onStart()`, not in the constructor.

### Scheduling tasks

Use the module's own scheduler methods instead of `Bukkit.getScheduler()`. Any task still waiting or repeating is cancelled when the module stops, so reloading a module never leaves old timers running.

```java
runTask(() -> player.sendMessage("Next tick"));
runLater(() -> player.sendMessage("5 seconds later"), 20 * 5);
runTimer(this::spawnParticles, 0, 20);
runAsync(() -> database.save(stats));
```

| Method | Runs |
|---|---|
| `runTask(task)` | On the next tick |
| `runLater(task, delay)` | After `delay` ticks |
| `runTimer(task, delay, period)` | Every `period` ticks, starting after `delay` |
| `runAsync(task)`, `runAsyncLater(...)`, `runAsyncTimer(...)` | The same, off the main thread |

Each returns a `BukkitTask`, so you can still cancel one yourself. There are 20 ticks in a second.

### Configs and messages

Ship a `config.yml` in `src/main/resources/` and turn on jar defaults. Any setting you add in a later version is then added to servers' existing files, without touching what they've changed:

```java
public final class WarpsConfig extends Config {

    private int delay;

    public WarpsConfig(Module module) {
        super(module, "config.yml");
    }

    @Override
    protected boolean useDefaultsFromJar() {
        return true;
    }

    @Override
    protected void loadValues() {
        delay = getConfig().getInt("teleport.delay", 3);
    }
}
```

Leave it off for data files, such as a `warps.yml` of saved warps. Otherwise a warp you ship as an example comes back every time someone deletes it.

`MessageFile` reads messages from a config, fills in `{placeholders}` and adds the prefix:

```java
MessageFile messages = new MessageFile(settings);
messages.send(player, "teleported", "warp", warp.name());
String title = messages.text("menu.title");
List<String> lore = messages.lines("menu.lore", "world", warp.world());
```

`send` and `message` read from the `messages:` section and `send` adds `messages.prefix`. Use `new MessageFile(config, "")` for messages at the top of the file. `text` and `lines` read any path.

These need `core-version: 1.2.0` in your `module.yml`.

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

## Building menus in game

You can build menus without touching a file. Each menu is saved to its own file in `plugins/ShaCore/menus/`.

1. Run `/sc menu create shop chest 3`. This creates `menus/shop.yml` and opens the editor.
2. Drag items into the menu from your inventory.
3. Shift-right-click an item to set what it does. The menu closes and asks in chat. Type one action such as `open:shop`, or several separated by `;` such as `close; command:spawn; message:&aWelcome!`. Type `none` to remove them, or `cancel` to go back. The editor then opens again.
4. Shift-left-click an item to make it need a permission, such as `vip.kit`. Type `none` to remove it.
5. Close the menu to save it.
6. Try it with `/sc menu open shop`.
7. Run `/sc menu command shop shop` so players can open it with `/shop`.

To run different actions for different clicks, start an action with a click type in square brackets:

```
[left] command:shop buy sword 1; [shift-left] command:shop buy sword 64; [right] open:sword-info
```

The click types are `[left]`, `[right]`, `[shift-left]` and `[shift-right]`. Actions without a click type run for any click that has no actions of its own.

Run `/sc menu edit shop` to change it later, and `/sc menu title shop &8My Shop` to change its title.

Items you drag into the editor are moved out of your inventory, not copied. Build menus in creative mode and middle-click items to copy them.

Plain items are saved as readable `material`, `name` and `lore` lines. Items with enchantments or other data are saved in full under `item:`, so nothing is lost.

Menu names can only use `a-z`, `0-9`, `-` and `_`.

## Menu types

Set the type when creating a menu, or with `type:` in its file.

| Type | Layout |
|---|---|
| `chest` | 1 to 6 rows, set with `rows:` |
| `ender_chest`, `barrel`, `shulker_box` | 3 rows |
| `hopper` | 5 slots |
| `dispenser`, `dropper` | 3 by 3 |
| `furnace`, `blast_furnace`, `smoker` | 3 slots |
| `brewing` | 5 slots |
| `anvil` | Text input |

## Anvil menus

An anvil menu asks the player to type something. They type in the rename box and click the result slot to submit. Closing the anvil cancels it.

### Building one in game

1. Run `/sc menu create namewarp anvil`. The editor opens as a real anvil.
2. Put an item in the **left** slot. This is the item the player renames, so its look sets the style of the box.
3. Put an item in the **right** slot if you want a decoration, such as a sign or a book. It's optional.
4. Click the **result** slot while holding an item to make it the submit button. Click it with an empty hand to go back to the default paper.
5. Type in the rename box to set the starting text, or clear it to start empty.
6. Shift-right-click any slot to set the submit actions in chat.
7. Close the anvil to save it, then try it with `/sc menu open namewarp`.

The result button's name and lore can use `{input}` to show what the player has typed. If the button has no name, it shows the typed text.

Like the chest editor, items you put in the anvil editor are moved out of your inventory, not copied.

### Anvil files

```yaml
title: "&8Name your warp"
type: anvil
text: "my-warp"
actions:
  - "command:warp set {input}"
  - "message:&aSaved warp {input}"
```

`text` is the starting text in the box, and `{input}` in any action is replaced with what the player typed. The editor saves the left, right and result items under `items:` in slots 0, 1 and 2.

From code:

```java
new AnvilInput(plugin, player)
        .title("&8Search")
        .text("")
        .left(new ItemBuilder(Material.NAME_TAG).build())
        .result(new ItemBuilder(Material.LIME_DYE).name("&aSearch for {input}").build())
        .onSubmit(text -> search(player, text))
        .onCancel(() -> player.sendMessage("Cancelled"))
        .open();
```

## Menus from YAML

Menus can also be written by hand. Every `.yml` file in `plugins/ShaCore/menus/` loads at startup, and `/sc reload` picks up new files.

```yaml
title: "&8Shop"
type: chest
rows: 3
items:
  sword:
    slot: 11
    material: DIAMOND_SWORD
    name: "&bDiamond Sword"
    lore:
      - "&7Click to buy"
    actions:
      - "command:shop buy sword"
  close:
    slot: 22
    material: BARRIER
    name: "&cClose"
    actions:
      - "close"
```

Open it from code with `menuRegistry.open("shop", player)`.

### Opening menus with a command

`/sc menu open` is for admins. To let players open a menu, add a `command` to the top of its file, next to `title`:

```yaml
title: "&8Shop"
command: shop
aliases: [store, market]
permission: server.shop
rows: 3
```

| Key | Effect |
|---|---|
| `command` | Registers a command that opens the menu, so `command: shop` gives `/shop`. Names can use `a-z`, `0-9`, `-` and `_` |
| `aliases` | Other names for the same command. Only used when `command` is set |
| `permission` | The permission a player needs to open the menu. Without it, everyone can open it. Players without it get the `menu-locked` message |

You can also set the command in game with `/sc menu command shop shop`, and remove it with `/sc menu command shop none`. Commands update on `/sc reload` and when a menu is deleted. The editor keeps these keys when it saves.

### Requirements to open a menu

`requirements` at the top of a menu's file are checked before it opens. If one fails, the player gets its message and the menu stays shut:

```yaml
title: "&8Buy a diamond sword"
requirements:
  - "has-permission:shop.weapons"
  - "has-money:100"
```

Or set them in game with `/sc menu require buy-sword has-permission:shop.weapons; has-money:100`. See [Requirements](#requirements) for the full list. `pay:` works too, and charges the player every time they open the menu.

The menu's `permission` and `requirements` are also checked when another menu opens it with `open:<menu>`. `/sc menu open` and `menuRegistry.open(...)` skip them, so admins and other plugins can always open a menu.

If another plugin already uses the command, ShaCore logs a warning and the menu opens with `/shacore:<command>` instead. Two menus can't share a command; the second one is skipped with a warning.

| Action | Effect |
|---|---|
| `close` | Closes the menu |
| `command:<command>` | Runs a command as the player |
| `open:<menu>` | Opens another menu |
| `message:<text>` | Sends the player a coloured message |
| `title:<title>` or `title:<title> \| <subtitle>` | Shows a big title in the middle of the screen |
| `actionbar:<text>` | Shows text above the hotbar |
| `sound:<sound> [volume] [pitch]` | Plays a sound to the player, such as `sound:entity.player.levelup` |
| `give-item:<material> [amount]` | Gives plain items, such as `give-item:DIAMOND 2`. What doesn't fit is dropped at their feet |
| `sell:<material> <price each> [most]` | Buys the items the player is carrying, such as `sell:COAL 2`. Renamed and enchanted items are left alone (needs Vault) |
| `console:<command>` | Runs a command from the console. Use `%player%` for the player's name |
| `give-money:<amount>` | Gives the player money (needs Vault) |
| `take-money:<amount>` | Takes money without checking they have it (needs Vault) |
| `confirm` or `confirm:<title>` | Opens an "Are you sure?" menu. The actions after it only run if the player clicks Confirm |

An item can run several actions, in order from top to bottom:

```yaml
  creative:
    slot: 13
    material: GRASS_BLOCK
    name: "&aCreative"
    actions:
      - "close"
      - "command:gamemode creative"
      - "message:&aCreative mode"
```

A single `action:` line also works, and can hold several actions separated by `;`.

### Click types

Use `left-actions`, `right-actions`, `shift-left-actions` or `shift-right-actions` to react to one click type. `actions` runs for any click type that has no list of its own.

```yaml
  sword:
    slot: 11
    material: DIAMOND_SWORD
    name: "&bDiamond Sword"
    lore:
      - "&7Left-click to buy 1"
      - "&7Shift-left-click to buy 64"
    left-actions:
      - "command:shop buy sword 1"
    shift-left-actions:
      - "command:shop buy sword 64"
    actions:
      - "message:&cUse left-click to buy."
```

### Permissions

Give an item a `permission` and only players with it can use it. Everyone else sees a grey "Locked" pane, or your own `locked` item. Set `hide-locked: true` to hide the item completely instead.

```yaml
  kit:
    slot: 13
    material: CHEST
    name: "&6VIP Kit"
    permission: "vip.kit"
    actions:
      - "command:kit vip"
    locked:
      material: BARRIER
      name: "&cVIP only"
      lore:
        - "&7Buy VIP to unlock this kit"
```

The locked pane's name and the "no permission" message are in `messages.yml` as `menu-locked-item` and `menu-locked`.

### Requirements

Give an item `requirements` to lock it until the player has a rank, a level, money or items. All of them must pass before its actions run:

```yaml
  mine-b:
    slot: 12
    material: IRON_PICKAXE
    name: "&fMine B"
    lore:
      - "&7You need:"
      - "{requirements}"
    requirements:
      - "has-permission:rank.miner | Miner rank"
      - "check:%mine_level% >= 10 | Mine level 10"
      - "pay:500"
    deny:
      - "message:&cMine B is still locked."
    actions:
      - "command:warp mine-b"
```

| Requirement | Passes if |
|---|---|
| `has-permission:<permission>` | The player has the permission |
| `has-money:<amount>` | They have at least that much money |
| `pay:<amount>` | They can afford it. The money is taken |
| `has-level:<level>` | They have at least that many XP levels |
| `has-item:<material> [amount]` | They're carrying the items, such as `has-item:DIAMOND 2` |
| `take-item:<material> [amount]` | They're carrying the items. The items are taken |
| `check:<value> <operator> <value>` | The comparison is true. Use it with placeholders, and `>=`, `<=`, `>`, `<`, `=` or `!=` |

- **Labels:** text after ` | ` is what players see instead of the requirement itself.
- **`{requirements}`** in the lore becomes one line for each requirement, with a tick or a cross.
- **`deny`** actions run when a requirement fails. Without them, the player is told the first thing they're missing.
- **`locked`** items are also shown while a requirement is missing, as in [Permissions](#permissions).
- Money and items are only taken once every requirement passes. They're taken before the actions run, so with `confirm`, use `has-money` here and put `pay` after `confirm` in the actions.
- `has-item` and `take-item` only count plain items, not renamed or enchanted ones.

In the menu editor, press Q on an item to set its requirements, or Ctrl+Q to set its deny actions.

Requirements also work inside an action list, without labels. If one fails, the actions after it don't run:

```yaml
    actions:
      - "confirm:&8Buy for $100?"
      - "pay:100"
      - "message:&aBought a diamond sword!"
```

`command:` runs as the player, so they need permission for it. `console:` doesn't check permissions, so put requirements before it, and never use an anvil menu's `{input}` in it.

Modules can add their own requirements with `registerRequirement`, and they're removed when the module stops. Implement `MenuRequirement` so ticks, crosses and locked items work too:

```java
registerRequirement("mine-level", new MenuRequirement() {
    @Override
    public boolean check(Player player, String value) {
        return mines.getLevel(player) >= Integer.parseInt(value);
    }

    @Override
    public String describe(Player player, String value) {
        return "Mine level " + value;
    }

    @Override
    public void deny(Player player, String value) {
        player.sendMessage("You need mine level " + value + ".");
    }
});
```

Plugins can use `menuRegistry.registerCondition(...)` instead. The messages are the `requirement-` ones, `not-enough-money` and `economy-disabled` in `messages.yml`.

### Confirming and cooldowns

Put `confirm` before actions that shouldn't happen by accident. Empty slots are filled with blank black glass. Everything after it waits for the player to click Confirm, and closing the menu or clicking Cancel stops them.

```yaml
  reset:
    slot: 22
    material: TNT
    name: "&cReset your plot"
    cooldown: 30
    actions:
      - "confirm:&8Reset your plot?"
      - "command:plot reset"
      - "message:&aYour plot was reset."
```

`cooldown` is in seconds, for each player and each item. Players with `shacore.cooldown.bypass` skip it. The wait message is `cooldown` in `messages.yml`, shared with command cooldowns.

### Placeholders

Menu titles, item names, lore and actions can use placeholders. They are filled in for each player when the menu opens.

| Placeholder | Value |
|---|---|
| `%player%` | The player's name |
| `%player_displayname%` | The player's display name |
| `%uuid%` | The player's UUID |
| `%world%` | The world they are in |
| `%online%` | Players online |
| `%max_players%` | The server's player limit |
| `%first_join%` | When the player first joined |
| `%last_join%` | When the player last joined |
| `%balance%` | The player's money, formatted by your economy plugin |

```yaml
title: "&8Welcome, %player%"
items:
  profile:
    slot: 4
    material: PLAYER_HEAD
    name: "&a%player%"
    lore:
      - "&7World: &f%world%"
      - "&7Online: &f%online%/%max_players%"
```

In a menu item's actions, you can also show the item that was clicked:

| Placeholder | Shows |
|---|---|
| `%item_name%` | The item's name, or its type (such as `Diamond Sword`) if it has no custom name |
| `%item_amount%` | How many are in the stack |
| `%item_price%` | What the item's `pay:` costs, such as `$100`. Several are added together |

```yaml
    actions:
      - "confirm:&8Buy %item_name%&8?"
      - "pay:100"
      - "give-item:DIAMOND_SWORD"
      - "message:&aYou bought %item_name% &afor %item_price%!"
```

They work in the item's actions and `deny`, but not in names, lore, regions or anvil menus. The name keeps its own colours, so add a colour code after it.

If [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) is installed, every PlaceholderAPI placeholder works too, such as `%vault_eco_balance%`.

Add your own from a plugin with `Placeholders.register("rank", player -> getRank(player))`, or from a module with `registerPlaceholder(...)`. Module placeholders are removed when the module stops. You can also use `Placeholders.apply(player, text)` anywhere else.

Plugins and modules can add their own actions:

```java
menuRegistry.registerAction("buy", (player, item) -> shop.buy(player, item));
```

```yaml
action: "buy:diamond_sword"
```

### Menus in code

```java
public class SettingsMenu extends Menu {

    public SettingsMenu(Player player) {
        super("&8Settings", GuiType.HOPPER, 1, player);
    }

    @Override
    protected void setItems() {
        getInventory().setItem(2, new ItemBuilder(Material.COMPARATOR).name("&eSettings").build());
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        if (event.getRawSlot() == 2) {
            getPlayer().sendMessage("Clicked settings");
        }
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
    }
}
```

Open it with `new SettingsMenu(player).open()`. Clicks are cancelled for you; override `cancelClicks()` to return `false` for menus players can take items from.

### Paginated menus

`PaginatedMenu` splits a long list across pages, with previous and next arrows in the bottom row. Give it the entries, how to draw one, and what happens on click.

```java
public class WarpListMenu extends PaginatedMenu<Warp> {

    private final WarpManager warps;

    public WarpListMenu(WarpManager warps, Player player) {
        super("&8Warps", 6, player);
        this.warps = warps;
    }

    @Override
    protected List<Warp> getEntries() {
        return warps.getAll();
    }

    @Override
    protected ItemStack createItem(Warp warp) {
        return new ItemBuilder(Material.ENDER_PEARL).name("&a" + warp.name()).build();
    }

    @Override
    protected void onEntryClick(Warp warp, InventoryClickEvent event) {
        getPlayer().teleport(warp.location());
    }
}
```

By default, entries fill every row except the last, the arrows sit in the bottom corners, and they only show when there's another page. Override these to change it:

| Method | Default |
|---|---|
| `getEntrySlots()` | Every slot except the bottom row |
| `getPreviousSlot()`, `getNextSlot()` | Bottom-left and bottom-right |
| `getPreviousButton()`, `getNextButton()` | Arrows showing the page number |
| `setControls()` | Nothing. Put extra bottom-row items here, such as a close button |

Call `setPage(n)` to jump to a page, or `update()` to redraw after the list changes. Paginated menus need at least 2 rows.

### Confirm menus in code

```java
new ConfirmMenu(plugin, "&8Delete warp?", player)
        .info(new ItemBuilder(Material.ENDER_PEARL).name("&e" + warp.name()).build())
        .onConfirm(() -> warps.delete(warp))
        .onCancel(() -> player.sendMessage("Kept your warp"))
        .open();
```

Closing the menu counts as cancelling. `confirmItem(...)` and `cancelItem(...)` change the two buttons.

## Item editor

Hold an item and run `/sc item` to edit it in a menu. Changes apply to the item in your hand straight away, so you can see them in the preview at the top.

| Button | Left-click | Right-click |
|---|---|---|
| Name | Rename it in chat | Reset the name |
| Lore | Add a line in chat | Remove the last line. Shift-right-click clears it |
| Enchantments | Opens the enchantment list | |
| Amount | +1. Shift-left-click for a full stack | -1. Shift-right-click for 1 |
| Glow, Unbreakable, Hide details | Toggles it on or off | |
| Give a copy | Puts a copy in your inventory | |

In the enchantment list, left-click adds a level and right-click removes one. Shift-left-click sets the normal maximum, and shift-right-click removes the enchantment. Levels go up to 255, and any enchantment can go on any item. Greyed-out ones are enchantments the item couldn't normally have.

The same edits work as commands, which is quicker when you know what you want:

```
/sc item name &bLegendary Sword
/sc item lore add &7Forged in the nether
/sc item lore set 1 &7Forged in the end
/sc item enchant sharpness 10
/sc item glow
```

This pairs well with the menu editor: make an item here, then drag it into `/sc menu edit`.

## Player data

Each player has a file at `plugins/ShaCore/players/<uuid>.yml`. It's created the first time they join, loaded when they log in, and saved when they leave. Everyone online is also saved every 5 minutes and when the server stops. The file uses the player's UUID, so it keeps working if they change their name.

```yaml
name: Steve
first-join: 1766000000000
last-join: 1766089000000
modules:
  Warps:
    homes:
      base: "world,100,64,-20"
  Economy:
    balance: 250.0
```

### From a module

`getPlayerData(player)` gives your module its own section of the player's file, so modules can't overwrite each other's data. Change it and ShaCore saves it for you.

```java
getPlayerData(player).set("balance", 250.0);
double balance = getPlayerData(player).getDouble("balance", 0);
```

Call it on the main thread, for online players. For someone who's offline, load their file in the background:

```java
getPlayerDataManager().load(uuid).thenAccept(data -> {
    if (data == null) {
        return;
    }
    data.section("modules." + getName()).set("balance", 0.0);
    getPlayerDataManager().save(data);
});
```

`data` is `null` if that player has never joined. Offline data isn't saved automatically, so call `save(data)` after changing it.

### First join

`PlayerFirstJoinEvent` fires when a player joins for the first time, which is useful for starter kits or welcome messages:

```java
@EventHandler
public void onFirstJoin(PlayerFirstJoinEvent event) {
    event.getPlayer().getInventory().addItem(starterKit);
}
```

### Dates

`%first_join%`, `%last_join%` and `/sc player` use `date-format` from `messages.yml`. The default is `dd/MM/yyyy`. It uses Java's [date pattern letters](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/format/DateTimeFormatter.html#patterns), so `yyyy-MM-dd HH:mm` also works.

## Economy

If [Vault](https://www.spigotmc.org/resources/vault.34315/) and an economy plugin such as EssentialsX are installed, ShaCore hooks into them once the server has started. Without them, everything else still works and money requirements fail with the `economy-disabled` message.

From a plugin, use `shaCore.getEconomy()`. From a module, use `getEconomy()`.

```java
EconomyService economy = getEconomy();
if (economy.isEnabled() && economy.withdraw(player, 50)) {
    player.sendMessage("Paid " + economy.format(50));
}
```

| Method | Does |
|---|---|
| `isEnabled()` | `true` if an economy plugin was found |
| `getBalance(player)`, `has(player, amount)` | Checks money |
| `withdraw(player, amount)`, `deposit(player, amount)` | Takes or gives money, returning `true` if it worked |
| `format(amount)` | Formats money the way your economy plugin does, such as `$1,000.00` |

## Regions

A region is a named box in a world. Regions don't protect blocks by themselves: they tell plugins and modules where players are.

1. Run `/sc region wand`, then left click one corner and right click the other. A yellow outline shows your selection while you hold the wand.
2. Run `/sc region create spawn`, or `/sc region create spawn full` to cover every height.

### Making things happen

Regions run the same actions and requirements as menus. Set them in game, separated by `;`:

```
/sc region enter market message:&aWelcome to the market!; open:shop
/sc region leave market message:&7Come back soon.
```

Or in `regions.yml`, then run `/sc reload`:

```yaml
regions:
  vip-portal:
    world: world
    min: [0, 60, 0]
    max: [2, 63, 1]
    enter:
      - "has-permission:portal.vip"
      - "pay:100"
      - "command:warp vip"
```

`/sc region edit market` opens an editor for the area, actions, cooldown and outline. To move or resize a region, select two new corners and run `/sc region redefine market`. The same settings in the file are `cooldown` (in seconds), `color` and `show-on-enter`.

With a `cooldown`, the actions wait that long before running again for the same player, even if they rejoin or the server restarts. Enter and leave are counted separately. Always set one with `give-money:` or `give-item:`, or players can collect by walking in and out. The cooldown starts even if a requirement then fails.

A requirement that fails stops the rest. Enter actions also run when someone joins, respawns or teleports into the region. Leave actions don't run when a player quits.

### Outlines and code

Outlines are only drawn within 24 blocks of the player, and only they can see them. As well as the edges of the box, a line follows the border at the player's own height, so the edge of a tall region is visible from the ground.

From code, use `getRegions()` in a module, or `ShaCore.get().getRegions()` in a plugin:

```java
Region region = Region.between("arena", firstBlock, secondBlock);
getRegions().save(region);
getRegions().show(player, region, 15);
boolean inArena = region.contains(player.getLocation());
```

`RegionEnterEvent` and `RegionLeaveEvent`, in `dev.sha256.shaCore.region.event`, fire when players walk, ride, teleport, respawn, join or quit. They can't be cancelled.

## Events

ShaCore fires Bukkit events, so other plugins and modules can react to menus without changing them. Listen to them like any Bukkit event.

| Event | Fires | Cancelling it |
|---|---|---|
| `MenuOpenEvent` | Before any menu opens, including menus made in code | Stops the menu opening |
| `MenuCloseEvent` | When a menu closes | |
| `MenuClickEvent` | When a player clicks an item they can use in a menu from a file | Stops that item's actions |
| `MenuActionEvent` | Before each action or requirement runs, such as `command:` or `pay:` | Skips it and every action after it |
| `MenusLoadEvent` | After menus load at startup and on `/sc reload` | |
| `ModuleEnableEvent` | After a module starts | |
| `ModuleDisableEvent` | Before a module stops | |
| `ShaCoreReloadEvent` | After `/sc reload` | |

The menu events are in `dev.sha256.shaCore.menu.event`, the module events in `module.event`, and `ShaCoreReloadEvent` in `core.event`. All of them fire on the main thread.

`getMenuName()` gives the menu's file name, such as `shop`. It's `null` for menus made in code, and for actions run with `runActions` without a menu name. `MenuOpenEvent.getMenu()` is `null` for anvil menus from files, which aren't inventories.

```java
@EventHandler
public void onAction(MenuActionEvent event) {
    if (event.getAction().equals("pay") && event.getPlayer().hasPermission("vip.discount")) {
        double price = Double.parseDouble(event.getValue());
        event.setValue(String.valueOf(price * 0.8));
    }
}

@EventHandler
public void onOpen(MenuOpenEvent event) {
    if ("shop".equals(event.getMenuName()) && inCombat(event.getPlayer())) {
        event.setCancelled(true);
        event.getPlayer().sendMessage("You can't shop during a fight.");
    }
}
```

## Utilities

### Cooldowns

`Cooldowns` tracks cooldowns for any key, such as a player's UUID. Command and menu cooldowns use it too.

```java
private final Cooldowns<UUID> kitCooldowns = new Cooldowns<>();

if (!kitCooldowns.tryStart(player.getUniqueId(), Duration.ofHours(1))) {
    player.sendMessage("Wait " + kitCooldowns.remainingSeconds(player.getUniqueId()) + "s");
    return;
}
giveKit(player);
```

`tryStart` starts the cooldown and returns `true`, or returns `false` if one is already running. There's also `start`, `isActive`, `remainingMillis`, `clear` and `clearAll`.

### Items and colours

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
├── core         the core plugin's own classes, commands, config.yml and reload event
├── economy      Vault economy hook
├── item         the item editor and its edit methods
├── menu         menu system, menu types and the menu registry
│   ├── anvil    anvil text input and anvil sessions
│   ├── config   menus loaded from YAML files
│   ├── editor   the in-game chest and anvil editors
│   └── event    menu events
├── message      messages.yml and MessageFile
├── module       module loader, base Module class and module events
├── player       player data, its listener and events
├── region       regions, their outlines and events
└── util         ItemBuilder, ColorUtil, ChatPrompt and Placeholders
```

## Contributing

Bug reports and pull requests are welcome. Please open an issue first for larger changes, so the idea can be discussed before you spend time on it.

## License

ShaCore is released under the [MIT License](LICENSE).

You may use, copy, modify, merge, publish, distribute, sublicense and sell copies of this software, including in commercial and closed-source projects, as long as the copyright notice and the license text are included with it. The software is provided as is, without warranty of any kind.
