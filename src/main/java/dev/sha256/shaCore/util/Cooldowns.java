package dev.sha256.shaCore.util;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public class Cooldowns<K> {

    private final Map<K, Long> until = new ConcurrentHashMap<>();
    private final LongSupplier clock;

    public Cooldowns() {
        this(System::currentTimeMillis);
    }

    public Cooldowns(LongSupplier clock) {
        this.clock = clock;
    }

    public void start(K key, Duration duration) {
        long now = clock.getAsLong();
        until.values().removeIf(end -> end <= now);
        if (!duration.isNegative() && !duration.isZero()) {
            until.put(key, now + duration.toMillis());
        }
    }

    public boolean tryStart(K key, Duration duration) {
        if (isActive(key)) {
            return false;
        }
        start(key, duration);
        return true;
    }

    public boolean isActive(K key) {
        return remainingMillis(key) > 0;
    }

    public long remainingMillis(K key) {
        Long end = until.get(key);
        if (end == null) {
            return 0;
        }
        long left = end - clock.getAsLong();
        if (left <= 0) {
            until.remove(key, end);
            return 0;
        }
        return left;
    }

    public long remainingSeconds(K key) {
        return (remainingMillis(key) + 999) / 1000;
    }

    public void clear(K key) {
        until.remove(key);
    }

    public void clearAll() {
        until.clear();
    }
}
