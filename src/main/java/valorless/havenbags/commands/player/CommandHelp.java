package valorless.havenbags.commands.player;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Message;

/**
 * Sends HavenBags help output to players using modern or legacy formatting.
 */
public class CommandHelp {

	/**
	 * Executes the help command.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {
		
		Player player = (Player)command.sender;
		if(Main.config.getBool("old-help-menu") == false) {
			HelpMessage(player);
        }
		else {
			HelpMessageOld(player);
		}
		
		return true;
	}
	
	static void HelpMessage(Player player) {
		Message message = new Message("&a&lHaven&b&lBags &8- &fHelp Menu\n"
				+ "&7Optional: [] - Required: <>\n"
				+ "&8(Mouseover commands for information)");
		message.addNewLine("");
		if(player.hasPermission("havenbags.rename") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags rename <name>",
					"&eRename the bag in your hand\n"
					+ "&eYou cannot rename any bags you aren't bound to.\n"
					+ "&7&o(Supports Hex. Leave value empty to reset)"
					);
		}
		if(player.hasPermission("havenbags.empty") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags empty",
					"&eEmpty the content of the bag\n"
					+ " in your hand, onto the ground.");
		}
		if(player.hasPermission("havenbags.autopickup") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags autopickup <filter>",
					"&eAutomatically put items inside the bag.");
		}
		if(player.hasPermission("havenbags.trust") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags trust <player>",
					"&eAllow trusted player to open your bound bag.");
		}
		if(player.hasPermission("havenbags.trust") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags untrust <player>",
					"&eRemove a trusted player from accessing your bound bag.");
		}
		if(player.hasPermission("havenbags.texture") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags texture <texture or base64>",
					"&eSet the texture of the bag you're holding.\n"
					+ "You can only change textures of bags you own.");
		}
		if(player.hasPermission("havenbags.modeldata") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags texture <texture or base64>",
					"&eSet the CustomModelData of the bag you're holding.\n"
					+ "You can only change modeldata of bags you own.");
		}
		if(player.hasPermission("havenbags.gui") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags gui",
					"&eOpens Admin GUI.");
		}
		if(player.hasPermission("havenbags.create") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags create [ownerless] <size>",
					"&eCreate a new bag.\n"
					+ "&7(Also in GUI)");
		}
		if(player.hasPermission("havenbags.give") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags give <player> [ownerless] <size>",
					"&eGive player a bag.");
		}
		if(player.hasPermission("havenbags.restore") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags restore <player>",
					"&eShows a list of bags by that player.\n"
					+ "&7(Also in GUI)");
			
			message.addNewLine(" &e/bags restore <player> <bag-uuid>",
					"&eGives a copy of the bag stored on the server.\n"
					+ "&7(Also in GUI)");
		}
		if(player.hasPermission("havenbags.preview") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags preview <player>",
					"&eShows a list of bags by that player.\n"
					+ "&7(Also in GUI)");

			message.addNewLine(" &e/bags preview <player> <bag-uuid>",
					"&ePreview a copy of the bag stored on the server.\n"
					+ "&7(Also in GUI)");
		}
		if(player.hasPermission("havenbags.info") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags info",
					"&eShows information about the bag"
					+ " you're currently holding.");
			
			message.addNewLine(" &e/bags rawinfo",
					"&eShows raw metadata about the bag"
					+ " you're currently holding.");
		}
		if(player.hasPermission("havenbags.weight") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags weight <number>",
					"&eSet the weight limit of the bag"
					+ " you're currently holding.");
		}
		if(player.hasPermission("havenbags.token") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags token <type> <value>",
					"&eCreate a skin token of the chosen type.");
		}
		if(player.hasPermission("havenbags.autosort") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags autosort <on/off>",
					"&eAutomatically sort the contents of a bag.");
		}
		if(player.hasPermission("havenbags.autocraft") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags autocraft <on/off>",
					"&eAutomatically craft the contents of a bag.");
		}
		if(player.hasPermission("havenbags.database") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags convertdatabase <files/sqlite/mysql>",
					"&eSeamlessly change & convert how the plugin stores it's data.");
		}
		if(player.hasPermission("havenbags.reload") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags reload",
					"&eReloads config files.");
		}
		if(player.hasPermission("havenbags.reload") || player.hasPermission("havenbags.help")) {
			message.addNewLine(" &e/bags reload force",
					"&eReload all config files AND force load all bags from the server.\n"
					+ "(Any unsaved bags be reset to last save).");
		}
		message.addNewLine(" &e/bags help",
				"&eYou are here.");
		message.send(player);
	}
	
	static void HelpMessageOld(Player player) {
		List<String> help = new ArrayList<String>();
		help.add("&a&lHaven&b&lBags &8- &fHelp Menu\n"
				+ "&7Optional: [] - Required: <>\n"
				+ "&8(Mouseover commands for information)");
		help.add("");
		if(player.hasPermission("havenbags.rename") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags rename <name>");
			help.add("&7&o Rename the bag in your hand");
			help.add("&7&o You cannot rename any bags you aren't bound to");
			help.add("&7&o (Supports Hex. Leave value empty to reset.)");
		}
		if(player.hasPermission("havenbags.empty") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags empty");
			help.add("&7&o Empty the content of the bag in your hand, onto the ground");
		}
		if(player.hasPermission("havenbags.autopickup") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags autopickup <filter>");
			help.add("&7&o Automatically put items inside the bag.");
		}
		if(player.hasPermission("havenbags.trust") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags trust <player>");
			help.add("&7&o Allow trusted player to open your bound bag.");
		}
		if(player.hasPermission("havenbags.trust") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags untrust <player>");
			help.add("&7&o Remove a trusted player from accessing your bound bag.");
		}
		if(player.hasPermission("havenbags.texture") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags texture <texture or base64>");
			help.add("&7&o Set the texture of the bag you're holding.");
			help.add("&7&o You can only change textures of bags you own.");
		}
		if(player.hasPermission("havenbags.gui") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags gui");
			help.add("&7&o Opens Admin GUI");
		}
		if(player.hasPermission("havenbags.create") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags create [ownerless] <size>");
			help.add("&7&o Create a new bag");
			help.add("&8 (Also in GUI)");
		}
		if(player.hasPermission("havenbags.give") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags give <player> [ownerless] <size>");
			help.add("&7&o Give player a bag");
		}
		if(player.hasPermission("havenbags.restore") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags restore <player>");
			help.add("&7&o Shows a list of bags by that player");
			help.add("&8 (Also in GUI)");
						
			help.add("&e/bags restore <player> <bag-uuid>");
			help.add("&7&o Gives a copy of the bag stored on the server");
			help.add("&8 (Also in GUI)");
		}
		if(player.hasPermission("havenbags.preview") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags preview <player>");
			help.add("&7&o Shows a list of bags by that player");
			help.add("&8 (Also in GUI)");

			help.add("&e/bags preview <player> <bag-uuid>");
			help.add("&7&o Preview a copy of the bag stored on the server");
			help.add("&8 (Also in GUI)");
		}
		if(player.hasPermission("havenbags.info") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags info");
			help.add("&7&o Shows information about the bag you're currently holding");
			
			help.add("&e/bags rawinfo");
			help.add("&7&o Shows raw metadata about the bag you're currently holding");
		}
		if(player.hasPermission("havenbags.weight") || player.hasPermission("havenbags.help")) {
			help.add(" &e/bags weight <number>");
			help.add("&eSet the weight limit of the bag you're currently holding.");
		}
		if(player.hasPermission("havenbags.token") || player.hasPermission("havenbags.help")) {
			help.add(" &e/bags token <type> <value>");
			help.add("&eCreate a skin token of the chosen type.");
		}
		if(player.hasPermission("havenbags.reload") || player.hasPermission("havenbags.help")) {
			help.add("&e/bags reload");
			help.add("&7&o Reloads config files");
		}
		help.add("&e/bags help");
		help.add("&7&o You are here");
		
		String helpString = "";
		for(String i : help) {
			helpString = helpString + Lang.parse(i, player) + "\n ";
		}
		player.sendMessage(helpString);
	}
}
