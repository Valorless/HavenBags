package valorless.havenbags.features.bag;

import java.util.*;

import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import org.bukkit.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;

import dev.lone.itemsadder.api.CustomStack;
import net.md_5.bungee.api.ChatMessageType;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.datamodels.*;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.features.BagWeight;
import valorless.havenbags.hooks.CraftEngineHook;
import valorless.havenbags.hooks.ItemsAdderHook;
import valorless.havenbags.hooks.NexoHook;
import valorless.havenbags.hooks.OraxenHook;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.TextFeatures;
import valorless.havenbags.logging.Log;
import valorless.havenbags.config.Config;
import valorless.valorlessutils.tags.TagType;
import valorless.valorlessutils.tags.Tags;
import valorless.valorlessutils.utils.Utils;

//@SuppressWarnings("deprecation")
/**
 * Automatic pickup feature that routes dropped items into eligible HavenBags.
 *
 * <p>Supports filter-based matching, plugin custom-item identifiers, and
 * optional inventory scanning hooks.</p>
 */
public class AutoPickup implements Listener {

	private static boolean enabled = false;

	/**
	 * Filter configuration file accessor.
	 */
	public static Config filter;

	private static final List<Filter> filters = new ArrayList<>();
	/** A list of filters without generated filters for specific items, used for the GUI, to prevent lag when opening and bloating the GUI. */
	private static final List<Filter> noGenFilters = new ArrayList<>();

	private static final List<CustomItemTag> customItemTags = new ArrayList<>();

	/**
	 * Creates an AutoPickup listener.
	 */
	public AutoPickup() {
	}

	/**
	 * Registers listener/timer behavior for automatic pickup.
	 */
	public static void init() {
		Log.debug("Registering AutoPickup");
		Main.registerListener(new AutoPickup());

		if(!Main.config.getBool("auto-pickup.enabled")) return;
		enabled = true;
		int ticks = 10;
		Main.runTaskTimer(() -> {
					for (Player player : Bukkit.getOnlinePlayers()) {
						if (player.getInventory().firstEmpty() != -1) continue; // Inventory isn't full
						for (Entity entity : player.getNearbyEntities(1, 1, 1)) {
							if (!(entity instanceof Item dropped)) continue;
							if (dropped.isDead() || !dropped.isValid()) continue;
							if (dropped.getOwner() != null && dropped.getOwner() != player.getUniqueId()) continue;
							if (dropped.getPickupDelay() > 0) continue;

							if(!HavenBags.inventoryContainsBag(player)) continue;
							ItemStack item = dropped.getItemStack();

							Log.debug("[AutoPickup] " + item.getType().toString());
							boolean cancel = putItemInBag(item, player);
							Log.debug("[AutoPickup] " + "Cancelled: " + cancel);
							if(cancel) {
								pickupParticles(player, dropped.getLocation(), item);
								dropped.remove();
								return;
							}
						}
					}
				},
				ticks, ticks);
	}

