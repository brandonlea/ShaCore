package dev.sha256.shaCore.command;

import java.util.Locale;

public record CommandClash(String command, String owner, String usedBy) {

    public String describe() {
        String fallback = "/" + owner.toLowerCase(Locale.ROOT) + ":" + command;
        if (usedBy == null) {
            return "/" + command + " from " + owner + " is already taken. Use " + fallback + " instead";
        }
        if (usedBy.equals("Essentials")) {
            return "/" + command + " from " + owner + " is used by Essentials. Add \"" + command
                    + "\" to disabled-commands in plugins/Essentials/config.yml, then restart";
        }
        return "/" + command + " from " + owner + " is used by " + usedBy + ". Turn it off there, or use " + fallback;
    }
}
