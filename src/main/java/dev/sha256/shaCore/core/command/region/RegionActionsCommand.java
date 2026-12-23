package dev.sha256.shaCore.core.command.region;

import dev.sha256.shaCore.ShaCore;
import dev.sha256.shaCore.command.BaseCommand;
import dev.sha256.shaCore.command.CommandContext;
import dev.sha256.shaCore.command.argument.Args;
import dev.sha256.shaCore.menu.config.MenuConfig;
import dev.sha256.shaCore.region.RegionTrigger;

import java.util.List;

public class RegionActionsCommand extends BaseCommand {

    private final ShaCore plugin;
    private final RegionTrigger trigger;

    public RegionActionsCommand(ShaCore plugin, RegionTrigger trigger) {
        super(trigger.key());
        this.plugin = plugin;
        this.trigger = trigger;
        permission("shacore.admin.region.actions");
        description("Set what happens when players " + trigger.key() + ", split with ; or none");
        arg("name", RegionCommand.region(plugin));
        optionalArg("actions", Args.text());
    }

    @Override
    protected void execute(CommandContext context) {
        String name = context.get("name");
        if (context.has("actions")) {
            String text = context.<String>get("actions").trim();
            plugin.getRegions().setActions(name, trigger,
                    text.equalsIgnoreCase("none") ? List.of() : MenuConfig.parseActions(text));
        }

        List<String> actions = plugin.getRegions().getActions(name, trigger);
        context.message("region-actions", "region", name, "trigger", trigger.key(),
                "actions", actions.isEmpty() ? "none" : String.join("; ", actions));
    }
}
