package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.argument.ArgumentType;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.region.RegionTrigger;

public class RegionCommand extends BaseCommand {

    public RegionCommand(ShaCore plugin) {
        super("region");
        aliases("regions", "rg");
        permission("shacore.admin.region");
        description("Create regions and see their outlines");
        sub(new RegionWandCommand(plugin));
        sub(new RegionCreateCommand(plugin));
        sub(new RegionRedefineCommand(plugin));
        sub(new RegionEditCommand(plugin));
        sub(new RegionActionsCommand(plugin, RegionTrigger.ENTER));
        sub(new RegionActionsCommand(plugin, RegionTrigger.LEAVE));
        sub(new RegionShowCommand(plugin));
        sub(new RegionHideCommand(plugin));
        sub(new RegionDeleteCommand(plugin));
        sub(new RegionListCommand(plugin));
    }

    static ArgumentType<String> region(ShaCore plugin) {
        return Args.choice(() -> plugin.getRegions().getNames());
    }
}
