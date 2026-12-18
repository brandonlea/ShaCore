package dev.sha256.shaCore.core.command.menu;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.argument.ArgumentType;
import dev.sha256.shaCore.command.argument.Args;

final class MenuArgs {

    private MenuArgs() {
    }

    static ArgumentType<String> menu(ShaCore plugin) {
        return Args.choice(() -> plugin.getMenuRegistry().getNames());
    }
}
