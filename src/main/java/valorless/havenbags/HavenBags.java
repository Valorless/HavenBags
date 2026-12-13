package valorless.havenbags;

import java.util.*;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import com.nexomc.nexo.api.NexoItems;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.BlacklistNBT;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;
import valorless.havenbags.config.Config;
import valorless.havenbags.utils.HeadCreator;

/**
 * Core static utility facade for HavenBags item, bag-data, and token operations.
 */
public class HavenBags {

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
		return Database.getBag(ItemFactory.getBagUUID(bag)).getContent();
	}

	/**
	 * Resolves the texture for a bag according to capacity thresholds.
	 *
	 * @param bag bag item
	 * @param content bag content snapshot
	 * @return matching Base64 texture value
	 */
	public static String capacityTexture(ItemStack bag, List<ItemStack> content) {
		double capacity = Database.getBag(ItemFactory.getBagUUID(bag)).usedCapacity();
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
		ItemFactory.updateBagItem(bag, player);
	}

	/**
	 * Checks whether a player inventory or linked ethereal bags contain any bag.
	 *
	 * @param player player to inspect
	 * @return {@code true} when any bag exists
	 */
	public static boolean inventoryContainsBag(Player player) {
		for(ItemStack item : player.getInventory().getContents()) {
			if(ItemFactory.isBag(item)) return true;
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
			if(ItemFactory.isBag(item)) invBags++;
		}

		return invBags < max;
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
			if(ItemFactory.isBag(i) && BagState.getState(i) == BagState.USED) {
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
			if(ItemFactory.isBag(i) && BagState.getState(i) == BagState.USED) {
				bags.add(Database.getBag(ItemFactory.getBagUUID(i)));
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
			if(ItemFactory.isBag(i)) {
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
			if(ItemFactory.isBag(i)) {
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
			count += Database.getBag(ItemFactory.getBagUUID(bag.item)).getSize();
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
			if(Database.getBag(ItemFactory.getBagUUID(bag.item)).getOwner().equalsIgnoreCase(uuid)) access = true;
			for(String trusted : Database.getBag(ItemFactory.getBagUUID(bag.item)).getTrusted()) {
				if (trusted.equalsIgnoreCase(uuid)) {
					access = true;
					break;
				}
			}
			if(player.hasPermission("havenbags.bypass")) access = true;
		}

		return !access;
	}

}
