package valorless.havenbags.prevention;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Prevents moving bags into bundles when bundle nesting is disabled.
 */
public class BundlePrevention implements Listener {
	
	/**
	 * Registers this prevention listener.
	 */
	public static void init() {
		Log.debug("Registering BundlePrevention");
		Main.registerListener(new BundlePrevention());
	}
	
	/**
	 * Cancels click actions that would place bags into bundles or vice versa.
	 *
	 * @param e inventory click event
	 */
	@EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
		if(Main.config.getBool("bags-in-bundles")) return;
		if(e.getRawSlot() == -1 || e.getRawSlot() == 999) return;
		Log.debug("[BundlePrevention] Inventory Click");
		boolean isBag = e.getCursor() != null ? ItemFactory.isBag(e.getCursor()) : false;
		Material held = e.getCursor() != null ? e.getCursor().getType() : Material.AIR;
		Material clicked = e.getCurrentItem() != null ? e.getCurrentItem().getType() : Material.AIR;
		boolean clickedBag = e.getCurrentItem() != null ? ItemFactory.isBag(e.getCurrentItem()) : false;
		
		//Cursor, holding bag clicking bundle.
		if(isBag && clicked.toString().contains("BUNDLE")) {
	        e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-bundles-error"));
			e.setCancelled(true);
			return;
		}
		
		//Clicked, holding bundle clicking bag.
		if(held.toString().contains("BUNDLE") && clickedBag){
        	e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-bundles-error"));
			e.setCancelled(true);
		}
    }
	
}
