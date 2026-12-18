package dev.sha256.shaCore.core.command;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;

public class ShaCoreCommand extends BaseCommand {

    public ShaCoreCommand(ShaCore plugin) {
        super("shacore");
        aliases("sc");
        permission("shacore.admin");
        description("ShaCore admin commands");
        sub(new ReloadCommand(plugin));
        sub(new ModulesCommand(plugin));
    }
}