	/**
	 * Rebuilds filter/tag caches from filter configuration.
	 */
	public static void initiate() {
		if(!Main.config.getBool("auto-pickup.enabled")) return;
		filters.clear();
		noGenFilters.clear();
		customItemTags.clear();
		long startTime1 = System.currentTimeMillis();
		Log.info("Creating CustomItemTags..");
		for(String tag : filter.getConfigurationSection("custom-item-tags").getKeys(false)) {
			List<String> items = new ArrayList<>();
			for(String item : filter.getStringList(String.format("custom-item-tags.%s", tag))) {
				if(item.startsWith("#")) {
					List<Material> materials = getTagItems(item.substring(1)); // remove # and get materials.
					if(materials.isEmpty()){
						Log.error(String.format("[Filters] Tag '%s' couldnt be found, skipping.", item));
						continue;
					}
					for(Material material : materials){
						items.add(material.toString());
					}
				}else{
					items.add(item);
				}
			}
			customItemTags.add(new CustomItemTag("#" + tag, items));
			Log.debug("[AutoPickup] " + "CustomItemTag: " + tag + items.toString());
		}
		long endTime1 = System.currentTimeMillis();
		long duration1 = endTime1 - startTime1;
		Log.info(String.format("Loaded %s CustomItemTags. %sms", filter.getConfigurationSection("custom-item-tags").getKeys(false).size(), duration1));
		//Object[] f = filter.getConfigurationSection("filters").getKeys(false).toArray();
		Log.debug("[AutoPickup] " + "Filters: " + filter.getConfigurationSection("filters").getKeys(false).size());
		for(String key : filter.getConfigurationSection("filters").getKeys(false)) {
			List<String> items = new ArrayList<>();
			for(String item : filter.getStringList(String.format("filters.%s.items", key))){
				if(item.startsWith("#")){ // item tag
					if(customItemTags.stream().anyMatch(t -> t.tag.equalsIgnoreCase(item))){
						CustomItemTag customTag = customItemTags.stream().filter(t -> t.tag.equalsIgnoreCase(item)).findFirst().get();
						items.addAll(customTag.items);
						continue;
					}
					List<Material> materials = getTagItems(item.substring(1)); // remove # and get materials.
					if(materials.isEmpty()){
						Log.error(String.format("[Filters] Tag '%s' couldnt be found, skipping.", item));
						continue;
					}
					for(Material material : materials){
						items.add(material.toString());
					}
				}
				else items.add(item);
			}
			Filter entry = new Filter(
					key,
					filter.getString(String.format("filters.%s.displayname", key)),
					items
			);
			if(filter.hasKey(String.format("filters.%s.gui.show", key))){
				entry.guiShow = filter.getBool(String.format("filters.%s.gui.show", key));
			}
			if(filter.hasKey(String.format("filters.%s.gui.icon", key))){
				entry.guiIcon = filter.getString(String.format("filters.%s.gui.icon", key));
			}
			if(filter.hasKey(String.format("filters.%s.gui.lore", key))){
				entry.guiLore = filter.getStringList(String.format("filters.%s.gui.lore", key));
			}
			if(filter.hasKey(String.format("filters.%s.gui.line-format", key))){
				entry.lineFormat = filter.getString(String.format("filters.%s.gui.line-format", key));
			}
			if(filter.hasKey(String.format("filters.%s.gui.lore-limit", key))){
				entry.loreLimit = filter.getInt(String.format("filters.%s.gui.lore-limit", key));
			}
			if(filter.hasKey(String.format("filters.%s.gui.and-more", key))){
				entry.andMore = filter.getString(String.format("filters.%s.gui.and-more", key));
			}
			if(filter.hasKey(String.format("filters.%s.permission.node", key))){
				entry.permissionNode = filter.getString(String.format("filters.%s.permission.node", key));
			}
			if(filter.hasKey(String.format("filters.%s.permission.apply", key))){
				entry.permissionApply = filter.getBool(String.format("filters.%s.permission.apply", key));
			}
			if(filter.hasKey(String.format("filters.%s.permission.use", key))){
				entry.permissionUse = filter.getBool(String.format("filters.%s.permission.use", key));
			}
			filters.add(entry);
			noGenFilters.add(entry);

			Log.debug("[AutoPickup] " + "Filter: " + key);
		}

		try {
			if(filter.getBool("allow-specific")) {
				long startTime2 = System.currentTimeMillis();
				Log.info("Creating filters..");
				int i = 0;
				List<Material> validMaterials = Arrays.stream(Material.values())
						.filter(Material::isItem)
						.toList();
				for(Material mat : validMaterials) {
					List<String> thisMat = new ArrayList<>();
					thisMat.add(mat.toString());
					try {
						filters.add(new Filter(Main.translator.translate(
								mat.getTranslationKey()).toLowerCase().replace(" ", "_"),
								Main.translator.translate(mat.getTranslationKey()), thisMat));
						i++;
					}catch(Exception e) {
						Log.error(String.format("Failed to translate '%s'.", mat.getTranslationKey()));
						//e.printStackTrace();
					}
				}
				long endTime2 = System.currentTimeMillis();
				long duration2 = endTime2 - startTime2;
				Log.info(String.format("Created %s filters. %sms", i, duration2));
			}
		}catch(Exception e) {
			Log.error("Something went wrong creating filters for specific items:");
			e.printStackTrace();
		}
	}

	/**
	 * Returns all loaded filters, including generated per-material filters.
	 *
	 * @return complete filter list
	 */
	public static List<Filter> getFilters(){
		return filters;
	}

	/**
	 * Returns filters excluding auto-generated per-item entries.
	 *
	 * <p>Used by GUIs to avoid lag and excessive option lists.</p>
	 *
	 * @return list of non-generated filters used for display/editing
	 */
	public static List<Filter> getNoGenFilters(){
		return noGenFilters;
	}

	/**
	 * Returns filter keys visible to a specific player based on permission rules.
	 *
	 * @param player player to evaluate permissions for; may be {@code null}
	 * @return list of filter keys allowed for the player context
	 */
	public static List<String> getFilterNames(Player player){
		List<String> filternames = new ArrayList<String>();
		for(Filter filter : filters) {
			if(filter.permissionNode != null && player != null) {
				if(!player.hasPermission("havenbags.bypass")) {
					if(!filter.permissionNode.equalsIgnoreCase("none")) {
						if(filter.permissionApply) {
							if(!player.hasPermission(filter.permissionNode)) continue;
						}else {
							continue;
						}
					}
				}
			}
			filternames.add(filter.key);
		}
		return filternames;
	}

	/**
	 * Triggers delayed inventory sweep after block-break pickup scenarios.
	 *
	 * @param event block break event
	 */
	@EventHandler
	public void onBlockBreak(BlockBreakEvent event) {
		if(Main.config.getBool("auto-pickup.inventory.enabled")) {
			if(Main.config.getBool("auto-pickup.inventory.events.onBlockBreak")) {
				Main.scheduleSyncDelayedTask(() -> fromInventory(event.getPlayer()), 5L);
			}
		}
	}

