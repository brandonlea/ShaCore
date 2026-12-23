package dev.sha256.shaCore.menu.requirement;

import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.message.Messages;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.function.ToDoubleFunction;
import java.util.logging.Logger;

public final class BuiltInRequirements {

    private final Messages messages;
    private final EconomyService economy;
    private final ToDoubleFunction<String> amounts;
    private final Logger logger;

    public BuiltInRequirements(Messages messages, EconomyService economy, ToDoubleFunction<String> amounts, Logger logger) {
        this.messages = messages;
        this.economy = economy;
        this.amounts = amounts;
        this.logger = logger;
    }

    public void register(MenuRegistry registry) {
        registry.registerCondition("has-permission", new PermissionRequirement());
        registry.registerCondition("has-money", new MoneyRequirement(false));
        registry.registerCondition("pay", new MoneyRequirement(true));
        registry.registerCondition("has-level", new LevelRequirement());
        registry.registerCondition("has-item", new ItemRequirement(false));
        registry.registerCondition("take-item", new ItemRequirement(true));
        registry.registerCondition("check", new CheckRequirement());
    }

    private void denyNeeded(Player player, String requirement) {
        messages.send(player, "requirement-needed", "requirement", requirement);
    }

    private final class PermissionRequirement implements MenuRequirement {

        @Override
        public boolean check(Player player, String value) {
            return player.hasPermission(value);
        }

        @Override
        public String describe(Player player, String value) {
            return messages.raw("requirement-permission", "permission", value);
        }

        @Override
        public void deny(Player player, String value) {
            messages.send(player, "menu-locked");
        }
    }

    private final class MoneyRequirement implements MenuRequirement {

        private final boolean taken;

        private MoneyRequirement(boolean taken) {
            this.taken = taken;
        }

        @Override
        public boolean check(Player player, String value) {
            double amount = amounts.applyAsDouble(value);
            return amount >= 0 && economy.isEnabled() && economy.has(player, amount);
        }

        @Override
        public boolean take(Player player, String value) {
            return !taken || economy.withdraw(player, amounts.applyAsDouble(value));
        }

        @Override
        public String describe(Player player, String value) {
            double amount = amounts.applyAsDouble(value);
            return amount < 0 ? value : economy.format(amount);
        }

        @Override
        public void deny(Player player, String value) {
            double amount = amounts.applyAsDouble(value);
            if (amount < 0) {
                return;
            }
            if (!economy.isEnabled()) {
                messages.send(player, "economy-disabled");
                return;
            }
            messages.send(player, "not-enough-money", "price", economy.format(amount),
                    "balance", economy.format(economy.getBalance(player)));
        }
    }

    private final class LevelRequirement implements MenuRequirement {

        @Override
        public boolean check(Player player, String value) {
            double level = amounts.applyAsDouble(value);
            return level >= 0 && player.getLevel() >= level;
        }

        @Override
        public String describe(Player player, String value) {
            return messages.raw("requirement-level", "level", value);
        }

        @Override
        public void deny(Player player, String value) {
            denyNeeded(player, describe(player, value));
        }
    }

    private final class ItemRequirement implements MenuRequirement {

        private final boolean taken;

        private ItemRequirement(boolean taken) {
            this.taken = taken;
        }

        private ItemAmount item(String value) {
            ItemAmount item = ItemAmount.parse(value);
            if (item == null || item.material().isAir() || !item.material().isItem()) {
                logger.warning("Invalid item in menu requirement: " + value);
                return null;
            }
            return item;
        }

        @Override
        public boolean check(Player player, String value) {
            ItemAmount item = item(value);
            return item != null && player.getInventory().containsAtLeast(new ItemStack(item.material()), item.amount());
        }

        @Override
        public boolean take(Player player, String value) {
            if (!taken) {
                return true;
            }
            if (!check(player, value)) {
                return false;
            }
            ItemAmount item = item(value);
            int left = item.amount();
            while (left > 0) {
                int amount = Math.min(left, item.material().getMaxStackSize());
                player.getInventory().removeItem(new ItemStack(item.material(), amount));
                left -= amount;
            }
            return true;
        }

        @Override
        public String describe(Player player, String value) {
            ItemAmount item = ItemAmount.parse(value);
            return item == null ? value
                    : messages.raw("requirement-item", "amount", item.amount(), "item", item.itemName());
        }

        @Override
        public void deny(Player player, String value) {
            denyNeeded(player, describe(player, value));
        }
    }

    private final class CheckRequirement implements MenuRequirement {

        @Override
        public boolean check(Player player, String value) {
            if (!Comparison.isValid(value)) {
                logger.warning("Invalid check in menu requirement: " + value);
                return false;
            }
            return Comparison.test(value);
        }

        @Override
        public String describe(Player player, String value) {
            return value;
        }

        @Override
        public void deny(Player player, String value) {
            denyNeeded(player, value);
        }
    }
}
