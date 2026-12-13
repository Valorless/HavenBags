package valorless.havenbags.commands.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Handles the player command for emptying the bag in hand.
 */
public class CommandEmpty {

	/**
	 * Executes the empty command for the bag in the player's main hand.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		Player player = (Player)command.sender;
		ItemStack item = player.getInventory().getItemInMainHand();
		if(ItemFactory.isBag(item)) {
			if(Database.isBagOpen(item)) {
				Log.warning("Due to an old bug, this player may be attempting to exploit the empty command while the bag is open: " + player.getName());
				return true;
			}
			if(ItemFactory.isOwner(item, player)) {
				HavenBags.emptyBag(item, player);
			}else {
				player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
			}
		}
		return true;
	}
}
