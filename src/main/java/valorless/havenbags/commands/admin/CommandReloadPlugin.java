package valorless.havenbags.commands.admin;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.valorlessutils.reloader.PluginReloader;

/**
 * Admin command to trigger a full plugin reload through external reloader utility.
 */
public class CommandReloadPlugin {
	
	/**
	 * Executes plugin reload.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {
		command.sender.sendMessage(Lang.parse("Reloading the HavenBags plugin, please wait..", null));
		PluginReloader.reloadPlugin(Main.plugin, 200, false);
		return true;
	}
}
