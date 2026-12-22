package dev.sha256.shaCore.player;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

public class PlayerDataManager {

    private final JavaPlugin plugin;
    private final Map<UUID, PlayerData> loaded = new ConcurrentHashMap<>();
    private final Set<UUID> firstJoins = ConcurrentHashMap.newKeySet();
    private final ExecutorService io = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "ShaCore-PlayerData");
        thread.setDaemon(true);
        return thread;
    });
    private final long autosaveTicks;
    private BukkitTask autosave;

    public PlayerDataManager(JavaPlugin plugin) {
        this(plugin, 5);
    }

    public PlayerDataManager(JavaPlugin plugin, int autosaveMinutes) {
        this.plugin = plugin;
        this.autosaveTicks = 20L * 60 * Math.max(1, autosaveMinutes);
    }

    public void start() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            loaded.put(player.getUniqueId(), read(player.getUniqueId(), player.getName()));
        }
        autosave = Bukkit.getScheduler().runTaskTimer(plugin, this::saveAll, autosaveTicks, autosaveTicks);
    }

    public void shutdown() {
        if (autosave != null) {
            autosave.cancel();
        }
        loaded.values().forEach(this::save);
        loaded.clear();
        io.shutdown();
        try {
            if (!io.awaitTermination(10, TimeUnit.SECONDS)) {
                plugin.getLogger().warning("Timed out saving player data");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    void login(UUID uuid, String name) throws ExecutionException, InterruptedException {
        PlayerData data = io.submit(() -> read(uuid, name)).get();
        loaded.put(uuid, data);
    }

    void cancelLogin(UUID uuid) {
        loaded.remove(uuid);
        firstJoins.remove(uuid);
    }

    boolean takeFirstJoin(UUID uuid) {
        return firstJoins.remove(uuid);
    }

    void quit(UUID uuid) {
        firstJoins.remove(uuid);
        PlayerData data = loaded.remove(uuid);
        if (data != null) {
            save(data);
        }
    }

    private PlayerData read(UUID uuid, String name) {
        PlayerData data = new PlayerData(plugin, uuid);
        boolean firstJoin = !data.getFile().exists();
        data.load();
        data.joined(name);
        if (firstJoin) {
            firstJoins.add(uuid);
        }
        return data;
    }

    public PlayerData get(Player player) {
        return get(player.getUniqueId());
    }

    public PlayerData get(UUID uuid) {
        return loaded.get(uuid);
    }

    public boolean isLoaded(UUID uuid) {
        return loaded.containsKey(uuid);
    }

    public CompletableFuture<PlayerData> load(UUID uuid) {
        PlayerData online = loaded.get(uuid);
        if (online != null) {
            return CompletableFuture.completedFuture(online);
        }
        return CompletableFuture.supplyAsync(() -> {
            PlayerData data = new PlayerData(plugin, uuid);
            if (!data.getFile().exists()) {
                return null;
            }
            data.load();
            return data;
        }, io);
    }

    public void save(PlayerData data) {
        String text = data.snapshot();
        Path path = data.getFile().toPath();
        io.execute(() -> {
            try {
                Files.createDirectories(path.getParent());
                Files.writeString(path, text);
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not save " + path.getFileName(), e);
            }
        });
    }

    public int getLoadedCount() {
        return loaded.size();
    }

    public void saveAll() {
        loaded.values().forEach(this::save);
    }
}
