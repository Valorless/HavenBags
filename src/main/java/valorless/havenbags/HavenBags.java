package valorless.havenbags;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import com.nexomc.nexo.api.NexoItems;
import io.th0rgal.oraxen.api.OraxenItems;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import com.google.gson.Gson;

import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.BlacklistNBT;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.enums.TokenType;
import valorless.havenbags.features.*;
import valorless.havenbags.features.bag.AutoCraft;
import valorless.havenbags.features.bag.AutoPickup;
import valorless.havenbags.features.bag.AutoSorter;
import valorless.havenbags.features.bag.BagEffects;
import valorless.havenbags.mods.HavenBagsPreview;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.Base64Validator;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.config.Config;
import valorless.valorlessutils.items.ItemUtils;
import valorless.valorlessutils.nbt.NBT;
import valorless.havenbags.utils.HeadCreator;
import valorless.havenbags.utils.TextFeatures;
import valorless.valorlessutils.utils.Utils;

/**
 * Core static utility facade for HavenBags item, bag-data, and token operations.
 */
public class HavenBags {
	private static final Gson gson = new Gson();

	/**
	 * Checks whether an item is recognized as a HavenBag.
	 *
	 * @param item item to inspect
	 * @return {@code true} when bag metadata is present
	 */
	public static Boolean isBag(@NotNull ItemStack item) {
		return PDC.has(item, "uuid");
	}

	/**
	 * Checks whether an item is a skin token.
	 *
	 * @param item item to inspect
	 * @return {@code true} when token-skin metadata is present
	 */
	public static Boolean isSkinToken(@NotNull ItemStack item) {
		return item.hasItemMeta() ? PDC.has(item, "token-skin") : false;
	}

	/**
	 * Gets the bag UUID embedded on an item.
	 *
	 * @param item bag item
	 * @return bag UUID, or {@code null} when the item is not a bag
	 */
	public static String getBagUUID(@NotNull ItemStack item) {
		return isBag(item) ? PDC.getString(item, "uuid") : null;
	}

	/**
	 * Returns a bag to a player inventory, or drops it if no safe slot is available.
	 *
	 * @param bag bag item to return
	 * @param player player receiving the bag
	 */
	public static void returnBag(ItemStack bag, Player player) {
		Log.debug("[HavenBags] " + "Returning bag to " + player.getName());
		Log.debug("[HavenBags] " + "health " + player.getHealth());

		if(player.isDead()) {
			if (Bukkit.getPluginManager().getPlugin("AngelChest") == null) {
				Log.debug("[HavenBags] " + "Player dead, dropping bag instead.");
				player.getWorld().dropItem(player.getLocation(), bag);
				return;
			}else {
				if(player.getInventory().getItemInMainHand().getType() == Material.AIR) {
					Log.debug("[HavenBags] " + "Hand Empty.");
					player.getInventory().setItemInMainHand(bag);
					return;
				}
				if(player.getInventory().firstEmpty() != -1) {
					player.getInventory().addItem(bag);
				} else {
					player.sendMessage(Lang.get("prefix") + Lang.get("inventory-full"));

					Sound sound = new Sound(Main.config.getString("sound.inventory-full.key"),
							Main.config.getDouble("sound.inventory-full.volume"),
							Main.config.getDouble("sound.inventory-full.pitch"));
					sound.play(player);
					player.getWorld().dropItem(player.getLocation(), bag);
				}
			}
		}else {
			Log.debug("[HavenBags] " + "Player alive.");
			if(player.getInventory().getItemInMainHand().getType() == Material.AIR) {
				Log.debug("[HavenBags] " + "Hand Empty.");
				player.getInventory().setItemInMainHand(bag);
				return;
			}
			if(player.getInventory().firstEmpty() != -1) {
				player.getInventory().addItem(bag);
			} else {
				player.sendMessage(Lang.get("prefix") + Lang.get("inventory-full"));
				Sound sound = new Sound(Main.config.getString("sound.inventory-full.key"),
						Main.config.getDouble("sound.inventory-full.volume"),
						Main.config.getDouble("sound.inventory-full.pitch"));
				sound.play(player);
				player.getWorld().dropItem(player.getLocation(), bag);
			}
		}
	}

	/**
	 * Loads bag content from persistent storage.
	 *
	 * @param bag bag item
	 * @return stored content list
	 */
	public static List<ItemStack> loadBagContentFromServer(ItemStack bag){
		return Database.getBag(getBagUUID(bag)).getContent();
	}

	/**
	 * Refreshes bag persistent-data-container values from stored bag data.
	 *
	 * @param bag bag item to update
	 */
	public static void updatePDC(ItemStack bag) {
		String uuid = PDC.getString(bag, "uuid");
		String id = uuid.replace(".json", "");
		Bag data = Database.getBag(id);

		if(bag.getType() == Material.PLAYER_HEAD) {
			String texture = data.getTexture();
			if(!Utils.IsStringNullOrEmpty(texture)) {
				if(!texture.contains("null")) {
					HeadCreator.setTextureValue(bag, texture);
				}
			}
		}else {
			int cmd = data.getModeldata() != null ? data.getModeldata() : 0;
			if(cmd != 0) {
				if(bag.hasItemMeta()) {
					bag.getItemMeta().setCustomModelData(cmd);
				}
			}
			if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
				String im = data.getItemmodel();
				if(!Utils.IsStringNullOrEmpty(im)) {
					if(bag.hasItemMeta()) {
						ItemUtils.SetItemModel(bag, im);
					}
				}
			}
		}

		PDC.setString(bag, "owner", data.getOwner());

		if(data.getOwner().equalsIgnoreCase("ownerless")) {
			PDC.setBoolean(bag, "binding", false);
		} else {
			PDC.setBoolean(bag, "binding", true);
		}
		if(isPowerOfNine(data.getSize())) {
			PDC.setInteger(bag, "size", data.getSize());
		}

		if(data.getAutopickup().equalsIgnoreCase("null")) {
			PDC.setString(bag, "filter", null);
		}else {
			PDC.setString(bag, "filter", data.getAutopickup());
		}
		if(Main.weight.getBool("enabled")){
			if(data.getWeightMax() > 0) {
				PDC.setDouble(bag, "weight-limit", data.getWeightMax());
			}else {
				if(Main.weight.getBool("weight-per-size")) {
					PDC.setDouble(bag, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
					data.setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
				}else {
					PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
					data.setWeightMax(Main.weight.getDouble("weight-limit"));
				}
			}
		}
	}

