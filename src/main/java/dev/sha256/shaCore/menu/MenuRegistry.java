package dev.sha256.shaCore.menu;

import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.config.ConfigManager;
import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.anvil.AnvilInput;
import dev.sha256.shaCore.menu.config.ConfigMenu;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.menu.config.MenuItem;
import dev.sha256.shaCore.menu.event.MenuActionEvent;
import dev.sha256.shaCore.menu.event.MenuOpenEvent;
import dev.sha256.shaCore.menu.event.MenusLoadEvent;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ColorUtil;
import dev.sha256.shaCore.util.Cooldowns;
import dev.sha256.shaCore.util.ItemBuilder;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class MenuRegistry {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;
    private final Messages messages;
    private final Map<String, MenuConfig> menus = new TreeMap<>();
    private final Map<String, MenuAction> actions = new HashMap<>();
    private final Map<String, MenuCondition> conditions = new HashMap<>();
    private final EconomyService economy;
    private final Cooldowns<String> cooldowns = new Cooldowns<>();
    private final CommandManager commandManager;
    private final List<MenuShortcutCommand> commands = new ArrayList<>();

    public MenuRegistry(JavaPlugin plugin, ConfigManager configManager, Messages messages, EconomyService economy,
                        CommandManager commandManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.messages = messages;
        this.economy = economy;
        this.commandManager = commandManager;

        registerAction("close", (player, value) -> player.closeInventory());
        registerAction("command", (player, value) -> player.performCommand(value));
        registerAction("message", (player, value) -> player.sendMessage(ColorUtil.color(value)));
        registerAction("open", (player, value) -> openAsPlayer(value, player));
        registerAction("give-money", (player, value) -> {
            double amount = amount(value);
            if (amount >= 0) {
                economy.deposit(player, amount);
            }
        });
        registerAction("take-money", (player, value) -> {
            double amount = amount(value);
            if (amount >= 0) {
                economy.withdraw(player, amount);
            }
        });

        registerCondition("has-permission", (player, value) -> {
            if (player.hasPermission(value)) {
                return true;
            }
            messages.send(player, "menu-locked");
            return false;
        });
        registerCondition("has-money", (player, value) -> canAfford(player, value));
        registerCondition("pay", (player, value) -> canAfford(player, value) && economy.withdraw(player, amount(value)));
    }

    public void loadAll() {
        File folder = new File(plugin.getDataFolder(), "menus");
        folder.mkdirs();
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) {
            return;
        }
        for (File file : files) {
            register(file.getName().substring(0, file.getName().length() - 4));
        }
        syncCommands();
        Bukkit.getPluginManager().callEvent(new MenusLoadEvent(Set.copyOf(menus.keySet())));
    }

    public void syncCommands() {
        commands.forEach(commandManager::unregister);
        commands.clear();

        Map<String, String> used = new HashMap<>();
        for (MenuConfig config : menus.values()) {
            String name = config.getCommand();
            if (name == null) {
                continue;
            }
            String owner = used.get(name);
            if (owner != null) {
                plugin.getLogger().warning("Menu " + config.getName() + " cannot use /" + name + " because menu " + owner + " already does");
                continue;
            }

            List<String> aliases = new ArrayList<>();
            for (String alias : config.getAliases()) {
                String aliasOwner = used.get(alias);
                if (aliasOwner != null) {
                    plugin.getLogger().warning("Menu " + config.getName() + " cannot use /" + alias + " because menu " + aliasOwner + " already does");
                } else {
                    aliases.add(alias);
                }
            }
            used.put(name, config.getName());
            aliases.forEach(alias -> used.put(alias, config.getName()));

            MenuShortcutCommand command = new MenuShortcutCommand(this, config.getName(), name, aliases);
            commandManager.register(command);
            commands.add(command);
            if (!commandManager.ownsName(command)) {
                plugin.getLogger().warning("/" + name + " is already used by another plugin, so menu " + config.getName()
                        + " opens with /" + plugin.getName().toLowerCase(Locale.ROOT) + ":" + name);
            }
        }
    }

    public String commandOwner(String command) {
        for (MenuConfig config : menus.values()) {
            if (command.equals(config.getCommand()) || config.getAliases().contains(command)) {
                return config.getName();
            }
        }
        return null;
    }

    public boolean ownsCommand(String menu) {
        for (MenuShortcutCommand command : commands) {
            if (command.getMenu().equalsIgnoreCase(menu)) {
                return commandManager.ownsName(command);
            }
        }
        return false;
    }

    public void register(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        if (menus.containsKey(key)) {
            return;
        }
        menus.put(key, configManager.register(new MenuConfig(plugin, name)));
    }

    public MenuConfig create(String name, GuiType type, int rows) {
        MenuConfig config = configManager.register(new MenuConfig(plugin, name));
        config.setup(type, rows);
        menus.put(name.toLowerCase(Locale.ROOT), config);
        return config;
    }

    public void delete(String name) {
        MenuConfig config = menus.remove(name.toLowerCase(Locale.ROOT));
        if (config == null) {
            return;
        }
        configManager.unregister(config);
        if (!config.getFile().delete()) {
            plugin.getLogger().warning("Could not delete " + config.getFile().getName());
        }
        if (config.getCommand() != null) {
            syncCommands();
        }
    }

    public boolean exists(String name) {
        return menus.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public MenuConfig get(String name) {
        return menus.get(name.toLowerCase(Locale.ROOT));
    }

    public Set<String> getNames() {
        return Collections.unmodifiableSet(menus.keySet());
    }

    public boolean openAsPlayer(String name, Player player) {
        MenuConfig config = get(name);
        if (config != null && !config.canOpen(player)) {
            messages.send(player, "menu-locked");
            return false;
        }
        open(name, player);
        return config != null;
    }

    public void open(String name, Player player) {
        MenuConfig config = get(name);
        if (config == null) {
            plugin.getLogger().warning("Menu " + name + " was not registered!");
            return;
        }

        if (config.getType() == GuiType.ANVIL) {
            MenuOpenEvent event = new MenuOpenEvent(player, null, config.getName());
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            new AnvilInput(plugin, player)
                    .title(Placeholders.apply(player, config.getTitle()))
                    .text(Placeholders.apply(player, config.getText()))
                    .left(anvilItem(config, AnvilInput.LEFT_SLOT, player))
                    .right(anvilItem(config, AnvilInput.RIGHT_SLOT, player))
                    .result(anvilItem(config, AnvilInput.RESULT_SLOT, player))
                    .onSubmit(input -> runActions(Placeholders.apply(player, config.getSubmitActions()).stream()
                            .map(action -> action.replace("{input}", input))
                            .toList(), player, config.getName()))
                    .open();
            return;
        }

        new ConfigMenu(this, config, player).open();
    }

    private static ItemStack anvilItem(MenuConfig config, int slot, Player player) {
        MenuItem item = config.getItems().get(slot);
        return item == null ? null : Placeholders.apply(player, item.item());
    }

    public ItemStack getLockedItem() {
        return new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(messages.raw("menu-locked-item")).build();
    }

    public Messages getMessages() {
        return messages;
    }

    private boolean canAfford(Player player, String value) {
        double amount = amount(value);
        if (amount < 0) {
            return false;
        }
        if (!economy.isEnabled()) {
            messages.send(player, "economy-disabled");
            return false;
        }
        if (economy.has(player, amount)) {
            return true;
        }
        messages.send(player, "not-enough-money", "price", economy.format(amount),
                "balance", economy.format(economy.getBalance(player)));
        return false;
    }

    private double amount(String value) {
        try {
            double amount = Double.parseDouble(value);
            if (amount >= 0 && Double.isFinite(amount)) {
                return amount;
            }
        } catch (NumberFormatException ignored) {
        }
        plugin.getLogger().warning("Invalid money amount in menu action: " + value);
        return -1;
    }

    public void registerCondition(String name, MenuCondition condition) {
        conditions.put(name.toLowerCase(Locale.ROOT), condition);
    }

    public void registerAction(String name, MenuAction action) {
        actions.put(name.toLowerCase(Locale.ROOT), action);
    }

    public void runAction(String action, Player player) {
        runActions(MenuConfig.parseActions(action), player);
    }

    public void runActions(List<String> list, Player player) {
        runActions(list, player, null);
    }

    public void runActions(List<String> list, Player player, String menuName) {
        if (list.isEmpty()) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> execute(list, 0, player, menuName));
    }

    private void execute(List<String> list, int start, Player player, String menuName) {
        for (int i = start; i < list.size(); i++) {
            String action = list.get(i);
            String[] parts = action.split(":", 2);
            String name = parts[0].trim().toLowerCase(Locale.ROOT);
            String value = parts.length > 1 ? parts[1].trim() : "";

            if (!name.equals("confirm")) {
                MenuActionEvent event = new MenuActionEvent(player, menuName, name, value);
                Bukkit.getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    return;
                }
                value = event.getValue() == null ? "" : event.getValue();
            }

            if (name.equals("confirm")) {
                int next = i + 1;
                String title = value.isEmpty() ? messages.raw("menu-confirm-title") : ColorUtil.color(value);
                new ConfirmMenu(plugin, title, player).onConfirm(() -> execute(list, next, player, menuName)).open();
                return;
            }

            MenuCondition condition = conditions.get(name);
            if (condition != null) {
                if (!condition.test(player, value)) {
                    return;
                }
                continue;
            }

            MenuAction handler = actions.get(name);
            if (handler == null) {
                plugin.getLogger().warning("Unknown menu action: " + action);
                continue;
            }
            handler.run(player, value);
        }
    }

    public boolean checkCooldown(Player player, MenuConfig config, MenuItem item) {
        if (item.cooldownMillis() <= 0 || player.hasPermission("shacore.cooldown.bypass")) {
            return true;
        }
        String key = player.getUniqueId() + ":" + config.getName() + ":" + item.slot();
        if (cooldowns.tryStart(key, Duration.ofMillis(item.cooldownMillis()))) {
            return true;
        }
        messages.send(player, "cooldown", "time", cooldowns.remainingSeconds(key));
        return false;
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }
}
