package valorless.havenbags.commands.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.items.ItemFactory;

/**
 * Handles the trust command used to grant another player access to a held bag.
 */
public class CommandTrust {

	/**
	 * Executes the trust command.
	 *
	 * @param command parsed command context
	 * @param permission permission required to execute the command
	 * @return {@code true} when command handling should stop, {@code false} when permission is missing
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		Player player = (Player)command.sender;
		if(!Main.config.getBool("trusting")) {
			player.sendMessage(Lang.get("prefix") + Lang.get("feature-disabled"));
			return true;
		}
		if(command.args.length >= 2) {
			ItemStack item = player.getInventory().getItemInMainHand();
			if(ItemFactory.isBag(item)) {
				Bag data = Database.getBag(ItemFactory.getBagUUID(item));
				if(ItemFactory.isOwner(item, player)) {
					if(data.isPlayerTrusted(command.args[1])) {
						return true;
					}
					try {
						Database.getBag(ItemFactory.getBagUUID(item)).addTrusted(command.args[1]);
						ItemFactory.updateBagItem(item, player);
						
						List<Placeholder> ph = new ArrayList<>();
						ph.add(new Placeholder("%trusted%", command.args[1]));
						player.sendMessage(Lang.get("prefix") + Lang.parse(Lang.get("player-trusted"), ph));
						return true;
					}catch(Exception e) {
						e.printStackTrace();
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
