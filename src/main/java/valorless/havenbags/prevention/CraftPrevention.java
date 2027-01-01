package valorless.havenbags.prevention;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Main;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Prevents bag items from being used in vanilla crafting and furnace/anvil flows.
 */
public class CraftPrevention implements Listener {

	/**
	 * Registers this listener.
	 */
	public static void init() {
		Log.debug("Registering CraftPrevention");
		Main.registerListener(new CraftPrevention());
	}
	
	@EventHandler
	void onPrepareItemCraft(PrepareItemCraftEvent e) {
		for(ItemStack item : e.getInventory().getContents()) {
			if(item.isSimilar(e.getInventory().getResult())) return;
			if(ItemFactory.isBag(item)) {
				Log.debug("[CraftPrevention] Trying to craft with bag.");
				e.getInventory().setResult(null);
			}
		}
	}
	
	/**
	 * Cancels crafting when a bag is used as an ingredient.
	 *
	 * @param e craft event
	 */
	@EventHandler
	public void onCraftItem (CraftItemEvent e) {
		for(ItemStack item : e.getInventory().getContents()) {
			if(item.isSimilar(e.getInventory().getResult())) return;
			if(ItemFactory.isBag(item)) {
				Log.debug("[CraftPrevention] Trying to craft with bag.");
				e.setCancelled(true);
			}
		}
	}
	
	/**
	 * Cancels furnace burn when a bag is used as fuel.
	 *
	 * @param e furnace burn event
	 */
	@EventHandler
	public void onFurnaceBurn (FurnaceBurnEvent e) {
		if(ItemFactory.isBag(e.getFuel())){
			e.setCancelled(true);
		}
	}
	
	/**
	 * Cancels smelting when a bag is used as source item.
	 *
	 * @param e furnace smelt event
	 */
	@EventHandler
	public void onFurnaceSmelt (FurnaceSmeltEvent e) {
		if(ItemFactory.isBag(e.getSource())){
			e.setCancelled(true);
		}
	}
	
	/**
	 * Clears anvil output when bag items are involved.
	 *
	 * @param e anvil preparation event
	 */
	@EventHandler
	public void onPrepareAnvil (PrepareAnvilEvent e) {
		if(e.getResult() != null) return;
		for(ItemStack item : e.getInventory().getContents()) {
			if(ItemFactory.isBag(item)) {
				e.setResult(null);
			}
		}
	}
	
}
