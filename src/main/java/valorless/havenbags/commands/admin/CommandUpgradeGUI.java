package valorless.havenbags.commands.admin;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.gui.UpgradeGUI;
import valorless.valorlessutils.utils.Utils;

/**
 * Opens the upgrade GUI for a target player.
 */
public class CommandUpgradeGUI {

	/**
	 * Executes the upgrade GUI command.
	 *
	 * @param command parsed command context
	 * @param permission permission required to execute the command
	 * @return {@code true} when command handling should stop, {@code false} when permission is missing
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		if(command.args.length < 2) {
			command.sender.sendMessage(Lang.get("prefix") + "§cUsage: /havenbags upgradegui <target>");
			return true;
		}

		Player target = Bukkit.getPlayer(command.args[1]);
		if(target == null){
			command.sender.sendMessage(Lang.get("prefix") + "§cPlayer not found.");
			return true;
		}

		target.closeInventory();
		// Let the inventory close before opening a new.
		Main.runTaskLater(() -> new UpgradeGUI(target), 1L);
		return true;
	}
}
