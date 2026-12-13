package valorless.havenbags.prevention;

import java.util.UUID;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import valorless.havenbags.*;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Prevents bag pickup/movement edge cases such as hopper transfer and owner pickup bypass.
 */
public class PickupPrevention implements Listener {
	/** Plugin instance reference used by legacy integrations. */
	public static JavaPlugin plugin;

	/**
	 * Registers this listener.
	 */
	public static void init() {
		Log.debug("Registering PickupPrevention");
		Main.registerListener(new PickupPrevention());
	}

	/**
	 * Sets dropped bag owner metadata for protected pickup behavior.
	 *
	 * @param event player drop event
	 */
	@EventHandler
	public void onPlayerDropItem(PlayerDropItemEvent event) {
		if(!Main.config.getBool("protect-bags-players")) return;
		ItemStack item = event.getItemDrop().getItemStack();
		if(!ItemFactory.isBag(item)) return;
		String owner = PDC.getString(item, "owner");
		if(owner.equalsIgnoreCase("ownerless") || owner.equalsIgnoreCase("null")) return;
		try {
			event.getItemDrop().setOwner(UUID.fromString(owner));
		}catch(Exception e) {}
	}

	/**
	 * Cancels hopper transfers for bag items.
	 *
	 * @param e inventory move event
	 */
	@EventHandler
	public void onHopperPickup(InventoryMoveItemEvent e) {
		if(e.getDestination().getType() == InventoryType.HOPPER && ItemFactory.isBag(e.getItem())) {
			e.setCancelled(true);
		}

		if(e.getSource().getType() == InventoryType.HOPPER && ItemFactory.isBag(e.getItem())) {
			e.setCancelled(true);
		}

	}
}
