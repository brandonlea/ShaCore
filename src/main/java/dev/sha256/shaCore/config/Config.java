package dev.sha256.shaCore.config;

import dev.sha256.shaCore.module.Module;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class Config implements IConfig {

    private final File file;
    private final String path;
    private final Function<String, InputStream> resources;
    private final Logger logger;
    private FileConfiguration config;


    protected Config(File dataFolder, String path, Function<String, InputStream> resources, Logger logger) {
        this.file = new File(dataFolder, path);
        this.path = path;
        this.resources = resources;
        this.logger = logger;
    }

    protected Config(JavaPlugin plugin, String path) {
        this(plugin.getDataFolder(), path, plugin::getResource, plugin.getLogger());
    }

    protected Config(Module module, String path) {
        this(module.getDataFolder(), path, module::getResource, module.getPlugin().getLogger());
    }

    protected abstract void loadValues();

    protected void setDefaults() {}

    protected boolean useDefaultsFromJar() {
        return false;
    }

    private void loadDefaultsFromJar() {
        try (InputStream in = resources.apply(path)) {
            if (in != null) {
                config.setDefaults(YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8)));
            }
        } catch (IOException e) {
            logger.log(Level.WARNING, "Could not read the default " + path, e);
        }
    }

    @Override
    public void load() {
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try (InputStream in = resources.apply(path)) {
                if (in != null) {
                    Files.copy(in, file.toPath());   // copy the default from the jar
                } else {
                    file.createNewFile();            // no default shipped: start empty
                }
            } catch (IOException e) {
                logger.log(Level.SEVERE, "Could not create " + path, e);
            }
        }

        config = YamlConfiguration.loadConfiguration(file);
        if (useDefaultsFromJar()) {
            loadDefaultsFromJar();
        }
        setDefaults();
        config.options().copyDefaults(true);
        save();
        loadValues();
    }

    @Override
    public void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Could not save file " + path, e);
        }
    }

    @Override
    public void reload() {
        load();
    }

    @Override
    public FileConfiguration getConfig() {
        return config;
    }

    @Override
    public File getFile() {
        return file;
    }

    protected Logger getLogger() {
        return logger;
    }
}
