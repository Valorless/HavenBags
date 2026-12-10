package valorless.havenbags.commands.admin;

import java.util.Arrays;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.events.BagEtherealCreateEvent;
import valorless.havenbags.events.HavenEvents;

/**
 * Admin helper command for granting ethereal bags to players.
 */
public class CommandGiveEthereal {
	
	/**
	 * Executes the ethereal give flow and fires {@link BagEtherealCreateEvent} on success.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean Run(HBCommand command) {
		//     0    1      2        3 4
		// bag give PLAYER ethereal 3 id
		
		String playerName = command.args[1];
		List<OfflinePlayer> offlinePlayers = Arrays.asList(Bukkit.getOfflinePlayers());
		OfflinePlayer target = offlinePlayers.stream()
				.filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(playerName))
				.findFirst()
				.orElse(null);
		int size = Integer.parseInt(command.args[3]);
		String id = command.args[4];

		if(target == null) {
			command.sender.sendMessage(Lang.get("prefix") + "Player not found!");
			return true;
		}
		
		if(EtherealBags.addBag(target.getUniqueId(), id, size)){
			command.sender.sendMessage(Lang.get("prefix") + "Gave " + target.getName() + " an ethereal bag with ID " + id);
			HavenEvents.callEvent(
		    		new BagEtherealCreateEvent(target, command.sender, id,
		    				EtherealBags.formatBagId(target.getUniqueId(), id), EtherealBags.getBagSettings(target.getUniqueId(), id))
			);
		}else {
			command.sender.sendMessage(Lang.get("prefix") + "An ethereal bag with ID " + id + " already exists for " + target.getName());
		}

		return true;
	}
}
