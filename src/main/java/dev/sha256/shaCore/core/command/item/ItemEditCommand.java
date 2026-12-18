package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.item.HeldItem;
import org.bukkit.inventory.ItemStack;

abstract class ItemEditCommand extends BaseCommand {

    ItemEditCommand(String name) {
        super(name);
        playerOnly();
    }

    @Override
    protected final void execute(CommandContext context) {
        HeldItem held = HeldItem.of(context.player());
        ItemStack item = held.get();
        if (item == null) {
            context.message("item-no-item");
            return;
        }
        ItemStack changed = edit(context, item);
        if (changed != null) {
            held.set(changed);
            context.message("item-updated");
        }
    }

    protected abstract ItemStack edit(CommandContext context, ItemStack item);
}
