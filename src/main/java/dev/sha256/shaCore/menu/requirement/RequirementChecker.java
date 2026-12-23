package dev.sha256.shaCore.menu.requirement;

import dev.sha256.shaCore.menu.MenuCondition;
import dev.sha256.shaCore.message.Messages;
import dev.sha256.shaCore.util.ColorUtil;
import dev.sha256.shaCore.util.Placeholders;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Logger;

public class RequirementChecker {

    @FunctionalInterface
    public interface ValueFilter {
        String apply(Player player, String menuName, String name, String value);
    }

    public final class Passed {

        private final Player player;
        private final boolean quiet;
        private final List<Step> steps;

        private Passed(Player player, boolean quiet, List<Step> steps) {
            this.player = player;
            this.quiet = quiet;
            this.steps = steps;
        }

        public boolean take() {
            for (Step step : steps) {
                if (!step.requirement().take(player, step.line().value())) {
                    if (!quiet) {
                        deny(player, step);
                    }
                    return false;
                }
            }
            return true;
        }
    }

    private record Step(MenuRequirement requirement, RequirementLine line) {
    }

    private final Function<String, MenuCondition> conditions;
    private final ValueFilter filter;
    private final Messages messages;
    private final Logger logger;

    public RequirementChecker(Function<String, MenuCondition> conditions, ValueFilter filter, Messages messages, Logger logger) {
        this.conditions = conditions;
        this.filter = filter;
        this.messages = messages;
        this.logger = logger;
    }

    public Optional<Passed> check(Player player, String menuName, List<String> requirements, boolean quiet) {
        List<Step> steps = new ArrayList<>();
        for (String text : requirements) {
            RequirementLine line = RequirementLine.parse(Placeholders.apply(player, text));
            MenuCondition condition = conditions.apply(line.name());
            if (condition == null) {
                logger.warning("Unknown requirement in menu " + menuName + ": " + text);
                return Optional.empty();
            }

            String value = filter.apply(player, menuName, line.name(), line.value());
            if (value == null) {
                return Optional.empty();
            }

            if (condition instanceof MenuRequirement requirement) {
                Step step = new Step(requirement, new RequirementLine(line.name(), value, line.label()));
                if (!requirement.check(player, value)) {
                    if (!quiet) {
                        deny(player, step);
                    }
                    return Optional.empty();
                }
                steps.add(step);
            } else if (!condition.test(player, value)) {
                return Optional.empty();
            }
        }
        return Optional.of(new Passed(player, quiet, steps));
    }

    private void deny(Player player, Step step) {
        if (step.line().label() == null) {
            step.requirement().deny(player, step.line().value());
        } else {
            messages.send(player, "requirement-needed", "requirement", ColorUtil.color(step.line().label()));
        }
    }

    public boolean isMissingAny(Player player, List<String> requirements) {
        return requirements.stream().map(text -> step(player, text))
                .anyMatch(step -> step != null && !step.requirement().check(player, step.line().value()));
    }

    public List<String> describe(Player player, List<String> requirements) {
        List<String> lines = new ArrayList<>();
        for (String text : requirements) {
            Step step = step(player, text);
            if (step == null) {
                continue;
            }
            String value = step.line().value();
            String label = step.line().label() == null
                    ? step.requirement().describe(player, value) : ColorUtil.color(step.line().label());
            lines.add(messages.raw(step.requirement().check(player, value) ? "requirement-met" : "requirement-missing",
                    "requirement", label));
        }
        return lines;
    }

    private Step step(Player player, String text) {
        RequirementLine line = RequirementLine.parse(Placeholders.apply(player, text));
        return conditions.apply(line.name()) instanceof MenuRequirement requirement ? new Step(requirement, line) : null;
    }

    public static List<String> expand(List<String> lore, List<String> lines) {
        List<String> result = new ArrayList<>();
        for (String line : lore) {
            if (line.contains("{requirements}")) {
                result.addAll(lines);
            } else {
                result.add(line);
            }
        }
        return result;
    }
}
