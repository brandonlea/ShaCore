package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;

import java.util.List;

public class RegionListCommand extends BaseCommand {

    private final ShaCore plugin;

    public RegionListCommand(ShaCore plugin) {
        super("list");
        this.plugin = plugin;
        permission("shacore.admin.region");
        description("List every region");
    }

    @Override
    protected void execute(CommandContext context) {
        List<String> names = plugin.getRegions().getNames();
        context.message("region-list", "count", names.size(), "regions", names.isEmpty() ? "none" : String.join(", ", names));
    }
}
