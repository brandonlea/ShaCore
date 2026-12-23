package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class RegionWandCommand extends BaseCommand {

    private final ShaCore plugin;

    public RegionWandCommand(ShaCore plugin) {
        super("wand");
        this.plugin = plugin;
        permission("shacore.admin.region");
        description("Get the wand for choosing two corners");
        playerOnly();
    }

    @Override
    protected void execute(CommandContext context) {
        Player player = context.player();
        ItemStack wand = plugin.getRegions().getSelections().createWand(
                context.messages().raw("region-wand-name"), context.messages().raw("region-wand-lore"));
        player.getInventory().addItem(wand).values()
                .forEach(left -> player.getWorld().dropItem(player.getLocation(), left));
        context.message("region-wand-given");
    }
}
