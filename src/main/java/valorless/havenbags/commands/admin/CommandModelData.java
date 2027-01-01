package valorless.havenbags.commands.admin;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.items.ItemFactory;

/**
 * Admin command for setting custom model data values on bags.
 */
public class CommandModelData {

	/**
	 * Executes the modeldata command.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		Player player = (Player)command.sender;
		if(command.args.length >= 2) {
			ItemStack item = player.getInventory().getItemInMainHand();
			if(ItemFactory.isBag(item)) {
				if(ItemFactory.isOwner(item, player) || player.hasPermission("havenbags.bypass")) {
					if(command.args.length >= 3) {
						try {
							Material mat = Material.valueOf(command.args[2].toUpperCase());
							item.setType(mat);
						}catch(Exception e) {}
					}
					ItemMeta meta = item.getItemMeta();
					try {
						int cmd = Integer.valueOf(command.args[1]);
						if(cmd != 0) {
							meta.setCustomModelData(cmd);
						}else meta.setCustomModelData(null);
						item.setItemMeta(meta);
					}catch(Exception e) { player.sendMessage(Lang.get("prefix") + Lang.get("malformed-command")); }
				}else {
					player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
				}
			}
			return true;
		}
		return true;
	}
}
