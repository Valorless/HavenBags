package valorless.havenbags.commands.admin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.enums.TokenType;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Admin command for generating and optionally giving token items.
 */
public class CommandToken {

	/**
	 * Executes token creation command.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;

		try {
			Player player = null;
			if(command.sender instanceof Player pl) {
				player = pl;
			}
			Player target = null;
			if(command.args.length >= 3) {
				if(command.args.length >= 4) {
					target = Bukkit.getPlayer(command.args[3]);
				}
				if(command.args[1].equalsIgnoreCase("texture")) {
					String value = command.args[2];
					ItemStack token = null;
					token = ItemFactory.createSkinToken(value, TokenType.Texture);
					if(token != null) {
						if(target != null) {
							if(target.getInventory().firstEmpty() != -1) {
								target.getInventory().addItem(token);
							} else {
								target.getWorld().dropItem(player.getLocation(), token);
							}
							Log.info(String.format("Gave token %s to %s.", command.args[2], command.args[3]));
						}else {
							player.getInventory().addItem(token);
						}
					}else {
						player.sendMessage(Lang.parse(Lang.get("prefix") +  "&cInvalid texture value."));
					}
				}
				else if(command.args[1].equalsIgnoreCase("custommodeldata")) {
					ItemStack token = ItemFactory.createSkinToken(command.args[2], TokenType.ModelData);
					if(target != null) {
						if(target.getInventory().firstEmpty() != -1) {
							target.getInventory().addItem(token);
						} else {
							target.getWorld().dropItem(player.getLocation(), token);
						}
						Log.info(String.format("Gave token %s to %s.", command.args[2], command.args[3]));
					}else {
						player.getInventory().addItem(token);
					}
					//player.getInventory().addItem(HavenBags.CreateToken(command.args[2]));
				}
				else if(command.args[1].equalsIgnoreCase("itemmodel")) {
					ItemStack token = ItemFactory.createSkinToken(command.args[2], TokenType.ItemModel);
					if(target != null) {
						if(target.getInventory().firstEmpty() != -1) {
							target.getInventory().addItem(token);
						} else {
							target.getWorld().dropItem(player.getLocation(), token);
						}
						Log.info(String.format("Gave token %s to %s.", command.args[2], command.args[3]));
					}else {
						player.getInventory().addItem(token);
					}
					//player.getInventory().addItem(HavenBags.CreateToken(command.args[2]));
				}
				else if(command.args[1].equalsIgnoreCase("effect")) {
					ItemStack token = ItemFactory.createEffectToken(command.args[2]);
					if(target != null) {
						if(target.getInventory().firstEmpty() != -1) {
							target.getInventory().addItem(token);
						} else {
							target.getWorld().dropItem(player.getLocation(), token);
						}
						Log.info(String.format("Gave token %s to %s.", command.args[2], command.args[3]));
					}else {
						player.getInventory().addItem(token);
					}
					//player.getInventory().addItem(HavenBags.CreateToken(command.args[2]));
				}
				return true;
			}
			return true;
		}catch(Exception e) {
			//e.printStackTrace();
			return false;
		}
	}
}