	/**
	 * Attempts to redirect picked-up arrows/items into bags.
	 *
	 * @param event arrow pickup event
	 */
	@EventHandler
	public void onArrowPickup(PlayerPickupArrowEvent event) {
		Player player = event.getPlayer();
		ItemStack item = event.getItem().getItemStack();
		if(event.getItem().getOwner() != null) {
			if(event.getItem().getOwner() != player.getUniqueId()) return;
		}
		Log.debug("[AutoPickup] " + "AutoPickupArrow");
		List<String> blacklist = Main.config.getStringList("blacklist");
		if(blacklist != null) {
			if(!blacklist.isEmpty()) {
				Log.debug("[DI-150] " + "Player World: " + player.getWorld().getName());
				for(String world : blacklist) {
					Log.debug("[DI-151] " + "Blacklist: " + world);
					if(player.getWorld().getName().equalsIgnoreCase(world)) return;
				}
			}
		}
		if(!HavenBags.inventoryContainsBag(player)) return;
		if(ItemFactory.isBag(item)) return;
		Log.debug("[AutoPickup] " + item.getType().toString());
		boolean cancel = putItemInBag(item, player);
		Log.debug("[AutoPickup] " + "Cancelled: " + cancel);
		if(cancel) {
			event.setCancelled(true);
			int count = 10;
			double force = 0.1;
			try {
				player.spawnParticle(Particle.BLOCK, event.getItem().getLocation(), count, 0, 0.1, 0, force, item.getType().createBlockData());
			} catch (Exception e) {
				player.spawnParticle(Particle.ITEM, event.getItem().getLocation(), count, 0, 0.1, 0, force, item);
			}
			player.spawnParticle(Particle.SMOKE, event.getItem().getLocation(), 5, 0, 0.1, 0, 0.02);
			event.getArrow().remove();
			event.getItem().remove();
		}

		if(Main.config.getBool("auto-pickup.inventory.enabled")) {
			if(Main.config.getBool("auto-pickup.inventory.events.onItemPickup")) {
				Main.scheduleSyncDelayedTask(() -> fromInventory(player), 5L);
			}
		}
	}

	/**
	 * Attempts to redirect dropped-item pickups into bags for players.
	 *
	 * @param event entity pickup event
	 */
	@EventHandler
	public void onEntityPickupItem(EntityPickupItemEvent event) {
		if(!enabled) return;
		if(event.getEntityType() != EntityType.PLAYER) return;
		Player player = (Player)event.getEntity();
		if(event.getItem().getOwner() != null) {
			if(event.getItem().getOwner() != player.getUniqueId()) return;
		}

		if(!HavenBags.inventoryContainsBag(player)) return;
		ItemStack item = event.getItem().getItemStack();

		Log.debug("[AutoPickup] " + item.getType().toString());
		boolean cancel = putItemInBag(item, player);
		Log.debug("[AutoPickup] " + "Cancelled: " + cancel);
		if(cancel) {
			event.setCancelled(true);
			pickupParticles(player, event.getItem().getLocation(), item);
			event.getItem().remove();
		}

		if(Main.config.getBool("auto-pickup.inventory.enabled")) {
			if(Main.config.getBool("auto-pickup.inventory.events.onItemPickup")) {
				Main.scheduleSyncDelayedTask(() -> fromInventory(player), 5L);
			}
		}
	}
	
