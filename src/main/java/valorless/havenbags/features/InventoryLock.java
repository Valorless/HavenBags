package valorless.havenbags.features;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Main;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.gui.UpgradeGUI;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Prevents moving or dropping bag items according to inventory lock rules.
 */
public class InventoryLock implements Listener {

	/**
	 * Registers this listener.
	 */
	public static void init() {
		Log.debug("Registering InventoryLock");
		Main.registerListener(new InventoryLock());
	}
	
	/**
	 * Handles hopper-style item movement and blocks configured bag states.
	 *
	 * @param e inventory move event
	 */
	@EventHandler
	public void onInventoryMoveItem(InventoryMoveItemEvent e) {
		//Log.Error(Main.plugin, e.getEventName());
		if(!Main.config.getBool("inventory-lock.enabled")) return;
		try {
			Player player = (Player) e.getSource().getViewers().getFirst();
			ItemStack item = e.getItem();
			if(ItemFactory.isBag(item) && e.getSource() == player.getInventory()) {
				if(Main.config.getBool("inventory-lock.unbound") && BagState.getState(item) == BagState.NEW &&
						PDC.getBoolean(item, "binding") == true) {
					if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
						e.setCancelled(true);
						return;
					}
				}
				if(Main.config.getBool("inventory-lock.bound") && BagState.getState(item) == BagState.USED &&
						PDC.getBoolean(item, "binding") == true) {
					if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
						e.setCancelled(true);
						return;
					}
				}
				if(Main.config.getBool("inventory-lock.unused") && BagState.getState(item) == BagState.NEW &&
						PDC.getBoolean(item, "binding") == false) {
					if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
						e.setCancelled(true);
						return;
					}
				}
				if(Main.config.getBool("inventory-lock.used") && BagState.getState(item) == BagState.USED &&
						PDC.getBoolean(item, "binding") == false) {
					if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
						e.setCancelled(true);
						return;
					}
				}
			}
		}catch(Exception E) {
			E.printStackTrace();
		}
		
	}

	/**
	 * Handles inventory clicks and blocks configured bag transfers.
	 *
	 * @param e inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent e) {
		//Log.Error(Main.plugin, e.getEventName());
		if(!Main.config.getBool("inventory-lock.enabled")) return;
		Log.debug("[InventoryLock] Inventory Click");
		
		Inventory inv = e.getInventory();
		
		// Check if the inventory is the upgrade gui.
		UpgradeGUI upgrade = UpgradeGUI.OpenGUIs.get((Player) e.getWhoClicked());
		if(upgrade != null && upgrade.GetInv() == inv) return;
		
		ItemStack clickedItem = e.getCurrentItem();
		ItemStack cursorItem = e.getCursor();
		boolean holdingBag = ItemFactory.isBag(cursorItem);
    	boolean clickedBag = ItemFactory.isBag(clickedItem);
    	
    	if(inv.getType() == InventoryType.ANVIL) return; //Ignore anvils, they can be used for skins and upgrades.
    	
    	if(e.getRawSlot() < inv.getSize() && holdingBag){
    		ItemStack item = cursorItem;
    		if(Main.config.getBool("inventory-lock.unbound") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == true) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.bound") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == true) {
				if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.unused") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.used") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
					e.setCancelled(true);
					return;
				}
			}
        }
		else if(e.getRawSlot() > inv.getSize() && clickedBag && e.isShiftClick()){
			ItemStack item = clickedItem;
			if(Main.config.getBool("inventory-lock.unbound") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == true) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.bound") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == true) {
				if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.unused") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.used") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
					e.setCancelled(true);
					return;
				}
			}
        }
	}
	
	/**
	 * Handles dropped items and blocks configured bag drop cases.
	 *
	 * @param e player drop event
	 */
	@EventHandler
	public void onPlayerDropItem(PlayerDropItemEvent e) {
		//Log.Error(Main.plugin, e.getEventName());
		if(!Main.config.getBool("inventory-lock.enabled")) return;
		ItemStack item = e.getItemDrop().getItemStack();
		if(ItemFactory.isBag(item)) {
			if(Main.config.getBool("inventory-lock.unbound") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == true) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.bound") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == true) {
				if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.unused") && BagState.getState(item) == BagState.NEW &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
					e.setCancelled(true);
					return;
				}
			}
			if(Main.config.getBool("inventory-lock.used") && BagState.getState(item) == BagState.USED &&
					PDC.getBoolean(item, "binding") == false) {
				if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
					e.setCancelled(true);
					return;
				}
			}
		}
		
	}
	
}
