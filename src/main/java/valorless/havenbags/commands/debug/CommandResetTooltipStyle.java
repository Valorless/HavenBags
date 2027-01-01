package valorless.havenbags.commands.debug;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;

/**
 * Debug/admin helper command to reset stored tooltip styles.
 */
public class CommandResetTooltipStyle {
	/**
	 * Executes tooltip-style reset.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean Run(HBCommand command) {
		Database.resetTooltipStyles();
		command.sender.sendMessage(Lang.get("prefix") + "TooltipStyles reset");
		return true;
	}
}