	/*
	boolean PutItemInBag(ItemStack item, Player player){
		Log.debug("PutItemInBag?");
		
		if(ItemFilter(item) == null) {
			Log.debug("false");
			return false;
		}
	
		List<Bag> bags = new ArrayList<Bag>();
		Log.debug("Checking for bags.");
		for(ItemStack i : player.getInventory().getContents()) {
			//Log.debug(HavenBags.BagState(i).toString());
			if(HavenBags.IsBag(i) && HavenBags.BagState(i) == HavenBags.BagState.Used) { 
				if(PDC.Has(i, "bag-filter")) {
					bags.add(new Bag(i, HavenBags.LoadBagContentFromServer(i, null)));
				}
			}
		}
		Log.debug("bags:" + bags.size());
		Log.debug("Checking bag filters.");
		for(Bag bag : bags) {
			Log.debug("bag: " + PDC.GetString(bag.item, "bag-uuid"));
			boolean c = false;
			for(Filter f : filters) {
				//Log.debug("Filter: " + f.name);
				//Log.debug("Bag Filter: " + PDC.GetString(bag.item, "bag-filter"));
				if(f.name.equalsIgnoreCase(PDC.GetString(bag.item, "bag-filter"))) {
					c = true;
					break;
				}
			}
			Log.debug("Filter " + c);
			if(!c) {
				Log.debug("No filters, skipping.");
				continue;
			}
			
			if(!IsItemInFilter(PDC.GetString(bag.item, "bag-filter"), item)) {
				Log.debug("Item " + item.getType().toString() + " is not in the filter. Skipping.");
				continue;
			}
			

	    	List<Placeholder> placeholders = new ArrayList<Placeholder>();
	        if(PDC.Has(bag.item, "bag-weight") && PDC.Has(bag.item, "bag-weight-limit") && Main.weight.GetBool("enabled")) {
	        	placeholders.add(new Placeholder("%bar%", TextFeatures.CreateBarWeight(HavenBags.GetWeight(bag.item), PDC.GetDouble(bag.item, "bag-weight-limit"), Main.weight.GetInt("bar-length"))));
	        	placeholders.add(new Placeholder("%weight%", TextFeatures.LimitDecimal(String.valueOf(HavenBags.GetWeight(bag.item)),2)));
	        	placeholders.add(new Placeholder("%limit%", String.valueOf(PDC.GetDouble(bag.item, "bag-weight-limit").intValue())));
	        	placeholders.add(new Placeholder("%percent%", TextFeatures.LimitDecimal(String.valueOf(Utils.Percent(HavenBags.GetWeight(bag.item), PDC.GetDouble(bag.item, "bag-weight-limit"))), 2) + "%"));
	        	placeholders.add(new Placeholder("%bag-weight%", Lang.Parse(Main.weight.GetString("weight-lore"), placeholders, player)));
	        }
			
			
			int maxContent = PDC.GetInt(bag.item, "bag-size");
			Log.debug("cont:" + bag.content.size());
			int contSize = 0;
//			for(int i = 0; i < bag.content.size(); i++) {
//				if(bag.content.get(i) == null) {
//					bag.content.remove(i);
//					continue;
//				}
//				if(bag.content.get(i).getType() != Material.AIR) {
//					contSize++;
//				}
//			}
			Log.debug("Checking bag content.");
			for(ItemStack i : bag.content) {
				try {
					if(i.getType() != Material.AIR) {
						contSize++;
					}
				} catch (Exception e) {
					continue;
				}
			}
			
			if(HavenBags.CanCarry(item, bag.item) == false) return false;
			
			Log.debug("contsize:" + contSize);
			Log.debug("size:" + maxContent);
			if(Contains(bag.content, item)) {
				Log.debug("Contains");
				for(ItemStack i : bag.content) {
					if(i == null) continue;
					if(i.getAmount() == i.getMaxStackSize()) continue;
					if(StackHasSpace(i, item)) {
						Log.debug("stack Has Space");
						if(item.getType().equals(i.getType())){
							if(i.getAmount() != i.getMaxStackSize()) {
								i.setAmount(i.getAmount() + item.getAmount());
								Log.debug(bag.content.toString());
								if(Main.weight.GetBool("enabled")) {
						        	PDC.SetDouble(bag.item, "bag-weight", HavenBags.GetWeight(bag.content));
									if(Main.weight.GetBool("weight-text-pickup")) {
										Message weightMessage = new Message(ChatMessageType.ACTION_BAR, 
												Lang.Parse(Main.weight.GetString("weight-lore"), placeholders, player)
											);
										weightMessage.Send(player);
									}
						        }
								HavenBags.UpdateBagItem(bag.item, bag.content, player);
								HavenBags.WriteBagToServer(bag.item, bag.content, player);
								PickupSound(player);
								return true; // Only do it to the first stack found.
							}
							else {
								continue;
							}
						}
					}else {
						Log.debug("stack overflow, adding new.");
						for(int is = 0; is < bag.content.size(); is++) {
							if(bag.content.get(is) == null) {
								bag.content.set(is, item);
								Log.debug(bag.content.toString());
								if(Main.weight.GetBool("enabled")) {
						        	PDC.SetDouble(bag.item, "bag-weight", HavenBags.GetWeight(bag.content));
									if(Main.weight.GetBool("weight-text-pickup")) {
										Message weightMessage = new Message(ChatMessageType.ACTION_BAR, 
												Lang.Parse(Main.weight.GetString("weight-lore"), placeholders, player)
											);
										weightMessage.Send(player);
									}
						        }
								HavenBags.UpdateBagItem(bag.item, bag.content, player);
								HavenBags.WriteBagToServer(bag.item, bag.content, player);
								PickupSound(player);
								return true; // Only do it to the first stack found.
								//break;
							}
						}
						
					}
				}
			}
			if(contSize < maxContent) {
				Log.debug("Has Space");
				for(int i = 0; i < bag.content.size(); i++) {
					if(bag.content.get(i) == null) {
						bag.content.set(i, item);
						break;
					}
				}
				
				//bag.content.add(item);
				Log.debug(bag.content.toString());
				HavenBags.UpdateBagItem(bag.item, bag.content, player);
				HavenBags.WriteBagToServer(bag.item, bag.content, player);
				PickupSound(player);
				if(Main.weight.GetBool("enabled")) {
					if(Main.weight.GetBool("weight-text-pickup")) {
						Message weightMessage = new Message(ChatMessageType.ACTION_BAR, 
								Lang.Parse(Main.weight.GetString("weight-lore"), placeholders, player)
								);
						weightMessage.Send(player);
					}
				}
				return true;
			}
		}
		Log.debug("Item was not put in bag.");
		return false;
	}
	*/

