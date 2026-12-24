package dev.sha256.shaCore.region;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegionStorageTest {

    @TempDir
    Path folder;

    private RegionStorage load() {
        RegionStorage storage = new RegionStorage(folder.toFile(), path -> null, Logger.getAnonymousLogger());
        storage.load();
        return storage;
    }

    @Test
    void savedRegionsLoadAgain() {
        Region region = new Region("spawn", "world", -10, 60, -10, 10, 80, 10);
        load().put(region);

        assertEquals(region, load().get("SPAWN"));
    }

    @Test
    void actionsAreKeptWhenARegionIsResized() {
        RegionStorage storage = load();
        storage.put(new Region("market", "world", 0, 0, 0, 1, 1, 1));
        storage.setActions("Market", RegionTrigger.ENTER, List.of("message:&aHello", "open:shop"));
        storage.put(new Region("market", "world", 0, 0, 0, 9, 9, 9));

        assertEquals(List.of("message:&aHello", "open:shop"), load().actions("market", RegionTrigger.ENTER));
        assertEquals(List.of(), load().actions("market", RegionTrigger.LEAVE));
    }

    @Test
    void settingsAreKeptWhenARegionIsResized() {
        RegionStorage storage = load();
        storage.put(new Region("market", "world", 0, 0, 0, 1, 1, 1));
        storage.setSetting("market", "cooldown", 30L);
        storage.setSetting("market", "color", "#ffaa00");
        storage.setSetting("market", "show-on-enter", false);
        Region moved = new Region("market", "world_nether", 5, 5, 5, 9, 9, 9);
        storage.put(moved);

        RegionStorage loaded = load();
        assertEquals(moved, loaded.get("market"));
        assertEquals(30, ((Number) loaded.setting("market", "cooldown")).longValue());
        assertEquals("#ffaa00", loaded.setting("market", "color"));
        assertEquals(false, loaded.setting("market", "show-on-enter"));
    }

    @Test
    void actionsCanBeRemoved() {
        RegionStorage storage = load();
        storage.put(new Region("market", "world", 0, 0, 0, 1, 1, 1));
        storage.setActions("market", RegionTrigger.LEAVE, List.of("close"));
        storage.setActions("market", RegionTrigger.LEAVE, List.of());

        assertEquals(List.of(), load().actions("market", RegionTrigger.LEAVE));
    }

    @Test
    void deletedRegionsStayDeleted() {
        load().put(new Region("spawn", "world", 0, 0, 0, 1, 1, 1));
        load().remove("spawn");

        assertNull(load().get("spawn"));
    }

    @Test
    void brokenRegionsAreSkippedButKeptInTheFile() throws Exception {
        Files.writeString(folder.resolve("regions.yml"), """
                regions:
                  broken:
                    world: world
                    min: [0, 0]
                  good:
                    world: world
                    min: [0, 0, 0]
                    max: [5, 5, 5]
                """);

        RegionStorage storage = load();
        assertEquals(1, storage.all().size());
        storage.put(new Region("new", "world", 0, 0, 0, 1, 1, 1));
        assertTrue(Files.readString(folder.resolve("regions.yml")).contains("broken"));
    }
}
