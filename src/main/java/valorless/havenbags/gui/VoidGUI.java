package valorless.havenbags.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Inventory interface for configuring which items a bag automatically voids.
 * <p>
 * Each slot accepts one item as a filter. The configured list is saved to the
 * bag when the inventory closes.
 * </p>
 */
public class VoidGUI implements Listener {

	/** Describes whether the clicked slot and cursor currently contain items. */
	public enum State {
		ClickCursor, ClickNoCursor, NoClickCursor, NoClickNoCursor;

		/**
		 * Determines the click state from the clicked item and cursor item.
		 *
		 * @param clicked item in the clicked slot, or {@code null}
		 * @param cursor item on the cursor, or {@code null}
		 * @return the corresponding click state
		 */
		public static State get(ItemStack clicked, ItemStack cursor){

			if(clicked == null || clicked.getType().isAir()){
				if(cursor == null || cursor.getType().isAir()){
					return NoClickNoCursor;
				}else{
					return NoClickCursor;
				}
			}else{
				if(cursor == null || cursor.getType().isAir()){
					return ClickNoCursor;
				}else{
					return ClickCursor;
				}
			}
		}
	}

	/**
	 * Tracks currently open void GUIs.
	 * Used to close all open GUIs when the server stops or the plugin is disabled.
	 */
	public static class OpenGUIs {

		// Static map of Players -> their open VoidGUI
		private static final HashMap<Player, VoidGUI> guis = new HashMap<>();

		/**
		 * Registers an opened void GUI for a player.
		 *
		 * @param player player that owns the open GUI
		 * @param gui open GUI instance
		 */
		public static void add(Player player, VoidGUI gui) {
			guis.put(player, gui); // replaces existing if already present
		}

		/**
		 * Checks whether a player currently has a tracked open GUI.
		 *
		 * @param player player to check
		 * @return {@code true} if tracked
		 */
		public static boolean contains(Player player) {
			return guis.containsKey(player);
		}

		/**
		 * Checks whether this GUI instance is currently tracked.
		 *
		 * @param gui GUI instance to check
		 * @return {@code true} if tracked
		 */
		public static boolean contains(VoidGUI gui) {
			return guis.containsValue(gui);
		}

		/**
		 * Gets the tracked GUI instance for a player.
		 *
		 * @param player player owning the GUI
		 * @return tracked GUI, or {@code null}
		 */
		public static VoidGUI get(Player player) {
			return guis.get(player); // returns null if not present
		}

		/**
		 * Removes a player's GUI tracking entry.
		 *
		 * @param player player to untrack
		 */
		public static void remove(Player player) {
			guis.remove(player);
		}

		/**
		 * Removes tracking entries that reference the given GUI instance.
		 *
		 * @param gui GUI instance to untrack
		 */
		public static void remove(VoidGUI gui) {
			guis.entrySet().removeIf(entry -> entry.getValue().equals(gui));
		}

		/**
		 * Closes every tracked void GUI.
		 */
		public static void closeAll() {
			guis.forEach((player, gui) -> gui.close(true));
		}
	}

	/** Inventory displayed for editing the bag's void filters. */
	private final Inventory inv;
	/** Bag data whose void filters are being edited. */
	public Bag data;
	/** Player editing the void filters. */
	public Player player;
	/** Bag item associated with the edited data. */
	public ItemStack bagItem;

	/**
	 * Creates and opens a void-filter editor for a bag.
	 *
	 * @param player player editing the filters
	 * @param data bag data to edit
	 * @param bagItem item representing the bag
	 */
	public VoidGUI(Player player, Bag data, ItemStack bagItem) {
		Main.registerListener(this);

		this.player = player;
		this.bagItem = bagItem;
		this.data = data;

		String title = Lang.parse(Lang.get("autovoid-title"));
		InventoryType type = InventoryType.valueOf(Main.config.getString("auto-void.size").toUpperCase());
		inv = Bukkit.createInventory(player, type, title);

		inv.setMaxStackSize(1);
		inv.setStorageContents(data.getVoided().toArray(new ItemStack[0]));

		player.openInventory(inv);
	}

	/**
	 * Handles clicks in the editor, allowing single-item filter entries while
	 * preventing shift-click transfers.
	 *
	 * @param e inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent e) {
		if (!e.getInventory().equals(inv)) return;
		if(e.getClick().isShiftClick()) {
			e.setCancelled(true);
			return;
		}
		if(e.getRawSlot() < 0 || e.getRawSlot() >= inv.getSize()) {
			return;
		}

		ItemStack clicked = e.getCurrentItem();
		ItemStack cursor = e.getCursor();

		State state = State.get(clicked, cursor);
		Log.debug("[VoidGUI] Click state: " + state.name());

		switch(state) {
			case ClickCursor -> {
				ItemStack clone = cursor.clone();
				clone.setAmount(1);
				inv.setItem(e.getSlot(), clone);
				e.setCancelled(true);
			}
			case ClickNoCursor -> {
				inv.setItem(e.getSlot(), null);
				e.setCancelled(true);
			}
			case NoClickCursor -> {
				ItemStack clone = cursor.clone();
				clone.setAmount(1);
				inv.setItem(e.getSlot(), clone);
				e.setCancelled(true);
			}
			case NoClickNoCursor -> {
				e.setCancelled(true);
			}
		}


	}

	/**
	 * Prevents dragging items across the editor inventory.
	 *
	 * @param e inventory drag event
	 */
	@EventHandler
	public void onInventoryDrag(InventoryDragEvent e) {
		if (!e.getInventory().equals(inv)) return;
		e.setCancelled(true);
	}

	/**
	 * Saves the edited void filters when this editor is closed.
	 *
	 * @param e inventory close event
	 */
	@EventHandler
	public void onInventoryClose(final InventoryCloseEvent e) {
		if (!e.getInventory().equals(inv)) return;
		close(false);
	}

	/**
	 * Saves the editor contents, refreshes the bag display, and unregisters this listener.
	 *
	 * @return {@code true} after the editor is closed and saved
	 */
	public boolean close(boolean forced) {
		List<ItemStack> voided = new ArrayList<>();
		for(int i = 0; i < inv.getSize(); i++) {
			voided.add(inv.getItem(i));
		}

		data.setVoided(voided);

		Main.runTaskLater(() -> ItemFactory.updateBagLore(bagItem, player), 1);

		Log.debug("[VoidGUI] Unregistering listener for " + player.getName());
		//Unregister this GUI from listening to events.
		Main.unregisterListener(this);

		if (!forced) Main.runTaskLater(() -> new FeaturesGUI(player, bagItem, data), 1);

		return true;
	}
}
