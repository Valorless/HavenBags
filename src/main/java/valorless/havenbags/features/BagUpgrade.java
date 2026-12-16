package valorless.havenbags.features;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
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
import valorless.havenbags.utils.HeadCreator;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.items.ItemUtils;

/**
 * Handles bag-size upgrades through anvil recipes.
 */
@Deprecated @MarkedForRemoval @Unused("Kept for reference; functionality moved to UpgradeGUI.")
public class BagUpgrade implements Listener{
	
	/**
	 * Registers this feature listener.
	 */
	public static void init() {
		Log.debug("Registering BagUpgrade");
		Main.registerListener(new BagUpgrade());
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
	 * Validates bag + upgrade input and prepares the upgraded anvil result.
	 *
	 * @param event anvil prepare event
	 */
	@EventHandler
	public void onPrepareAnvil(PrepareAnvilEvent event) {
		if(Main.config.getBool("upgrades.enabled") == false) return;
		if(event.getInventory().getItem(0) == null) return;
		if(event.getInventory().getItem(1) == null) return;
		ItemStack bag = null;
		ItemStack upgrade = null;
		try {
			Log.debug("[BagUpgrade] Checking items.");
			int i = 0;
			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(0), event.getInventory().getItem(1)))) {
				if(ItemFactory.isBag(item)) {
					Log.debug("[BagUpgrade] Bag in slot " + i + ".");
					bag = item;
				}
				else upgrade = item;
				i++;
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		if(bag == null || upgrade == null) return;
		Log.debug("[BagUpgrade] Is non-bag item a token?");
		if(PDC.has(upgrade, "token-skin")) return; // If the item in slot 2 is a skin token, return.
		//Log.Debug(Main.plugin, bag.toString());
		//Log.Debug(Main.plugin, upgrade.toString());
		if(PDC.has(bag, "upgrade")) {
			if(PDC.getBoolean(bag, "upgrade") == false) {
				Log.debug("[BagUpgrade] Bag cannot upgrade.");
				return;
			}
		}
		int size = PDC.getInteger(bag, "size");
		Log.debug("[BagUpgrade] Is bag max size?");
		if(size == 54) return;
		Log.debug("[BagUpgrade] Is bag used?");
		if(BagState.getState(bag) == BagState.NEW) return;
		Log.debug("[BagUpgrade] Is player allowed to upgrade this size?");
		if(!event.getView().getPlayer().hasPermission(String.format("havenbags.upgrade.%s", size))) return;
		Log.debug("[BagUpgrade] Is player allowed to open the new size?");
		if(!event.getView().getPlayer().hasPermission(String.format("havenbags.open.%s", size+9))) return;
		Log.debug("[BagUpgrade] Is player the owner of the bag, or has bypass?");
		if(!ItemFactory.isOwner(bag, (Player)event.getView().getPlayer())) return;

		String[] split = Main.config.getString(String.format("upgrades.from-%s-to-%s", size, size+9)).split(":");
		int cmd = 0;
		String model = null;
		Material requirement = Material.getMaterial(split[0]);
		int amount = Integer.parseInt(split[1]);
		try {
			if(split.length == 3) {
				cmd = Integer.parseInt(split[2]);
				if(upgrade.hasItemMeta()) {
					if(!upgrade.getItemMeta().hasCustomModelData()) return;
					if(upgrade.getItemMeta().getCustomModelData() != cmd) return;
				}else return;
			}
		}catch(Exception e) { //ItemModel
			if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
				model = split[2];
				if(upgrade.hasItemMeta()) {
					if(ItemUtils.GetItemModel(upgrade) == null) return;
					if(!ItemUtils.GetItemModel(upgrade).getKey().equalsIgnoreCase(model)) return;
				}else return;
			}
		}
		if(upgrade.getType() != requirement || upgrade.getAmount() != amount) return;
		ItemStack result = bag.clone();
		
