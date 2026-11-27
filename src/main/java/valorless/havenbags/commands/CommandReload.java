package valorless.havenbags.commands;

import org.bukkit.entity.Player;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.features.AutoPickup;
import valorless.havenbags.features.BagHealth;
import valorless.havenbags.features.Crafting;
import valorless.havenbags.features.CustomBags;
import valorless.havenbags.features.CustomData;
import valorless.havenbags.features.Encumbering;
import valorless.valorlessutils.logging.Log;
import valorless.valorlessutils.translate.Language;
import valorless.valorlessutils.translate.Translator;

@SuppressWarnings("deprecation")
public class CommandReload {
	
	static String Name = "§7[§aHaven§bBags§7]§r";

	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		try {
			Main.closeBags();
			Main.config.Reload();
			Lang.lang.Reload();
			Main.blacklist.Reload();
			Main.plugins.Reload();
			Database.reload();
			if (command.args.length >= 2){
				if(command.args[1].equalsIgnoreCase("force")) {
					Database.forceReload();
				}
			}
			Crafting.config.Reload();
			Crafting.removeRecipes();
			Crafting.PrepareRecipes();
			AutoPickup.filter.Reload();
			AutoPickup.initiate();
			Main.weight.Reload();
			Encumbering.reload();
			CustomBags.file.Reload();
			CustomBags.init();
			Main.textures.Reload();
			CustomData.reload();
			BagHealth.reload();
			Main.translator = new Translator(Language.getLanguage(Main.config.getString("language")));

			if (command.args.length >= 2){
				if(!(command.sender instanceof Player)) { 
					Log.info(Main.plugin, "Reload Forced!");
				}else {
					command.sender.sendMessage(Name +" §aReload Forced.");
				}
			}else {
				if(!(command.sender instanceof Player)) { 
					Log.info(Main.plugin, "Reloaded!");
				}else {
					command.sender.sendMessage(Name +" §aReloaded.");
				}
			}
			Log.warning(Main.plugin, "It is possible that not everything was reloaded, to ensure everything has reloaded, it is recommended to restart or reload the server.");
			return true;
		}catch(Exception e) {
			Log.error(Main.plugin, "Something failed during reload.");
			return true;
		}
	}
}
