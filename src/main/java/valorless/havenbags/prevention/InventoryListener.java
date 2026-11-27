package valorless.havenbags.prevention;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

public class InventoryListener implements Listener {
	
	public static void init() {
		Log.debug("[DI-11] Registering InventoryListener");
		Main.registerListener(new InventoryListener());
	}
		
	final private List<InventoryType> allowedContainers = prepareAllowedContainers();
		
	List<InventoryType> prepareAllowedContainers() {
		Log.debug("[DI-198] " + "[InventoryListener] Preparing Allowed Containers");
		List<InventoryType> cont = new ArrayList<InventoryType>();
		cont.add(InventoryType.CRAFTING);
		cont.add(InventoryType.HOPPER);
		cont.add(InventoryType.PLAYER);
		cont.add(InventoryType.CREATIVE);
		cont.add(InventoryType.WORKBENCH);
		for(String container : Main.config.getStringList("allowed-containers")) {
			cont.add(getInventoryType(container));
		}
		Log.debug("[DI-199] " + "[InventoryListener] Allowed Containers:");
		for(InventoryType type : cont) {
			Log.debug("- " + type.toString());
		}
		Log.debug("[DI-200] " + "[InventoryListener] To update this list, you have to restart or reload the server, not /bags reload.");
		return cont;
	}

	@EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
		if(e.getRawSlot() == -1 || e.getRawSlot() == 999) return;
		Log.debug("[DI-223] " + "[InventoryListener] Inventory Click");
		if (e.getHotbarButton() != -1) {
            ItemStack swapItem = e.getWhoClicked().getInventory().getItem(e.getHotbarButton());
            if (swapItem != null && HavenBags.isBag(swapItem)) e.setCancelled(true);
        }
		
		skulkers(e);
		containers(e);
    }
	
	void containers(final InventoryClickEvent e) {
        if(e.getInventory().getType() == InventoryType.SHULKER_BOX) return;
		Log.debug("[DI-224] " + "[InventoryListener] Container");
		boolean holdingBag = HavenBags.isBag(e.getCursor());
		if(e.getClickedInventory() == null) return;
        
        if(e.getClickedInventory().getType() != InventoryType.PLAYER && holdingBag){
        	if(!allowedContainers.contains(e.getInventory().getType())) {
        		e.setCancelled(true);
        		return;
        	}
        }
        
        ItemStack clickedItem = e.getCurrentItem();
        if(clickedItem == null) return;
        
        if(HavenBags.isBag(clickedItem) && e.isShiftClick()) {
        	if(!allowedContainers.contains(e.getInventory().getType())) {
        		e.setCancelled(true);
        		return;
        	}
        }
	}
	
	void skulkers(final InventoryClickEvent e) {
        if(e.getInventory().getType() != InventoryType.SHULKER_BOX) return;
		Log.debug("[DI-225] " + "[InventoryListener] Shulker");
        if (Main.config.getBool("bags-in-shulkers") == true) return;

        boolean holdingBag = HavenBags.isBag(e.getCursor());
		if(e.getClickedInventory() == null) return;
        
        if(e.getClickedInventory().getType() != InventoryType.PLAYER && holdingBag){
        	e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-shulker-error"));
        	e.setCancelled(true);
        	return;
        }
        
        ItemStack clickedItem = e.getCurrentItem();
        if(clickedItem == null) return;
        
        if(HavenBags.isBag(clickedItem) && e.isShiftClick()) {
        	e.setCancelled(true);
        	e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-shulker-error"));
        }
	}
	
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event){
		//Log.Warning(Main.plugin, event.getInventory().getType().toString());
		
        if (event.getInventory().getType() == InventoryType.SHULKER_BOX) {
    		if (Main.config.getBool("bags-in-shulkers") == true) return;
    		
    		if(event.getInventory().getContents().length == 0) return;
        	for (ItemStack item : event.getInventory().getContents()) {
        		if(HavenBags.isBag(item)) {
        			ItemStack Return = item.clone();
        			//event.getInventory().remove(item);
        			HavenBags.returnBag(Return, (Player)event.getPlayer());
        			item.setAmount(0);
            	}
        	}
        }
    }
	
	public InventoryType getInventoryType(String string) {
		for(InventoryType type : InventoryType.values()) {
			if(string.equalsIgnoreCase(type.toString())) {
				return type;
			}
		}
		Log.error(String.format("InventoryType does not contain '%s'.", string));
		return null;
	}
	
}
