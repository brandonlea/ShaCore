package dev.sha256.shaCore.command;

import dev.sha256.shaCore.command.argument.Argument;
import dev.sha256.shaCore.command.argument.ArgumentException;
import dev.sha256.shaCore.command.argument.ArgumentType;
import dev.sha256.shaCore.message.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public abstract class BaseCommand {

    private static final String COOLDOWN_BYPASS = "shacore.cooldown.bypass";

    private final String name;
    private final List<String> aliases = new ArrayList<>();
    private final List<Argument> arguments = new ArrayList<>();
    private final Map<String, BaseCommand> subCommands = new LinkedHashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private String permission;
    private String description = "";
    private boolean playerOnly;
    private long cooldownMillis;

    protected BaseCommand(String name) {
        this.name = name.toLowerCase(Locale.ROOT);
    }

    protected void execute(CommandContext context) {
        sendHelp(context.sender(), context.label(), context.messages());
    }

    protected final void aliases(String... names) {
        for (String alias : names) {
            aliases.add(alias.toLowerCase(Locale.ROOT));
        }
    }

    protected final void permission(String permission) {
        this.permission = permission;
    }

    protected final void description(String description) {
        this.description = description;
    }

    protected final void playerOnly() {
        this.playerOnly = true;
    }

    protected final void cooldown(long seconds) {
        this.cooldownMillis = seconds * 1000L;
    }

    protected final void arg(String name, ArgumentType<?> type) {
        addArgument(new Argument(name, type, false));
    }

    protected final void optionalArg(String name, ArgumentType<?> type) {
        addArgument(new Argument(name, type, true));
    }

    protected final void sub(BaseCommand command) {
        subCommands.put(command.name, command);
    }

    private void addArgument(Argument argument) {
        if (!arguments.isEmpty()) {
            Argument last = arguments.get(arguments.size() - 1);
            if (last.type().greedy()) {
                throw new IllegalStateException("No argument can follow '" + last.name() + "' in /" + name);
            }
            if (last.optional() && !argument.optional()) {
                throw new IllegalStateException("Required argument '" + argument.name() + "' cannot follow an optional one in /" + name);
            }
        }
        arguments.add(argument);
    }

    final void handle(CommandSender sender, String label, String[] args, Messages messages) {
        if (!hasPermission(sender)) {
            messages.send(sender, "no-permission");
            return;
        }

        if (args.length > 0) {
            BaseCommand sub = findSub(args[0]);
            if (sub != null) {
                sub.handle(sender, label + " " + sub.name, Arrays.copyOfRange(args, 1, args.length), messages);
                return;
            }
            if (!subCommands.isEmpty() && arguments.isEmpty()) {
                sendHelp(sender, label, messages);
                return;
            }
        }

        if (playerOnly && !(sender instanceof Player)) {
            messages.send(sender, "player-only");
            return;
        }

        Map<String, Object> values;
        try {
            values = parse(sender, label, args);
        } catch (ArgumentException e) {
            messages.send(sender, e.getKey(), e.getReplacements());
            return;
        }

        if (sender instanceof Player player && isOnCooldown(player, messages)) {
            return;
        }

        execute(new CommandContext(sender, label, values, messages));

        if (sender instanceof Player player && cooldownMillis > 0 && !player.hasPermission(COOLDOWN_BYPASS)) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis() + cooldownMillis);
        }
    }

    final List<String> tabComplete(CommandSender sender, String[] args) {
        if (!hasPermission(sender) || args.length == 0) {
            return List.of();
        }

        if (args.length > 1) {
            BaseCommand sub = findSub(args[0]);
            if (sub != null) {
                return sub.tabComplete(sender, Arrays.copyOfRange(args, 1, args.length));
            }
        }

        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            for (BaseCommand sub : subCommands.values()) {
                if (sub.hasPermission(sender)) {
                    options.add(sub.name);
                }
            }
        }

        Argument argument = argumentAt(args.length - 1);
        if (argument != null) {
            options.addAll(argument.type().suggest(sender));
        }

        return StringUtil.copyPartialMatches(args[args.length - 1], options, new ArrayList<>());
    }

    private Map<String, Object> parse(CommandSender sender, String label, String[] args) throws ArgumentException {
        Map<String, Object> values = new HashMap<>();
        int index = 0;
        for (Argument argument : arguments) {
            if (index >= args.length) {
                if (argument.optional()) {
                    break;
                }
                throw new ArgumentException("usage", "usage", usage(label));
            }

            if (argument.type().greedy()) {
                values.put(argument.name(), argument.type().parse(sender, String.join(" ", Arrays.copyOfRange(args, index, args.length))));
                index = args.length;
            } else {
                values.put(argument.name(), argument.type().parse(sender, args[index]));
                index++;
            }
        }

        if (index < args.length) {
            throw new ArgumentException("usage", "usage", usage(label));
        }
        return values;
    }

    private Argument argumentAt(int index) {
        if (arguments.isEmpty()) {
            return null;
        }
        if (index < arguments.size()) {
            return arguments.get(index);
        }
        Argument last = arguments.get(arguments.size() - 1);
        return last.type().greedy() ? last : null;
    }

    private boolean isOnCooldown(Player player, Messages messages) {
        if (cooldownMillis <= 0 || player.hasPermission(COOLDOWN_BYPASS)) {
            return false;
        }

        Long until = cooldowns.get(player.getUniqueId());
        long now = System.currentTimeMillis();
        if (until == null) {
            return false;
        }
        if (until <= now) {
            cooldowns.remove(player.getUniqueId());
            return false;
        }

        messages.send(player, "cooldown", "time", (until - now + 999) / 1000);
        return true;
    }

    private BaseCommand findSub(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        BaseCommand sub = subCommands.get(lower);
        if (sub != null) {
            return sub;
        }
        for (BaseCommand command : subCommands.values()) {
            if (command.aliases.contains(lower)) {
                return command;
            }
        }
        return null;
    }

    private void sendHelp(CommandSender sender, String label, Messages messages) {
        sender.sendMessage(messages.get("help-header", "command", label));
        if (subCommands.isEmpty() || !arguments.isEmpty()) {
            sender.sendMessage(messages.raw("help-line", "usage", usage(label), "description", description));
        }
        for (BaseCommand sub : subCommands.values()) {
            if (sub.hasPermission(sender)) {
                String subLabel = label + " " + sub.name;
                sender.sendMessage(messages.raw("help-line", "usage", sub.usage(subLabel), "description", sub.description));
            }
        }
    }

    public String usage(String label) {
        StringBuilder usage = new StringBuilder("/").append(label);
        if (!subCommands.isEmpty() && arguments.isEmpty()) {
            usage.append(" <").append(String.join("|", subCommands.keySet())).append(">");
        }
        for (Argument argument : arguments) {
            usage.append(" ").append(argument.usage());
        }
        return usage.toString();
    }

    public boolean hasPermission(CommandSender sender) {
        return permission == null || sender.hasPermission(permission);
    }

    public String getName() {
        return name;
    }

    public List<String> getAliases() {
        return Collections.unmodifiableList(aliases);
    }

    public String getPermission() {
        return permission;
    }

    public String getDescription() {
        return description;
    }
}
