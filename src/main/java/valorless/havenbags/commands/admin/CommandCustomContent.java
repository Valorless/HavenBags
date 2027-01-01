package valorless.havenbags.commands.admin;

import org.bukkit.entity.Player;

import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.features.CustomContent;

/**
 * Admin command for editing, loading, and saving custom bag content templates.
 */
public class CommandCustomContent {

	/**
	 * Executes custom-content command actions.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {

		Player player = (Player)command.sender;

		try {
			if (command.args.length == 2){
				if(command.args[1].equalsIgnoreCase("edit")) {
					CustomContent.open(player);
					return true;
				}
			}
			else if (command.args.length >= 3) {
				if(command.args[1].equalsIgnoreCase("load")) {
					String name = command.args[2];
					CustomContent.setContent(CustomContent.load(name));
					CustomContent.open(player);
					return true;
				}
				if(command.args[1].equalsIgnoreCase("save")) {
					String name = command.args[2];
					CustomContent.save(name);
					command.sender.sendMessage(Lang.parse(
							String.format("'%s' saved to '../plugins/HavenBags/customcontent/%s.yml'", name, name)
							, null));
					return true;
				}
			}
		}catch(Exception e) {}
		
		return true;
	}
}
