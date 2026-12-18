package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.item.ItemEdits;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

class ItemEnchantCommand extends ItemEditCommand {

    ItemEnchantCommand() {
        super("enchant");
        description("Set an enchantment level, 0 removes it");
        arg("enchantment", Args.choice(() -> ItemEdits.enchantments().stream().map(ItemEdits::enchantmentId).toList()));
        arg("level", Args.integer(0, 255));
    }

    @Override
    protected ItemStack edit(CommandContext context, ItemStack item) {
        Enchantment enchantment = ItemEdits.findEnchantment(context.get("enchantment"));
        return ItemEdits.setEnchant(item, enchantment, context.get("level"));
    }
}
