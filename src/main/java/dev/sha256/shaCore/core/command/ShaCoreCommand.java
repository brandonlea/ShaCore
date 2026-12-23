package dev.sha256.shaCore.core.command;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.core.command.item.ItemCommand;
import dev.sha256.shaCore.core.command.menu.MenuCommand;
import dev.sha256.shaCore.core.command.player.PlayerCommand;
import dev.sha256.shaCore.core.command.region.RegionCommand;

public class ShaCoreCommand extends BaseCommand {

    public ShaCoreCommand(ShaCore plugin) {
        super("shacore");
        aliases("sc");
        permission("shacore.admin");
        description("ShaCore admin commands");
        sub(new ReloadCommand(plugin));
        sub(new ModulesCommand(plugin));
        sub(new MenuCommand(plugin));
        sub(new PlayerCommand(plugin));
        sub(new ItemCommand(plugin));
        sub(new RegionCommand(plugin));
        sub(new DebugCommand(plugin));
    }
}
