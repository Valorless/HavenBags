package valorless.havenbags.commands.admin;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.features.bag.BagEffects;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;

/**
 * Admin command for assigning/removing configured bag effects.
 */
public class CommandEffect {

	/**
	 * Executes effect selection for the bag in the player's hand.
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
				Bag data = Database.getBag(ItemFactory.getBagUUID(item));
				if(command.args[1].equalsIgnoreCase("none")) {
					//PDC.SetString(item, "bag-filter", null);
					data.setEffect("null");
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("effects-command").replace("%value%",
							"none"), player));
					ItemFactory.updateBagItem(item, player);
					return true;
				}
				boolean c = false;
				for(String effect : BagEffects.getEffectNames()) {
					if(effect.equalsIgnoreCase(command.args[1])) {
						if(PDC.getString(item, "uuid").equalsIgnoreCase("null")) {
							PDC.setString(item, "effect", effect);
							List<Placeholder> ph = new ArrayList<>();
							ph.add(new Placeholder("%effect%", Lang.parse(BagEffects.getEffectDisplayname(effect), null)));
							ItemMeta meta = item.getItemMeta();
							List<String> lore = meta.getLore();
							lore.add(Lang.parse(Lang.get("bag-effect"), ph));
							meta.setLore(lore);
							item.setItemMeta(meta);
							player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("effects-command").replace("%value%",
									BagEffects.getEffectDisplayname(effect)), player));
							return true;
						}
						data.setEffect(effect);
						player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("effects-command").replace("%value%",
								BagEffects.getEffectDisplayname(effect)), player));
						//PDC.SetString(item, "bag-filter", args[1]);
						ItemFactory.updateBagItem(item, player);
						c = true; // Future Valor: why this? // Future Future Valor: I still have no clue.
						return true;
					}
				}
				if(c == false) {
					player.sendMessage(Lang.get("prefix") + Lang.get("malformed-command"));
				}
			}
			return true;
		} else {
			ItemStack item = player.getInventory().getItemInMainHand();
			if(ItemFactory.isBag(item)) {
				if(PDC.getString(item, "uuid").equalsIgnoreCase("null")) {
					PDC.setString(item, "effect", "null");
					List<Placeholder> ph = new ArrayList<>();
					ph.add(new Placeholder("%effect%", "null"));
					ItemMeta meta = item.getItemMeta();
					List<String> lore = meta.getLore();
					lore.add(Lang.parse(Lang.get("bag-effect"), ph));
					meta.setLore(lore);
					item.setItemMeta(meta);
					return true;
				}
				Bag data = Database.getBag(ItemFactory.getBagUUID(item));
				data.setEffect("null");
				player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("effects-command").replace("%value%",
						"none"), player));
				ItemFactory.updateBagItem(item, player);
				//HavenBags.UpdateBagLore(item, player);
				return true;
			}
		}
		return true;
	}
}
