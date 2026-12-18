package dev.sha256.shaCore.command.argument;

public class ArgumentException extends Exception {

    private final String key;
    private final Object[] replacements;

    public ArgumentException(String key, Object... replacements) {
        super(key, null, false, false);
        this.key = key;
        this.replacements = replacements;
    }

    public String getKey() {
        return key;
    }

    public Object[] getReplacements() {
        return replacements;
    }
}
