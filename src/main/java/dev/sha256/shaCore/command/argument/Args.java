package dev.sha256.shaCore.command.argument;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

public final class Args {

    private Args() {
    }

    public static ArgumentType<String> word() {
        return (sender, input) -> input;
    }

    public static ArgumentType<String> text() {
        return new ArgumentType<>() {
            @Override
            public String parse(CommandSender sender, String input) {
                return input;
            }

            @Override
            public boolean greedy() {
                return true;
            }
        };
    }

    public static ArgumentType<Integer> integer() {
        return integer(Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    public static ArgumentType<Integer> integer(int min, int max) {
        return (sender, input) -> {
            int value;
            try {
                value = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                throw new ArgumentException("invalid-number", "input", input);
            }
            if (value < min) {
                throw new ArgumentException("number-too-small", "min", min);
            }
            if (value > max) {
                throw new ArgumentException("number-too-large", "max", max);
            }
            return value;
        };
    }

    public static ArgumentType<Double> decimal() {
        return decimal(-Double.MAX_VALUE, Double.MAX_VALUE);
    }

    public static ArgumentType<Double> decimal(double min, double max) {
        return (sender, input) -> {
            double value;
            try {
                value = Double.parseDouble(input);
            } catch (NumberFormatException e) {
                throw new ArgumentException("invalid-number", "input", input);
            }
            if (!Double.isFinite(value)) {
                throw new ArgumentException("invalid-number", "input", input);
            }
            if (value < min) {
                throw new ArgumentException("number-too-small", "min", min);
            }
            if (value > max) {
                throw new ArgumentException("number-too-large", "max", max);
            }
            return value;
        };
    }

    public static ArgumentType<Boolean> bool() {
        return new ArgumentType<>() {
            @Override
            public Boolean parse(CommandSender sender, String input) throws ArgumentException {
                if (input.equalsIgnoreCase("true")) {
                    return true;
                }
                if (input.equalsIgnoreCase("false")) {
                    return false;
                }
                throw new ArgumentException("invalid-boolean", "input", input);
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return List.of("true", "false");
            }
        };
    }

    public static ArgumentType<Player> player() {
        return new ArgumentType<>() {
            @Override
            public Player parse(CommandSender sender, String input) throws ArgumentException {
                Player target = Bukkit.getPlayerExact(input);
                if (target == null || !canSee(sender, target)) {
                    throw new ArgumentException("player-not-found", "input", input);
                }
                return target;
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return Bukkit.getOnlinePlayers().stream()
                        .filter(target -> canSee(sender, target))
                        .map(Player::getName)
                        .toList();
            }
        };
    }

    public static ArgumentType<World> world() {
        return new ArgumentType<>() {
            @Override
            public World parse(CommandSender sender, String input) throws ArgumentException {
                World world = Bukkit.getWorld(input);
                if (world == null) {
                    throw new ArgumentException("world-not-found", "input", input);
                }
                return world;
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return Bukkit.getWorlds().stream().map(World::getName).toList();
            }
        };
    }

    public static ArgumentType<String> choice(String... options) {
        List<String> list = List.copyOf(Arrays.asList(options));
        return choice(() -> list);
    }

    public static ArgumentType<String> choice(Supplier<Collection<String>> options) {
        return new ArgumentType<>() {
            @Override
            public String parse(CommandSender sender, String input) throws ArgumentException {
                Collection<String> values = options.get();
                for (String option : values) {
                    if (option.equalsIgnoreCase(input)) {
                        return option;
                    }
                }
                throw new ArgumentException("invalid-choice", "input", input, "choices", String.join(", ", values));
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return List.copyOf(options.get());
            }
        };
    }

    public static <E extends Enum<E>> ArgumentType<E> enumOf(Class<E> type) {
        List<String> names = Arrays.stream(type.getEnumConstants())
                .map(value -> value.name().toLowerCase(Locale.ROOT))
                .toList();
        return new ArgumentType<>() {
            @Override
            public E parse(CommandSender sender, String input) throws ArgumentException {
                try {
                    return Enum.valueOf(type, input.toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException e) {
                    throw new ArgumentException("invalid-choice", "input", input, "choices", String.join(", ", names));
                }
            }

            @Override
            public List<String> suggest(CommandSender sender) {
                return names;
            }
        };
    }

    private static boolean canSee(CommandSender sender, Player target) {
        return !(sender instanceof Player player) || player.canSee(target);
    }
}
