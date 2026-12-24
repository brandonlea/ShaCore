package dev.sha256.shaCore.menu.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemPlaceholdersTest {

    @Test
    void fillsInTheItem() {
        ItemPlaceholders item = new ItemPlaceholders("Diamond Sword", 2, "$100");
        assertEquals(List.of("message:Bought 2 Diamond Sword for $100, %player%"),
                item.apply(List.of("message:Bought %item_amount% %ITEM_NAME% for %item_price%, %player%")));
    }

    @Test
    void namesAndPricesCanHaveSpecialCharacters() {
        ItemPlaceholders item = new ItemPlaceholders("$1 \\ Sword", 1, "$5");
        assertEquals(List.of("$1 \\ Sword $5"), item.apply(List.of("%item_name% %item_price%")));
    }

    @Test
    void priceComesFromPay() {
        UnaryOperator<String> same = text -> text;
        assertEquals(100, ItemPlaceholders.price(List.of(), List.of("confirm:Buy?", "pay:100", "close"), same));
        assertEquals(500, ItemPlaceholders.price(List.of("has-money:900", "pay:500 | The fee"), List.of(), same));
        assertEquals(0, ItemPlaceholders.price(List.of(), List.of("sell:COAL 2"), same));
        assertEquals(0, ItemPlaceholders.price(List.of(), List.of("pay:lots"), same));
    }

    @Test
    void priceCanBeAPlaceholder() {
        assertEquals(250, ItemPlaceholders.price(List.of(), List.of("pay:%rank_price%"),
                text -> text.replace("%rank_price%", "250")));
    }
}
