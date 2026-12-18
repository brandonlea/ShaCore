package dev.sha256.shaCore.core.command.item;

import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.item.ItemEdits;
import org.bukkit.inventory.ItemStack;

import java.util.List;

class ItemLoreCommand extends BaseCommand {

    ItemLoreCommand() {
        super("lore");
        description("Change the item's lore");
        sub(new Add());
        sub(new Set());
        sub(new Remove());
        sub(new Clear());
    }

    private static class Add extends ItemEditCommand {
        Add() {
            super("add");
            description("Add a lore line");
            arg("text", Args.text());
        }

        @Override
        protected ItemStack edit(CommandContext context, ItemStack item) {
            return ItemEdits.addLore(item, context.get("text"));
        }
    }

    private static class Set extends ItemEditCommand {
        Set() {
            super("set");
            description("Replace a lore line");
            arg("line", Args.integer(1, 100));
            arg("text", Args.text());
        }

        @Override
        protected ItemStack edit(CommandContext context, ItemStack item) {
            int line = context.get("line");
            if (line > ItemEdits.getLore(item).size()) {
                context.message("item-no-lore-line", "line", line);
                return null;
            }
            return ItemEdits.setLoreLine(item, line, context.get("text"));
        }
    }

    private static class Remove extends ItemEditCommand {
        Remove() {
            super("remove");
            description("Remove a lore line");
            arg("line", Args.integer(1, 100));
        }

        @Override
        protected ItemStack edit(CommandContext context, ItemStack item) {
            int line = context.get("line");
            if (line > ItemEdits.getLore(item).size()) {
                context.message("item-no-lore-line", "line", line);
                return null;
            }
            return ItemEdits.removeLoreLine(item, line);
        }
    }

    private static class Clear extends ItemEditCommand {
        Clear() {
            super("clear");
            description("Remove all lore");
        }

        @Override
        protected ItemStack edit(CommandContext context, ItemStack item) {
            return ItemEdits.setLore(item, List.of());
        }
    }
}
