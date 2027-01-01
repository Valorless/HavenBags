package valorless.havenbags.gui;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.nexomc.nexo.api.NexoItems;
import io.th0rgal.oraxen.api.OraxenItems;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.*;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.datamodels.api.EffectToken;
import valorless.havenbags.datamodels.api.SkinToken;
import valorless.havenbags.datamodels.api.UpgradeToken;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.enums.TokenType;
import valorless.havenbags.events.BagEffectEvent;
import valorless.havenbags.events.BagSkinEvent;
import valorless.havenbags.events.BagUpgradeEvent;
import valorless.havenbags.events.HavenEvents;
import valorless.havenbags.events.gui.PrepareUpgradeEvent;
import valorless.havenbags.features.bag.BagEffects;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.Base64Validator;
import valorless.havenbags.utils.HeadCreator;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.items.ItemUtils;

/**
 * UpgradeGUI is a GUI for upgrading bags or applying skins to them.
 * It allows players to upgrade their bags to larger sizes or apply skins using tokens.
 * The GUI is opened by right-clicking a specific block (defined in the config).
 */
public class UpgradeGUI implements Listener {

	/**
	 * Enum to define the type of result for the upgrade GUI.
	 * It can either be an upgrade to a larger bag size or applying a skin to a bag.
	 */
	public enum ResultType {
		/**
		 * Result type indicating a size upgrade operation.
		 */
		Upgrade,
		/**
		 * Result type indicating a skin-application operation.
		 */
		Skin,
		/**
		 * Result type indicating an effect-application operation.
		 */
		Effect
	}

	/**
	 * Static class to keep track of all open UpgradeGUIs.
	 * Used to close all open GUIs when the server stops or the plugin is disabled.
	 */
	public static class OpenGUIs {

		// Static map of Players -> their open UpgradeGUI
		private static final HashMap<Player, UpgradeGUI> guis = new HashMap<>();

		/**
		 * Registers or replaces the currently open upgrade GUI for a player.
		 *
		 * @param player player owning the GUI
		 * @param gui GUI instance
		 */
		public static void add(Player player, UpgradeGUI gui) {
			guis.put(player, gui); // replaces existing if already present
		}

		/**
		 * Checks whether a player currently has an open upgrade GUI.
		 *
		 * @param player player to check
		 * @return {@code true} when a GUI is tracked for the player
		 */
		public static boolean contains(Player player) {
			return guis.containsKey(player);
		}

		/**
		 * Checks whether a specific GUI instance is currently tracked.
		 *
		 * @param gui GUI instance to check
		 * @return {@code true} when the instance is tracked
		 */
		public static boolean contains(UpgradeGUI gui) {
			return guis.containsValue(gui);
		}

		/**
		 * Gets the tracked GUI for a player.
		 *
		 * @param player player owner
		 * @return tracked GUI, or {@code null}
		 */
		public static UpgradeGUI get(Player player) {
			return guis.get(player); // returns null if not present
		}

		/**
		 * Removes a tracked GUI by player owner.
		 *
		 * @param player player owner
		 */
		public static void remove(Player player) {
			guis.remove(player);
		}

		/**
		 * Removes a tracked GUI by instance reference.
		 *
		 * @param gui GUI instance
		 */
		public static void remove(UpgradeGUI gui) {
			guis.entrySet().removeIf(entry -> entry.getValue().equals(gui));
		}

		/**
		 * Closes every tracked upgrade GUI instance.
		 */
		public static void closeAll() {
			guis.forEach((player, gui) -> gui.close(new ArrayList<>()));
		}
	}


	Inventory inv;
	int invSize = 27; // 3 rows of 9 slots
	Player player;

	int itemSlot1 = 10;
	int itemSlot2 = 12;
	int resultSlot = 15;

	ResultType resultType = ResultType.Upgrade;

	Material filler = Material.GRAY_STAINED_GLASS_PANE;

	int upgAmount = 0;

