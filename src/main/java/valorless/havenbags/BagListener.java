package valorless.havenbags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.util.BlockIterator;

import me.chancesd.pvpmanager.player.CombatPlayer;
import valorless.havenbags.database.BagCache.Observer;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.enums.DatabaseType;
import valorless.havenbags.features.BagWeight;
import valorless.havenbags.gui.BagGUI;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.valorlessutils.Server;
import valorless.havenbags.logging.Log;

/**
 * Listener for handling player interactions with bags.
 * This class manages the opening of bags, ensuring proper permissions,
 * cooldowns, and bag ownership checks are enforced.
 * <p>
 * To activate this listener, call the static {@link #init()} method during your plugin's startup.
 * </p>
 */
public class BagListener implements Listener{
	
	/**
	 * Initializes the BagListener by registering it with the Bukkit event system.
	 * This method should be called during plugin startup to ensure the listener is active.
	 */
	public static void init() {
		Log.debug("Registering BagListener");
		Main.registerListener(new BagListener());
	}
	
	/**
	 * This listener handles player interactions with bags.
	 * It checks for cooldowns to prevent spamming and processes bag opening.
	 */
	// Cooldown map to prevent spamming interactions
	private final Map<UUID, Long> interactCooldowns = new HashMap<>();
	
	/**
	 * Handles player login events to clear any existing cooldowns.
	 * 
	 * @param event The PlayerJoinEvent triggered when a player joins the server.
	 */
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
	    interactCooldowns.remove(event.getPlayer().getUniqueId());
	}
	
	/**
	 * Handles player interactions with bags.
	 * 
	 * @param event The PlayerInteractEvent triggered by the player.
	 */
	@EventHandler
	public void onPlayerInteract(PlayerInteractEvent event) {
	    Player player = event.getPlayer();
	    UUID uuid = player.getUniqueId();
	    
		if(event.getHand() != EquipmentSlot.HAND) return;
		if(event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {

			// Since 1.20 players can now edit signs. Block bag interaction if a sign is clicked.
			try {
				if(getTargetBlock(player, 5).getType().toString().contains("SIGN")) { // My old way, before i learned about the reach attribute.
					return; 
				}
			}catch(Exception e) {}

			if(event.getClickedBlock() != null) {
				if(event.getClickedBlock().getType().toString().contains("SIGN")) {
					return;
				}
			}
			
			ItemStack hand = player.getInventory().getItemInMainHand();
			
			Observer.checkInventory(player.getInventory().getContents());

			//player.sendMessage("Right click");
			if(ItemFactory.isBag(hand)) {

			    long now = System.currentTimeMillis();
			    long last = interactCooldowns.getOrDefault(uuid, 0L);

			    if (now - last < 250) { // 250ms cooldown (~5 ticks)
			    	//player.sendMessage("Bag cooldown");
			        return;
			    }

			    interactCooldowns.put(uuid, now);
			    
				if(!Database.isReady()) {
					event.setCancelled(true);
					return;
				}

				if(!player.hasPermission("havenbags.use")) {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), null));
					event.setCancelled(true);
					return;
				}else {    			
					ItemMeta item = player.getInventory().getItemInMainHand().getItemMeta();
					if(item == null) {
						return;
					}

					if(Main.plugins.getBool("plugins.PvPManager.enabled")) {
						if(Bukkit.getPluginManager().getPlugin("PvPManager") != null) {
							try {
								Log.debug("[BagListener] " + "Checking if player is pvp.");
								//PlayerHandler playerHandler = PvPManager.getInstance().getPlayerHandler();
								CombatPlayer pvplayer = CombatPlayer.get(player);
								boolean pvp = pvplayer.hasPvPEnabled();
								boolean tagged = pvplayer.isInCombat();
								//if(!Settings.isGlobalStatus()) pvp = false;
								//if(PvPManager.getInstance().)  //if global pvp = false, set pvp to false.
								if(pvp && Main.plugins.getBool("plugins.PvPManager.pvp") == false) {
									Log.debug("[BagListener] " + "Pvp.");
									player.sendMessage(Lang.parse(Lang.get("prefix") + Main.plugins.getString("plugins.PvPManager.message"), player));
									return;
								}
								if(tagged && Main.plugins.getBool("plugins.PvPManager.tagged") == false) {
									player.sendMessage(Lang.parse(Lang.get("prefix") + Main.plugins.getString("plugins.PvPManager.message"), player));
									Log.debug("[BagListener] " + "Pvp.");
									return;
								}
								Log.debug("[BagListener] " + "No pvp.");
							}catch (Exception e) {
								Log.stackTrace("[BagListener] " + "Failed to get PvPManager's API. Is it up to date?", e);
							}
						}
					}

					List<Placeholder> placeholders = new ArrayList<>();
					List<String> blacklist = Main.config.getStringList("blacklist");
					if(blacklist != null) {
						if(!blacklist.isEmpty()) {
							Log.debug("[BagListener] " + "Player World: " + player.getWorld().getName());
							for(String world : blacklist) {
								Log.debug("[BagListener] " + "Blacklist: " + world);
								if(player.getWorld().getName().equalsIgnoreCase(world)) return;
							}
						}
					}

					Log.debug("[BagListener] " + player.getName() + " is attempting to open a bag");
					
					boolean ownerless = !PDC.getBoolean(hand, "binding");
					
					int size = ItemFactory.findClosestNine(PDC.getInteger(hand, "size"));
					for(int i = 9; i <= 54; i += 9) {
						Log.debug("[BagListener] " + "havenbags.open." + i + ": "+ player.hasPermission("havenbags.open." + i));
						if(size != i) continue;
						if(!player.hasPermission("havenbags.open." + i)) {
							player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), null));
							event.setCancelled(true);
							return;
						}
					}
					
					if(PDC.getString(hand, "owner").equalsIgnoreCase("null")) {
						if(creationLimit(player)) {
							player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("max-bags"), player));
							event.setCancelled(true);
							return;
						}
					}
					
					if(createBag(hand, ownerless, player, placeholders)) {
						if(Database.getDatabaseType() == DatabaseType.MYSQL || Database.getDatabaseType() == DatabaseType.MYSQLPLUS) {
							return;
						}
						Bukkit.getScheduler().runTaskLater(Main.plugin, () -> {
							openBag(hand, ownerless, player, event);
						}, 1L);
					}else {
						openBag(hand, ownerless, player, event);
					}

				}
			}
		}
	}
	
	/**
	 * Finds the first non-air block in the player's line of sight.
	 *
	 * @param player player to ray-trace from
	 * @param range max search distance
	 * @return first non-air block hit, or last checked block in range
	 */
	public final Block getTargetBlock(Player player, int range) {
		BlockIterator iter = new BlockIterator(player, range);
		Block lastBlock = iter.next();
		while (iter.hasNext()) {
			lastBlock = iter.next();
			if (lastBlock.getType() == Material.AIR) {
				continue;
			}
			break;
		}
		return lastBlock;
	}
	
	@SuppressWarnings("deprecation")
	private boolean createBag(ItemStack bag, boolean ownerless, Player player, List<Placeholder> placeholders) {
		if(!PDC.getString(bag, "owner").equalsIgnoreCase("null")) return false;
		
		String uuid = PDC.getString(bag, "uuid");
		if(uuid.equalsIgnoreCase("null")) {
			Log.debug("[BagListener] " + "bag-uuid null");
			uuid = UUID.randomUUID().toString();
			PDC.setString(bag, "uuid", uuid);
			//return;
		}
		
		ItemMeta meta = bag.getItemMeta();
		
		meta.setDisplayName(ownerless ? Lang.get("bag-ownerless-used") : Lang.parse(Lang.lang.getString("bag-bound-name"), player));
		if(PDC.has(bag, "name")) meta.setDisplayName(Lang.parse(PDC.getString(bag, "name"), player));
		
		List<String> lore = new ArrayList<>() ;

		for (String l : Lang.lang.getStringList("bag-lore")) {
			lore.add(Lang.parse(l, player));
		}
		
		if(!ownerless) {
			placeholders.add(new Placeholder("%owner%", player.getName()));
			lore.add(Lang.parse(Lang.get("bound-to"), placeholders, player));
		}
		
		if(PDC.has(bag, "size")) {
			placeholders.add(new Placeholder("%size%", PDC.getInteger(bag, "size")));
			lore.add(Lang.parse(Lang.get("bag-size"), placeholders, player));
		}
		
		meta.setLore(lore);

		bag.setItemMeta(meta);
		PDC.setString(bag, "owner", ownerless ? "ownerless" : player.getUniqueId().toString());
		PDC.setDouble(bag, "weight", 0.0);

		List<ItemStack> cont = new ArrayList<>();
		for(int i = 0; i < ItemFactory.findClosestNine(PDC.getInteger(bag, "size")); i++) {
			if(i < PDC.getInteger(bag, "size")) {
				cont.add(null);
			} else {
				ItemStack blocker = new ItemStack(Material.BARRIER);
				ItemMeta bm = blocker.getItemMeta();
				bm.setCustomModelData(99999);
				// hide tooltip
				if(Server.VersionHigherOrEqualTo(Server.Version.v1_20_5)) {
					bm.setHideTooltip(true);
				}
				bm.setDisplayName(" ");
				blocker.setItemMeta(bm);
				PDC.setBoolean(blocker, "locked", true);
				
				cont.add(blocker);
			}
		}
		
		if(ownerless) {
			Database.createBag(uuid, "ownerless", cont, player, bag);
			Log.debug("[BagListener] " + "Ownerless bag created.");
			Log.debug("[BagListener] " + "Creating timestamp for " + uuid);
		}else {
			Database.createBag(uuid, player.getUniqueId().toString(), cont, player, bag);
			Log.debug("[BagListener] " + "Bound new bag to: " + player.getName());
			Log.debug("[BagListener] " + "Creating timestamp for " + uuid);
		}

		return true;
	}
	
	@SuppressWarnings("unused")
	private void openBag(ItemStack bag, boolean ownerless, Player player, PlayerInteractEvent event) {
		if(bag.getType() == Material.AIR) return;
		String uuid = ItemFactory.getBagUUID(bag);
		Log.debug("[BagListener] " + "Opening " +  uuid);
		Bag data = Database.getBag(uuid);

		if(data == null) {
			// This bag doesnt exist and has possibly been removed.
			// Removing the item to prevent further issues.
			Log.error(String.format("Player %s tried opening a removed bag, removing the item. (uuid: %s)",
					player.getName(), uuid));
			bag.setAmount(0);
			player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-does-not-exist"), null));
			return;
		}

		if(data.getViewer() != null && data.getViewer() == player) {
			player.sendMessage(String.format("viewer: %s", data.getViewer() == null ? "null" : data.getViewer().getName()));
			Log.debug("[BagListener] " + "This bag is already open by " + player.getName() + ".");
			event.setCancelled(true);
			return;
		}
		
		if(data.isOpen()) {
			if(data.getViewer() != null && data.getViewer() != player) {
				player.sendMessage(String.format("Open by: %s", data.getViewer() == null ? "null" : data.getViewer().getName()));
				player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-already-open"), null));
				Log.debug("[BagListener] " + "This bag is already open.");
				event.setCancelled(true);
				return;
			}
		}
		if(data.getOwner().equalsIgnoreCase(player.getUniqueId().toString())) {
			Log.debug("[BagListener] " + "Attempting to open bag");

			if(EventCommands.onBagOpen(player).cancelled){
				event.setCancelled(true);
				return;
			}
			
			try {
				event.setCancelled(true);
				BagWeight.hasWeightLimit(bag);
				ItemFactory.updateBagItem(bag, player);
				BagGUI gui = new BagGUI(Main.plugin, data.getSize(), player, bag, bag.getItemMeta());
				Sound sound = new Sound(Main.config.getString("sound.open.key"),
		    			Main.config.getDouble("sound.open.volume"),
		    			Main.config.getDouble("sound.open.pitch"));
				sound.play(player);
			}catch(Exception e) {
				e.printStackTrace();
				Database.markBagClosed(uuid);
			}
			return;
		}
		else if(ownerless) {
			Log.debug("[BagListener] " + "Attempting to open ownerless bag");

			if(EventCommands.onBagOpen(player).cancelled){
				event.setCancelled(true);
				return;
			}

			try {
				event.setCancelled(true);
				BagWeight.hasWeightLimit(bag);
				ItemFactory.updateBagItem(bag, player);
				BagGUI gui = new BagGUI(Main.plugin, data.getSize(), player, bag, bag.getItemMeta());
				Sound sound = new Sound(Main.config.getString("sound.open.key"),
		    			Main.config.getDouble("sound.open.volume"),
		    			Main.config.getDouble("sound.open.pitch"));
				sound.play(player);
			}catch(Exception e) {
				e.printStackTrace();
				Database.markBagClosed(uuid);
			}
			return;
		}
		else if (player.hasPermission("havenbags.bypass") && !ownerless) {

			if(EventCommands.onBagOpen(player).cancelled){
				event.setCancelled(true);
				return;
			}

			try {
				event.setCancelled(true);
				BagWeight.hasWeightLimit(bag);
				ItemFactory.updateBagItem(bag, player);
				BagGUI gui = new BagGUI(Main.plugin, data.getSize(), player, bag, bag.getItemMeta());
				//BagData.MarkBagOpen(uuid, bag, player, gui);
				Sound sound = new Sound(Main.config.getString("sound.open.key"),
		    			Main.config.getDouble("sound.open.volume"),
		    			Main.config.getDouble("sound.open.pitch"));
				sound.play(player);
				Log.debug("[BagListener] " + player + "has attempted to open a bag, bypassing the lock");
			}catch(Exception e) {
				e.printStackTrace();
				Database.markBagClosed(uuid);
			}
			return;
		}
		else if(data.isPlayerTrusted(player.getName()) && !ownerless) {

			if(EventCommands.onBagOpen(player).cancelled){
				event.setCancelled(true);
				return;
			}

			try {
				event.setCancelled(true);
				BagWeight.hasWeightLimit(bag);
				ItemFactory.updateBagItem(bag, player);
				BagGUI gui = new BagGUI(Main.plugin, data.getSize(), player, bag, bag.getItemMeta());
				//BagData.MarkBagOpen(uuid, bag, player, gui);
				Sound sound = new Sound(Main.config.getString("sound.open.key"),
		    			Main.config.getDouble("sound.open.volume"),
		    			Main.config.getDouble("sound.open.pitch"));
				sound.play(player);
			}catch(Exception e) {
				e.printStackTrace();
				Database.markBagClosed(uuid);
			}
			return;
		}
		else{
			player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), null));
			event.setCancelled(true);
			return;
		}
	}
	
	/**
	 * Resolves a player's maximum bag creation limit from permissions.
	 *
	 * @param player player to evaluate
	 * @return permission-based limit, or config default when none matched
	 */
	public static int getPlayerBagLimit(Player player) {
        int highestNumber = 0;
	    for (PermissionAttachmentInfo perm : player.getEffectivePermissions()) {
	        String permName = perm.getPermission();

	        if (permName.startsWith("havenbags.max.")) {
	            try {
	            	int num = Integer.parseInt(permName.substring("havenbags.max.".length())); // Extract full number
	                if(num > highestNumber) highestNumber = num;
	            } catch (Exception e) {
	                return Main.config.getInt("max-bags"); // Fallback if parsing fails
	            }
	        }
	     
	    }
	    return highestNumber != 0 ? highestNumber : Main.config.getInt("max-bags");
	}
	
	/**
	 * Checks whether a player has reached their bag creation limit.
	 *
	 * @param player player to evaluate
	 * @return {@code true} when creating another bag is not allowed
	 */
	public boolean creationLimit(Player player) {
		if(Main.config.getInt("max-bags") > 0) {
			if(!player.hasPermission("havenbags.bypass")) {
				int limit = getPlayerBagLimit(player);
				if(Database.getBags(player.getUniqueId().toString()).size() >= limit) {
					return true;
				}
			}
		}
		return false;
	}

}
