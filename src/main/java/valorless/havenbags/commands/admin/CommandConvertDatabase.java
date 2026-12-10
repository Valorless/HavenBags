package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.enums.DatabaseType;
import valorless.havenbags.logging.Log;

/**
 * Admin command that migrates runtime persistence to another configured database type.
 */
public class CommandConvertDatabase {
	

	/**
	 * Executes the database conversion command.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		try {
			DatabaseType type = DatabaseType.get(command.args[1].toUpperCase());
			if(type == null) {
				return false;
			}
			
			Database.changeDatabase(type);
			Main.scheduleSyncDelayedTask(() -> Database.saveData(false, true), 1);
			
			Main.config.set("save-type", type.toString().toLowerCase());
			Main.config.saveConfig();
			
			if(!(command.sender instanceof Player)) { 
				Log.info(String.format("Database type changed to %s!", type.toString()));
			}else {
				command.sender.sendMessage(Lang.get("prefix") +  String.format(" Database type changed to %s", type.toString()));
			}
			
			return true;
		}catch(Exception e) {
			if(!(command.sender instanceof Player)) { 
				Log.error("Something failed during the change.");
			}else {
				command.sender.sendMessage(Lang.get("prefix") +  " Something failed during the change, please check the console.");
			}
			e.printStackTrace();
			return true;
		}
	}
}
