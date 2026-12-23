package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

public class RegionDeleteCommand extends BaseCommand {

    private final ShaCore plugin;

    public RegionDeleteCommand(ShaCore plugin) {
        super("delete");
        this.plugin = plugin;
        permission("shacore.admin.region.delete");
        description("Delete a region");
        arg("name", RegionCommand.region(plugin));
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.get("name");
        plugin.getRegions().delete(name);
        context.message("region-deleted", "region", name);
    }
}