	/**
	 * Refreshes bag persistent-data-container values from provided bag data.
	 *
	 * @param bag bag item to update
	 * @param data source bag data
	 */
	public static void updatePDC(ItemStack bag, Bag data) {
		String uuid = PDC.getString(bag, "uuid");
		String id = uuid.replace(".json", "");

		if(bag.getType() == Material.PLAYER_HEAD) {
			String texture = data.getTexture();
			if(!Utils.IsStringNullOrEmpty(texture)) {
				if(!texture.contains("null")) {
					HeadCreator.setTextureValue(bag, texture);
				}
			}
		}else {
			int cmd = data.getModeldata() != null ? data.getModeldata() : 0;
			if(cmd != 0) {
				if(bag.hasItemMeta()) {
					bag.getItemMeta().setCustomModelData(cmd);
				}
			}
			if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
				String im = data.getItemmodel();
				if(!Utils.IsStringNullOrEmpty(im)) {
					if(bag.hasItemMeta()) {
						ItemUtils.SetItemModel(bag, im);
					}
				}
			}
		}

		PDC.setString(bag, "owner", data.getOwner());

		if(data.getOwner().equalsIgnoreCase("ownerless")) {
			PDC.setBoolean(bag, "binding", false);
		} else {
			PDC.setBoolean(bag, "binding", true);
		}
		if(isPowerOfNine(data.getSize())) {
			PDC.setInteger(bag, "size", data.getSize());
		}

		if(data.getAutopickup().equalsIgnoreCase("null")) {
			PDC.setString(bag, "filter", null);
		}else {
			PDC.setString(bag, "filter", data.getAutopickup());
		}
		if(Main.weight.getBool("enabled")){
			if(data.getWeightMax() > 0) {
				PDC.setDouble(bag, "weight-limit", data.getWeightMax());
			}else {
				if(Main.weight.getBool("weight-per-size")) {
					PDC.setDouble(bag, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
					data.setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
				}else {
					PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
					data.setWeightMax(Main.weight.getDouble("weight-limit"));
				}
			}
		}
	}

	/**
	 * Rebuilds bag visuals and metadata for either NEW or USED bag states.
	 *
	 * @param bag bag item to refresh
	 * @param player related player context
	 * @param preview optional flag to skip some persistent updates
	 */
	public static void updateBagItem(ItemStack bag, OfflinePlayer player, boolean...preview) {
		if(bag == null || bag.getType() == Material.AIR) {
			Log.warning(String.format("Failed to update bag item for player '%s'.\n"
					+ "It's possible they have a mod allowing them to move the item away.", player.getName()));
			return;
		}

		String uuid = HavenBags.getBagUUID(bag);

		try {
			// Apply custom data before anything else, so that it can be used in the following methods.
			CustomData.updateBag(bag);
		} catch(Exception e) {
			Log.error("Failed to apply custom data to bag " + uuid + " for player " + player.getName());
			e.printStackTrace();
		}

		if(BagState.getState(bag) == BagState.USED) {
			if(preview.length == 0) {
				updatePDC(bag);
			}
			updateUsed(bag, Database.getBag(uuid), player);
		}else if (BagState.getState(bag) == BagState.NEW) {
			updateNew(bag, player);
		}
	}

	private static void updateNew(ItemStack bag, OfflinePlayer player) {
		ItemMeta meta = bag.getItemMeta();
		meta.setMaxStackSize(1);
		bag.setItemMeta(meta);

		List<Placeholder> placeholders = new ArrayList<>();

		ItemMeta bagMeta = bag.getItemMeta();

		List<String> lore = new ArrayList<>();
		for (String l : Lang.lang.getStringList("bag-lore")) {
			if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
		}
		if(PDC.has(bag, "lore")) {
			lore.clear();
			for (String l : PDC.getStringList(bag, "lore")) {
				if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
			}
		}
		if(PDC.has(bag, "size")) {
			placeholders.add(new Placeholder("%size%", PDC.getInteger(bag, "size")));
			placeholders.add(new Placeholder("%bag-size%", Lang.parse(Lang.get("bag-size"), placeholders, player)));
		}

		if(PDC.has(bag, "filter")) {
			placeholders.add(new Placeholder("%filter%", AutoPickup.getFilterDisplayname(PDC.getString(bag, "filter"))));
			placeholders.add(new Placeholder("%bag-auto-pickup%", Lang.parse(Lang.get("bag-auto-pickup"), placeholders, player)));
		}

		for(String line : Lang.lang.getStringList("bag-lore-add")) {
			if(line.contains("%bag-auto-pickup%")) {
				if(!PDC.has(bag, "filter")) continue;
				if(PDC.getString(bag, "filter").equalsIgnoreCase("null")) continue;
				lore.add(Lang.parse(line, placeholders, player));
			}
			if(line.contains("%bag-size%")) {
				lore.add(Lang.parse(line, placeholders, player));
			}
		}

		if(PDC.has(bag, "tooltip")) {
			if(Server.versionHigherOrEqualTo(Version.v1_21_3)) {
				bagMeta.setTooltipStyle(NamespacedKey.fromString(PDC.getString(bag, "tooltip")));
			}
		}

		bagMeta.setLore(lore);
		bag.setItemMeta(bagMeta);
	}

