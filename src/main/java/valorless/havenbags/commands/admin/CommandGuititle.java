package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;

import java.util.Arrays;

/**
 * Admin command for changing size metadata of a held bag.
 */
public class CommandGuititle {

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
			player.sendMessage(Lang.get("prefix") + "§cUsage: /havenbags guititle <title>");
			return true;
		}

		String title = String.join(" ", Arrays.copyOfRange(command.args, 1, command.args.length));

		ItemStack item = player.getInventory().getItemInMainHand();
		if(ItemFactory.isBag(item)) {
			if(ItemFactory.isOwner(item, player)) {
				BagState state = BagState.getState(item);
				switch (state){
					case NEW -> PDC.setString(item, "guititle", title);
					case USED -> {
						try {
							if(Database.isBagOpen(item)) {
								player.sendMessage(Lang.get("prefix") + "§cYou cannot change the title of an open bag.");
								return true;
							}

							Database.getBag(ItemFactory.getBagUUID(item)).setGuiTitle(title);
						} catch (Exception e) {
							player.sendMessage(Lang.get("prefix") + "§cSomething went wrong.");
							player.sendMessage(e.getMessage());
							return true;
						}
					}
				}

				ItemFactory.updateBagLore(item, player);
			}
		}
		return true;
	}
}
