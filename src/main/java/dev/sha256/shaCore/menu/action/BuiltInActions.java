package dev.sha256.shaCore.menu.action;

import dev.sha256.shaCore.economy.EconomyService;
import dev.sha256.shaCore.menu.MenuRegistry;
import dev.sha256.shaCore.menu.requirement.ItemAmount;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ColorUtil;
import dev.sha256.shaCore.util.Items;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.logging.Logger;

public final class BuiltInActions {

    private static final int FADE_TICKS = 10;
    private static final int STAY_TICKS = 60;

    private final Messages messages;
    private final EconomyService economy;
    private final Logger logger;

    public BuiltInActions(Messages messages, EconomyService economy, Logger logger) {
        this.messages = messages;
        this.economy = economy;
        this.logger = logger;
    }

    public void register(MenuRegistry registry) {
        registry.registerAction("close", (player, value) -> player.closeInventory());
        registry.registerAction("command", (player, value) -> player.performCommand(value));
        registry.registerAction("console", this::console);
        registry.registerAction("message", (player, value) -> player.sendMessage(ColorUtil.color(value)));
        registry.registerAction("title", this::title);
        registry.registerAction("actionbar", (player, value) -> player.spigot()
                .sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(ColorUtil.color(value))));
        registry.registerAction("sound", this::sound);
        registry.registerAction("give-item", this::giveItem);
        registry.registerAction("sell", this::sell);
    }

    private void console(Player player, String value) {
        String command = value.startsWith("/") ? value.substring(1) : value;
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
    }

    private void title(Player player, String value) {
        String[] parts = value.split(" \\| ", 2);
        player.sendTitle(ColorUtil.color(parts[0].trim()), parts.length > 1 ? ColorUtil.color(parts[1].trim()) : "",
                FADE_TICKS, STAY_TICKS, FADE_TICKS);
    }

    private void sound(Player player, String value) {
        SoundEffect sound = SoundEffect.parse(value);
        if (sound == null) {
            logger.warning("Invalid sound in menu action: " + value);
            return;
        }
        player.playSound(player.getLocation(), sound.key(), sound.volume(), sound.pitch());
    }

    private void giveItem(Player player, String value) {
        ItemAmount item = ItemAmount.parse(value);
        if (item == null || !Items.isGiveable(item.material())) {
            logger.warning("Invalid item in menu action: " + value);
            return;
        }
        Items.give(player, item.material(), item.amount());
    }

    private void sell(Player player, String value) {
        SellOffer offer = SellOffer.parse(value);
        ItemAmount item = offer == null ? null : ItemAmount.parse(offer.material());
        if (item == null || !Items.isGiveable(item.material())) {
            logger.warning("Invalid sell action: " + value + ". Use sell:<material> <price each> [most to sell]");
            return;
        }
        if (!economy.isEnabled()) {
            messages.send(player, "economy-disabled");
            return;
        }

        int amount = offer.amount(Items.count(player, item.material()));
        if (amount == 0) {
            messages.send(player, "sell-none", "item", item.itemName());
            return;
        }
        double total = offer.total(amount);
        if (!economy.deposit(player, total)) {
            messages.send(player, "economy-disabled");
            return;
        }
        Items.take(player, item.material(), amount);
        messages.send(player, "sell-done", "amount", amount, "item", item.itemName(), "price", economy.format(total));
    }
}
