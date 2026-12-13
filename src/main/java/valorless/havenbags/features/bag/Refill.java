package valorless.havenbags.features.bag;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;
import valorless.havenbags.Database.BagSimple;

/**
 * Refills placed blocks/items from bag contents when stacks are depleted.
 */
public class Refill implements Listener {
		
	/**
	 * Registers this listener.
	 */
	public static void init() {
		Log.debug("Registering Refill");
		Main.registerListener(new Refill());
	}
	
	/**
	 * Refills the held block/item from eligible bag contents after placement.
	 *
	 * @param event block place event
	 */
	@EventHandler
	public void onBlockPlace(BlockPlaceEvent event) {
	    Player player = event.getPlayer();
	    ItemStack item = event.getItemInHand();

	    Log.debug("[Refill] refill cancel? " + event.isCancelled());
	    
	    if (item.getAmount() == 1) {
	        List<Database.BagSimple> bags = HavenBags.getBagsDataInInventory(player);
	        Log.debug("[Refill] Bags?");
	    	if(bags.isEmpty()) return;
	    	Log.debug("[Refill] Bags! " + bags.size());
	    	for(BagSimple bag : bags) {
	    		Bag data = Database.getBag(ItemFactory.getBagUUID(bag.item));
	    		if(!data.hasRefill()) continue;
				ItemStack block = refill(item, bag, player);
		        Log.debug("[Refill] block?");
				if(block == null) continue;
		        Log.debug("[Refill] block!");
				Main.runTaskLater(() -> {
					// Hand empty? Give item directly.
					if(player.getInventory().getItemInMainHand().getType() == Material.AIR) {
						player.getInventory().setItemInMainHand(block);
					}else {
						boolean hasSpace = player.getInventory().firstEmpty() != -1;

						if (hasSpace) player.getInventory().addItem(block);
						else player.getWorld().dropItem(player.getLocation(), block);
					}
				}, 1L);
				
				return;
			}
	    }
	}
    
    private ItemStack refill(ItemStack hand, Database.BagSimple bag, Player player) {
    	for(ItemStack item : bag.content) {
    		if(item == null) continue;
    		if(item.isSimilar(hand)) {
    			ItemStack clone = item.clone();
				item.setAmount(0);
				Database.updateBag(bag.item, bag.content);
				ItemFactory.updateBagLore(bag.item, player);

				return clone;
    		}
    	}
    	
    	return null;
    }
}
