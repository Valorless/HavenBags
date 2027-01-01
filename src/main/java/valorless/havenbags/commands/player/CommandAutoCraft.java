package valorless.havenbags.commands.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.items.ItemFactory;

/**
 * Handles the player command for toggling bag auto-crafting.
 */
public class CommandAutoCraft {
	
	/**
	 * Executes the auto-craft toggle command for the bag in the player's hand.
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
			if(ItemFactory.isOwner(item, player)) {
				String uuid = ItemFactory.getBagUUID(item);
				if(command.args.length >= 2) {
					if(command.args[1].equalsIgnoreCase("on") || command.args[1].equalsIgnoreCase("off")) {
						boolean value = false;
						if(command.args[1].equalsIgnoreCase("on")) value = true;
						if(command.args[1].equalsIgnoreCase("off")) value = false;
						Bag data = Database.getBag(uuid);
						data.setAutoCraft(value);
						ItemFactory.updateBagItem(item, player);
						player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-craft-command").replace("%value%", command.args[1]), player));
						return true;
					}
				}else {
					Bag data = Database.getBag(uuid);
					data.setAutoCraft(false);
					ItemFactory.updateBagItem(item, player);
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-craft-command").replace("%value%", "off"), player));
					return true;

				}
			}else {
				player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), player));
			}
		}
		return true;
	}
}
