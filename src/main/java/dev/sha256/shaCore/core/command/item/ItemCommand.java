package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.item.HeldItem;
import dev.sha256.shaCore.item.ItemEditorMenu;

public class ItemCommand extends BaseCommand {

    private final ShaCore plugin;

    public ItemCommand(ShaCore plugin) {
        super("item");
        this.plugin = plugin;
        aliases("i");
        permission("shacore.admin.item");
        description("Edit the item in your hand");
        playerOnly();
        sub(new ItemNameCommand());
        sub(new ItemLoreCommand());
        sub(new ItemEnchantCommand());
        sub(ItemToggleCommand.glow());
        sub(ItemToggleCommand.unbreakable());
    }

    @Override
    protected void execute(CommandContext context) {
        HeldItem held = HeldItem.of(context.player());
        if (held.get() == null) {
            context.message("item-no-item");
            return;
        }
        new ItemEditorMenu(plugin, plugin.getChatPrompt(), plugin.getMessages(), held).open();
    }
}
