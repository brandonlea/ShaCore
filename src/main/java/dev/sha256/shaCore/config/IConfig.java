package dev.sha256.shaCore.config;

import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;

public interface IConfig {

    void load();
    void save();
    void reload();

    FileConfiguration getConfig();
    File getFile();
}
