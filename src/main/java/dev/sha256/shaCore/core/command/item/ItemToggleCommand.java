package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.item.ItemEdits;
import org.bukkit.inventory.ItemStack;

import java.util.function.UnaryOperator;

final class ItemToggleCommand extends ItemEditCommand {

    private final UnaryOperator<ItemStack> toggle;

    private ItemToggleCommand(String name, String description, UnaryOperator<ItemStack> toggle) {
        super(name);
        this.toggle = toggle;
        description(description);
    }

    static ItemToggleCommand glow() {
        return new ItemToggleCommand("glow", "Toggle the enchanted glow", ItemEdits::toggleGlow);
    }

    static ItemToggleCommand unbreakable() {
        return new ItemToggleCommand("unbreakable", "Toggle unbreakable", ItemEdits::toggleUnbreakable);
    }

    @Override
    protected ItemStack edit(CommandContext context, ItemStack item) {
        return toggle.apply(item);
    }
}
