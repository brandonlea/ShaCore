package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.region.Region;
import dev.sha256.shaCore.region.RegionManager;

public class RegionRedefineCommand extends BaseCommand {

    private static final int SHOW_SECONDS = 30;

    private final ShaCore plugin;

    public RegionRedefineCommand(ShaCore plugin) {
        super("redefine");
        this.plugin = plugin;
        permission("shacore.admin.region.redefine");
        description("Move or resize a region to your two corners");
        playerOnly();
        arg("name", RegionCommand.region(plugin));
        optionalArg("height", Args.choice("selected", "full"));
    }

    @Override
    protected void execute(CommandContext context) {
        RegionManager regions = plugin.getRegions();
        boolean full = context.getOrDefault("height", "selected").equals("full");
        Region region = regions.redefine(context.player(), context.get("name"), full).orElse(null);
        if (region == null) {
            context.message("region-no-selection");
            return;
        }
        regions.show(context.player(), region, SHOW_SECONDS);
        context.message("region-redefined", "region", region.name(), "size", region.size());
    }
}
