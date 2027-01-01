package valorless.havenbags.commands.admin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import valorless.havenbags.Database;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.logging.Log;

/**
 * Admin command for clearing bag contents by UUID, player, or globally.
 */
public class CommandClearContent {
	
	// This command is only runnable from the console for safety reasons.

	/**
	 * Executes clear-content operation.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {

		if (command.args.length == 2){
			String target = command.args[1];
			Bag bag = Database.getBag(target);
			if(bag != null) {
				return Database.clearBagContent(target);
			}
			else if(target.equalsIgnoreCase("all")) {
				return Database.clearAllBagContents();
			}
			else if(Bukkit.getPlayer(target) != null) {
				Player player = Bukkit.getPlayer(target);
				return Database.clearBagContentPlayer(player.getUniqueId().toString());
			}
			else {
				Log.error("Unable to find the targeted bag(s) to clear.");
				return true;
			}
		}
		else {
			Log.error("/havenbags clearcontent <all/player/bag-uuid>");
			return true;
		}
		
	}
}
