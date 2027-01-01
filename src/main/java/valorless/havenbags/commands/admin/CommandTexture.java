package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.utils.HeadCreator;
import valorless.valorlessutils.utils.Utils;

/**
 * Admin command for applying texture/base64 skins to held bags.
 */
public class CommandTexture {

	/**
	 * Executes texture assignment for the bag in the player's hand.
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
					if(command.args[1].chars().count() > 30) {
						
						try {
							Database.getBag(ItemFactory.getBagUUID(item)).setTexture(command.args[1]);
						}catch(Exception e) {} // No data found, just change the texture of the item only.
						HeadCreator.setTextureValue(item, command.args[1]);
					}else {
						String texture = Main.textures.getString(String.format("textures.%s", command.args[1]));
				        if(Utils.IsStringNullOrEmpty(texture)) {
				        	player.sendMessage(Lang.get("prefix") + Lang.get("bag-texture-not-found").replace("%texture%", command.args[1]));
				        	return true;
				        }
						try {
							Database.getBag(ItemFactory.getBagUUID(item)).setTexture(texture);
						}catch(Exception e) {} // No data found, just change the texture of the item only.
						HeadCreator.setTextureValue(item, texture);
					}
					
				}else {
					player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
				}
			}
			return true;
		}
		return true;
	}
}
