package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.region.Region;
import dev.sha256.shaCore.region.RegionEditorMenu;
import dev.sha256.shaCore.region.RegionListMenu;
import dev.sha256.shaCore.region.RegionManager;

public class RegionEditCommand extends BaseCommand {

    private final ShaCore plugin;

    public RegionEditCommand(ShaCore plugin) {
        super("edit");
        this.plugin = plugin;
        permission("shacore.admin.region.edit");
        description("Open the region editor");
        playerOnly();
        optionalArg("name", RegionCommand.region(plugin));
    }

    @Override
    protected void execute(CommandContext context) {
        RegionManager regions = plugin.getRegions();
        Region region = context.has("name") ? regions.get(context.get("name")).orElse(null) : null;
        if (region == null) {
            new RegionListMenu(plugin, plugin.getChatPrompt(), plugin.getMessages(), regions, context.player()).open();
            return;
        }
        new RegionEditorMenu(plugin, plugin.getChatPrompt(), plugin.getMessages(), regions,
                region.name(), context.player()).open();
    }
}
