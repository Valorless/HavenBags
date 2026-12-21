package valorless.havenbags.gui;

import com.nexomc.nexo.api.NexoItems;
import io.th0rgal.oraxen.api.OraxenItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Filter;
import valorless.havenbags.enums.GUIAction;
import valorless.havenbags.features.bag.AutoPickup;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.GUI;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.items.ItemUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * GUI for toggling per-bag feature flags such as magnet and auto-sort.
 */
public class FeaturesGUI implements Listener {

	/**
	 * Pair of item representations for enabled/disabled toggle states.
	 */
	public static class ToggleButton{
		ItemStack enabled;
		ItemStack disabled;
		/**
		 * Creates a toggle button pair for enabled and disabled states.
		 *
		 * @param enabled icon used when the feature is enabled
		 * @param disabled icon used when the feature is disabled
		 */
		public ToggleButton(ItemStack enabled, ItemStack disabled) {
			this.enabled = enabled;
			this.disabled = disabled;
		}
	}

	/**
	 * Static class to keep track of all open UpgradeGUIs.
	 * Used to close all open GUIs when the server stops or the plugin is disabled.
	 */
	public static class OpenGUIs {

		// Static map of Players -> their open UpgradeGUI
		private static final HashMap<Player, FeaturesGUI> guis = new HashMap<>();

