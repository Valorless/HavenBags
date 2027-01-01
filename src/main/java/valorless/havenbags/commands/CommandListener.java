package valorless.havenbags.commands;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.admin.*;
import valorless.havenbags.commands.debug.CommandDumpLog;
import valorless.havenbags.commands.debug.CommandGetNote;
import valorless.havenbags.commands.debug.DebugHandler;
import valorless.havenbags.commands.player.fun.CommandExplode;
import valorless.havenbags.commands.player.*;
import valorless.havenbags.logging.Log;

/**
 * Root Bukkit command dispatcher for HavenBags subcommands.
 */
public class CommandListener implements CommandExecutor {

    /**
     * Dispatches the root command and routes subcommands.
     *
     * @param sender command sender
     * @param command executed command
     * @param label command alias used
     * @param args command arguments
     * @return command handled state
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    	Log.debug("[CommandListener] Sender: " + sender.getName());
    	Log.debug("[CommandListener] Command: " + command.toString());
    	Log.debug("[CommandListener] Label: " + label);
    	for(int i = 0; i < args.length; i++) {
			Log.debug("[CommandListener] Arg " + i + ": " + args[i]);
		}
    	final HBCommand cmd = new HBCommand(sender, command, label, args);
    	
		if(args.length == 0) {
			//sender.sendMessage(Name + " HavenBags by Valorless.");
			return false;
		}

		final String subCommand = args[0];

		try {
			if (subCommand.equals("reload")) {
				return CommandReload.run(cmd, "havenbags.reload");
			}
			if(!Database.isReady()) {
				return true;
			}
			switch(subCommand) {
				//region Player Commands
				case "help": return CommandHelp.run(cmd);
				case "rename": return CommandRename.run(cmd, "havenbags.rename");
				case "open": return CommandOpen.run(cmd, "havenbags.ethereal");
				case "ethereal": return CommandEthereal.run(cmd, "havenbags.ethereal");
				case "autosort": return CommandAutoSort.run(cmd, "havenbags.autosort");
				case "autocraft": return CommandAutoCraft.run(cmd, "havenbags.autocraft");
				case "magnet": return CommandMagnet.run(cmd, "havenbags.magnet");
				case "refill": return CommandRefill.run(cmd, "havenbags.refill");
				case "explode": return CommandExplode.run(cmd, "havenbags.empty"); // Not visible in tabcompletion.
				case "mod": return CommandMod.run(cmd);
				case "trust": return CommandTrust.run(cmd, "havenbags.trust");
				case "untrust": return CommandUntrust.run(cmd, "havenbags.trust");
				case "autopickup": return CommandAutopickup.run(cmd, "havenbags.autopickup");
				case "empty": return CommandEmpty.run(cmd, "havenbags.empty");
				//endregion

				//region Admin Commands
				case "create": return CommandCreate.run(cmd, "havenbags.create");
				case "give": return CommandGive.run(cmd, "havenbags.give");
				case "info": return CommandInfo.run(cmd, "havenbags.info");
				case "rawinfo": return CommandRawInfo.run(cmd, "havenbags.info");
				case "gui": return CommandGUI.run(cmd, "havenbags.gui");
				case "weight": return CommandWeight.run(cmd, "havenbags.weight");
				case "texture": return CommandTexture.run(cmd, "havenbags.texture");
				case "modeldata": return CommandModelData.run(cmd, "havenbags.modeldata");
				case "itemmodel": return CommandItemModel.run(cmd, "havenbags.modeldata");
				case "token": return CommandToken.run(cmd, "havenbags.token");
				case "convertdatabase": return CommandConvertDatabase.run(cmd, "havenbags.database");
				case "effect": return CommandEffect.run(cmd, "havenbags.effects");
				case "size": return CommandSize.run(cmd, "havenbags.size");
				case "upgradegui": return CommandUpgradeGUI.run(cmd, "havenbags.upgradegui");
				case "guititle": return CommandGuititle.run(cmd, "havenbags.guititle");
				//endregion
			}

			if(sender.isOp()) {
				switch (subCommand) {
					case "debug": return DebugHandler.debug(cmd);
					case "convertminepacks": return CommandConvertMinepacks.run(cmd);
					case "convertepicbackpacks": return CommandConvertEpicBackpacks.run(cmd);
					case "customcontent": return CommandCustomContent.run(cmd);
					case "pluginreload": return CommandReloadPlugin.run(cmd);
					case "dumplog": return CommandDumpLog.run(cmd);
					case "getnote": return CommandGetNote.run(cmd);
				}
			}

			if(subCommand.equalsIgnoreCase("clearcontent")) {
				if(sender instanceof ConsoleCommandSender) {
					return CommandClearContent.run(cmd);
				}else {
					sender.sendMessage(Lang.get("prefix") + "§cYou must run this command from the console.");
					return true;
				}
			}

			sender.sendMessage("Unknown command.");
			return false;


		} catch(Exception e) {
			sender.sendMessage(Lang.get("prefix") + Lang.get("malformed-command"));
			Log.stackTrace(e.getMessage(), e);
			return false;
		}
    }
	
	/**
	 * Lists non-directory file names in a directory path.
	 *
	 * @param dir directory path to scan
	 * @return set of file names (excluding directories)
	 */
	public static Set<String> listFilesUsingJavaIO(String dir) {
	    return Stream.of(new File(dir).listFiles())
	      .filter(file -> !file.isDirectory())
	      .map(File::getName)
	      .collect(Collectors.toSet());
	}

}