	static boolean putItemInBag(ItemStack item, Player player){
		if(!Database.isReady()) {
			return false;
		}

		Log.debug("[AutoPickup] " + "AutoPickup");
		List<String> blacklist = Main.config.getStringList("blacklist");
		if(blacklist != null) {
			if(!blacklist.isEmpty()) {
				Log.debug("[AutoPickup] " + "Player World: " + player.getWorld().getName());
				for(String world : blacklist) {
					Log.debug("[AutoPickup] " + "Blacklist: " + world);
					if(player.getWorld().getName().equalsIgnoreCase(world)) return false;
				}
			}
		}

		// For some reason handling ExecutableItems items, would duplicate the item.
		if (Bukkit.getPluginManager().getPlugin("ExecutableItems") != null) {
			if(Tags.Has((JavaPlugin)Bukkit.getPluginManager().getPlugin("ExecutableItems"), item.getItemMeta().getPersistentDataContainer(), "ei-id", TagType.STRING)) {
				Log.debug("[AutoPickup] " + "Item is ExecutableItem, skipping.");
				return false;
			}
		}

		if(ItemFactory.isBag(item)) return false;

		Log.debug("[AutoPickup] " + "PutItemInBag?");

		if(itemFilter(item) == null) {
			Log.debug("[AutoPickup] " + "false");
			//return false;
		}

		if(item.getType() == Material.AIR) return false;

		List<BagSimple> bags = new ArrayList<Database.BagSimple>();
		Log.debug("[AutoPickup] " + "Checking for bags.");
		for(ItemStack i : player.getInventory().getContents()) {
			//Log.debug(HavenBags.BagState(i).toString());
			if(ItemFactory.isBag(i) && BagState.getState(i) == BagState.USED) {
				if(PDC.has(i, "filter")) {
					bags.add(new Database.BagSimple(i, HavenBags.loadBagContentFromServer(i)));
				}
			}
		}
		Log.debug("[AutoPickup] " + "bags:" + bags.size());
		Log.debug("[AutoPickup] " + "Checking bag filters.");
		//if(HavenBags.IsItemBlacklisted(item)) return false;
		for(Database.BagSimple bag : HavenBags.getBagsDataInInventory(player)) {
			Bag data = Database.getBag(ItemFactory.getBagUUID(bag.item));
			if(HavenBags.isItemBlacklisted(item, data)) continue;
			Log.debug("[AutoPickup] " + "bag: " + PDC.getString(bag.item, "uuid"));
			//if(Database.isBagOpen(PDC.getString(bag.item, "uuid"), bag.item)) continue;
			if(data.isOpen()) continue;
			if(data.isFull()) continue;
			boolean c = false;
			filters.forEach(f -> {
				Log.debug("[AutoPickup] " + "Filter: " + f.key);
			});
			for(Filter filter : filters) {
				//Log.debug("Filter: " + f.name);
				//Log.debug("Bag Filter: " + PDC.GetString(bag.item, "bag-filter"));
				if(filter.key.equalsIgnoreCase(PDC.getString(bag.item, "filter"))) {
					if(filter.permissionNode != null) {
						Log.debug("[AutoPickup] Permission");
						if(!filter.permissionNode.equalsIgnoreCase("none")) {
							Log.debug("[AutoPickup] Permission " + filter.key);
							if(filter.permissionUse) {
								if(!player.hasPermission(filter.permissionNode)) {
									Log.debug("[AutoPickup] Permission Use true - Player false");
									c = false; break;
								}else {
									Log.debug("[AutoPickup] Permission Use true - Player true");
								}
							}else {
								Log.debug("[AutoPickup] Permission Use false");
								c = false; break;
							}
						}
					}
					c = true;
					break;
				}
			}

			Log.debug("[AutoPickup] " + "Filter " + c);
			if(!c) {
				Log.debug("[AutoPickup] " + "No filters, skipping.");
				continue;
			}

			if(!isItemInFilter(PDC.getString(bag.item, "filter"), item)) {
				Log.debug("[AutoPickup] " + "Item " + item.getType() + " is not in the filter. Skipping.");
				continue;
			}

			if(Main.config.getBool("auto-void.enabled")) {
				for (ItemStack v : data.getVoided()) {
					if (v == null) continue;
					if (v.isSimilar(item)) {
						Log.debug("[AutoPickup] " + "Item " + item.getType() + " is voided in bag. Destroying.");
						item.setType(Material.AIR);
						item.setAmount(0);
						if(Main.config.getBool("auto-void.sound.enabled")) {
							Sound s = new Sound(
									Main.config.getString("auto-void.sound.key"),
									Main.config.getDouble("auto-void.sound.volume"),
									Main.config.getDouble("auto-void.sound.pitch"));
							s.play(player);
						}
						return true;
					}
				}
			}

			List<Placeholder> placeholders = new ArrayList<>();
			if(data.getWeightMax() > 0.0 && Main.weight.getBool("enabled")) {
				placeholders.add(new Placeholder("%bar%", TextFeatures.createBarWeight(BagWeight.getWeight(bag.item), PDC.getDouble(bag.item, "weight-limit"), Main.weight.getInt("bar-length"))));
				placeholders.add(new Placeholder("%weight%", TextFeatures.limitDecimal(String.valueOf(BagWeight.getWeight(bag.item)),2)));
				placeholders.add(new Placeholder("%limit%", String.valueOf(PDC.getDouble(bag.item, "weight-limit").intValue())));
				placeholders.add(new Placeholder("%percent%", TextFeatures.limitDecimal(String.valueOf(Utils.Percent(BagWeight.getWeight(bag.item), PDC.getDouble(bag.item, "weight-limit"))), 2) + "%"));
				placeholders.add(new Placeholder("%bag-weight%", Lang.parse(Main.weight.getString("weight-lore"), placeholders, player)));
			}

			int maxContent = PDC.getInteger(bag.item, "size");
			Log.debug("[AutoPickup] " + "cont:" + bag.content.size());
			int contSize = bag.content.stream().filter(i -> i != null && i.getType() != Material.AIR).toList().size();
			Log.debug("[AutoPickup] " + "Checking bag content.");

			if(!BagWeight.canCarry(item, bag.item)) return false;

			Log.debug("[AutoPickup] " + "maxContent:" + maxContent);
			//if(contSize >= maxContent) return false;
			Log.debug("[AutoPickup] " + "contSize:" + contSize);
			if(contSize == 0) {
				if(!bag.content.isEmpty()) {
					bag.content.set(0, item);
				}else bag.content.add(item);
				if(Main.weight.getBool("enabled")) {
					PDC.setDouble(bag.item, "weight", BagWeight.getWeight(bag.content));
					if(Main.weight.getBool("weight-text-pickup")) {
						Message weightMessage = new Message(ChatMessageType.ACTION_BAR,
								Lang.parse(Main.weight.getString("weight-lore"), placeholders, player)
						);
						weightMessage.send(player);
					}
				}
				ItemFactory.updateBagItem(bag.item, player);
				//HavenBags.WriteBagToServer(bag.item, bag.content, player);
				Database.updateBag(bag.item, bag.content);
				pickupSound(player);
				return true;
			}

			// Can't deal with empty bags.
			if(HavenBags.addItemToInventory(bag.content, PDC.getInteger(bag.item, "size"), item, player)) {
				if(Main.weight.getBool("enabled")) {
					PDC.setDouble(bag.item, "weight", BagWeight.getWeight(bag.content));
					if(Main.weight.getBool("weight-text-pickup")) {
						Message weightMessage = new Message(ChatMessageType.ACTION_BAR,
								Lang.parse(Main.weight.getString("weight-lore"), placeholders, player)
						);
						weightMessage.send(player);
					}
				}
				ItemFactory.updateBagItem(bag.item, player);
				//HavenBags.WriteBagToServer(bag.item, bag.content, player);
				Database.updateBag(bag.item, bag.content);
				pickupSound(player);
				Log.debug("[AutoPickup] " + "Item put in bag.");
				return true;
			}else {
				Log.debug("[AutoPickup] " + "Item was not put in bag.");
				return false;
			}
		}

		for(String ebag : EtherealBags.getPlayerBags(player.getUniqueId())) {
			String key = EtherealBags.formatBagId(player.getUniqueId(), ebag);
			if(HavenBags.isItemBlacklisted(item)) continue;
			Log.debug("[AutoPickup] " + "ethereal bag: " + key);
			if(EtherealBags.isOpen(key)) continue;
			if(EtherealBags.isBagFull(player.getUniqueId(), ebag)) continue;
			boolean c = false;
			String filter = EtherealBags.getBagAutoPickup(player.getUniqueId(), ebag);
			for(Filter f : filters) {
				//Log.debug("Filter: " + f.name);
				//Log.debug("Bag Filter: " + PDC.GetString(bag.item, "bag-filter"));
				if(f.key.equalsIgnoreCase(filter)) {
					if(f.permissionNode != null) {
						Log.debug("[AutoPickup] Permission");
						if(!f.permissionNode.equalsIgnoreCase("none")) {
							Log.debug("[AutoPickup] Permission " + f.key);
							if(f.permissionUse) {
								if(!player.hasPermission(f.permissionNode)) {
									Log.debug("[AutoPickup] Permission Use true - Player false");
									c = false; break;
								}else {
									Log.debug("[AutoPickup] Permission Use true - Player true");
								}
							}else {
								Log.debug("[AutoPickup] Permission Use false");
								c = false; break;
							}
						}
					}
					c = true;
					break;
				}
			}

			Log.debug("[AutoPickup] " + "Filter " + c);
			if(!c) {
				Log.debug("[AutoPickup] " + "No filters, skipping.");
				continue;
			}

			if(!isItemInFilter(filter, item)) {
				Log.debug("[AutoPickup] " + "Item " + item.getType() + " is not in the filter. Skipping.");
				continue;
			}

			List<ItemStack> content = EtherealBags.getBagContentsOrEmpty(player.getUniqueId(), ebag);
			Log.debug("[AutoPickup] " + "Checking bag content.");
			int contSize = content.stream().filter(i -> i != null && i.getType() != Material.AIR).toList().size();

			Log.debug("[AutoPickup] " + "maxContent:" + content.size());
			//if(contSize >= maxContent) return false;
			Log.debug("[AutoPickup] " + "contSize:" + contSize);
			if(contSize == 0) {
				if(!content.isEmpty()) {
					content.set(0, item);
				}else content.add(item);
				EtherealBags.updateBagContents(player.getUniqueId(), ebag, content);
				pickupSound(player);
				return true;
			}

			// Can't deal with empty bags.
			HashMap<Boolean, List<ItemStack>> modified = HavenBags.addItemToEtherealInventory(player, ebag, item);
			if(modified.containsKey(true)) {
				pickupSound(player);
				Log.debug("[AutoPickup] " + "Item put in bag.");
				EtherealBags.updateBagContents(player.getUniqueId(), ebag, modified.get(true));
				return true;
			}else {
				Log.debug("[AutoPickup] " + "Item was not put in bag.");
				return false;
			}
		}

		Log.debug("[AutoPickup] " + "Item was not put in bag.");
		return false;
	}

