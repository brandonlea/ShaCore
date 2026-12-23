package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

public class RegionHideCommand extends BaseCommand {

    private final ShaCore plugin;

    public RegionHideCommand(ShaCore plugin) {
        super("hide");
        this.plugin = plugin;
        permission("shacore.admin.region");
        description("Hide the outlines you can see");
        playerOnly();
    }

    @Override
    protected void execute(CommandContext context) {
        plugin.getRegions().hide(context.player());
        context.message("region-hidden");
    }
}
