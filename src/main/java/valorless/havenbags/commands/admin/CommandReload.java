package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.Translator;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.features.*;
import valorless.havenbags.features.bag.AutoPickup;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.translate.Language;

/**
 * Admin command for reloading HavenBags configuration and runtime caches.
 */
public class CommandReload {

	/**
	 * Executes reload and optional force reload behavior.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		try {
			Main.closeBags();
			Main.config.reload();
			Lang.lang.reload();
			Main.blacklist.reload();
			Main.plugins.reload();
			Database.reload();
			if (command.args.length >= 2){
				if(command.args[1].equalsIgnoreCase("force")) {
					Database.forceReload();
				}
			}
			Crafting.config.reload();
			Crafting.removeRecipes();
			Crafting.PrepareRecipes();
			AutoPickup.filter.reload();
			AutoPickup.initiate();
			Main.weight.reload();
			BagWeight.init();
			Encumbering.reload();
			CustomBags.file.reload();
			CustomBags.init();
			Main.textures.reload();
			CustomData.reload();
			BagHealth.reload();
			Main.translator = new Translator(Language.getLanguage(Main.config.getString("language")));

			if (command.args.length >= 2){
				if(!(command.sender instanceof Player)) { 
					Log.info("Reload Forced!");
				}else {
					command.sender.sendMessage(Lang.get("prefix") + " §aReload Forced.");
				}
			}else {
				if(!(command.sender instanceof Player)) { 
					Log.info("Reloaded!");
				}else {
					command.sender.sendMessage(Lang.get("prefix") + " §aReloaded.");
				}
			}
			Log.warning("It is possible that not everything was reloaded, to ensure everything has reloaded, it is recommended to restart or reload the server.");
			return true;
		}catch(Exception e) {
			Log.error("Something failed during reload.");
			return true;
		}
	}
}
