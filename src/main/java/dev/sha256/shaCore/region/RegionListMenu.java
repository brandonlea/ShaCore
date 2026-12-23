package dev.sha256.shaCore.region;

import dev.sha256.shaCore.menu.PaginatedMenu;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ChatPrompt;
import dev.sha256.shaCore.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public class RegionListMenu extends PaginatedMenu<Region> {

    private final JavaPlugin plugin;
    private final ChatPrompt prompt;
    private final Messages messages;
    private final RegionManager regions;

    public RegionListMenu(JavaPlugin plugin, ChatPrompt prompt, Messages messages, RegionManager regions, Player player) {
        super(messages.raw("region-list-title"), 6, player);
        this.plugin = plugin;
        this.prompt = prompt;
        this.messages = messages;
        this.regions = regions;
    }

    @Override
    protected List<Region> getEntries() {
        return List.copyOf(regions.getRegions());
    }

    @Override
    protected ItemStack createItem(Region region) {
        return new ItemBuilder(RegionEditorMenu.icon(region)).addLore("", "&aClick &7to edit").build();
    }

    @Override
    protected void onEntryClick(Region region, InventoryClickEvent event) {
        Bukkit.getScheduler().runTask(plugin, () ->
                new RegionEditorMenu(plugin, prompt, messages, regions, region.name(), getPlayer()).open());
    }
}
