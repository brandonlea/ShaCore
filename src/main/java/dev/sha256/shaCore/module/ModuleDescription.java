package dev.sha256.shaCore.module;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public record ModuleDescription(String name, String main, String version, String coreVersion,
                                String description, String author) {

    public static ModuleDescription read(JarFile jar) throws IOException {
        JarEntry entry = jar.getJarEntry("module.yml");
        if (entry == null) {
            throw new IOException("Missing module.yml");
        }
        try (Reader reader = new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8)) {
            YamlConfiguration yml = YamlConfiguration.loadConfiguration(reader);
            String name = yml.getString("name");
            String main = yml.getString("main");
            if (name == null || main == null) {
                throw new IOException("module.yml needs 'name' and 'main'");
            }
            return new ModuleDescription(name, main, yml.getString("version", "1.0.0"),
                    yml.getString("core-version"), yml.getString("description", ""), yml.getString("author", ""));
        }
    }
}
