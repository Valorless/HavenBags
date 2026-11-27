package valorless.havenbags.prevention;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

public class CraftPrevention implements Listener {

	public static void init() {
		Log.debug("Registering CraftPrevention");
		Main.registerListener(new CraftPrevention());
	}
	
	@EventHandler
	void onPrepareItemCraft(PrepareItemCraftEvent e) {
		for(ItemStack item : e.getInventory().getContents()) {
			if(item.isSimilar(e.getInventory().getResult())) return;
			if(HavenBags.isBag(item)) {
				Log.debug("[CraftPrevention] Trying to craft with bag.");
				e.getInventory().setResult(null);
			}
		}
	}
	
	@EventHandler
	public void onCraftItem (CraftItemEvent e) {
		for(ItemStack item : e.getInventory().getContents()) {
			if(item.isSimilar(e.getInventory().getResult())) return;
			if(HavenBags.isBag(item)) {
				Log.debug("[CraftPrevention] Trying to craft with bag.");
				e.setCancelled(true);
			}
		}
	}
	
	@EventHandler
	public void onFurnaceBurn (FurnaceBurnEvent e) {
		if(HavenBags.isBag(e.getFuel())){
			e.setCancelled(true);
		}
	}
	
	@EventHandler
	public void onFurnaceSmelt (FurnaceSmeltEvent e) {
		if(HavenBags.isBag(e.getSource())){
			e.setCancelled(true);
		}
	}
	
	@EventHandler
	public void onPrepareAnvil (PrepareAnvilEvent e) {
		if(e.getResult() != null) return;
		for(ItemStack item : e.getInventory().getContents()) {
			if(HavenBags.isBag(item)) {
				e.setResult(null);
			}
		}
	}
	
}
