package valorless.havenbags.prevention;

import valorless.havenbags.Main;
import valorless.havenbags.database.BagCache.Observer;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * Blocks placement of bag and related protected items.
 */
public class PlacementBlocker implements Listener {
	
	/**
	 * Registers this listener.
	 */
	public static void init() {
    	Log.debug("Registering PlacementBlocker");
		Main.registerListener(new PlacementBlocker());
	}
	
	/**
	 * Cancels block placement when the placed item is a bag or protected token.
	 *
	 * @param event block placement event
	 */
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event) {
		Block block = event.getBlockPlaced();
		ItemStack item = event.getItemInHand();
		ItemMeta nbt = item.getItemMeta();
		Log.debug("[PlacementBlocker] " + "Block Placed: " + block.getType());
		Log.debug("[PlacementBlocker] " + "Player Holding: " + item.getType());
		
		if(nbt != null) {
			Observer.checkItem(event.getItemInHand());
		}
		
		if(ItemFactory.isBag(event.getItemInHand())) {
			event.setCancelled(true); 
			return;
		}
		
		if(nbt != null) {
			Log.debug("[PlacementBlocker] " + "Block has ItemMeta.");
			if(ItemFactory.isBag(item)) {
				Log.debug("[PlacementBlocker] " + "Block was bag!");
				block.setType(Material.AIR);
				event.setCancelled(true);
			}
			if(ItemFactory.isSkinToken(item)) {
				Log.debug("[PlacementBlocker] " + "Block was skin token!");
				block.setType(Material.AIR);
				event.setCancelled(true);
			}
		}
		if(item.getType() == Material.AIR) {
			if(Main.config.getString("bag.type").equalsIgnoreCase("ITEM")) {
			if(block.getType() == Main.config.getMaterial("bag.material")) {
				block.setType(Material.AIR);
				event.setCancelled(true);
				Log.debug("[PlacementBlocker] " + "Player was caught holding AIR, usually triggered by BagListener removing the item from the player when it's a bag.");
				Log.debug("[PlacementBlocker] " + "Block was likely bag, removing.");
			}
			}else if(Main.config.getString("bag.type").equalsIgnoreCase("HEAD")) {
				if(block.getType() == Material.PLAYER_HEAD || block.getType() == Material.PLAYER_WALL_HEAD) {
					block.setType(Material.AIR);
					event.setCancelled(true);
					Log.debug("[PlacementBlocker] " + "Player was caught holding AIR, usually triggered by BagListener removing the item from the player when it's a bag.");
					Log.debug("[PlacementBlocker] " + "Block was likely bag, removing.");
				}
			} 
		}
	}
	
	/*
	@EventHandler (priority = EventPriority.LOWEST)
	public void onRightClickDisplay(PlayerInteractAtEntityEvent event) {
		Player player = event.getPlayer();
		event.setCancelled(true);
		if (event.getRightClicked() instanceof Interaction inter) {
	        event.getPlayer().sendMessage("PlayerInteractAtEntityEvent");
	        event.getPlayer().sendMessage(inter.getType().toString());
	        if(HavenBags.IsBag(player.getInventory().getItemInMainHand())) {
		        event.getPlayer().sendMessage("Cancelled");
	        	event.setCancelled(true);
	        }
	    }
	}
	*/
}