	static String itemFilter(ItemStack item) {

		return filters.stream().filter(f -> f.entries.contains(item.getType().toString()))
				.map(f -> f.key)
				.findFirst()
				.orElse(null);
	}

	/**
	 * Checks whether an item matches the configured entries of a filter key.
	 *
	 * @param filter filter key to test against
	 * @param item item to evaluate
	 * @return {@code true} when the item belongs to the filter
	 */
	@SuppressWarnings("deprecation")
	public static boolean isItemInFilter(String filter, ItemStack item) {
		//Log.debug("[DI-175] " + "IsItemInFilter?");
		int cmd = 0;
		if(item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
			cmd = item.getItemMeta().getCustomModelData();
		}

		for(Filter f : filters) {
			if(f.key.equalsIgnoreCase(filter)) {
				if(checkPlugins(f.entries, item)) return true;

				if(cmd != 0) {
					if(f.entries.contains(item.getType().toString() + "-" + cmd)){
						return true;
					}else if(f.entries.contains(item.getType().toString() + ":" + cmd)){
						return true;
					}else{
						if(f.entries.contains(item.getType().toString())){
							return true;
						}
					}
				}else {
					if(f.entries.contains(item.getType().toString())){
						return true;
					}
				}
			}
		}

		//Log.debug("[DI-177] " + "IsItemInFilter false");
		return false;
	}

