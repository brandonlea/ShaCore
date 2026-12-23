package dev.sha256.shaCore.region;

import java.util.Locale;

public enum RegionTrigger {

    ENTER,
    LEAVE;

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }
}