	/**
	 * Rebuilds metadata and lore for a persisted (used) bag.
	 *
	 * @param bag bag item
	 * @param data persisted bag data
	 * @param player player context for placeholder parsing
	 */
	public static void updateUsed(ItemStack bag, Bag data, OfflinePlayer player) {
		if(Server.versionHigherOrEqualTo(Version.v1_21)) {
			ItemUtils.SetMaxStackSize(bag, 1);
		}

		List<ItemStack> inventory = data.getContent();
		if(data.hasAutoSort()) {
			inventory = AutoSorter.sortInventory(inventory);
		}

		if(Main.config.getBool("auto-craft.enabled")) {
			if(data.hasAutoCraft()) {
				if(player != null && player.isOnline()) {
					AutoCraft.condenseInventory(data, player.getPlayer());
				}
			}
		}

		if(Main.plugins.getBool("mods.HavenBagsPreview.enabled")) {
			try {
				NBT.SetString(bag, "bag-preview-content", gson.toJson(new HavenBagsPreview(inventory)));
				NBT.SetString(bag, "bag-uuid", "yes");
				NBT.SetInt(bag, "bag-size", PDC.getInteger(bag, "size"));
			}catch(Exception e) {} // Moved away from NBT, but need it for the mod.
			PDC.setString(bag, "mod", gson.toJson(new HavenBagsPreview(inventory)));
		}

		List<Placeholder> placeholders = new ArrayList<>();

		ItemMeta bagMeta = bag.getItemMeta();

		List<ItemStack> cont = new ArrayList<>();
		List<String> items = new ArrayList<>();

		if(inventory != null) {
			if(!Lang.lang.getBool("bag-content-stack")) {
				for (int i = 0; i < inventory.size(); i++) {
					if (PDC.has(inventory.get(i), "locked")) continue;
					cont.add(inventory.get(i));
					if (inventory.get(i) != null && inventory.get(i).getType() != Material.AIR) {
						List<Placeholder> itemph = new ArrayList<>();
						String itemName = Main.translator.translate(itemName(inventory.get(i)));
						itemph.add(new Placeholder("%item%", itemName));
						itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));

						if (inventory.get(i).getAmount() != 1) {
							items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						} else {
							items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						}

						//if (inventory.get(i).hasItemMeta()) {
						//	if (inventory.get(i).getItemMeta().hasDisplayName()) {
						//		itemph.add(new Placeholder("%item%", inventory.get(i).getItemMeta().getDisplayName()));
						//		itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));
//
						//		if (inventory.get(i).getAmount() != 1) {
						//			items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						//		} else {
						//			items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						//		}
						//	} else if (Server.versionHigherOrEqualTo(Version.v1_20_5)) {
						//		if (ItemUtils.HasItemName(inventory.get(i))) {
						//			itemph.add(new Placeholder("%item%", ItemUtils.GetItemName(inventory.get(i))));
						//			itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));
//
						//			if (inventory.get(i).getAmount() != 1) {
						//				items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						//			} else {
						//				items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						//			}
						//		} else {
						//			itemph.add(new Placeholder("%item%", Main.translator.translate(inventory.get(i).getType().getTranslationKey())));
						//			itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));
//
						//			if (inventory.get(i).getAmount() != 1) {
						//				items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						//			} else {
						//				items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						//			}
						//		}
						//	} else {
						//		itemph.add(new Placeholder("%item%", Main.translator.translate(inventory.get(i).getType().getTranslationKey())));
						//		itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));
//
						//		if (inventory.get(i).getAmount() != 1) {
						//			items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						//		} else {
						//			items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						//		}
						//	}
						//} else {
						//	itemph.add(new Placeholder("%item%", Main.translator.translate(inventory.get(i).getType().getTranslationKey())));
						//	itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));
//
						//	if (inventory.get(i).getAmount() != 1) {
						//		items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
						//	} else {
						//		items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
						//	}
						//}
					}
				}
			}else{
				HashMap<String, Integer> itemMap = new HashMap<>();
                for (ItemStack item : inventory) {
                    if (PDC.has(item, "locked")) continue;
                    cont.add(item);
                    if (item == null || item.getType() == Material.AIR) continue;
					String key = Main.translator.translate(itemName(item));
					int amount = itemMap.getOrDefault(key, 0);
					amount += item.getAmount();
					itemMap.put(key, amount);

                    //if (item.hasItemMeta()) {
                    //    if (item.getItemMeta().hasDisplayName()) {
                    //        String key = item.getItemMeta().getDisplayName();
                    //        int amount = itemMap.getOrDefault(key, 0);
                    //        amount += item.getAmount();
                    //        itemMap.put(key, amount);
                    //    } else if (Server.versionHigherOrEqualTo(Version.v1_20_5)) {
                    //        if (ItemUtils.HasItemName(item)) {
                    //            String key = ItemUtils.GetItemName(item);
                    //            int amount = itemMap.getOrDefault(key, 0);
                    //            amount += item.getAmount();
                    //            itemMap.put(key, amount);
                    //        } else {
                    //            String key = Main.translator.translate(item.getType().getTranslationKey());
                    //            int amount = itemMap.getOrDefault(key, 0);
                    //            amount += item.getAmount();
                    //            itemMap.put(key, amount);
                    //        }
                    //    } else {
                    //        String key = Main.translator.translate(item.getType().getTranslationKey());
                    //        int amount = itemMap.getOrDefault(key, 0);
                    //        amount += item.getAmount();
                    //        itemMap.put(key, amount);
                    //    }
                    //} else {
                    //    String key = Main.translator.translate(item.getType().getTranslationKey());
                    //    int amount = itemMap.getOrDefault(key, 0);
                    //    amount += item.getAmount();
                    //    itemMap.put(key, amount);
                    //}
                }

                for(Entry<String, Integer> entry : itemMap.entrySet()) {
					List<Placeholder> ph = List.of(
							new Placeholder("%item%", entry.getKey()),
							new Placeholder("%amount%", entry.getValue())
					);
					items.add(
							entry.getValue() != 1 ?
									Lang.parse(
											Lang.get("bag-content-item-amount"), ph, player
									) :
									Lang.parse(
											Lang.get("bag-content-item"), ph, player
									)
					);
				}
			}
		}

		List<String> lore = new ArrayList<>();
		for (String l : Lang.lang.getStringList("bag-lore")) {
			if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
		}
		if(PDC.has(bag, "lore")) {
			lore.clear();
			for (String l : PDC.getStringList(bag, "lore")) {
				if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
			}
		}
		if(PDC.getBoolean(bag, "binding") == true) {
			placeholders.add(new Placeholder("%owner%", Bukkit.getOfflinePlayer(UUID.fromString(data.getOwner())).getName()));
			placeholders.add(new Placeholder("%bound-to%", Lang.parse(Lang.get("bound-to"), placeholders, player)));
		}
		if(PDC.has(bag, "size")) {
			placeholders.add(new Placeholder("%size%", PDC.getInteger(bag, "size")));
			placeholders.add(new Placeholder("%slots_used%", items.size()));
			placeholders.add(new Placeholder("%slots_free%", PDC.getInteger(bag, "size") - items.size()));
			placeholders.add(new Placeholder("%bag-size%", Lang.parse(Lang.get("bag-size"), placeholders, player)));
		}

		if(PDC.has(bag, "filter")) {
			placeholders.add(new Placeholder("%filter%", AutoPickup.getFilterDisplayname(PDC.getString(bag, "filter"))));
			placeholders.add(new Placeholder("%bag-auto-pickup%", Lang.parse(Lang.get("bag-auto-pickup"), placeholders, player)));
		}

		if(PDC.has(bag, "weight") && PDC.has(bag, "weight-limit") && Main.weight.getBool("enabled")) {
			placeholders.add(new Placeholder("%bar%", TextFeatures.createBarWeight(BagWeight.getWeight(bag), PDC.getDouble(bag, "weight-limit"), Main.weight.getInt("bar-length"))));
			placeholders.add(new Placeholder("%weight%", TextFeatures.limitDecimal(String.valueOf(BagWeight.getWeight(bag)),2)));
			placeholders.add(new Placeholder("%limit%", String.valueOf(PDC.getDouble(bag, "weight-limit").intValue())));
			placeholders.add(new Placeholder("%percent%", TextFeatures.limitDecimal(String.valueOf(Utils.Percent(BagWeight.getWeight(bag), PDC.getDouble(bag, "weight-limit"))), 2) + "%"));
			placeholders.add(new Placeholder("%bag-weight%", Lang.parse(Main.weight.getString("weight-lore"), placeholders, player)));
		}

		boolean hasTrust = false;
		if(!data.getTrusted().isEmpty()) {
			List<String> trust = data.getTrusted();
			String trusted = "";
			if(!trust.isEmpty()) {
				for(int i = 0; i < trust.size(); i++) {
					if(i != 0) {
						trusted = trusted + ", " + trust.get(i);
					}else {
						trusted = trust.get(i);
					}
				}
			}
			placeholders.add(new Placeholder("%trusted%", trusted));
			placeholders.add(new Placeholder("%bag-trusted%", Lang.parse(Lang.get("bag-trusted"), placeholders, player)));

			if(!Utils.IsStringNullOrEmpty(trusted)) hasTrust = true;
		}

		if(data.hasAutoSort()) {
			placeholders.add(new Placeholder("%sorting%", Lang.parse(Lang.get("bag-autosort-on"), placeholders, player)));
		}else {
			placeholders.add(new Placeholder("%sorting%", Lang.parse(Lang.get("bag-autosort-off"), placeholders, player)));
		}
		placeholders.add(new Placeholder("%bag-autosort%", Lang.parse(Lang.get("bag-autosort"), placeholders, player)));

		if(data.hasMagnet()) {
			placeholders.add(new Placeholder("%magnet%", Lang.parse(Lang.get("bag-magnet-on"), placeholders, player)));
		}else {
			placeholders.add(new Placeholder("%magnet%", Lang.parse(Lang.get("bag-magnet-off"), placeholders, player)));
		}
		placeholders.add(new Placeholder("%bag-magnet%", Lang.parse(Lang.get("bag-magnet"), placeholders, player)));

		if(data.hasRefill()) {
			placeholders.add(new Placeholder("%refill%", Lang.parse(Lang.get("bag-refill-on"), placeholders, player)));
		}else {
			placeholders.add(new Placeholder("%refill%", Lang.parse(Lang.get("bag-refill-off"), placeholders, player)));
		}
		placeholders.add(new Placeholder("%bag-refill%", Lang.parse(Lang.get("bag-refill"), placeholders, player)));

		if(data.getEffect() != null) {
			placeholders.add(new Placeholder("%effect%", Lang.parse(BagEffects.getEffectDisplayname(data.getEffect()), placeholders, player)));
		}
		placeholders.add(new Placeholder("%bag-effect%", Lang.parse(Lang.get("bag-effect"), placeholders, player)));

		if(data.hasAutoCraft()) {
			placeholders.add(new Placeholder("%crafting%", Lang.parse(Lang.get("bag-autocraft-on"), placeholders, player)));
		}else {
			placeholders.add(new Placeholder("%crafting%", Lang.parse(Lang.get("bag-autocraft-off"), placeholders, player)));
		}
		placeholders.add(new Placeholder("%bag-autocraft%", Lang.parse(Lang.get("bag-autocraft"), placeholders, player)));

		for(String line : Lang.lang.getStringList("bag-lore-add")) {
			if(line.contains("%bound-to%") && !PDC.getBoolean(bag, "binding")) continue;
			if(line.contains("%bag-effect%")) {
				if(Lang.lang.getBool("bag-effect-hide")) continue;
				if(data.getEffect() == null) continue;
				if(data.getEffect() != null && data.getEffect().equalsIgnoreCase("null")) continue;
			}
			if(line.contains("%bag-trusted%") && !hasTrust) continue;
			if(line.contains("%bag-auto-pickup%") && !PDC.has(bag, "filter")) continue;
			if(line.contains("%bag-weight%") && !Main.weight.getBool("enabled")) continue;
			if(line.contains("%bag-autosort%") && Lang.lang.getBool("bag-autosort-off-hide")) continue;
			if(line.contains("%bag-autocraft%") && Lang.lang.getBool("bag-autocraft-off-hide")) continue;
			if(line.contains("%bag-magnet%") && Lang.lang.getBool("bag-magnet-off-hide")) continue;
			if(line.contains("%bag-refill%") && Lang.lang.getBool("bag-refill-off-hide")) continue;
			lore.add(Lang.parse(line, placeholders, player));
		}

		for(int i = 0; i < lore.size(); i++) {
			if(lore.get(i).contains("%bag-weight%")) lore.remove(i);
		}

		if(!items.isEmpty() && Lang.lang.getBool("show-bag-content")) {
			lore.add(Lang.parse(Lang.get("bag-content-title"), player));
			for(int k = 0; k < items.size(); k++) {
				if(k < Lang.lang.getInt("bag-content-preview-size")) {
					lore.add("  " + items.get(k));
				}

			}
			if(items.size() > Lang.lang.getInt("bag-content-preview-size")) {
				lore.add(Lang.get("bag-content-and-more"));
			}
		}

		if(data.getTooltipStyle() != null) {
			if(!Utils.IsStringNullOrEmpty(data.getTooltipStyle())) {
				bagMeta.setTooltipStyle(NamespacedKey.fromString(data.getTooltipStyle()));
			}
		}else {
			if(Utils.IsStringNullOrEmpty(Main.config.getString("bag.tooltip-style"))) {
				bagMeta.setTooltipStyle(NamespacedKey.fromString(Main.config.getString("bag.tooltip-style")));
			}
		}
		if(PDC.has(bag, "tooltip")) {
			bagMeta.setTooltipStyle(NamespacedKey.fromString(PDC.getString(bag, "tooltip")));
		}

		if(bagMeta.hasTooltipStyle()) {
			if(bagMeta.getTooltipStyle().toString().equalsIgnoreCase("minecraft:null") || bagMeta.getTooltipStyle().toString().equalsIgnoreCase("minecraft:minecraft")) {
				if(Utils.IsStringNullOrEmpty(Main.config.getString("bag.tooltip-style"))) {
					bagMeta.setTooltipStyle(null);
					data.setTooltipStyle(null);
				}
				else {
					bagMeta.setTooltipStyle(NamespacedKey.fromString(Main.config.getString("bag.tooltip-style")));
					data.setTooltipStyle(Main.config.getString("bag.tooltip-style"));
				}
			}
		}

		bagMeta.setLore(lore);
		bag.setItemMeta(bagMeta);
		Log.debug("[HavenBags] Updated bag lore for " + data.getUuid() + " for player " + player.getName() + ". Lore:\n" + String.join("\n", lore));
	}

	/**
	 * Resolves a display-friendly item name.
	 *
	 * @param item item to name
	 * @return display name, custom item name, or translated material key
	 */
	public static String itemName(ItemStack item){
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

	/**
	 * Resolves the texture for a bag according to capacity thresholds.
	 *
	 * @param bag bag item
	 * @param content bag content snapshot
	 * @return matching Base64 texture value
	 */
	public static String capacityTexture(ItemStack bag, List<ItemStack> content) {
		double capacity = Database.getBag(getBagUUID(bag)).usedCapacity();
		//Log.Error(Main.plugin, capacity + "");
		Map<Double, String> map = new HashMap<>();
		for(Object entry : Main.config.getConfigurationSection("capacity-based-textures.textures").getKeys(false)) {
			Double key = Double.valueOf(entry.toString());
			String value = Main.config.getString("capacity-based-textures.textures." + entry);
			map.put(key, value);
		}
		// Sorting the map by keys in descending order
		Map<Double, String> sortedMap = map.entrySet()
				.stream()
				.sorted((e1, e2) -> e2.getKey().compareTo(e1.getKey())) // Descending order
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(oldValue, newValue) -> oldValue, // Handle duplicate keys
						LinkedHashMap::new // Maintain sorted order
				));

		for(Entry<Double, String> entry : sortedMap.entrySet()) {
			if(capacity >= entry.getKey()) {
				//Log.Error(Main.plugin, entry.getKey() + "");
				return entry.getValue();
			}
		}
		return HeadCreator.getTextureValue(bag);
	}

	/**
	 * Updates bag lore and metadata while retrying once if a transient exception occurs.
	 *
	 * @param bag bag item
	 * @param player player context
	 * @param preview optional preview mode flag
	 */
	public static void updateBagLore(ItemStack bag, Player player, boolean...preview) {
		try {
			updateBagItem(bag, player, preview);
		} catch (Exception e) {
			updateBagItem(bag, player, preview);
		}
	}

	/**
	 * Empties all non-locked contents from a bag into world drops near the player.
	 *
	 * @param bag bag item
	 * @param player player dropping the contents
	 */
	public static void emptyBag(ItemStack bag, Player player) {
		String uuid = PDC.getString(bag, "uuid");
		Log.debug("[HavenBags] " + "Attempting to initialize bag items");
		List<ItemStack> content = Database.getBag(uuid).getContent();

		Sound sound = new Sound(Main.config.getString("sound.close.key"),
				Main.config.getDouble("sound.close.volume"),
				Main.config.getDouble("sound.close.pitch"));
		sound.play(player);
		for(int i = 0; i < content.size(); i++) {
			try {
				if(PDC.has(content.get(i), "locked")) continue;
				Item dropped = player.getWorld().dropItem(player.getLocation(), content.get(i));
				dropped.setPickupDelay(100);
				content.set(i, null);
			} catch (Exception e) {}
		}
		Database.updateBag(uuid, content);
		updateBagItem(bag, player);
	}

	/**
	 * Checks whether a player can interact with a bag based on owner and bypass rules.
	 *
	 * @param bag bag item
	 * @param player player attempting access
	 * @return {@code true} when access is allowed
	 */
	public static boolean isOwner(ItemStack bag, Player player) {
		String owner = PDC.getString(bag, "owner");
		return owner.equalsIgnoreCase("ownerless") ||
				player.hasPermission("havenbags.bypass") ||
				owner.equalsIgnoreCase(Bukkit.getPlayer(player.getName()).getUniqueId().toString());
	}

	/**
	 * Checks whether a player inventory or linked ethereal bags contain any bag.
	 *
	 * @param player player to inspect
	 * @return {@code true} when any bag exists
	 */
	public static boolean inventoryContainsBag(Player player) {
		for(ItemStack item : player.getInventory().getContents()) {
			if(isBag(item)) return true;
		}
		return EtherealBags.hasBags(player.getUniqueId());
	}

	/**
	 * Builds a display item representing the configured base bag type.
	 *
	 * @return configured bag display item, or {@code null} for invalid config
	 */
	public static ItemStack getDisplayBagItem() {
		ItemStack bagItem;
		String bagTexture = Main.config.getString("bag.texture");

		if(Main.config.getString("bag.type.material").startsWith("nexo:")){
			String nexoId = Main.config.getString("bag.type.material").substring(5);
			return NexoItems.exists(nexoId) ? NexoItems.itemFromId(nexoId).build() : new ItemStack(Material.PLAYER_HEAD);
		}
		if(Main.config.getString("bag.type").equalsIgnoreCase("HEAD")){
			bagItem = HeadCreator.itemFromBase64(bagTexture);
		} else if(Main.config.getString("bag.type").equalsIgnoreCase("ITEM")) {
			bagItem = new ItemStack(Main.config.getMaterial("bag.material"));
		} else {
			Log.error(Lang.get("prefix") + "&cbag.type must be either HEAD or ITEM.");
			return null;
		}
		return bagItem;
	}



	/**
	 * Attempts to add an item stack to bag content respecting slot and stack limits.
	 *
	 * @param items bag content list
	 * @param inventorySlots maximum slot count
	 * @param itemToAdd item to insert
	 * @param player player for fallback drop location
	 * @return {@code true} when fully inserted
	 */
	public static boolean addItemToInventory(List<ItemStack> items, int inventorySlots, ItemStack itemToAdd, Player player) {
		Log.debug("[HavenBags] " + "Put item in bag?");

		items = removeAir(items);

		// Check if there is still space in the list for new items

		if (items.size() >= inventorySlots && allSlotsFull(items, itemToAdd)) {
			Log.debug("[HavenBags] " + "bag full!");
			return false; // The bag is full and item is dropped
		}

		boolean added = false;
		Log.debug("[HavenBags] " + "checking bag.");
		for (ItemStack stack : items) {
			if(stack == null) continue;
			if (stack.isSimilar(itemToAdd)) {
				int maxStackSize = stack.getMaxStackSize();
				int totalAmount = stack.getAmount() + itemToAdd.getAmount();

				if (totalAmount <= maxStackSize) {
					Log.debug("[HavenBags] " + "stack has space.");
					stack.setAmount(totalAmount); // Perfect fit or less
					return true;
				} else {
					Log.debug("[HavenBags] " + "stack overflow, adjusting.");
					stack.setAmount(maxStackSize); // Max out the stack
					itemToAdd.setAmount(totalAmount - maxStackSize); // Adjust remaining
					added = true; // Partially added
				}
			}
		}

		// Try to add remaining part of itemToAdd in a new slot if not all added
		if (!added || itemToAdd.getAmount() > 0) {
			if (items.size() < inventorySlots) {
				items.add(itemToAdd.clone());
				itemToAdd.setAmount(0);
				Log.debug("[HavenBags] " + "success.");
				return true; // New stack added successfully
			} else {
				Log.debug("[HavenBags] " + "no space.");
				dropItem(player.getLocation(), itemToAdd); // No space left, drop the remaining items
				return false;
			}
		}
		Log.debug("[HavenBags] " + "failed.");

		return true; // This line is theoretically unreachable
	}

	/**
	 * Attempts to add an item stack to an ethereal bag inventory.
	 *
	 * @param player owner of the ethereal bag
	 * @param bagId ethereal bag identifier
	 * @param itemToAdd item to insert
	 * @return map keyed by success flag with resulting content list
	 */
	public static HashMap<Boolean, List<ItemStack>> addItemToEtherealInventory(Player player, String bagId, ItemStack itemToAdd) {
		HashMap<Boolean, List<ItemStack>> result = new HashMap<>();
		Log.debug("[HavenBags] " + "Put item in bag? (ethereal)");

		List<ItemStack> items = EtherealBags.getBagContentsOrNull(player.getUniqueId(), bagId);

		// Check if there is still space in the list for new items

		if (EtherealBags.isBagFull(player.getUniqueId(), bagId)) {
			Log.debug("[HavenBags] " + "bag full!");
			result.put(false, items);
			return result;
		}

		Log.debug("[HavenBags] " + "checking bag.");
		for (ItemStack stack : items) {
			if(stack == null) continue;
			if (stack.isSimilar(itemToAdd)) {
				int maxStackSize = stack.getMaxStackSize();
				int totalAmount = stack.getAmount() + itemToAdd.getAmount();

				if (totalAmount <= maxStackSize) {
					Log.debug("[HavenBags] " + "stack has space.");
					stack.setAmount(totalAmount); // Perfect fit or less
					result.put(true, items);
					return result;
				} else {
					Log.debug("[HavenBags] " + "stack overflow, adjusting.");
					stack.setAmount(maxStackSize); // Max out the stack
					itemToAdd.setAmount(totalAmount - maxStackSize); // Adjust remaining
				}
			}
		}

		// Try to add remaining part of itemToAdd in a new slot if not all added
		if (itemToAdd.getAmount() > 0) {
			Log.debug("[HavenBags] " + "adding new stack.");
			int free = -1;
			for(int i = 0; i < items.size(); i++) {
				if(items.get(i) == null || items.get(i).getType() == Material.AIR) {
					free = i;
					break;
				}
			}
			if(free != -1) {
				items.set(free, itemToAdd.clone());
				itemToAdd.setAmount(0);
				Log.debug("[HavenBags] " + "success.");
				result.put(true, items);
				return result;
			}else {
				result.put(false, items);
				return result;
			}
		}
		Log.debug("[HavenBags] " + "failed.");
		result.put(false, items);
		return result;
	}

	private static boolean allSlotsFull(List<ItemStack> items, ItemStack add) {
		for (ItemStack item : items) {
			if(item.getAmount() == item.getMaxStackSize()) continue;
			if(item.isSimilar(add)) {
				return item.getMaxStackSize() < item.getAmount() + add.getAmount();
			}
		}
		return true; // All stacks are full
	}

	private static List<ItemStack> removeAir(List<ItemStack> items){
		Log.debug("[HavenBags] " + "removing air, if any.");
		for(int i = 0; i < items.size(); i++) {
			if(items.get(i) == null) {
				items.remove(i);
			}else {
				if(items.get(i).getType() == Material.AIR) items.remove(i);
			}
		}
		return items;
	}

	private static void dropItem(Location location, ItemStack itemStack) {
		location.getWorld().dropItemNaturally(location, itemStack);
	}

	/**
	 * Checks whether an item is blocked by bag-level or global blacklist rules.
	 *
	 * @param item item to check
	 * @param bagData optional bag context for per-bag blacklist/whitelist
	 * @return {@code true} when insertion should be blocked
	 */
	public static boolean isItemBlacklisted(ItemStack item, Bag... bagData) {
		if(item == null) return false;
		if(item.getType() == Material.AIR) return false;

		// Check bag's own blacklist
		if(bagData != null && bagData.length != 0) {
			Bag data = bagData[0];
			if(data.getBlacklist() != null && !data.getBlacklist().isEmpty()) {
				Log.debug("[HavenBags] " + "Checking bag's whitelist.");
				boolean whitelist = data.isWhitelist();
				if(whitelist) Log.debug("[HavenBags] " + "Treating blacklist as whitelist!");
				for(String entry : data.getBlacklist()) {
					Log.debug(entry);
					Material mat = null;
					int cmd = 0;
					if(entry.contains(":")) {
						mat = Material.valueOf(entry.split(":")[0]);
						cmd = Integer.parseInt(entry.split(":")[1]);
					}else if(entry.contains("-")) {
						mat = Material.valueOf(entry.split("-")[0]);
						cmd = Integer.parseInt(entry.split("-")[1]);
					}
					else {
						mat = Material.valueOf(entry);
					}
					if(item.getType() == mat) {
						Log.debug("[HavenBags] " + "Material blacklisted!");
						return !whitelist;
					}
					if(item.hasItemMeta()) {
						if(item.getItemMeta().hasCustomModelData()) {
							if(cmd == item.getItemMeta().getCustomModelData()) {
								Log.debug("[HavenBags] " + "CustomModelData blacklisted!");
								return !whitelist;
							}
						}
					}
				}
				if(whitelist) return true; // If using as whitelist, and not found, return true
				if(data.isIngoreGlobalBlacklist()) return false; // If ignoring global blacklist, return false
			}
		}


		Config blacklist = Main.blacklist;
		if(!blacklist.getBool("enabled")) {
			return false;
		}
		boolean whitelist = blacklist.getBool("use-as-whitelist");
		if(item.getType() == Material.AIR) return false;
		if(whitelist) Log.debug("[HavenBags] " + "Treating blacklist as whitelist!");
		Log.debug("[HavenBags] " + "Is item blacklisted?");
		List<Material> materials = new ArrayList<>();
		List<String> names = blacklist.getStringList("blacklist.displayname");
		List<Integer> cmd = blacklist.getIntList("blacklist.custommodeldata");
		List<BlacklistNBT> nbt = new ArrayList<>();

		for(String mat : blacklist.getStringList("blacklist.materials")) {
			//Log.Debug(Main.plugin, "Blacklisted Material: " + mat);	
			materials.add(Material.valueOf(mat));
		}

		for(String n : blacklist.getStringList("blacklist.nbt")) {
			String[] split = n.split(":");
			if(split.length != 1) {
				//Log.Debug(Main.plugin, "Blacklisted NBT key: " + split[0]);
				//Log.Debug(Main.plugin, "Blacklisted NBT value: " + split[1]);
				nbt.add(new BlacklistNBT(split[0], split[1]));
			}else {
				//Log.Debug(Main.plugin, "Blacklisted NBT key: " + split[0]);
				//Log.Debug(Main.plugin, "Blacklisted NBT value: " + "null");
				nbt.add(new BlacklistNBT(split[0], null));
			}
		}

		if(materials.contains(item.getType())) {
			Log.debug("[HavenBags] " + "Material blacklisted!");
			return !whitelist;
		}

		if(item.hasItemMeta()) {
			for(String name : names) {
				if(name.equalsIgnoreCase(Lang.removeColorFormatting(item.getItemMeta().getDisplayName()))) {
					Log.debug("[HavenBags] " + "Name blacklisted!");
					return !whitelist;
				}
			}

			for(Integer c : cmd) {
				if(item.getItemMeta().hasCustomModelData()) {
					if(c == item.getItemMeta().getCustomModelData()) {
						Log.debug("[HavenBags] " + "CustomModelData blacklisted!");
						return !whitelist;
					}
				}
			}
		}

		for(BlacklistNBT nk : nbt) {
			if(PDC.has(item, nk.key)) {
				Log.debug("[HavenBags] " + "NBT blacklisted!");
				return !whitelist;
			}
		}

		return whitelist;
	}

	/**
	 * Checks whether a player can carry another bag under the configured hard limit.
	 *
	 * @param player player to evaluate
	 * @return {@code true} when below carry cap
	 */
	public static boolean canCarryMoreBags(Player player) {
		int max = Main.config.getInt("bags-carry-max");
		int invBags = 0;

		for(ItemStack item : player.getInventory().getContents()) {
			if(isBag(item)) invBags++;
		}

		return invBags < max;
	}

	/**
	 * Creates a skin token item for texture, item-model, or custom-model-data skins.
	 *
	 * @param value token payload value
	 * @param type skin token type
	 * @return generated token item
	 */
	public static ItemStack createSkinToken(String value, TokenType type) {
		String name = Main.config.getString("token.skin.displayname");
		String material = Main.config.getString("token.skin.material");
		int cmd = Main.config.getInt("token.skin.custommodeldata");
		String itemModel = Main.config.getString("token.skin.itemmodel");
		boolean useTokenSkin = Main.config.getBool("token.skin.use-token-skin");
		String skin = null;
		List<String> lore = Main.config.getStringList("token.skin.lore");
		List<Placeholder> ph = new ArrayList<>();
		boolean isBase64 = (long) value.length() > 30;
		if(!isBase64) {
			skin = Main.textures.getString(String.format("textures.%s", value));
		}
		if(type == TokenType.ItemModel &&
				Main.textures.hasKey(String.format("itemmodels.%s", value))) {
			skin = Main.textures.getString(String.format("itemmodels.%s", value));
		}
		//Log.Info(Main.plugin, "Creating skin token with value: " + value + " and resolved skin: " + skin);

		//ItemStack item = new ItemStack(material);
		ItemStack item = material.startsWith("nexo:") ?
				NexoItems.itemFromId(material.replace("nexo:", "")).build() :
				material.startsWith("oraxen:") ?
						OraxenItems.getItemById(material.replace("oraxen:", "")).build() :
						material.startsWith("craftengine:") ?
								CraftEngineItems.byId(material.replace("craftengine:", "")).buildBukkitItem() :
								new ItemStack(Material.valueOf(material.toUpperCase()));

		// Set this first to give the item ItemMeta
		PDC.setString(item, "token-skin", skin != null ? skin : value);
		PDC.setString(item, "token-type", type.toString());
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(Lang.parse(name, ph));
		if(useTokenSkin) {
			if (cmd > 0) {
				meta.setCustomModelData(cmd);
			} else {
				try {
					meta.setCustomModelData(Integer.valueOf(value));
				} catch (Exception e) {
					try {
						meta.setItemModel(NamespacedKey.fromString(value));
					} catch (Exception E) {
					}
				}
			}

			if(!Utils.IsStringNullOrEmpty(skin)) {
				meta.setItemModel(NamespacedKey.fromString(skin));
			}
		}else{
			if (cmd > 0) {
				meta.setCustomModelData(cmd);
			} else {
				try {
					meta.setCustomModelData(Integer.valueOf(value));
				} catch (Exception e) {
					try {
						ItemUtils.SetItemModel(item, itemModel);
					} catch (Exception E) {
					}
				}
			}

			if(!Utils.IsStringNullOrEmpty(itemModel)) {
				meta.setItemModel(NamespacedKey.fromString(itemModel));
			}
		}
		List<String> l = new ArrayList<>();
		for (String line : lore) {
			if(!Utils.IsStringNullOrEmpty(line)) {
				l.add(Lang.parse(line.replace("%skin%", isBase64 ? "" : value), null));
			}
		}
		meta.setLore(l);
		item.setItemMeta(meta);

		if(Material.valueOf(material.toUpperCase()) == Material.PLAYER_HEAD &&
				type == TokenType.Texture && (isBase64 || skin != null)) {
			HeadCreator.setTextureValue(item, skin != null ? skin : value);
		}

		return item;
	}

	/**
	 * Creates an effect token item.
	 *
	 * @param value effect identifier
	 * @return generated token item
	 */
	public static ItemStack createEffectToken(String value) {
		String name = Main.config.getString("token.effect.displayname");
		String material = Main.config.getString("token.effect.material");
		int cmd = Main.config.getInt("token.effect.custommodeldata");
		List<String> lore = Main.config.getStringList("token.effect.lore");
		String skin = Main.config.getString("token.effect.texture");
		String itemModel = Main.config.getString("token.effect.itemmodel");
		List<Placeholder> ph = new ArrayList<>();
		ph.add(new Placeholder("%effect%", BagEffects.getEffectDisplayname(value)));

		//ItemStack item = new ItemStack(material);
		ItemStack item = material.startsWith("nexo:") ?
				NexoItems.itemFromId(material.replace("nexo:", "")).build() :
				material.startsWith("oraxen:") ?
						OraxenItems.getItemById(material.replace("oraxen:", "")).build() :
						material.startsWith("craftengine:") ?
								CraftEngineItems.byId(material.replace("craftengine:", "")).buildBukkitItem() :
								new ItemStack(Material.valueOf(material.toUpperCase()));
		// Set this first to give the item ItemMeta
		PDC.setString(item, "token-effect", value);
		PDC.setString(item, "token-type", TokenType.Effect.toString());
		ItemMeta meta = item.getItemMeta();
		meta.setDisplayName(Lang.parse(name, ph));
		if(cmd > 0) {
			meta.setCustomModelData(cmd);
		}
		List<String> l = new ArrayList<>();
		for (String line : lore) {
			if(!Utils.IsStringNullOrEmpty(line)) {
				l.add(Lang.parse(line, ph));
			}
		}
		meta.setLore(l);
		if(!Utils.IsStringNullOrEmpty(itemModel)) {
			meta.setItemModel(NamespacedKey.fromString(itemModel));
		}
		item.setItemMeta(meta);

		if(Material.valueOf(material.toUpperCase()) == Material.PLAYER_HEAD) {
			if(Base64Validator.isValidBase64(skin)) {
				HeadCreator.setTextureValue(item, skin);
			}else {
				Log.error("token.effect.texture is not a valid base64 skin.");
			}
		}

		return item;
	}

	/**
	 * Collects USED bag items in a player's inventory as lightweight bag snapshots.
	 *
	 * @param player player to inspect
	 * @return list of bag snapshots
	 */
	public static List<BagSimple> getBagsDataInInventory(Player player) {
		List<BagSimple> bags = new ArrayList<>();
		//Log.Debug(Main.plugin, "[DI-156-1] " + "Checking for bags.");
		for(ItemStack i : player.getInventory().getContents()) {
			if(HavenBags.isBag(i) && BagState.getState(i) == BagState.USED) {
				bags.add(new BagSimple(i, HavenBags.loadBagContentFromServer(i)));
			}
		}
		return bags;
	}

	/**
	 * Collects persisted bag data for USED bag items in a player's inventory.
	 *
	 * @param player player to inspect
	 * @return list of bag data models
	 */
	public static List<Bag> getBagsInInventory(Player player) {
		List<Bag> bags = new ArrayList<>();
		for(ItemStack i : player.getInventory().getContents()) {
			if(HavenBags.isBag(i) && BagState.getState(i) == BagState.USED) {
				bags.add(Database.getBag(HavenBags.getBagUUID(i)));
			}
		}
		return bags;
	}

	/**
	 * Counts all bag items currently in a player's inventory.
	 *
	 * @param player player to inspect
	 * @return bag item count
	 */
	public static int getAmountBagsInInventory(Player player) {
		int bags = 0;
		for(ItemStack i : player.getInventory().getContents()) {
			if(HavenBags.isBag(i)) {
				bags++;
			}
		}
		return bags;
	}

	/**
	 * Counts bag items in inventory that contribute toward carry-limit checks.
	 *
	 * @param player player to inspect
	 * @return carry-limit bag count
	 */
	public static int getBagsInInventoryCarryLimit(Player player) {
		int bags = 0;
		for(ItemStack i : player.getInventory().getContents()) {
			if(HavenBags.isBag(i)) {
				if(PDC.has(i, "climit") && PDC.getBoolean(i, "climit")) {
					continue;
				}
				bags++;
			}
		}
		return bags;
	}

	/**
	 * Counts total amount of a material across a list of item stacks.
	 *
	 * @param items item stacks to scan
	 * @param material material to count
	 * @return total amount across matching stacks
	 */
	public static int countItems(List<ItemStack> items, Material material) {
		int count = 0;
		for (ItemStack item : items) {
			if (item != null && item.getType() == material) {
				count += item.getAmount();
			}
		}
		return count;
	}

	/**
	 * Computes total bag-slot capacity from all USED bags in player inventory.
	 *
	 * @param player player to inspect
	 * @return sum of slot capacities
	 */
	public static int getBagSlotsInInventory(Player player) {
		int count = 0;

		for(BagSimple bag : HavenBags.getBagsDataInInventory(player)) {
			count += Database.getBag(HavenBags.getBagUUID(bag.item)).getSize();
		}

		return count;
	}

	/**
	 * Checks whether inventory contains any bag the player does not own or trust.
	 *
	 * @param player player to inspect
	 * @return {@code true} when at least one bag is not accessible to the player
	 */
	public static boolean hasOthersBag(Player player) {
		boolean access = false;
		String uuid = player.getUniqueId().toString();
		for(BagSimple bag : HavenBags.getBagsDataInInventory(player)) {
			if(Database.getBag(HavenBags.getBagUUID(bag.item)).getOwner().equalsIgnoreCase(uuid)) access = true;
			for(String trusted : Database.getBag(HavenBags.getBagUUID(bag.item)).getTrusted()) {
				if (trusted.equalsIgnoreCase(uuid)) {
					access = true;
					break;
				}
			}
			if(player.hasPermission("havenbags.bypass")) access = true;
		}

		return !access;
	}

	/**
	 * Rounds an inventory size upward to the nearest supported multiple of nine.
	 *
	 * @param size requested size
	 * @return nearest supported size between 9 and 54
	 */
	public static Integer findClosestNine(Integer size) {
		if(size <= 9) return 9;
		if(size <= 18) return 18;
		if(size <= 27) return 27;
		if(size <= 36) return 36;
		if(size <= 45) return 45;
		if(size <= 54) return 54;
		return 54;
	}

	/**
	 * Checks whether a slot size is divisible by nine.
	 *
	 * @param size slot count
	 * @return {@code true} when divisible by nine
	 */
	public static boolean isPowerOfNine(int size) {
		return size % 9 == 0;
	}
}