	/**
	 * Creates and opens a new upgrade GUI for the given player.
	 *
	 * @param player player opening the GUI
	 */
	public UpgradeGUI(Player player) {

		this.player = player;

		this.invSize = Main.config.getInt("upgrade-gui.gui-size");
		this.itemSlot1 = Main.config.getInt("upgrade-gui.slots.bag");
		this.itemSlot2 = Main.config.getInt("upgrade-gui.slots.token");
		this.resultSlot = Main.config.getInt("upgrade-gui.slots.result");

		this.inv = Bukkit.createInventory(player, invSize, Lang.parse(Main.config.getString("upgrade-gui.title"), player));

		try {
			filler = Material.getMaterial(Main.config.getString("upgrade-gui.filler"));
		} catch (Exception e) {
			Log.error("[UpgradeGUI] Failed to get filler material from config, using default: GRAY_STAINED_GLASS_PANE");
		}

		if(filler != Material.AIR) {
			for(int i = 0; i < invSize; i++) {
				if(i == itemSlot1 || i == itemSlot2 || i == resultSlot) continue;
				ItemStack fill = new ItemStack(filler);
				ItemMeta fillMeta = fill.getItemMeta();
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
				fill.setItemMeta(fillMeta);
				inv.setItem(i, fill);
			}
			Object[] f = Main.config.getConfigurationSection("upgrade-gui.custom-filler").getKeys(false).toArray();
			for(int i = 0; i < f.length; i++) {
				String slot = String.valueOf(f[i]);
				if(Integer.parseInt(slot) == itemSlot1 || Integer.parseInt(slot) == itemSlot2 || Integer.parseInt(slot) == resultSlot) continue;
				Material customFiller = Material.AIR;

				try {
					customFiller = Main.config.getMaterial(String.format("upgrade-gui.custom-filler.%s", slot));
				} catch (Exception e) {
					Log.error("[UpgradeGUI] Failed to get filler material from config, using default: AIR");
				}
				ItemStack fill = new ItemStack(customFiller);
				ItemMeta fillMeta = fill.getItemMeta();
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
				fill.setItemMeta(fillMeta);
				inv.setItem(Integer.parseInt(slot), fill);
			}
		}
		Main.runTaskLater(() -> player.openInventory(inv), 1); // Delay to ensure the inventory is ready before opening

		OpenGUIs.add(player, this);

		Main.registerListener(this);
		Log.debug("[UpgradeGUI] Opening UpgradeGUI for " + player.getName());
	}

	/**
	 * Returns the underlying inventory backing this GUI.
	 *
	 * @return upgrade GUI inventory
	 */
	public Inventory GetInv() {
		return inv;
	}

	/**
	 * Prevents drag interactions inside this GUI.
	 *
	 * @param event inventory drag event
	 */
	@EventHandler
	public void onInventoryDrag(InventoryDragEvent event) {
		if (!event.getInventory().equals(inv)) return;
		event.setCancelled(true);
	}

