package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;

/**
 * Updates the weight limit of the held bag.
 */
public class CommandWeight {

	/**
	 * Executes the weight command.
	 *
	 * @param command parsed command context
	 * @param permission permission required to execute the command
	 * @return {@code true} when command handling should stop, {@code false} when permission is missing
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		Player player = (Player)command.sender;
		ItemStack item = player.getInventory().getItemInMainHand();
		if(HavenBags.isBag(item)) {
			if(HavenBags.isOwner(item, player)) {
				try {
					double value = Double.parseDouble(command.args[1]);
					Database.getBag(HavenBags.getBagUUID(item)).setWeightMax(value);
					HavenBags.updateBagItem(item, player);
				} catch (Exception e) {
					player.sendMessage(Lang.get("prefix") + "§cValue must be a number.");
					return true;
				}
				HavenBags.updateBagLore(item, player);
			}
		}
		return true;
	}
}
