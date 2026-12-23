package dev.sha256.shaCore.menu.config;

import dev.sha256.shaCore.config.Config;
import dev.sha256.shaCore.menu.GuiType;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.Permissible;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static dev.sha256.shaCore.util.ColorUtil.color;

public class MenuConfig extends Config {

    private static final Set<String> ITEM_KEYS = Set.of("slot", "material", "amount", "name", "lore", "item");

    private final String name;
    private String title;
    private GuiType type;
    private int rows;
    private String text;
    private List<String> submitActions = List.of();
    private String command;
    private List<String> aliases = List.of();
    private String permission;
    private List<String> requirements = List.of();
    private final Map<Integer, MenuItem> items = new TreeMap<>();
    private final Map<Integer, String> keys = new HashMap<>();

    public MenuConfig(JavaPlugin plugin, String name) {
        super(plugin, "menus/" + name + ".yml");
        this.name = name;
    }

    @Override
    protected void loadValues() {
        title = color(getConfig().getString("title", "Menu"));
        type = GuiType.from(getConfig().getString("type", "chest"));
        rows = Math.max(1, Math.min(6, getConfig().getInt("rows", 3)));
        text = getConfig().getString("text", "");
        submitActions = readList(getConfig(), ClickKind.ANY);
        loadCommand();
        requirements = readLines(getConfig(), "requirements");

        items.clear();
        keys.clear();
        ConfigurationSection section = getConfig().getConfigurationSection("items");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection s = section.getConfigurationSection(key);
            if (s != null) {
                readMenuItem(key, s);
            }
        }
    }

    private void loadCommand() {
        String rawCommand = getConfig().getString("command");
        command = MenuCommandNames.normalize(rawCommand);
        if (command == null && !MenuCommandNames.isNone(rawCommand)) {
            getLogger().warning("Invalid command '" + rawCommand + "' in " + getFile().getName());
        }

        List<String> rawAliases = getConfig().isString("aliases")
                ? List.of(getConfig().getString("aliases"))
                : getConfig().getStringList("aliases");
        for (String alias : MenuCommandNames.invalid(rawAliases)) {
            getLogger().warning("Invalid alias '" + alias + "' in " + getFile().getName());
        }
        aliases = command == null ? List.of() : MenuCommandNames.aliases(command, rawAliases);
        permission = MenuCommandNames.permission(getConfig().getString("permission"));
    }

    public static List<String> readLines(ConfigurationSection section, String key) {
        if (section.isList(key)) {
            return section.getStringList(key).stream()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .toList();
        }
        return ClickActions.split(section.getString(key));
    }

    public void setRequirements(List<String> requirements) {
        getConfig().set("requirements", requirements.isEmpty() ? null : requirements);
        this.requirements = List.copyOf(requirements);
    }

    public static List<String> parseActions(String text) {
        return ClickActions.split(text);
    }

    public void setup(GuiType type, int rows) {
        getConfig().set("title", "&8" + name);
        getConfig().set("type", type.id());
        if (type == GuiType.CHEST) {
            getConfig().set("rows", rows);
        }
        if (type == GuiType.ANVIL) {
            getConfig().set("text", "");
            getConfig().set("actions", List.of());
        }
        save();
        loadValues();
    }

    public void setTitle(String rawTitle) {
        getConfig().set("title", rawTitle);
        title = color(rawTitle);
    }

    public void setText(String text) {
        getConfig().set("text", text);
        this.text = text;
    }

    public void setSubmitActions(List<String> actions) {
        getConfig().set("action", null);
        getConfig().set("actions", actions);
        submitActions = List.copyOf(actions);
    }

    public void setCommand(String command) {
        getConfig().set("command", command);
        if (command == null) {
            getConfig().set("aliases", null);
        }
        loadCommand();
    }

    public void setContents(Map<Integer, ItemStack> contents) {
        Map<Integer, ConfigurationSection> previous = new HashMap<>();
        keys.forEach((slot, key) -> previous.put(slot, getConfig().getConfigurationSection("items." + key)));
        Map<Integer, String> oldKeys = new HashMap<>(keys);

        getConfig().set("items", null);
        items.clear();
        keys.clear();

        for (Map.Entry<Integer, ItemStack> entry : new TreeMap<>(contents).entrySet()) {
            int slot = entry.getKey();
            String key = oldKeys.getOrDefault(slot, "slot-" + slot);

            ConfigurationSection s = getConfig().createSection("items." + key);
            s.set("slot", slot);
            writeItem(s, entry.getValue().clone());

            ConfigurationSection old = previous.get(slot);
            if (old != null) {
                copy(old, s, true);
            }
            readMenuItem(key, s);
        }
    }

    public void setClickActions(int slot, ClickActions actions) {
        ConfigurationSection section = sectionFor(slot);
        if (section == null) {
            return;
        }
        section.set("action", null);
        for (ClickKind kind : ClickKind.values()) {
            List<String> list = actions.get(kind);
            section.set(kind.key(), list.isEmpty() ? null : list);
        }
        readMenuItem(keys.get(slot), section);
    }

    public void setPermission(int slot, String permission) {
        ConfigurationSection section = sectionFor(slot);
        if (section == null) {
            return;
        }
        section.set("permission", permission == null || permission.isBlank() ? null : permission);
        readMenuItem(keys.get(slot), section);
    }

    public void setItemRequirements(int slot, List<String> requirements) {
        setItemLines(slot, "requirements", requirements);
    }

    public void setDenyActions(int slot, List<String> actions) {
        setItemLines(slot, "deny", actions);
    }

    private void setItemLines(int slot, String key, List<String> lines) {
        ConfigurationSection section = sectionFor(slot);
        if (section == null) {
            return;
        }
        section.set(key, lines.isEmpty() ? null : lines);
        readMenuItem(keys.get(slot), section);
    }

    public ClickActions getClickActions(int slot) {
        MenuItem item = items.get(slot);
        return item == null ? ClickActions.empty() : item.actions();
    }

    private ConfigurationSection sectionFor(int slot) {
        String key = keys.get(slot);
        return key == null ? null : getConfig().getConfigurationSection("items." + key);
    }

    private void readMenuItem(String key, ConfigurationSection s) {
        ItemStack item = readItem(key, s);
        if (item == null) {
            return;
        }

        Map<ClickKind, List<String>> actions = new EnumMap<>(ClickKind.class);
        for (ClickKind kind : ClickKind.values()) {
            actions.put(kind, readList(s, kind));
        }

        ItemStack locked = null;
        ConfigurationSection lockedSection = s.getConfigurationSection("locked");
        if (lockedSection != null) {
            locked = readItem(key + ".locked", lockedSection);
        }

        int slot = s.getInt("slot");
        items.put(slot, new MenuItem(slot, item, ClickActions.of(actions), s.getString("permission"),
                locked, s.getBoolean("hide-locked", false), (long) (s.getDouble("cooldown", 0) * 1000),
                readLines(s, "requirements"), readLines(s, "deny")));
        keys.put(slot, key);
    }

    private static List<String> readList(ConfigurationSection section, ClickKind kind) {
        if (section.isList(kind.key())) {
            return section.getStringList(kind.key()).stream()
                    .map(String::trim)
                    .filter(action -> !action.isEmpty())
                    .toList();
        }
        if (section.isString(kind.key())) {
            return ClickActions.split(section.getString(kind.key()));
        }
        if (kind == ClickKind.ANY) {
            return ClickActions.split(section.getString("action", ""));
        }
        return List.of();
    }

    private static void copy(ConfigurationSection from, ConfigurationSection to, boolean skipItemKeys) {
        for (String key : from.getKeys(false)) {
            if (skipItemKeys && ITEM_KEYS.contains(key)) {
                continue;
            }
            Object value = from.get(key);
            if (value instanceof ConfigurationSection section) {
                copy(section, to.createSection(key), false);
            } else {
                to.set(key, value);
            }
        }
    }

    private ItemStack readItem(String key, ConfigurationSection s) {
        if (s.isItemStack("item")) {
            return s.getItemStack("item");
        }

        Material material = Material.matchMaterial(s.getString("material", "STONE"));
        if (material == null || material.isAir() || !material.isItem()) {
            getLogger().warning("Invalid material for item '" + key + "' in " + getFile().getName());
            return null;
        }

        ItemBuilder builder = new ItemBuilder(material).amount(Math.max(1, s.getInt("amount", 1)));
        if (s.contains("name")) {
            builder.name(s.getString("name"));
        }
        List<String> lore = s.getStringList("lore");
        if (!lore.isEmpty()) {
            builder.lore(lore);
        }
        return builder.build();
    }

    private void writeItem(ConfigurationSection s, ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            s.set("item", item);
            return;
        }

        String displayName = meta.hasDisplayName() ? uncolor(meta.getDisplayName()) : null;
        List<String> lore = meta.hasLore() ? meta.getLore().stream().map(MenuConfig::uncolor).toList() : List.of();

        ItemBuilder simple = new ItemBuilder(item.getType()).amount(item.getAmount());
        if (displayName != null) {
            simple.name(displayName);
        }
        if (!lore.isEmpty()) {
            simple.lore(lore);
        }

        if (!simple.build().isSimilar(item)) {
            s.set("item", item);
            return;
        }

        s.set("material", item.getType().name());
        if (item.getAmount() > 1) {
            s.set("amount", item.getAmount());
        }
        if (displayName != null) {
            s.set("name", displayName);
        }
        if (!lore.isEmpty()) {
            s.set("lore", lore);
        }
    }

    private static String uncolor(String text) {
        return text.replace('\u00a7', '&');
    }

    public String getName() {
        return name;
    }

    public String getTitle() {
        return title;
    }

    public GuiType getType() {
        return type;
    }

    public int getRows() {
        return rows;
    }

    public String getText() {
        return text;
    }

    public List<String> getSubmitActions() {
        return submitActions;
    }

    public String getCommand() {
        return command;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public String getPermission() {
        return permission;
    }

    public List<String> getRequirements() {
        return requirements;
    }

    public boolean canOpen(Permissible player) {
        return permission == null || player.hasPermission(permission);
    }

    public Map<Integer, MenuItem> getItems() {
        return Collections.unmodifiableMap(items);
    }
}