	// Check for items from other plugins, like Nexo, Oraxen, etc.
	/**
	 * Resolves plugin-specific/custom identifiers against filter entries.
	 *
	 * @param entries filter entry values
	 * @param item item to test
	 * @return {@code true} when a plugin/custom id matches
	 */
	public static Boolean checkPlugins(List<String> entries, ItemStack item) {
		if(NexoHook.isNexoItem(item) || NexoHook.isNexoBlock(item)) {
			return entries.contains("nexo:" + NexoHook.getItemId(item).toLowerCase(Locale.ROOT));
		}

		if(OraxenHook.isOraxenItem(item) || OraxenHook.isOraxenBlock(item)) {
			return entries.contains("oraxen:" + OraxenHook.getItemId(item).toLowerCase(Locale.ROOT));
		}

		if(ItemsAdderHook.isItemsAdderItem(item) || ItemsAdderHook.isItemsAdderBlock(item)) {
			return entries.contains("itemsadder:" + ItemsAdderHook.getItemId(item).toLowerCase(Locale.ROOT));
		}

		if(CraftEngineHook.isCraftEngineItem(item)) {
			return entries.contains("craftengine:" + CraftEngineHook.getItemId(item).toLowerCase(Locale.ROOT));
		}

		/*
		// Assuming plugins use PDC.
		List<PluginTags> pluginTags = List.of(
				new PluginTags("Nexo", "nexo:", "id"),
				new PluginTags("Oraxen", "oraxen:", "id")
		);

		for(PluginTags plugin : pluginTags) {
			if(Main.plugins.getBool("plugins." + plugin.name + ".enabled")) {
				if(Bukkit.getPluginManager().getPlugin(plugin.name) != null) {
					JavaPlugin jplugin = (JavaPlugin)Bukkit.getPluginManager().getPlugin(plugin.name);
					try {
						if(entries.contains(plugin.namespace + Tags.Get(jplugin, item.getItemMeta().getPersistentDataContainer(), plugin.pdcKey, TagType.STRING))) {
							return true;
						}
					}catch (Exception e) {} // Ignore. Faster than checking if it has the itemmeta or tag first.
				}
			}
		}


		if(Main.plugins.getBool("plugins.ItemsAdder.enabled")) {
			if(Bukkit.getPluginManager().getPlugin("ItemsAdder") != null) {
				CustomStack citem = CustomStack.byItemStack(item);
				if(citem != null) {
					return entries.contains("itemsadder:" + citem.getId());
				}
			}
		}


		if(Main.plugins.getBool("plugins.CraftEngine.enabled")) {
			if(Bukkit.getPluginManager().getPlugin("CraftEngine") != null) {
				BukkitItemDefinition citem = CraftEngineItems.byItemStack(item);
				if(citem != null) {
					return entries.contains("craftengine:" + citem.id().toString());
				}
			}
		}


		if(Main.plugins.GetBool("plugins.Oraxen.enabled")) {
			if(Bukkit.getPluginManager().getPlugin("Oraxen") != null) {
				JavaPlugin oraxen = (JavaPlugin)Bukkit.getPluginManager().getPlugin("Oraxen");
				try {
					if(entries.contains("oraxen:" + Tags.Get(oraxen, item.getItemMeta().getPersistentDataContainer(), "id", TagType.STRING))) {
						return true;
					}
				}catch (Exception e) {} // Ignore. Faster than checking if it has the tag first.
			}
		}
		if(Main.plugins.GetBool("plugins.Nexo.enabled")) {
			if(Bukkit.getPluginManager().getPlugin("Nexo") != null) {
				JavaPlugin nexo = (JavaPlugin)Bukkit.getPluginManager().getPlugin("Nexo");
				try {
					if(entries.contains("nexo:" + Tags.Get(nexo, item.getItemMeta().getPersistentDataContainer(), "id", TagType.STRING))) {
						return true;
					}
				}catch (Exception e) {} // Ignore. Faster than checking if it has the tag first.

			}
		}
		*/
		return false;
	}

