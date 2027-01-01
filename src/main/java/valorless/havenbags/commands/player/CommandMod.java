package valorless.havenbags.commands.player;

import org.bukkit.entity.Player;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;

/**
 * Handles mod integration helper command output.
 */
public class CommandMod {

	/**
	 * Executes the mod command message flow.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {
		if(!Main.plugins.getBool("mods.HavenBagsPreview.enable-command")) return false;
		
		command.sender.sendMessage(Lang.parse(Main.plugins.getString("mods.HavenBagsPreview.command-message"), (Player)command.sender));
			
		return true;
	}
}