		/**
		 * Registers an opened features GUI for a player.
		 *
		 * @param player player that owns the open GUI
		 * @param gui open GUI instance
		 */
		public static void add(Player player, FeaturesGUI gui) {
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
		public static boolean contains(FeaturesGUI gui) {
			return guis.containsValue(gui);
		}

		/**
		 * Gets the tracked GUI instance for a player.
		 *
		 * @param player player owning the GUI
		 * @return tracked GUI, or {@code null}
		 */
		public static FeaturesGUI get(Player player) {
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
		public static void remove(FeaturesGUI gui) {
			guis.entrySet().removeIf(entry -> entry.getValue().equals(gui));
		}

		/**
		 * Closes every tracked features GUI.
		 */
		public static void closeAll() {
			guis.forEach((player, gui) -> gui.close());
		}
	}


	Inventory inv;
	int invSize = 27; // 3 rows of 9 slots
	Player player;
	ItemStack bagItem;
	Bag data;

	int autoPickupSlot;
	ToggleButton autoPickup;

	int autoCraftSlot;
	ToggleButton autoCraft;

	int magnetSlot;
	ToggleButton magnet;

	int autoSortSlot;
	ToggleButton autoSort;

	int refillingSlot;
	ToggleButton refilling;

	int voidSlot;
	ToggleButton autoVoid;

	int foodSlot;
	ToggleButton autoFood;

	String filler = "GRAY_STAINED_GLASS_PANE";

	int page = 1;

	enum ViewingType {
		MAIN,
		AUTO_PICKUP_FILTERS
	}

	ViewingType viewing = ViewingType.MAIN;

	int pageRows = 2;
	boolean hideOnePageNavigation = false;
	HashMap<GUIAction, GUI.GUIButton> pageButtons = new HashMap<>();

	/**
	 * Creates and opens the features GUI for the provided bag.
	 *
	 * @param player player viewing the GUI
	 * @param bagItem clicked bag item
	 * @param bagData bag data model backing feature toggles
	 */
	public FeaturesGUI(Player player, ItemStack bagItem, Bag bagData) {
		this.data = bagData;
		this.bagItem = bagItem;
		this.player = player;

		this.invSize = Main.config.getInt("features-gui.gui-size");
		this.autoPickupSlot = Main.config.getInt("features-gui.slots.auto-pickup.slot");
		this.autoPickup = createButton("auto-pickup");

		this.magnetSlot = Main.config.getInt("features-gui.slots.magnet.slot");
		this.magnet = createButton("magnet");

		this.autoSortSlot = Main.config.getInt("features-gui.slots.auto-sort.slot");
		this.autoSort = createButton("auto-sort");

		this.refillingSlot = Main.config.getInt("features-gui.slots.refilling.slot");
		this.refilling = createButton("refilling");

		this.autoCraftSlot = Main.config.getInt("features-gui.slots.auto-craft.slot");
		this.autoCraft = createButton("auto-craft");

		this.voidSlot = Main.config.getInt("features-gui.slots.auto-void.slot");
		this.autoVoid = createButton("auto-void");

		this.foodSlot = Main.config.getInt("features-gui.slots.auto-eat.slot");
		this.autoFood = createButton("auto-eat");

		//this.inv = Bukkit.createInventory(player, invSize, Lang.Parse(Main.config.getString("features-gui.title"), player));

		this.filler = Main.config.getString("features-gui.filler");

		setupPageCustomization();

		updateGUI();

		//BukkitRunnable task = new BukkitRunnable() {
		//	@Override
		//	public void run() {
		//		player.openInventory(inv);
		//	}
		//};
//
		//task.runTaskLater(Main.plugin, 1); // Delay to ensure the inventory is ready before opening
//
		OpenGUIs.add(player, this);

		Main.registerListener(this);
		Log.debug("[FeaturesGUI] Opening FeaturesGUI for " + player.getName());
	}

	private void setupPageCustomization() {
		List<String> keys = List.of("return", "next-page", "prev-page", "page-indicator");
		List<GUIAction> actions = List.of(GUIAction.RETURN, GUIAction.NEXT_PAGE, GUIAction.PREV_PAGE, GUIAction.PAGE_INDICATOR);
		for (int i = 0; i < keys.size(); i++) {
			String key = keys.get(i);
			GUIAction action = actions.get(i);
			String path = String.format("features-gui.pages-customization.%s", key);
			pageButtons.put(action, new GUI.GUIButton(
					Main.config.getString(path + ".name"),
					Main.config.getStringList(path + ".lore"),
					Main.config.getString(path + ".material"),
					Main.config.getInt(path + ".slot")
			));
		}

		pageRows = Main.config.getInt("features-gui.pages-customization.rows");
		hideOnePageNavigation = Main.config.getBool("features-gui.pages-customization.hide-one-page-navigation");
	}

	void mainPage(){
		inv = Bukkit.createInventory(player, invSize, Lang.parse(Main.config.getString("features-gui.titles.main"), player));
		ItemStack fillerItem;
		if(filler.startsWith("nexo:")){
			fillerItem = NexoItems.itemFromId(filler.replace("nexo:", "")).build();
		}else if(filler.startsWith("oraxen:")){
			fillerItem = OraxenItems.getItemById(filler.replace("oraxen:", "")).build();
		}else{
			fillerItem = new ItemStack(Material.valueOf(filler.toUpperCase()));
			if(fillerItem.getType() != Material.AIR) {
				ItemMeta fillMeta = fillerItem.getItemMeta();
				fillMeta.setDisplayName(" ");
				try {
					if (Server.versionHigherOrEqualTo(Version.v1_21)) {
						Method setHideTooltip = fillMeta.getClass().getMethod("setHideTooltip", boolean.class);
						setHideTooltip.setAccessible(true);
						setHideTooltip.invoke(fillMeta, true);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
				fillerItem.setItemMeta(fillMeta);
			}
		}

		for(int i = 0; i < invSize; i++) {
			inv.setItem(i, fillerItem);
		}

		Object[] f = Main.config.getSection("features-gui.custom-filler").getKeys(false).toArray();
		for(int i = 0; i < f.length; i++) {
			String slot = String.valueOf(f[i]);
			String customFiller = Main.config.getString(String.format("features-gui.custom-filler.%s", slot));
			ItemStack customFillerItem;

			if(customFiller.startsWith("nexo:")){
				customFillerItem = NexoItems.itemFromId(filler.replace("nexo:", "")).build();
			}else if(customFiller.startsWith("oraxen:")){
				customFillerItem = OraxenItems.getItemById(filler.replace("oraxen:", "")).build();
			}else{
				customFillerItem = new ItemStack(Material.valueOf(customFiller.toUpperCase()));
				if(fillerItem.getType() != Material.AIR) {
					ItemMeta fillMeta = customFillerItem.getItemMeta();
					fillMeta.setDisplayName(" ");
					try {
						if (Server.versionHigherOrEqualTo(Version.v1_21)) {
							Method setHideTooltip = fillMeta.getClass().getMethod("setHideTooltip", boolean.class);
							setHideTooltip.setAccessible(true);
							setHideTooltip.invoke(fillMeta, true);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					customFillerItem.setItemMeta(fillMeta);
				}
			}

			inv.setItem(Integer.parseInt(slot), customFillerItem);

			if (autoPickupSlot != -1)
				inv.setItem(autoPickupSlot, data.hasAutoPickup() ? autoPickup.enabled : autoPickup.disabled);
			if (magnetSlot != -1) inv.setItem(magnetSlot, data.hasMagnet() ? magnet.enabled : magnet.disabled);
			if (autoSortSlot != -1)
				inv.setItem(autoSortSlot, data.hasAutoSort() ? autoSort.enabled : autoSort.disabled);
			if (refillingSlot != -1)
				inv.setItem(refillingSlot, data.hasRefill() ? refilling.enabled : refilling.disabled);
			if (autoCraftSlot != -1)
				inv.setItem(autoCraftSlot, data.hasAutoCraft() ? autoCraft.enabled : autoCraft.disabled);
			if (voidSlot != -1)
				inv.setItem(voidSlot, data.hasVoided() ? autoVoid.enabled : autoVoid.disabled);
			if (foodSlot != -1)
				inv.setItem(foodSlot, data.hasFood() ? autoFood.enabled : autoFood.disabled);
		}
	}

	/**
	 * Returns the currently displayed inventory instance.
	 *
	 * @return backing inventory
	 */
	public Inventory getInv() {
		return inv;
	}

	/**
	 * Cancels drag actions inside this GUI inventory.
	 *
	 * @param event inventory drag event
	 */
	@EventHandler
	public void onInventoryDrag(InventoryDragEvent event) {
		if (!event.getInventory().equals(inv)) return;
		event.setCancelled(true);
	}

	/**
	 * Rebuilds and opens the current GUI page for the viewer.
	 */
	public void updateGUI(){
		if(viewing == ViewingType.MAIN) {
			mainPage();
			player.openInventory(inv);
		} else if (viewing == ViewingType.AUTO_PICKUP_FILTERS) {
			inv = GUI.createCustomPage(
					player,
					Lang.parse(Main.config.getString("features-gui.titles.auto-pickup"), player),
					page,
					autoPickupFilters(),
					pageRows,
					hideOnePageNavigation,
					pageButtons
			);
			//inv = GUI.createPage(
			//		player,
			//		Lang.parse(Main.config.getString("features-gui.titles.auto-pickup"), player),
			//		page,
			//		autoPickupFilters(),
			//		(invSize/9)
			//);
			player.openInventory(inv);

		}
	}

	/**
	 * Handles click interactions inside the features GUI.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if (!event.getInventory().equals(inv)) return;
		if(!(event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT)) {
			event.setCancelled(true);
			return;
		}

		if(viewing == ViewingType.MAIN) {

			if (event.getRawSlot() != autoPickupSlot &&
					event.getRawSlot() != magnetSlot &&
					event.getRawSlot() != autoSortSlot &&
					event.getRawSlot() != refillingSlot &&
					event.getRawSlot() != autoCraftSlot &&
					event.getRawSlot() != voidSlot &&
					event.getRawSlot() != foodSlot &&
					event.getRawSlot() < invSize) {
				event.setCancelled(true);
				return;
			}

			event.setCancelled(true);

			if (event.getRawSlot() == autoPickupSlot) {
				//data.setAutopickup(!data.isAutoPickup());
				if(player.hasPermission("havenbags.autopickup")) {
					viewing = ViewingType.AUTO_PICKUP_FILTERS;
				}else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == autoCraftSlot) {
				if(player.hasPermission("havenbags.autocraft")) {
					data.setAutoCraft(!data.hasAutoCraft());
				}else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == magnetSlot) {
				if (player.hasPermission("havenbags.magnet")) {
					data.setMagnet(!data.hasMagnet());
				} else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == autoSortSlot) {
				if (player.hasPermission("havenbags.autosort")) {
					data.setAutoSort(!data.hasAutoSort());
				} else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == refillingSlot) {
				if (player.hasPermission("havenbags.refill")) {
					data.setRefill(!data.hasRefill());
				} else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == voidSlot) {
				if (player.hasPermission("havenbags.autovoid")) {
					new VoidGUI(player, data, bagItem);
					return;
				} else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			} else if (event.getRawSlot() == foodSlot) {
				if (player.hasPermission("havenbags.autoeat")) {
					new FoodGUI(player, data, bagItem);
					return;
				} else {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("no-permission"), player));
					return;
				}
			}
		}else if (viewing == ViewingType.AUTO_PICKUP_FILTERS) {
			event.setCancelled(true);
			ItemStack item = event.getCurrentItem();
			GUIAction action = null;
			try {
				action = GUIAction.valueOf(PDC.getString(item, "bag-action"));
			} catch(Exception E) {}

			if(action != null) {
				if(action.equals(GUIAction.RETURN)){
					viewing = ViewingType.MAIN;
				}

				if(action.equals(GUIAction.PREV_PAGE)){
					page--;
				}

				if(action.equals(GUIAction.NEXT_PAGE)){
					page++;
				}
			}else{
				if(PDC.has(item, "filter")) {
					String filterKey = PDC.getString(item, "filter");
					data.setAutopickup(filterKey);
					viewing = ViewingType.MAIN;
				}
			}

		}
		updateGUI();

		ItemFactory.updateBagLore(bagItem, player);
	}

	/**
	 * Handles GUI close events and unregisters this instance.
	 *
	 * @param event inventory close event
	 */
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		if (!event.getInventory().equals(inv)) return;
		close();
	}

	/**
	 * Unregisters this GUI listener and removes it from tracked open GUIs.
	 */
	public void close(){
		Log.debug("[FeaturesGUI] Unregistering listener for " + player.getName());
		Main.unregisterListener(this);
		OpenGUIs.remove(this);
	}

	/**
	 * Builds enabled/disabled button variants from config for a feature key.
	 *
	 * @param key feature key under {@code features-gui.slots}
	 * @return toggle button with both states
	 */
	public ToggleButton createButton(String key){
		String enabledKey = String.format("features-gui.slots.%s.material.enabled", key);
		String disabledKey = String.format("features-gui.slots.%s.material.disabled", key);
		String enabled = Main.config.getString(enabledKey);
		String disabled = Main.config.getString(disabledKey);

		ItemStack enabledItem = Main.config.getCustomItem(enabledKey, Material.LIME_WOOL);
		ItemStack disabledItem = Main.config.getCustomItem(disabledKey, Material.RED_WOOL);
		//ItemStack enabledItem = enabled.startsWith("nexo:") ?
		//		NexoItems.itemFromId(enabled.replace("nexo:", "")).build() :
		//		enabled.startsWith("oraxen:") ?
		//				OraxenItems.getItemById(enabled.replace("oraxen:", "")).build() :
		//				enabled.startsWith("craftengine:") ?
		//						CraftEngineItems.byId(enabled.replace("craftengine:", "")).buildBukkitItem() :
		//						new ItemStack(Material.valueOf(enabled.toUpperCase()));
		//ItemStack disabledItem = disabled.startsWith("nexo:") ?
		//		NexoItems.itemFromId(disabled.replace("nexo:", "")).build() :
		//		disabled.startsWith("oraxen:") ?
		//				OraxenItems.getItemById(disabled.replace("oraxen:", "")).build() :
		//				disabled.startsWith("craftengine:") ?
		//						CraftEngineItems.byId(disabled.replace("craftengine:", "")).buildBukkitItem() :
		//						new ItemStack(Material.valueOf(disabled.toUpperCase()));

		ItemMeta emeta = enabledItem.getItemMeta();
		emeta.setDisplayName(Lang.parse(Main.config.getString(String.format("features-gui.slots.%s.name", key)), player));
		List<String> elore = new ArrayList<>();
		for(String line : Main.config.getStringList(String.format("features-gui.slots.%s.lore", key))){
			elore.add(Lang.parse(line, player));
		}
		emeta.setLore(elore);
		enabledItem.setItemMeta(emeta);

		ItemMeta dmeta = disabledItem.getItemMeta();
		dmeta.setDisplayName(Lang.parse(Main.config.getString(String.format("features-gui.slots.%s.name", key)), player));
		List<String> dlore = new ArrayList<>();
		for(String line : Main.config.getStringList(String.format("features-gui.slots.%s.lore", key))){
			dlore.add(Lang.parse(line, player));
		}
		dmeta.setLore(dlore);
		disabledItem.setItemMeta(dmeta);

		return new ToggleButton(enabledItem, disabledItem);
	}

	/**
	 * Creates GUI entries for all available auto-pickup filters.
	 *
	 * @return list of filter selection icons
	 */
	public List<ItemStack> autoPickupFilters(){
		List<ItemStack> filters = new ArrayList<>();

		ItemStack nullEntry = AutoPickup.filter.getCustomItem("gui.reset-filter.icon", Material.BARRIER);

		//String nullMat = AutoPickup.filter.getString("gui.reset-filter.icon");
		//ItemStack nullEntry = nullMat.startsWith("nexo:") ?
		//		NexoItems.itemFromId(nullMat.replace("nexo:", "")).build() :
		//		nullMat.startsWith("oraxen:") ?
		//				OraxenItems.getItemById(nullMat.replace("oraxen:", "")).build() :
		//				nullMat.startsWith("craftengine:") ?
		//						CraftEngineItems.byId(nullMat.replace("craftengine:", "")).buildBukkitItem() :
		//						new ItemStack(Material.valueOf(nullMat.toUpperCase()));
		ItemMeta nullMeta = nullEntry.getItemMeta();
		nullMeta.setDisplayName(Lang.parse(AutoPickup.filter.getString("gui.reset-filter.displayname"), player));

		List<String> nlore = new ArrayList<>();
		for(String line : AutoPickup.filter.getStringList("gui.reset-filter.lore")){
			nlore.add(Lang.parse(line, player));
		}
		nullMeta.setLore(nlore);
		nullEntry.setItemMeta(nullMeta);
		PDC.setString(nullEntry, "filter", "null");
		filters.add(nullEntry);

		for(Filter filter : AutoPickup.getNoGenFilters()){
			if(!filter.guiShow) continue;
			ItemStack guiEntry = ItemFactory.parseCustomItem(filter.guiIcon, Material.STONE);
			//ItemStack guiEntry = filter.guiIcon.startsWith("nexo:") ?
			//		NexoItems.itemFromId(filter.guiIcon.replace("nexo:", "")).build() :
			//		filter.guiIcon.startsWith("oraxen:") ?
			//				OraxenItems.getItemById(filter.guiIcon.replace("oraxen:", "")).build() :
			//				filter.guiIcon.startsWith("craftengine:") ?
			//						CraftEngineItems.byId(filter.guiIcon.replace("craftengine:", "")).buildBukkitItem() :
			//						new ItemStack(Material.valueOf(filter.guiIcon.toUpperCase()));
			ItemMeta meta = guiEntry.getItemMeta();
			meta.setDisplayName(Lang.parse(filter.displayname, player));

			String lineFormat = filter.lineFormat;

			List<String> lore = new ArrayList<>();
			for(String line : filter.guiLore){
				lore.add(Lang.parse(line, player));
			}
			int cap = filter.loreLimit; // Cap items to not overflow tooltip ui
			int i = 0;
			for(String entry : filter.entries){
				if(i >= cap) break;

                try {
					ItemStack ent = ItemFactory.parseCustomItem(entry, null);
					//ItemStack ent = entry.startsWith("nexo:") ?
					//		NexoItems.itemFromId(entry.replace("nexo:", "")).build() :
					//		entry.startsWith("oraxen:") ?
					//				OraxenItems.getItemById(entry.replace("oraxen:", "")).build() :
					//				entry.startsWith("craftengine:") ?
					//						CraftEngineItems.byId(entry.replace("craftengine:", "")).buildBukkitItem() :
					//						null;

					if(ent != null){
						lore.add(Lang.parse(String.format(lineFormat, Main.translator.translate(itemName(ent))), player));
					}
					else {
						Material mat = Material.valueOf(entry.toUpperCase());
						lore.add(
								Lang.parse(
										String.format(lineFormat, Main.translator.translate(mat.getTranslationKey()))
										, player)
						);
					}
				}catch(Exception e) {
					Log.stackTrace(String.format("Failed to translate '%s'.", entry), e);
					lore.add(Lang.parse(String.format(lineFormat, entry), player));
				}
				i++;
			}
			if(filter.entries.size() > cap){
				lore.add(Lang.parse(String.format(filter.andMore, filter.entries.size() - cap), player));
			}
			meta.setLore(lore);

			meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_DYE);

			guiEntry.setItemMeta(meta);

			PDC.setString(guiEntry, "filter", filter.key);

			filters.add(guiEntry);
		}

		return filters;
	}

	/**
	 * Resolves a display-friendly name for an item.
	 *
	 * @param item item to describe
	 * @return display name, custom item name, or translated material name
	 */
	public String itemName(ItemStack item){
		if (item.hasItemMeta()) {
			if (item.getItemMeta().hasDisplayName()) {
				return item.getItemMeta().getDisplayName();
			}
			else if (ItemUtils.HasItemName(item)) {
				return ItemUtils.GetItemName(item);
			}
			else {
				return Main.translator.translate(item.getType().getTranslationKey());
			}
		}
		else {
			return Main.translator.translate(item.getType().getTranslationKey());
		}
    }
}