		event.getInventory().setRepairCost(0);
		event.setResult(GetResult(result, size, size + 9, bag, upgrade));
		
	}
	
	/**
	 * Finalizes upgrade side-effects when the anvil output is taken.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		if(Main.config.getBool("upgrades.enabled") == false) return;
		if(event.getInventory().getType() != InventoryType.ANVIL) return;
		if(event.getInventory().getItem(0) == null) return;
		if(event.getInventory().getItem(1) == null) return;
		//Log.Debug(Main.plugin, event.getRawSlot()+ "");
		if(event.getRawSlot() != 2) return;
		ItemStack clicked = event.getCurrentItem();
		ItemStack bag = null;
		ItemStack upgrade = null;
		try {
			for (ItemStack item : new ArrayList<>(List.of(event.getInventory().getItem(0), event.getInventory().getItem(1)))) {
				if(ItemFactory.isBag(item)) bag = item;
				else upgrade = item;
			}
		}
		catch(Exception e) {}
		if(clicked == null || upgrade == null || bag == null) return;
		if(PDC.has(upgrade, "token-skin")) return; // If the item in slot 2 is a skin token, return.
		Log.debug("[BagUpgrade] is bag?");
		if(ItemFactory.isBag(clicked)) {
			Log.debug("[BagUpgrade] was bag");
			int size = PDC.getInteger(bag, "size");

			Log.debug("[BagUpgrade] Upgrade item is correct?");
			String[] split = Main.config.getString(String.format("upgrades.from-%s-to-%s", size, size+9)).split(":");
			int cmd = 0;
			String model = null;
			Material requirement = Material.getMaterial(split[0]);
			int amount = Integer.parseInt(split[1]);


			Log.debug("[BagUpgrade] Checking Type and Amount");
			if(upgrade.getType() != requirement || upgrade.getAmount() != amount) return;
			try { //CustomModelData
				if(split.length == 3) {
					Log.debug("[BagUpgrade] Checking CustomModelData");
					cmd = Integer.parseInt(split[2]);
					Log.debug("[BagUpgrade] " + cmd);
					if(upgrade.hasItemMeta()) {
						if(upgrade.getItemMeta().hasCustomModelData()) {
							if(upgrade.getItemMeta().getCustomModelData() != cmd) return;
						}else return;
					}else return;
				}
			}catch(Exception e) { //ItemModel
				if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
					Log.debug("[BagUpgrade] Checking ItemModel");
					model = split[2];
					Log.debug("[BagUpgrade] " + model);
					if(upgrade.hasItemMeta()) {
						if(ItemUtils.GetItemModel(upgrade) != null) {
							if(!ItemUtils.GetItemModel(upgrade).getKey().equalsIgnoreCase(model)) return;
						}else return;
					}else return;
				}
			}
			
			String owner = PDC.getString(clicked, "owner");
			Database.getBag(ItemFactory.getBagUUID(clicked)).setSize(PDC.getInteger(clicked, "size"));
			//BagData.GetBag(HavenBags.GetBagUUID(clicked), clicked).getData().Set("size", PDC.GetInt(clicked, "bag-size"));
			Log.debug("[BagUpgrade] Size set to " + PDC.getInteger(clicked, "size"));

			if(Main.weight.getBool("weight-per-size")) {
				Database.getBag(ItemFactory.getBagUUID(clicked)).setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", PDC.getInteger(clicked, "size"))));
				//Database.setWeightMax(HavenBags.getBagUUID(clicked), Main.weight.getDouble(String.format("weight-size-%s", PDC.getInteger(clicked, "size"))));
				Log.debug("[BagUpgrade] Weight Limit set to " + Main.weight.getDouble(String.format("weight-size-%s", PDC.getInteger(clicked, "size"))));
			}
			if(clicked.getType() == Material.PLAYER_HEAD) {
				if(Main.config.getBool("bag-textures.enabled") && !Main.config.getBool("upgrades.keep-texture")) {
					if(!owner.equalsIgnoreCase("ownerless")) {
						Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(Main.config.getString(String.format("bag-textures.size-%s", PDC.getInteger(clicked, "size"))));
					}else {
						Database.getBag(ItemFactory.getBagUUID(clicked)).setTexture(Main.config.getString(String.format("bag-textures.size-ownerless-%s", PDC.getInteger(clicked, "size"))));
					}
				}
			}
			ItemFactory.updateBagLore(clicked, null);
		}
		
	}
	
	ItemStack GetResult(ItemStack item, int from, int to, ItemStack bag, ItemStack upgrade) {

		ItemMeta meta = item.getItemMeta();
		//List<String> lore = meta.getLore();
		List<String> newLore = new ArrayList<String>();
		String owner = PDC.getString(bag, "owner");

		String[] split = Main.config.getString(String.format("upgrades.from-%s-to-%s", from, to)).split(":");
		Material requirement = Material.getMaterial(split[0]);
		int amount = Integer.parseInt(split[1]);
		if(upgrade.getType() == requirement && upgrade.getAmount() == amount) {
			/*String[] s = Lang.Get("bag-size").split("%size%"); 
			for(String line : lore) {
				String l = Lang.RemoveColorFormatting(line);
				Log.Debug(Main.plugin, "[BagUpgrade] " + l);
				s[0] = Lang.RemoveColorFormatting(s[0].replace("&", "§"));
				Log.Debug(Main.plugin, "[BagUpgrade] " + s[0]);
				
				
				if(l.contains(s[0])) {
					List<Placeholder> ph = new ArrayList<Placeholder>();
					ph.add(new Placeholder("%size%", "" + to));
					if(owner.equalsIgnoreCase("ownerless") || owner.equalsIgnoreCase("null")) {
						newLore.add(Lang.Parse(Lang.Get("bag-size"), ph));
					}else {
						newLore.add(Lang.Parse(Lang.Get("bag-size"), ph, Bukkit.getOfflinePlayer(UUID.fromString(owner))));
					}
					Log.Debug(Main.plugin, "[BagUpgrade] " + line);
					
				}else {
					newLore.add(line);
				}
			}*/
			meta.setLore(newLore);
			item.setItemMeta(meta);
			PDC.setInteger(item, "size", to);
			if(Main.weight.getBool("weight-per-size")) {
				PDC.setDouble(item, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", to)));
			}
			ItemFactory.updateBagLore(item, null, true);
			if(Main.config.getBool("bag-textures.enabled") && !Main.config.getBool("upgrades.keep-texture")) {
				if(owner.equalsIgnoreCase("ownerless")) {
					//BagData.GetBag(HavenBags.GetBagUUID(bag), bag).setTexture(Main.config.GetString(String.format("bag-textures.size-%s", to)));
					HeadCreator.setTextureValue(item, Main.config.getString(String.format("bag-textures.size-ownerless-%s", to)));
				}else {
					HeadCreator.setTextureValue(item, Main.config.getString(String.format("bag-textures.size-%s", to)));
				}
			}
		}
		return item;
	}
}
