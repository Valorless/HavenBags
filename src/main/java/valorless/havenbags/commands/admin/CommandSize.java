package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.items.ItemFactory;
import valorless.valorlessutils.utils.Utils;

/**
 * Admin command for changing size metadata of a held bag.
 */
public class CommandSize {

	/**
	 * Executes size change command for the bag in hand.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		Player player = (Player)command.sender;
		if(command.args.length < 2){
			player.sendMessage(Lang.get("prefix") + "§cUsage: /havenbags size <number>");
			return true;
		}

		ItemStack item = player.getInventory().getItemInMainHand();
		if(ItemFactory.isBag(item)) {
			if(ItemFactory.isOwner(item, player)) {
				try {
					if(Database.isBagOpen(item)) {
						player.sendMessage(Lang.get("prefix") + "§cYou cannot change the size of an open bag.");
						return true;
					}
					int value = Utils.Clamp(Integer.parseInt(command.args[1]), 1, 54);
					Database.getBag(ItemFactory.getBagUUID(item)).setSize(value);
					ItemFactory.updateBagItem(item, player);
				} catch (Exception e) {
					player.sendMessage(Lang.get("prefix") + "§cValue must be a number.");
					return true;
				}
				ItemFactory.updateBagLore(item, player);
			}
		}
		return true;
	}
}