	/**
	 * Handles click validation and scheduling of result refreshes.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if (!event.getInventory().equals(inv)) return;
		//Log.debug("[DI-2xx] [UpgradeGUI] " + event.getRawSlot());

		if(event.getAction() == InventoryAction.HOTBAR_SWAP) {
			event.setCancelled(true);
			return;
		}

		Main.runTaskLater(() -> updateGUI(event), 1);

		if(event.getRawSlot() == resultSlot && event.getInventory().getItem(resultSlot) == null) {
			event.setCancelled(true);
			return;
		}

		if(event.getRawSlot() != itemSlot1 && event.getRawSlot() != itemSlot2 && event.getRawSlot() != resultSlot && event.getRawSlot() < invSize) {
			event.setCancelled(true);
			return;
		}
	}

	/**
	 * Handles shift-click transfers between player inventory and GUI inputs.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryShiftClick(InventoryClickEvent event) {
		HumanEntity clicker = event.getWhoClicked();

		if (!(clicker instanceof Player)) return;
		if (!event.isShiftClick()) return;
		if (event.getInventory() != inv) return;

		ItemStack currentItem = event.getCurrentItem();
		if (currentItem == null || currentItem.getType().isAir()) return;

		int clickedSlot = event.getRawSlot(); // Absolute slot index
		int[] targetSlots = {itemSlot1, itemSlot2};

		if(clickedSlot == resultSlot) return;

		event.setCancelled(true); // Always cancel to override behavior

		// CASE 1: Shift-clicked from player inventory → move to GUI slots
		if (clickedSlot >= inv.getSize()) {
			for (int slot : targetSlots) {
				ItemStack target = inv.getItem(slot);
				if (target == null || target.getType().isAir()) {
					inv.setItem(slot, currentItem.clone());
					event.setCurrentItem(null);
					return;
				}
			}
		}

		// CASE 2: Shift-clicked from GUI input slots → move to player inventory
		else if (clickedSlot == itemSlot1 || clickedSlot == itemSlot2) {
			HashMap<Integer, ItemStack> leftovers = player.getInventory().addItem(currentItem.clone());
			if (leftovers.isEmpty()) {
				event.setCurrentItem(null); // Clear the item from the GUI slot
			}
		}

	}

	/**
	 * Applies the prepared result when the player clicks the output slot.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClickResult(InventoryClickEvent event) {
		if (!event.getInventory().equals(inv)) return;
		if(event.getAction() == InventoryAction.HOTBAR_SWAP) {
			event.setCancelled(true);
			return;
		}
		if(event.getRawSlot() != resultSlot) return; // Only handle clicks in the result slot
		//if(event.getInventory().getItem(itemSlot1) == null) return;
		//if(event.getInventory().getItem(itemSlot2) == null) return;
		if(event.getInventory().getItem(resultSlot) == null) return;

		Player player = (Player) event.getWhoClicked();
		Sound sound = Sound.parse(Main.config.getString("upgrade-gui.success-sound"));
		sound.play(player);

		ItemStack clicked = event.getInventory().getItem(resultSlot);

		ItemStack token = null;
		ItemStack upgrade = null;

		if(resultType == ResultType.Upgrade) {
			String owner = PDC.getString(clicked, "owner");
			int size = PDC.getInteger(clicked, "size");
			Database.getBag(ItemFactory.getBagUUID(clicked)).setSize(size);
			Log.debug("[UpgradeGUI] Size set to " + size);

			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(itemSlot1), event.getInventory().getItem(itemSlot2)))) {
				if(!ItemFactory.isBag(item)) {
					upgrade = item;
				}
			}

			if(Main.weight.getBool("weight-per-size")) {
				Database.getBag(ItemFactory.getBagUUID(clicked)).setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", size)));
				//Database.setWeightMax(HavenBags.getBagUUID(clicked), Main.weight.getDouble(String.format("weight-size-%s", PDC.getInteger(clicked, "size"))));
				Log.debug("[UpgradeGUI] Weight Limit set to " + Main.weight.getDouble(String.format("weight-size-%s", size)));
			}
			if(clicked.getType() == Material.PLAYER_HEAD) {
				if(Main.config.getBool("bag-textures.enabled") && !Main.config.getBool("upgrades.keep-texture")) {
					if(!owner.equalsIgnoreCase("ownerless")) {
						Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(Main.config.getString(String.format("bag-textures.size-%s", size)));
					}else {
						Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(Main.config.getString(String.format("bag-textures.size-ownerless-%s", size)));
					}
				}
			}
			ItemFactory.updateBagLore(clicked, player);

			UpgradeToken uToken = new UpgradeToken(token, size);
			HavenEvents.callEvent(new BagUpgradeEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), uToken));
			EventCommands.onBagUpgrade(player);
		}
		else if(resultType == ResultType.Skin) {

			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(itemSlot1), event.getInventory().getItem(itemSlot2)))) {
				if (!ItemFactory.isBag(item)) {
					token = item;
				}
			}
			Database.getBag(ItemFactory.getBagUUID(clicked));

			ItemMeta meta = clicked.getItemMeta();
			TokenType type = PDC.has(token, "token-type") ? TokenType.get(PDC.getString(token, "token-type")) : null;
			String value = PDC.getString(token, "token-skin");
			if (type != null) {
				// New tokens
				switch (type) {
					case Texture -> {
						if (value.length() < 30) {
							String texture = Main.textures.getString(String.format("textures.%s", value));
							if (BagState.getState(clicked) == BagState.NEW) {
								HeadCreator.setTextureValue(clicked, texture);
							} else {
								Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(texture);
							}

							SkinToken sToken = new SkinToken(token, value, type);
							HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
							EventCommands.onBagSkin(player);
						} else {
							if (Base64Validator.isValidBase64(value)) {
								if (BagState.getState(clicked) == BagState.NEW) {
									HeadCreator.setTextureValue(clicked, value);
								} else {
									Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(value);
								}

								SkinToken sToken = new SkinToken(token, value, type);
								HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
								EventCommands.onBagSkin(player);
							} else {
								Log.debug("[UpgradeGUI] Invalid Skin.");
								return;
							}
						}
					}
					case ItemModel -> {
						NamespacedKey model = NamespacedKey.fromString(value);
						if (BagState.getState(clicked) == BagState.NEW) {
							meta.setItemModel(model);
							clicked.setItemMeta(meta);
						}
						else Database.getBag(ItemFactory.getBagUUID(clicked)).setItemmodel(value);

						SkinToken sToken = new SkinToken(token, value, type);
						HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
						EventCommands.onBagSkin(player);
					}
					case ModelData -> {
						int cmd = Integer.parseInt(value);
						if (BagState.getState(clicked) == BagState.NEW) {
							meta.setCustomModelData(cmd);
							clicked.setItemMeta(meta);
						}
						else Database.getBag(ItemFactory.getBagUUID(clicked)).setModeldata(cmd);

						SkinToken sToken = new SkinToken(token, value, type);
						HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
						EventCommands.onBagSkin(player);
					}
				}
			}
			else {
				// Old tokens
				try {
					int cmd = Integer.parseInt(value);
					if (value != null && meta.hasCustomModelData()) {
						Log.debug("[UpgradeGUI] CustomModelData Skin.");
						meta.setCustomModelData(cmd);
						clicked.setItemMeta(meta);
					}
				} catch (Exception e) {
					if (value.chars().count() < 30) {
						Log.debug("[UpgradeGUI] Textures.yml Skin.");
						String texture = Main.textures.GetString(String.format("textures.%s", value));
						if (BagState.getState(clicked) == BagState.NEW) {
							HeadCreator.setTextureValue(clicked, texture);
						} else {
							Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(texture);
						}

						SkinToken sToken = new SkinToken(token, value, type);
						HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
						EventCommands.onBagSkin(player);
					} else {
						Log.debug("[UpgradeGUI] Texture Skin.");
						if (Base64Validator.isValidBase64(value)) {
							if (BagState.getState(clicked) == BagState.NEW) {
								HeadCreator.setTextureValue(clicked, value);
							} else {
								Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(value);
							}
						} else {
							Log.debug("[UpgradeGUI] Invalid Skin.");
							return;
						}

						SkinToken sToken = new SkinToken(token, value, type);
						HavenEvents.callEvent(new BagSkinEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), sToken));
						EventCommands.onBagSkin(player);
					}
				}
			}
			Log.debug("[UpgradeGUI] Applied skin!");
		}
		else if(resultType == ResultType.Effect) {
			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(itemSlot1), event.getInventory().getItem(itemSlot2)))) {
				if(!ItemFactory.isBag(item)) {
					token = item;
				}
			}

			String value = PDC.getString(token, "token-effect");
			Database.getBag(ItemFactory.getBagUUID(clicked)).setEffect(value);
			ItemFactory.updateBagLore(clicked, null);

			EffectToken eToken = new EffectToken(token, value);
			HavenEvents.callEvent(new BagEffectEvent(player, clicked, Database.getBag(ItemFactory.getBagUUID(clicked)), eToken));
			EventCommands.onBagEffect(player);
		}

		// Reset slots
		if(event.getInventory().getItem(itemSlot1).isSimilar(upgrade)) {
			if(upgrade != null && upgrade.getAmount() > upgAmount) {
				int amount = upgrade.getAmount() - upgAmount;
				upgrade.setAmount(amount);
			}else {
				event.getInventory().setItem(itemSlot1, new ItemStack(Material.AIR));
			}
		}else {
			event.getInventory().setItem(itemSlot1, new ItemStack(Material.AIR));
		}

		if(event.getInventory().getItem(itemSlot2).isSimilar(upgrade)) {
			if(upgrade != null && upgrade.getAmount() > upgAmount) {
				int amount = upgrade.getAmount() - upgAmount;
				upgrade.setAmount(amount);
			}else {
				event.getInventory().setItem(itemSlot2, new ItemStack(Material.AIR));
			}
		}else {
			event.getInventory().setItem(itemSlot2, new ItemStack(Material.AIR));
		}

		/*final ItemStack upg = upgrade;
		BukkitRunnable task = new BukkitRunnable() {
			@Override
			public void run() {

				// Reset slots
				if(event.getInventory().getItem(itemSlot1) == upg) {
					if(upg != null && upg.getAmount() > upgAmount) {
						int amount = upg.getAmount() - upgAmount;
						upg.setAmount(amount);
					}else {
						event.getInventory().setItem(itemSlot1, new ItemStack(Material.AIR));
					}
				}else {
					event.getInventory().setItem(itemSlot1, new ItemStack(Material.AIR));
				}

				if(event.getInventory().getItem(itemSlot2) == upg) {
					if(upg != null && upg.getAmount() > upgAmount) {
						int amount = upg.getAmount() - upgAmount;
						upg.setAmount(amount);
					}else {
						event.getInventory().setItem(itemSlot2, new ItemStack(Material.AIR));
					}
				}else {
					event.getInventory().setItem(itemSlot2, new ItemStack(Material.AIR));
				}
			}
		};
		task.runTaskLater(Main.plugin, 1);*/
	}

	void updateGUI(InventoryClickEvent event) {
		upgAmount = 0;
		ItemStack slot1 = event.getInventory().getItem(itemSlot1);
		ItemStack slot2 = event.getInventory().getItem(itemSlot2);
		ItemStack result = prepareResult(player,
				slot1 != null ? slot1.clone() : new ItemStack(Material.AIR),
				slot2 != null ? slot2.clone() : new ItemStack(Material.AIR));

		HavenEvents.callEvent(new PrepareUpgradeEvent(inv, player, slot1, slot2, result));
	}

	private ItemStack prepareResult(Player player, ItemStack slot1, ItemStack slot2) {
		Log.debug("[UpgradeGUI] Preparing result.");
		ItemStack bag = null;
		ItemStack token = null;

		try {
			Log.debug("[UpgradeGUI] Checking items.");
			int i = 0;
			for (ItemStack item : new ArrayList<>(List.of(slot1, slot2))) {
				if(ItemFactory.isBag(item)) {
					Log.debug("[UpgradeGUI] Bag in slot " + i + ".");
					bag = item;
				}
				else token = item;
				i++;
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		if(bag == null || token == null) return null;

		if(PDC.has(bag, "skin") && PDC.getBoolean(bag, "skin") == false) {
			Log.debug("[UpgradeGUI] Bag cannot be skinned.");
			return null;
		}
		if(PDC.has(token, "token-skin")) {
			Log.debug("[UpgradeGUI] Bag is skinnable.");
			TokenType type = PDC.has(token, "token-type") ? TokenType.get(PDC.getString(token, "token-type")) : null;
			resultType = ResultType.Skin;
			return getSkinResult(bag, token, type);
		}

		if(PDC.has(token, "token-effect")) {
			resultType = ResultType.Effect;
			return getEffectResult(bag, token);
		}


		if(PDC.has(bag, "upgrade") && PDC.getBoolean(bag, "upgrade") == false) {
			Log.debug("[UpgradeGUI] Bag cannot upgrade.");
			return null;
		}else {
			int size = PDC.getInteger(bag, "size");
			Log.debug("[UpgradeGUI] Is bag max size?");
			if(size == 54) return null;
			Log.debug("[UpgradeGUI] Is bag used?");
			if(BagState.getState(bag) == BagState.NEW) return null;
			Log.debug("[UpgradeGUI] Is player allowed to upgrade this size?");
			if(!player.hasPermission(String.format("havenbags.upgrade.%s", size))) return null;
			Log.debug("[UpgradeGUI] Is player allowed to open the new size?");
			if(!player.hasPermission(String.format("havenbags.open.%s", size+9))) return null;
			Log.debug("[UpgradeGUI] Is player the owner of the bag, or has bypass?");
			if(!ItemFactory.isOwner(bag, player)) return null;

			Log.debug("[UpgradeGUI] Do materials match?");
			String req = Main.config.getString(String.format("upgrades.from-%s-to-%s", size, size+9));
			int type = 0; // 0 = vanilla, 1 = nexo, 2 = oraxen
			if(req.startsWith("nexo:")){
				req = req.substring(5);
				type = 1;
			}
			if(req.startsWith("oraxen:")) {
				req = req.substring(7);
				type = 2;
			}
			if(req.startsWith("craftengine:")) {
				req = req.substring(12);
				type = 3;
			}
			String[] split = req.split(":");
			String material = split[0];
			int amount = Integer.parseInt(split[1]);
			switch (type){
				case 1 -> {
					String id = material;
					if(!NexoItems.exists(id)) return null;
					if(!NexoItems.exists(token)) return null;
					if(token.getAmount() < amount) return null;
					if(NexoItems.idFromItem(token).equalsIgnoreCase(id)) {
						upgAmount = amount;
						ItemStack result = bag.clone();
						resultType = ResultType.Upgrade;
						return getUpgradeResult(result, size+9, bag);
					}else return null;
				}
				case 2 -> {
					String id = material;
					if(!OraxenItems.exists(id)) return null;
					if(!OraxenItems.exists(token)) return null;
					if(token.getAmount() < amount) return null;
					if(OraxenItems.getIdByItem(token).equalsIgnoreCase(id)) {
						upgAmount = amount;
						ItemStack result = bag.clone();
						resultType = ResultType.Upgrade;
						return getUpgradeResult(result, size+9, bag);
					}else return null;

				}
				case 3 -> {
					String id = material;
					if(CraftEngineItems.byId(id) == null) return null;
					if(CraftEngineItems.byItemStack(token) == null) return null;
					if(token.getAmount() < amount) return null;
					if(CraftEngineItems.byItemStack(token).id().toString().equalsIgnoreCase(id)) {
						upgAmount = amount;
						ItemStack result = bag.clone();
						resultType = ResultType.Upgrade;
						return getUpgradeResult(result, size+9, bag);
					}else return null;

				}
				default -> {
					Log.debug("[UpgradeGUI] Do materials match?");
					int cmd = 0;
					String model = null;
					Material requirement = Material.getMaterial(split[0]);
					upgAmount = amount;
					try {
						if(split.length == 3) {
							cmd = Integer.parseInt(split[2]);
							if(token.hasItemMeta()) {
								if(!token.getItemMeta().hasCustomModelData()) return null;
								if(token.getItemMeta().getCustomModelData() != cmd) return null;
							}else return null;
						}
					}catch(Exception e) { //ItemModel
						if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
							model = split[2];
							if(token.hasItemMeta()) {
								if(ItemUtils.GetItemModel(token) == null) return null;
								if(!ItemUtils.GetItemModel(token).getKey().equalsIgnoreCase(model)) return null;
							}else return null;
						}
					}
					if(token.getType() != requirement || token.getAmount() < amount) return null;
					ItemStack result = bag.clone();
					resultType = ResultType.Upgrade;
					return getUpgradeResult(result, size+9, bag);
				}
			}
        }
		//return null;
	}

	@EventHandler
	void onPrepareUpgrade(PrepareUpgradeEvent event) {
		if(!event.getInventory().equals(inv)) return;
		inv.setItem(resultSlot, event.getResult());
	}

	/**
	 * Handles GUI close events and returns remaining input items to the player.
	 *
	 * @param event inventory close event
	 */
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event) {
		if (!event.getInventory().equals(inv)) return;
		List<ItemStack> returnItems = new ArrayList<>();

		if(event.getInventory().getItem(itemSlot1) != null) {
			returnItems.add(event.getInventory().getItem(itemSlot1));
		}

		if(event.getInventory().getItem(itemSlot2) != null) {
			returnItems.add(event.getInventory().getItem(itemSlot2));
		}

		close(returnItems);
	}

	/**
	 * Closes the UpgradeGUI and returns the items to the player's inventory.
	 * @param items The items to return to the player.
	 */
	public void close(List<ItemStack> items) {
		for(ItemStack item : items) {
			returnItem(player, item);
		}

		Log.debug("[UpgradeGUI] Unregistering listener for " + player.getName());
		Main.unregisterListener(this);
		OpenGUIs.remove(this);
	}

	void returnItem(Player player, ItemStack item) {
		if (item != null && item.getType() != Material.AIR) {
			// Attempt to add the item to the player's inventory
			HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item);
			if (!leftover.isEmpty()) {
				// Drop any items that didn't fit
				for (ItemStack drop : leftover.values()) {
					player.getWorld().dropItemNaturally(player.getLocation(), drop);
				}
			}
		}
	}

	ItemStack getUpgradeResult(ItemStack item, int to, ItemStack bag) {
		ItemMeta meta = item.getItemMeta();
		List<String> newLore = new ArrayList<String>();
		String owner = PDC.getString(bag, "owner");

		meta.setLore(newLore);
		item.setItemMeta(meta);
		PDC.setInteger(item, "size", to);
		if(Main.weight.getBool("weight-per-size")) {
			PDC.setDouble(item, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", to)));
		}
		ItemFactory.updateBagLore(item, player, true);
		if(Main.config.getBool("bag-textures.enabled") && !Main.config.getBool("upgrades.keep-texture")) {
			if(owner.equalsIgnoreCase("ownerless")) {
				HeadCreator.setTextureValue(item, Main.config.getString(String.format("bag-textures.size-ownerless-%s", to)));
			}else {
				HeadCreator.setTextureValue(item, Main.config.getString(String.format("bag-textures.size-%s", to)));
			}
		}
		return item;
	}

	ItemStack getSkinResult(ItemStack item, ItemStack skin, TokenType type) {
		Log.debug("[UpgradeGUI] Preparing Result.");
		ItemMeta meta = item.getItemMeta();
		String value = PDC.getString(skin, "token-skin");
		//TokenType type = PDC.Has(skin, "token-type") ? TokenType.get(PDC.GetString(skin, "token-type")) : null;

		if(type != null) {
			if(type ==  TokenType.Texture) {
				if(value.chars().count() < 30) {
					Log.debug("[UpgradeGUI] Textures.yml Skin.");
					String texture = Main.textures.getString(String.format("textures.%s", value));
					HeadCreator.setTextureValue(item, texture);
					if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
						ItemUtils.SetItemModel(item, "minecraft:player_head");
					}
				}else {
					Log.debug("[UpgradeGUI] Texture Skin.");
					if(Base64Validator.isValidBase64(value)) {
						item.setType(Material.PLAYER_HEAD);
						HeadCreator.setTextureValue(item, value);
						if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
							ItemUtils.SetItemModel(item, "minecraft:player_head");
						}
					}else {
						Log.debug("[UpgradeGUI] Invalid Skin.");
						item = new ItemStack(Material.AIR);
					}
				}

			}
			else if(type == TokenType.ModelData) {
				try {
					int cmd = Integer.parseInt(value);
					if(value != null) {
						Log.debug("[UpgradeGUI] CustomModelData Skin.");
						meta.setCustomModelData(cmd);
						item.setItemMeta(meta);
					}
				}catch(Exception e) {}
			}
			else if(type == TokenType.ItemModel && Server.versionHigherOrEqualTo(Version.v1_21_4)) {
				Log.debug("[UpgradeGUI] ItemModel Skin.");
				ItemUtils.SetItemModel(item, value);
			}

		}else { // Handle old tokens
			try {
				int cmd = Integer.parseInt(value);
				if(value != null) {
					Log.debug("[UpgradeGUI] CustomModelData Skin.");
					meta.setCustomModelData(cmd);
					item.setItemMeta(meta);
				}
			}catch(Exception e) {
				if(value.chars().count() < 30) {
					Log.debug("[UpgradeGUI] Textures.yml Skin.");
					String texture = Main.textures.getString(String.format("textures.%s", value));
					HeadCreator.setTextureValue(item, texture);
				}else {
					Log.debug("[UpgradeGUI] Texture Skin.");
					if(Base64Validator.isValidBase64(value)) {
						HeadCreator.setTextureValue(item, value);
					}else {
						Log.debug("[UpgradeGUI] Invalid Skin.");
						item = new ItemStack(Material.AIR);
					}
				}
			}

		}

		return item;
	}

	ItemStack getEffectResult(ItemStack item, ItemStack skin) {
		Log.debug("[UpgradeGUI] Preparing Result.");
		String value = PDC.getString(skin, "token-effect");
		String uuid = ItemFactory.getBagUUID(item);

		if(BagEffects.hasEffect(value)) {
			Bag data = Database.getBag(uuid).clone();
			data.setEffect(value);
			ItemFactory.updateUsed(item, data, player);
			return item;
		}
		else return new ItemStack(Material.AIR);
	}

}