	boolean stackHasSpace(ItemStack stack, ItemStack pickup) {
		Log.debug("[AutoPickup] " + "StackHasSpace?");
		int comb = stack.getAmount() + pickup.getAmount();
		Log.debug("[AutoPickup] " + "comb: " + comb);
		if((stack.getAmount() + pickup.getAmount()) <= stack.getMaxStackSize()) {
			Log.debug("[AutoPickup] " + "StackHasSpace true");
			return true;
		}else {
			Log.debug("[AutoPickup] " + "StackHasSpace false");
			return false;
		}
	}

	boolean contains(List<ItemStack> content, ItemStack item) {
		for(ItemStack i : content) {
			if (i == null) continue;
			if (i.getType() == item.getType()) return true;
		}
		return false;
	}

	static void pickupSound(Player player) {
		double pitch = Utils.RandomRange(
				Main.config.getDouble("auto-pickup.sound.pitch.min"),
				Main.config.getDouble("auto-pickup.sound.pitch.max")
		);

		Sound sound = new Sound(Main.config.getString("auto-pickup.sound.key"),
				Main.config.getDouble("auto-pickup.sound.volume"),
				pitch);
		sound.play(player);

	}

	/**
	 * Gets the configured display name for a filter key.
	 *
	 * @param filter filter key
	 * @return display name, or {@code null} if missing
	 */
	public static String getFilterDisplayname(String filter) {
		return filters.stream().filter(f -> f.key.equalsIgnoreCase(filter))
				.map(f -> f.displayname)
				.findFirst()
				.orElse(null);
	}

	void fromInventory(Player player) {
		Log.debug("[AutoPickup] " + "Checking for items in inventory, to put into bag.");
		PlayerInventory inv = player.getInventory();
		for(int i = 0; i < inv.getContents().length; i++) {
			// Never move items from the hotbar or equipped/off-hand slots.
			if(i <= 8 || (i >= 36 && i <= 40)) continue;

			ItemStack item = inv.getItem(i);
			if(item == null) continue;
			if(item.getType() == Material.AIR) continue;


			if(putItemInBag(item, player)) {
				inv.setItem(i, new ItemStack(Material.AIR));
			}
		}
	}

	/**
	 * Plays pickup particles at a location for visual feedback.
	 *
	 * @param player player seeing particles
	 * @param loc location where particles should appear
	 * @param item item used for block/item particle fallback
	 */
	public static void pickupParticles(Player player, Location loc, ItemStack item) {
		int count = 10;
		double force = 0.1;
		try {
			player.spawnParticle(Particle.BLOCK, loc, count, 0, 0.1, 0, force, item.getType().createBlockData());
		} catch (Exception e) {
			player.spawnParticle(Particle.ITEM, loc, count, 0, 0.1, 0, force, item);
		}
		player.spawnParticle(Particle.SMOKE, loc, 5, 0, 0.1, 0, 0.02);
	}

	/**
	 * Returns all materials belonging to a Minecraft tag.
	 * Checks both the blocks and items registries, returning the first non-null result.
	 *
	 * @param tag The tag string, e.g. "minecraft:logs" or just "logs".
	 * @return A list of materials in the tag, or an empty list if the tag does not exist.
	 */
	public static List<Material> getTagItems(String tag) {
		// Check manually defined tags first
		String normalised = tag.contains(":") ? tag : "minecraft:" + tag;

		// Strip namespace prefix if present (e.g. "minecraft:logs" -> "logs")
		String key = tag.contains(":") ? tag.split(":", 2)[1] : tag;
		String namespace = tag.contains(":") ? tag.split(":", 2)[0] : "minecraft";
		NamespacedKey namespacedKey = new NamespacedKey(namespace, key);

		Tag<Material> blockTag = Bukkit.getTag(Tag.REGISTRY_BLOCKS, namespacedKey, Material.class);
		if(blockTag != null) return new ArrayList<>(blockTag.getValues());

		Tag<Material> itemTag = Bukkit.getTag(Tag.REGISTRY_ITEMS, namespacedKey, Material.class);
		if(itemTag != null) return new ArrayList<>(itemTag.getValues());

		return new ArrayList<>();
	}
}
