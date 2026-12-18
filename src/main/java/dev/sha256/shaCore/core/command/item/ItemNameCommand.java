package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.item.ItemEdits;
import org.bukkit.inventory.ItemStack;

class ItemNameCommand extends ItemEditCommand {

    ItemNameCommand() {
        super("name");
        description("Rename the item, or reset it with none");
        arg("name", Args.text());
    }

    @Override
    protected ItemStack edit(CommandContext context, ItemStack item) {
        String name = context.get("name");
        return ItemEdits.setName(item, name.equalsIgnoreCase("none") ? null : name);
    }
}
