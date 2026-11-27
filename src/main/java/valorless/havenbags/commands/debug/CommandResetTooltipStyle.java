package valorless.havenbags.commands.debug;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;

public class CommandResetTooltipStyle {
	public static boolean Run(HBCommand command) {
		Database.resetTooltipStyles();
		command.sender.sendMessage(Lang.get("prefix") + "TooltipStyles reset");
		return true;
	}
}
