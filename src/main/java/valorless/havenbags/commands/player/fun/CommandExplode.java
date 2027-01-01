package valorless.havenbags.commands.player.fun;

import java.util.List;
import java.util.Random;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import valorless.havenbags.Database;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Fun command that ejects bag contents into the world with explosion-like spread.
 */
public class CommandExplode {

	/**
	 * Executes the explode command for the bag in the player's hand.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;
		
		Player player = (Player)command.sender;
		ItemStack item = player.getInventory().getItemInMainHand();
		if(ItemFactory.isBag(item)) {
			if(Database.isBagOpen(item)) {
				Log.warning("Due to an old bug, this player may be attempting to exploit the empty command while the bag is open: " + player.getName());
				return true;
			}
			if(ItemFactory.isOwner(item, player)) {
				Explode(item, player);
			}else {
				player.sendMessage(Lang.get("prefix") + Lang.get("bag-cannot-use"));
			}
		}
		return true;
	}
	
	/**
	 * Drops all bag contents around the player with random velocity and persists the emptied bag.
	 *
	 * @param bag bag item to explode
	 * @param player player receiving the effect
	 */
	public static void Explode(ItemStack bag, Player player) {
		Random random = new Random();
		String uuid = PDC.getString(bag, "uuid");
		List<ItemStack> content = Database.getBag(uuid).getContent();
		Sound sound = Sound.parse("ENTITY_GENERIC_EXPLODE:1.0:1.0");
		sound.play(player);
		for(int i = 0; i < content.size(); i++) {
			try {
				if(PDC.has(content.get(i), "locked")) continue;
				Item dropped = player.getWorld().dropItem(player.getLocation(), content.get(i));
				dropped.setPickupDelay(100);
				
		        double x = (random.nextDouble() - 0.5) * 0.6; // -0.3 to 0.3
		        double y = random.nextDouble() * 0.7; // Small upward boost (0 to 0.5)
		        double z = (random.nextDouble() - 0.5) * 0.6; // -0.3 to 0.3

		        dropped.setVelocity(new Vector(x, y, z));
				
				content.set(i, null);
			} catch (Exception e) {}
		}
		Database.updateBag(uuid, content);
		ItemFactory.updateBagItem(bag, player);
	}
}
