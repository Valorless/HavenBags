package valorless.havenbags.commands.admin;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.items.ItemFactory;

/**
 * Admin command that prints raw bag object state for the held bag.
 */
public class CommandRawInfo {

	/**
	 * Executes raw-info output for the sender's held bag.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		ItemStack hand = Bukkit.getPlayer(command.sender.getName()).getInventory().getItemInMainHand();

		if(ItemFactory.isBag(hand)) {
			String info = "§6## HavenBag Bag Raw Information ##";
			info = info + "\n  §f" + Database.getBag(ItemFactory.getBagUUID(hand)).toString();
			command.sender.sendMessage(info);
			return true;
		}
		return true;
	}
}
