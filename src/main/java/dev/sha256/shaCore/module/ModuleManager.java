package dev.sha256.shaCore.module;

import dev.sha256.shaCore.command.CommandManager;
import dev.sha256.shaCore.player.PlayerDataManager;
import dev.sha256.shaCore.util.Versions;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.logging.Level;

public class ModuleManager {

    private final JavaPlugin plugin;
    private final CommandManager commandManager;
    private final PlayerDataManager playerData;
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final Map<String, URLClassLoader> loaders = new HashMap<>();

    public ModuleManager(JavaPlugin plugin, CommandManager commandManager, PlayerDataManager playerData) {
        this.plugin = plugin;
        this.commandManager = commandManager;
        this.playerData = playerData;
    }

    public void loadAll(File folder) {
        loadAll(folder, List.of());
    }

    public void loadAll(File folder, Collection<String> disabled) {
        Set<String> skipped = new HashSet<>();
        disabled.forEach(name -> skipped.add(name.toLowerCase(Locale.ROOT)));
        folder.mkdirs();
        File[] jars = folder.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jars == null) {
            return;
        }
        for (File jar : jars) {
            try {
                load(jar, folder, skipped);
            } catch (ModuleLoadException e) {
                plugin.getLogger().severe("Could not load module " + jar.getName() + ": " + e.getMessage());
            } catch (Exception e) {
                plugin.getLogger().log(Level.SEVERE, "Could not load module " + jar.getName(), e);
            }
        }
    }

    private void load(File file, File folder, Set<String> skipped) throws Exception {
        ModuleDescription description;
        try (JarFile jar = new JarFile(file)) {
            description = ModuleDescription.read(jar);
        }

        if (skipped.contains(description.name().toLowerCase(Locale.ROOT))) {
            plugin.getLogger().info("Skipped module " + description.name() + " because it's disabled in config.yml");
            return;
        }

        String coreVersion = plugin.getDescription().getVersion();
        if (description.coreVersion() != null && !Versions.isAtLeast(coreVersion, description.coreVersion())) {
            throw new ModuleLoadException(description.name() + " needs ShaCore " + description.coreVersion()
                    + " or newer, but this server has " + coreVersion + ". Update ShaCore to use it.");
        }

        String key = description.name().toLowerCase();
        if (modules.containsKey(key)) {
            throw new ModuleLoadException("A module called '" + description.name() + "' is already loaded");
        }

        URLClassLoader loader = new URLClassLoader(
                new URL[]{file.toURI().toURL()}, plugin.getClass().getClassLoader());
        try {
            Class<?> main = Class.forName(description.main(), true, loader);
            if (!Module.class.isAssignableFrom(main)) {
                throw new IllegalArgumentException(description.main() + " does not extend Module");
            }

            Module module = (Module) main.getDeclaredConstructor().newInstance();
            module.init(plugin, description, new File(folder, description.name()), loader, commandManager, playerData);

            modules.put(key, module);
            loaders.put(key, loader);
        } catch (Exception e) {
            loader.close();
            throw e;
        }

        Module module = modules.get(key);
        run(module, "start", module::enable);
        plugin.getLogger().info("Loaded module " + description.name() + " v" + description.version());
    }

    public void disableAll() {
        List<Module> list = new ArrayList<>(modules.values());
        Collections.reverse(list);
        list.forEach(module -> run(module, "stop", module::disable));

        for (URLClassLoader loader : loaders.values()) {
            try {
                loader.close();
            } catch (IOException ignored) {
            }
        }
        loaders.clear();
        modules.clear();
    }

    public void reloadAll() {
        modules.values().forEach(module -> run(module, "reload", module::reload));
    }

    public Optional<Module> get(String name) {
        return Optional.ofNullable(modules.get(name.toLowerCase()));
    }

    public Collection<Module> getModules() {
        return Collections.unmodifiableCollection(modules.values());
    }

    private void run(Module module, String step, Runnable action) {
        try {
            action.run();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Module " + module.getName() + " failed to " + step, e);
        }
    }
}