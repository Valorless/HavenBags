package valorless.havenbags.prevention;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.PlayerInventory;

import valorless.havenbags.Main;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Prevents HavenBags from being equipped in helmet slots.
 */
public class EquipPrevention implements Listener {
	
	/**
	 * Registers the equip-prevention listener.
	 */
	public static void init() {
		Log.debug("Registering EquipPrevention");
        Main.registerListener(new EquipPrevention());
	}

	/**
	 * Cancels helmet-slot interactions that would equip bag items.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
		if (event.getWhoClicked().getGameMode() == GameMode.CREATIVE) {
            return;
        }
        Log.debug("[EquipPrevention] " + event.getWhoClicked().getOpenInventory().getTopInventory().getType());
        // Check if the event involves a player's own inventory
        if (event.getWhoClicked().getOpenInventory().getTopInventory().getType() != InventoryType.CRAFTING) {
            return;
        }

        // Handle regular clicks
        if (event.getSlot() == 39) {
            if (event.getCursor() != null && ItemFactory.isBag(event.getCursor())) {
                Log.debug("[EquipPrevention] Head!");
                event.setCancelled(true);
            }
        }
        // Handle shift-clicks
        else if (event.getClick() == ClickType.SHIFT_LEFT || event.getClick() == ClickType.SHIFT_RIGHT) {
            Log.debug("[EquipPrevention] Shift Click!");
            if (event.getCurrentItem() != null && ItemFactory.isBag(event.getCurrentItem())) {
                Log.debug("[EquipPrevention] Bag!");
                Inventory clickedInventory = event.getClickedInventory();
                Inventory topInventory = event.getView().getTopInventory();
                PlayerInventory playerInventory = event.getWhoClicked().getInventory();
                
                if(event.getCurrentItem().getType() != Material.PLAYER_HEAD) return;
                if(playerInventory.getHelmet() != null) return;
                
                // Ensure the event is within the player's inventory
                if (clickedInventory == playerInventory && topInventory == playerInventory) {
                	event.setCancelled(true);
                    
                } 
                // Moving from the hotbar to the main inventory
                else if (clickedInventory == playerInventory) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
