package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.region.Region;
import dev.sha256.shaCore.region.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.Locale;
import java.util.regex.Pattern;

public class RegionCreateCommand extends BaseCommand {

    private static final Pattern VALID_NAME = Pattern.compile("[a-z0-9_-]{1,32}");
    private static final int SHOW_SECONDS = 30;

    private final ShaCore plugin;

    public RegionCreateCommand(ShaCore plugin) {
        super("create");
        this.plugin = plugin;
        permission("shacore.admin.region.create");
        description("Create a region from your two corners");
        playerOnly();
        arg("name", Args.word());
        optionalArg("height", Args.choice("selected", "full"));
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.<String>get("name").toLowerCase(Locale.ROOT);
        if (!VALID_NAME.matcher(name).matches()) {
            context.message("region-invalid-name");
            return;
        }

        RegionManager regions = plugin.getRegions();
        if (regions.get(name).isPresent()) {
            context.message("region-exists", "region", name);
            return;
        }

        Region region = regions.getSelections().get(context.player(), name).orElse(null);
        World world = region == null ? null : Bukkit.getWorld(region.world());
        if (world == null) {
            context.message("region-no-selection");
            return;
        }

        if (context.getOrDefault("height", "selected").equals("full")) {
            region = region.withHeight(world.getMinHeight(), world.getMaxHeight() - 1);
        }
        regions.save(region);
        regions.getSelections().clear(context.player());
        regions.show(context.player(), region, SHOW_SECONDS);
        context.message("region-created", "region", name, "size", region.size());
    }
}
