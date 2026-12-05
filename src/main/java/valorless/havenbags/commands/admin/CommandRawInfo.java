package valorless.havenbags.commands.admin;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.commands.HBCommand;

public class CommandRawInfo {

	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		ItemStack hand = Bukkit.getPlayer(command.sender.getName()).getInventory().getItemInMainHand();

		if(HavenBags.isBag(hand)) {
			String info = "§6## HavenBag Bag Raw Information ##";
			info = info + "\n  §f" + Database.getBag(HavenBags.getBagUUID(hand)).toString();
			command.sender.sendMessage(info);
			return true;
		}
		return true;
	}
}
