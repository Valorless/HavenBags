package valorless.havenbags.commands.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.features.bag.AutoPickup;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Handles the player command for configuring bag auto-pickup filters.
 */
public class CommandAutopickup {

	/**
	 * Executes the autopickup command for the bag in the player's hand.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		Player player = (Player)command.sender;
		
		if(!Main.config.getBool("auto-pickup.enabled")) {
			player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("feature-disabled"), player));
			return true;
		}
		if(command.args.length >= 2) {
			ItemStack item = player.getInventory().getItemInMainHand();
			if(ItemFactory.isBag(item)) {
				if(ItemFactory.isOwner(item, player)) {
					if(command.args[1].equalsIgnoreCase("none")) {
						//PDC.SetString(item, "bag-filter", null);
						Database.getBag(ItemFactory.getBagUUID(item)).resetAutopickup();
						//Database.setAutoPickup(HavenBags.getBagUUID(item), "null");
						player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-pickup-command").replace("%value%",
								"none"), player));
						ItemFactory.updateBagItem(item, player);
						return true;
					}
					boolean c = false;
					for(String filter : AutoPickup.getFilterNames(null)) {
						if(filter.equalsIgnoreCase(command.args[1])) {
							if(AutoPickup.filter.hasKey("filters." + filter + ".permission.node")) {
								if(!player.hasPermission("havenbags.bypass")) {
									Log.debug("[CommandAutopickup] Has Permission");
									if(!AutoPickup.filter.getString("filters." + filter + ".permission.node").equalsIgnoreCase("none")) {
										Log.debug("[CommandAutopickup] Permission " + filter);
										if(AutoPickup.filter.getBool("filters." + filter + ".permission.apply")) {
											if(!command.sender.hasPermission(AutoPickup.filter.getString("filters." + filter + ".permission.node"))) {
												Log.debug("[CommandAutopickup] Permission Apply true - Player false");
												return true;
											}else {
												Log.debug("[CommandAutopickup] Permission Apply true - Player true");
											}
										}else {
											Log.debug("[CommandAutopickup] Permission Apply false");
											return true;
										}
									}
								}
							}
							if(PDC.getString(item, "uuid").equalsIgnoreCase("null")) {
								PDC.setString(item, "filter", filter);
								List<Placeholder> ph = new ArrayList<>();
								ph.add(new Placeholder("%filter%", AutoPickup.getFilterDisplayname(filter)));
								ItemMeta meta = item.getItemMeta();
								List<String> lore = meta.getLore();
								lore.add(Lang.parse(Lang.get("bag-auto-pickup"), ph));
								meta.setLore(lore);
								item.setItemMeta(meta);
								player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-pickup-command").replace("%value%",
										AutoPickup.getFilterDisplayname(filter)), player));
								return true;
							}
							//Database.setAutoPickup(HavenBags.getBagUUID(item), filter);
							Database.getBag(ItemFactory.getBagUUID(item)).setAutopickup(filter);
							player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-pickup-command").replace("%value%",
									AutoPickup.getFilterDisplayname(filter)), player));
							//PDC.SetString(item, "bag-filter", args[1]);
							ItemFactory.updateBagItem(item, player);
							c = true; // Future Valor: why this? // Future Future Valor: I still have no clue.
							// 2026 Valor: Yea.. idk.
							return true;
						}
					}
					if(!c) {
						player.sendMessage(Lang.get("prefix") + Lang.get("malformed-command"));
					}
					
				}else {
					player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
				}
			}
			return true;
		} else {
			ItemStack item = player.getInventory().getItemInMainHand();
			if(ItemFactory.isBag(item)) {
				if(ItemFactory.isOwner(item, player)) {
					//PDC.SetString(item, "bag-filter", null);
					if(PDC.getString(item, "uuid").equalsIgnoreCase("null")) {
						PDC.setString(item, "filter", "null");
						List<Placeholder> ph = new ArrayList<>();
						ph.add(new Placeholder("%filter%", "null"));
						ItemMeta meta = item.getItemMeta();
						List<String> lore = meta.getLore();
						lore.add(Lang.parse(Lang.get("bag-auto-pickup"), ph));
						meta.setLore(lore);
						item.setItemMeta(meta);
						return true;
					}
					Database.getBag(ItemFactory.getBagUUID(item)).resetAutopickup();
					//Database.setAutoPickup(HavenBags.getBagUUID(item), "null");
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("auto-pickup-command").replace("%value%",
							"none"), player));
					ItemFactory.updateBagItem(item, player);
					//HavenBags.UpdateBagLore(item, player);
					return true;
				}else {
					player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
				}
			}
		}
		return true;
	}
}
