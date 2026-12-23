package dev.sha256.shaCore.menu.requirement;

import dev.sha256.shaCore.menu.MenuCondition;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequirementCheckerTest {

    private final List<String> events = new ArrayList<>();

    private MenuRequirement requirement(String name, boolean met) {
        return new MenuRequirement() {
            @Override
            public boolean check(Player player, String value) {
                return met;
            }

            @Override
            public boolean take(Player player, String value) {
                events.add("take " + name + " " + value);
                return true;
            }

            @Override
            public String describe(Player player, String value) {
                return name;
            }

            @Override
            public void deny(Player player, String value) {
                events.add("deny " + name);
            }
        };
    }

    private RequirementChecker checker() {
        Map<String, MenuCondition> conditions = Map.of(
                "pay", requirement("pay", true), "level", requirement("level", false));
        return new RequirementChecker(conditions::get, (player, menu, name, value) -> value, null,
                Logger.getAnonymousLogger());
    }

    @Test
    void nothingIsTakenWhenALaterRequirementFails() {
        assertTrue(checker().check(null, "shop", List.of("pay:100", "level:10"), false).isEmpty());
        assertEquals(List.of("deny level"), events);
    }

    @Test
    void takesOnlyOnceEverythingPasses() {
        RequirementChecker.Passed passed = checker().check(null, "shop", List.of("pay:100"), false).orElseThrow();
        assertEquals(List.of(), events);
        assertTrue(passed.take());
        assertEquals(List.of("take pay 100"), events);
    }

    @Test
    void quietChecksSendNoMessage() {
        assertTrue(checker().check(null, "shop", List.of("level:10"), true).isEmpty());
        assertEquals(List.of(), events);
    }

    @Test
    void unknownRequirementsLockTheItem() {
        assertTrue(checker().check(null, "shop", List.of("levle:10"), false).isEmpty());
    }

    @Test
    void noRequirementsAlwaysPass() {
        assertTrue(checker().check(null, "shop", List.of(), false).isPresent());
        assertFalse(checker().isMissingAny(null, List.of()));
    }

    @Test
    void knowsWhenSomethingIsMissing() {
        assertTrue(checker().isMissingAny(null, List.of("pay:100", "level:10")));
        assertFalse(checker().isMissingAny(null, List.of("pay:100")));
    }

    @Test
    void loreLineBecomesOneLineForEach() {
        assertEquals(List.of("Price", "one", "two", "End"),
                RequirementChecker.expand(List.of("Price", "{requirements}", "End"), List.of("one", "two")));
    }
}
