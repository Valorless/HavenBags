package valorless.havenbags.features;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachmentInfo;

import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Enforces per-player limits on how many bags can be carried at once.
 */
public class BagCarryLimit implements Listener {

	/**
	 * Registers this feature listener.
	 */
	public static void init() {
		Log.debug("Registering BagCarryLimit");
		Main.registerListener(new BagCarryLimit());
	}

	/**
	 * Checks click actions that can move bags into player inventory and applies carry limit messaging.
	 *
	 * @param e inventory click event
	 */
	@EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
		if(e.getRawSlot() == -1 || e.getRawSlot() == 999) return;
		Player player = (Player)e.getWhoClicked();
		// Prevent hot-swapping bags.
		if (e.getHotbarButton() != -1) {
            ItemStack swapItem = e.getWhoClicked().getInventory().getItem(e.getHotbarButton());
            if (swapItem != null && ItemFactory.isBag(swapItem)) e.setCancelled(true);
        }
		
		boolean holdingBag = ItemFactory.isBag(e.getCursor());
		int limit = getBagCarryLimit(player);
		//Log.Error(Main.plugin, limit + "");
		if(limit == 0) return;
		if(e.getClickedInventory() == null) return;
		if(e.getClickedInventory().getType() == InventoryType.PLAYER && holdingBag){
			int size = PDC.getInteger(e.getCursor(), "size");
			if(e.getRawSlot() >= size) return;
			if(HavenBags.getBagsInInventoryCarryLimit(player) >= limit) {
				//e.setCancelled(true);
				player.sendMessage(Lang.parse(Lang.get("carry-limit").replace("%max%", limit + ""), player));
			}
		}

		//Log.Info(Main.plugin, e.getView().getTopInventory().getType().toString());
		//Log.Info(Main.plugin, e.getView().getBottomInventory().getType().toString());
		//e.getView().getTopInventory().getType();
		//e.getView().getBottomInventory().getType();
    }
	
	/**
	 * Cancels bag item pickup when the carry limit is reached.
	 *
	 * @param e entity pickup event
	 */
	@EventHandler
    public void onEntityPickupItem(EntityPickupItemEvent e) {
		if(e.getEntityType() != EntityType.PLAYER) return;
		if(!ItemFactory.isBag(e.getItem().getItemStack())) return;
		Player player = (Player)e.getEntity();
		int limit = getBagCarryLimit(player);
		if(limit == 0) return;
		if(PDC.has(e.getItem().getItemStack(), "climit") && PDC.getBoolean(e.getItem().getItemStack(), "climit")) {
			return;
		}
		if(HavenBags.getBagsInInventoryCarryLimit(player) >= limit) {
			e.setCancelled(true);
			e.getItem().setPickupDelay(100);
			player.sendMessage(Lang.parse(Lang.get("carry-limit").replace("%max%", limit + ""), player));
		}
		
	}
	
	/**
	 * Drops excess bags after inventory close if player exceeds carry limit.
	 *
	 * @param e inventory close event
	 */
	@EventHandler
    public void onInventoryClose(final InventoryCloseEvent e) {
		Player player = (Player) e.getPlayer();
		int limit = getBagCarryLimit(player);
		if(limit == 0) return;
		if(HavenBags.getBagsInInventoryCarryLimit(player) > limit) {
			for(ItemStack item : player.getInventory().getContents()) {
				if(ItemFactory.isBag(item)) {
					if(PDC.has(item, "climit") && PDC.getBoolean(item, "climit")) {
						continue;
					}
					ItemStack drop = item.clone();
					item.setAmount(0);
					player.getWorld().dropItem(player.getLocation(), drop);
					return;
				}
			}
		}
    }
	
	/**
	 * Resolves the carry limit for a player from permissions and config fallback.
	 *
	 * @param player player to evaluate
	 * @return maximum bag count the player can carry
	 */
	public static int getBagCarryLimit(Player player) {
        int highestNumber = 0;
	    for (PermissionAttachmentInfo perm : player.getEffectivePermissions()) {
	        String permName = perm.getPermission();

	        if (permName.startsWith("havenbags.carry.")) {
	            try {
	            	int num = Integer.parseInt(permName.substring("havenbags.carry.".length())); // Extract full number
	                if(num > highestNumber) highestNumber = num;
	            } catch (Exception e) {
	                return Main.config.getInt("carry-limit"); // Fallback if parsing fails
	            }
	        }
	     
	    }
	    return highestNumber != 0 ? highestNumber : Main.config.getInt("carry-limit");
	}
	
	
	
}
