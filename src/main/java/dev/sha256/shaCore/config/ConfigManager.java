package dev.sha256.shaCore.config;

import java.util.ArrayList;
import java.util.List;

public class ConfigManager {

    private final List<IConfig> configs = new ArrayList<>();

    public <T extends IConfig> T register(T config) {
        config.load();
        configs.add(config);
        return config;
    }

    public void reloadAll() {
        configs.forEach(IConfig::reload);
    }

    public void clear() {
        configs.clear();
    }
}
