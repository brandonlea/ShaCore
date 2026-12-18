package dev.sha256.shaCore.command.argument;

public record Argument(String name, ArgumentType<?> type, boolean optional) {

    public String usage() {
        return optional ? "[" + name + "]" : "<" + name + ">";
    }
}
