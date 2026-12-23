package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.region.Region;
import dev.sha256.shaCore.region.RegionManager;

import java.util.List;
import java.util.stream.Collectors;

public class RegionShowCommand extends BaseCommand {

    private static final int DEFAULT_SECONDS = 30;

    private final ShaCore plugin;

    public RegionShowCommand(ShaCore plugin) {
        super("show");
        this.plugin = plugin;
        permission("shacore.admin.region");
        description("Show a region's outline, or the one you're in");
        playerOnly();
        optionalArg("name", RegionCommand.region(plugin));
        optionalArg("seconds", Args.integer(1, 600));
    }

    @Override
    protected void execute(CommandContext context) {
        RegionManager regions = plugin.getRegions();
        List<Region> found = context.has("name")
                ? regions.get(context.get("name")).stream().toList()
                : regions.at(context.player().getLocation());
        if (found.isEmpty()) {
            context.message("region-not-inside");
            return;
        }

        int seconds = context.getOrDefault("seconds", DEFAULT_SECONDS);
        found.forEach(region -> regions.show(context.player(), region, seconds));
        context.message("region-shown", "seconds", seconds,
                "region", found.stream().map(Region::name).collect(Collectors.joining(", ")));
    }
}
