package valorless.havenbags.features;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Database;
import valorless.havenbags.Main;
import valorless.havenbags.annotations.MarkedForRemoval;
import valorless.havenbags.annotations.Unused;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.Base64Validator;
import valorless.havenbags.utils.HeadCreator;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.items.ItemUtils;

/**
 * Handles applying skin tokens to bags through anvil interactions.
 */
@Deprecated @MarkedForRemoval @Unused("Kept for reference; functionality moved to UpgradeGUI.")
public class BagSkin implements Listener{
	
	/**
	 * Registers this feature listener.
	 */
	public static void init() {
		Log.debug("Registering BagSkin");
		Main.registerListener(new BagSkin());
	}
	
	/**
	 * Mirror handler used when bag-event-monitor mode is enabled.
	 *
	 * @param event anvil prepare event
	 */
	@EventHandler (priority = EventPriority.MONITOR)
	public void onPrepareAnvilMonitor(PrepareAnvilEvent event) {
		if(!Main.config.getBool("bag-event-monitor")) return;
		onPrepareAnvil(event);
	}
	
	/**
	 * Prepares anvil output when a valid bag and skin token are present.
	 *
	 * @param event anvil prepare event
	 */
	@EventHandler
	public void onPrepareAnvil(PrepareAnvilEvent event) {
		if(event.getInventory().getItem(0) == null) return;
		if(event.getInventory().getItem(1) == null) return;
		ItemStack bag = null;
		ItemStack skin = null;
		try {
			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(0), event.getInventory().getItem(1)))) {
				if(ItemFactory.isBag(item)) bag = item;
				if(PDC.has(item, "token-skin")) skin = item;
			}
		}
		catch(Exception e) {}
		
		if(bag == null || skin == null) return;
		if(bag.getType() == Material.AIR || skin.getType() == Material.AIR) return;
		//Log.Debug(Main.plugin, bag.toString());
		//Log.Debug(Main.plugin, skin.toString());
		
		if(!ItemFactory.isBag(bag)) return;
		Log.debug("[BagSkin] Was bag.");
		if(PDC.has(bag, "skin")) {
			if(PDC.getBoolean(bag, "skin") == false) {
				Log.debug("[BagSkin] Bag cannot be skinned.");
				return;
			}
		}
		if(BagState.getState(bag) == BagState.NEW) return;
		Log.debug("[BagSkin] BagState.Used");
		if(!PDC.has(skin, "token-skin")) return;
		Log.debug("[BagSkin] Found skin.");
		
		ItemStack result = bag.clone();
		
		event.getInventory().setRepairCost(0);
		event.setResult(getResult(result, skin));
	}
	
	/**
	 * Applies selected skin to the resulting bag when taking the anvil output.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if(event.getInventory().getType() != InventoryType.ANVIL) return;
		if(event.getInventory().getItem(0) == null) return;
		if(event.getInventory().getItem(1) == null) return;
		//Log.Debug(Main.plugin, event.getRawSlot()+ "");
		if(event.getRawSlot() != 2) return;
		ItemStack clicked = event.getCurrentItem();
		ItemStack skin = null;
		try {
			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(0), event.getInventory().getItem(1)))) {
				if(PDC.has(item, "token-skin")) skin = item;
			}
		}
		catch(Exception e) {}
		if(clicked == null || skin == null) return;
		if(!PDC.has(skin, "token-skin")) return; // If the item in slot 2 isnt a skin token, return.
		Log.debug("[BagSkin] is bag?");
		if(ItemFactory.isBag(clicked)) {
			ItemMeta meta = clicked.getItemMeta();
			String value = PDC.getString(skin, "token-skin");
			try {
				int cmd = Integer.parseInt(value);
				if(value != null && meta.hasCustomModelData()) {
					Log.debug("[BagSkin] CustomModelData Skin.");
					meta.setCustomModelData(cmd);
					clicked.setItemMeta(meta);
				}
			}catch(Exception e) {
				if((long) value.length() < 30) {
					Log.debug("[BagSkin] Textures.yml Skin.");
					String texture = Main.textures.getString(String.format("textures.%s", value));
					if(BagState.getState(clicked) == BagState.NEW) {
						HeadCreator.setTextureValue(clicked, texture);
					}else {
						Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(texture);
					}
				}else {
					Log.debug("[BagSkin] Texture Skin.");
					if(Base64Validator.isValidBase64(value)) {
						if(BagState.getState(clicked) == BagState.NEW) {
							HeadCreator.setTextureValue(clicked, value);
						}else {
							Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(value);
						}
					}else {
						Log.debug("[BagSkin] Invalid Skin.");
						return;
					}
				}
				Log.debug("[BagSkin] Texture Skin.");
				Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(value);
			}
			Log.debug("[BagSkin] Applied skin!");
		}
		
	}
	
	ItemStack getResult(ItemStack item, ItemStack skin) {
		Log.debug("[BagSkin] Preparing Result.");
		ItemMeta meta = item.getItemMeta();
		String value = PDC.getString(skin, "token-skin");
		String type = PDC.has(skin, "token-type") ? PDC.getString(skin, "token-type") : null;
		
		if(type != null) {
			if(type.equalsIgnoreCase("texture")) {
				if((long) value.length() < 30) {
					Log.debug("[BagSkin] Textures.yml Skin.");
					String texture = Main.textures.getString(String.format("textures.%s", value));
					HeadCreator.setTextureValue(item, texture);
				}else {
					Log.debug("[BagSkin] Texture Skin.");
					if(Base64Validator.isValidBase64(value)) {
						HeadCreator.setTextureValue(item, value);
					}else {
						Log.debug("[BagSkin] Invalid Skin.");
						item = new ItemStack(Material.AIR);
					}
				}
			}
			else if(type.equalsIgnoreCase("modeldata")) {
				try {
					int cmd = Integer.parseInt(value);
					if(value != null) {
						Log.debug("[BagSkin] CustomModelData Skin.");
						meta.setCustomModelData(cmd);
						item.setItemMeta(meta);
					}
				}catch(Exception e) {}
			}
			else if(type.equalsIgnoreCase("itemmodel")) {
				Log.debug("[BagSkin] ItemModel Skin.");
				ItemUtils.SetItemModel(item, value);
			}
			
		}else { // Handle old tokens
			try {
				int cmd = Integer.parseInt(value);
				if(value != null) {
					Log.debug("[BagSkin] CustomModelData Skin.");
					meta.setCustomModelData(cmd);
					item.setItemMeta(meta);
				}
			}catch(Exception e) {
				if((long) value.length() < 30) {
					Log.debug("[BagSkin] Textures.yml Skin.");
					String texture = Main.textures.getString(String.format("textures.%s", value));
					HeadCreator.setTextureValue(item, texture);
				}else {
					Log.debug("[BagSkin] Texture Skin.");
					if(Base64Validator.isValidBase64(value)) {
						HeadCreator.setTextureValue(item, value);
					}else {
						Log.debug("[BagSkin] Invalid Skin.");
						item = new ItemStack(Material.AIR);
					}
				}
			}

		}
		
		return item;
	}
}
