package valorless.havenbags.gui;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import valorless.havenbags.*;
import valorless.havenbags.Database.UpdateSource;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.enums.DatabaseType;
import valorless.havenbags.events.BagCloseEvent;
import valorless.havenbags.events.BagOpenEvent;
import valorless.havenbags.events.HavenEvents;
import valorless.havenbags.features.BagWeight;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.utils.Utils;

/**
 * BagGUI class handles the creation and management of bag inventories in the HavenBags plugin.
 * It allows players to open, view, and interact with their bags, while also managing the content
 * and ensuring that multiple instances of the same bag are not opened simultaneously.
 */
public class BagGUI implements Listener {
  /** Plugin instance used for scheduling and listener registration. */
	public JavaPlugin plugin;
	private Inventory inv;
  /** Item currently representing this bag in inventory. */
	public ItemStack bagItem;
  /** Persistent bag UUID for this GUI session. */
	public final String uuid;
  /** Cached bag item meta used when rendering/updating. */
	public ItemMeta bagMeta;
  /** Current loaded bag content list. */
	public List<ItemStack> content;
  /** Player currently viewing/owning this GUI session. */
	public Player player;
  /** Owner UUID string of the bag (or ownerless marker). */
	public String bagOwner;
	String bag = "";
	boolean preview;
  /** Inventory size used for this bag GUI. */
	public int size;
	boolean ready = false;
	
  /**
   * Creates a bag GUI session for a player and opens it when content is ready.
   *
   * @param plugin plugin instance
   * @param size requested bag size
   * @param player player opening the bag
   * @param bagItem bag item being opened
   * @param bagMeta bag item metadata
   * @param preview optional preview mode flag (no state-changing close)
   */
    public BagGUI(JavaPlugin plugin, int size, Player player, ItemStack bagItem, ItemMeta bagMeta, boolean... preview) {
		Main.registerListener(this);
    	if(preview.length != 0) this.preview = preview[0];
    	
    	ready = false;
    	
    	try {
    		// Try get owner's name on the server.
    		this.bag = PDC.getString(bagItem, "owner") + "/" + PDC.getString(bagItem, "uuid");
    	} catch (Exception e) {
    		// Otherwise use MojangAPI
    		if(!PDC.getString(bagItem, "owner").equalsIgnoreCase("ownerless")) {
    			this.bag = PDC.getString(bagItem, "owner") + "/" + PDC.getString(bagItem, "uuid");
    		} else {
    			this.bagOwner = "ownerless" + "/" + PDC.getString(bagItem, "uuid");
    		}
    	}
    	Log.debug("[BagGUI] " + "Attempting to create and open bag " + bag);
    	this.plugin = plugin;
    	this.bagItem = bagItem;
    	this.uuid = PDC.getString(bagItem, "uuid");
    	this.bagMeta = bagMeta;
    	this.player = player;
    	this.size = ItemFactory.findClosestNine(size);
    	try {
    		// Try get owner's name on the server.
    		this.bagOwner = PDC.getString(bagItem, "owner");
    	} catch (Exception e) {
    		// Otherwise use MojangAPI
    		if(!PDC.getString(bagItem, "owner").equalsIgnoreCase("ownerless")) {
    			this.bagOwner = PDC.getString(bagItem, "owner");
    		} else {
    			this.bagOwner = "ownerless";
    		}
    	}

    	if(!this.preview) checkInstances(); // Check for multiple of the same bags
    	
    	if(Lang.lang.getBool("per-size-title")) {
    		for(int i = 9; i <= 54; i += 9) {
				if(this.size != i) continue;
				String title = Lang.parse(Lang.get("bag-inventory-title-" + String.valueOf(i)), player);
    			inv = Bukkit.createInventory(player, this.size, title.replace("%name%", bagMeta.getDisplayName()));
			}
    		if(inv == null) {
				if(!Utils.IsStringNullOrEmpty(Lang.get("bag-inventory-title"))) {
					inv = Bukkit.createInventory(player, this.size, Lang.parse(Lang.get("bag-inventory-title"), player));
				} else {
					inv = Bukkit.createInventory(player, this.size, bagMeta.getDisplayName());
				}
			}
    	}else {
    		if(!Utils.IsStringNullOrEmpty(Lang.get("bag-inventory-title"))) {
    			inv = Bukkit.createInventory(player, this.size, Lang.parse(Lang.get("bag-inventory-title"), player));
    		} else {
    			inv = Bukkit.createInventory(player, this.size, bagMeta.getDisplayName());
    		}
    	}
		
		Database.markBagOpen(uuid, bagItem, player, this);

		if(Database.getDatabaseType() == DatabaseType.MYSQLPLUS) {
			Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, () -> {
				try {
		        	this.content = loadContent();
		        	ready = true;
		        }catch(Exception e) {
		        	e.printStackTrace();
		        	inv = null;
		        	bagItem.setAmount(0);
		        	player.sendMessage(Lang.parse(Lang.get("bag-does-not-exist"), player));
		        	return;
		        }
			});
		}else {
			try {
	        	this.content = loadContent();
	        	ready = true;
	        }catch(Exception e) {
	        	e.printStackTrace();
	        	inv = null;
	        	bagItem.setAmount(0);
	        	player.sendMessage(Lang.parse(Lang.get("bag-does-not-exist"), player));
	        	return;
	        }
		}

		BukkitRunnable task = new BukkitRunnable() {
		    @Override
		    public void run() {
		    	if(ready) {
		    		if(content == null) {
		    			player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-already-open"), null));
		    			this.cancel();
		    			return;
		    		}

					if(!initializeItems()){
						this.cancel();
						return;
					}
		    	
					openInventory(player);
					HavenEvents.callEvent(new BagOpenEvent(inv, player, bagItem, Database.getBag(uuid)));
					this.cancel();
		    	}
		    }
		};

		task.runTaskTimer(Main.plugin, 1, 1);
        
        //LoadContent();
    }
    
    void checkInstances() {
    	List<BagGUI> thisUUID = new ArrayList<BagGUI>();
    	for (Bag openBag : Database.getOpenBags()) {
    		Log.debug("[BagGUI] " + "Open Bag: " + openBag.getUuid() + " - " + PDC.getString(bagItem, "uuid"));
    		if(openBag.getUuid().equalsIgnoreCase(PDC.getString(bagItem, "uuid"))) {
    			thisUUID.add(openBag.getGui());
    		}
    	}
    	if(thisUUID.size() > 1) {
    		Log.warning("Multiple instances of the same bag is opened by: " + thisUUID.get(0).player.getName() + " & " + thisUUID.get(1).player.getName());
    		Log.warning("They might be trying to dupe items. Forcing their bags to close.");
    		for (BagGUI openBag : thisUUID) {
    			openBag.close(true);
        	}
    		close(true);
    	}
    }
    
  /**
   * Initializes inventory slots from loaded content.
   *
   * @return {@code true} when initialization succeeded
   */
	public boolean initializeItems() {
		try {
			Log.debug("[BagGUI] " + "Attempting to initialize bag items");
    		for(int i = 0; i < content.size(); i++) {
    			inv.setItem(i, content.get(i));
    		}
		} catch (Exception e) {
			if(e.toString().contains("because \"this.content\" is null")) {
				ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
				//Log.Error(plugin, String.format("Failed to load content of bag '%s'. Is the file empty?", bag));
				String errorMessage = 
						ChatColor.RED + "\n################################\n" +
						"THIS IS A CUSTOM ERROR THROWN BY THE PLUGIN, NOT THE SERVER\n" +
						"\n" +
						"Failed to load content of bag\n" +
						ChatColor.GOLD + "'%s.yml'\n" +
						ChatColor.RED + "Please check if the file is empty or missing before reporting any errors.\n" +
						"\n" +
						"################################\n";
				console.sendMessage(String.format(errorMessage, bag));
				for (Bag openBag : Database.getOpenBags()) {
		    		Log.debug("[BagGUI] " + "Open Bag: " + openBag.getUuid() + " - " + PDC.getString(bagItem, "uuid"));
		    		if(openBag.getUuid().equalsIgnoreCase(PDC.getString(bagItem, "uuid"))) {
		    			close(true);
		    		}
		    	}
				throw(new NullPointerException(""));
			} else {
				e.printStackTrace();
				return false;
			}
		}
		return true;
    }
	
	List<ItemStack> loadContent() {
		Log.debug("[BagGUI] " + "Attempting to load bag content");

    	String uuid = PDC.getString(this.bagItem, "uuid");

		if(Database.getDatabaseType() == DatabaseType.MYSQLPLUS) {
			Bag data = Database.getMysql().loadBag(uuid);
			if(data.isOpen()) return null;
			List<ItemStack> content = data.getContent();
			data.setViewer(player); //Extra just to be sure
	    	return content;
		}else {
			return Database.getBag(uuid, UpdateSource.PLAYER).getContent();
		}
	}

  /**
   * Opens this GUI inventory for a human entity.
   *
   * @param ent viewer to open for
   */
    public void openInventory(final HumanEntity ent) {
    	try {
    		ent.openInventory(inv);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
  /**
   * Handles click interactions inside this bag inventory.
   *
   * @param e inventory click event
   */
    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(inv)) return;
        if(e.getRawSlot() == -999) return;
        if(e.getHotbarButton() != -1) {
        	Log.debug("[BagGUI] " + e.getHotbarButton());
        	e.setCancelled(true);
        	return;
        }
        Log.debug("[BagGUI] " + e.getRawSlot());
        
        ItemStack clickedItem = e.getCurrentItem();
        ItemStack cursorItem = e.getCursor();
        
        for(ItemStack item : player.getInventory().getContents()) {
			if(ItemFactory.isBag(item)) {
				if(uuid.equalsIgnoreCase(ItemFactory.getBagUUID(item))) {
					bagItem = item;
				}
			}
		}
        
        //Log.Debug(plugin, "clicked: " + e.getCurrentItem());
        //Log.Debug(plugin, "cursor: " + e.getCursor());
        
        //Check Weight When cursor isnt air, clicked item is null. Therefore we run this before the null check.
        if(cursorItem != null) {        	
        	if(e.getRawSlot() < inv.getSize() && !cursorItem.getType().equals(Material.AIR)) {
        		Log.debug("[BagGUI] " + "within");
        		if(Main.weight.getBool("enabled")) {
        			Log.debug("[BagGUI] " + "enabled");
        			List<ItemStack> cont = new ArrayList<ItemStack>();
        			for(int i = 0; i < inv.getSize(); i++) {
        				cont.add(inv.getItem(i));
        			}
        			//Log.Debug(Main.plugin, HavenBags.CanCarry(clickedItem, bagItem, cont) + "");
        			if(!BagWeight.canCarry(cursorItem, bagItem, cont)) {
						ItemStack clone = cursorItem.clone();
        				e.setCancelled(true);
						try {
							//e.getWhoClicked().sendMessage(Lang.Get("prefix") + Lang.Parse(Main.weight.GetString("bag-cant-carry")));
							List<Placeholder> placeholders = new ArrayList<Placeholder>();
							placeholders.add(new Placeholder("%item%", Main.translator.translate(clone.getTranslationKey())));
							placeholders.add(new Placeholder("%weight%", BagWeight.itemWeight(clone) * clone.getAmount() + ""));
							placeholders.add(new Placeholder("%remaining%", (PDC.getDouble(bagItem, "weight-limit") - BagWeight.getWeight(cont)) + ""));
							e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.parse(Main.weight.getString("bag-cant-carry"), placeholders, player));
							return;
						}catch (Exception ex) {
							return;
						}
        			}
        		}
        	}
        }
        
        if(clickedItem != null && clickedItem.isSimilar(bagItem)) {
        	e.setCancelled(true);
        	return;
        }
        
        if(PDC.has(clickedItem, "locked")) {
			e.setCancelled(true);
			return;
		}
    	
    	boolean holdingBag = ItemFactory.isBag(cursorItem);
    	boolean clickedBag = ItemFactory.isBag(clickedItem);
    	
    	if(e.getRawSlot() < inv.getSize() && holdingBag) {
    		if(uuid.equalsIgnoreCase(ItemFactory.getBagUUID(cursorItem))) {
    			e.setCancelled(true);
    		}
    	}
    	
		if(e.getRawSlot() < inv.getSize() && holdingBag && !Main.config.getBool("bags-in-bags")){
        	//e.getWhoClicked().closeInventory();
        	//e.getWhoClicked().sendMessage(Name + "§c Bags cannot be placed inside bags.");
        	e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-bag-error"));
        	e.setCancelled(true);
        }
		else if(e.getRawSlot() > inv.getSize() && clickedBag && e.isShiftClick() && !Main.config.getBool("bags-in-bags")){
            e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-bag-error"));
            e.setCancelled(true);
        }
        
		Bag data = Database.getBag(uuid);
        
        //if (Main.config.GetBool("bags-in-bags") == true) return;
    	if(e.getRawSlot() < inv.getSize() && HavenBags.isItemBlacklisted(cursorItem, data)) {
        	e.setCancelled(true);
    		e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.parse(Lang.get("item-blacklisted"), player));
    		return;
    	}
		else if(e.getRawSlot() > inv.getSize() && e.isShiftClick() && HavenBags.isItemBlacklisted(clickedItem, data)){
            e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.parse(Lang.get("item-blacklisted"), player));
            e.setCancelled(true);
        }
    	
        if(e.getRawSlot() > inv.getSize() && e.isShiftClick()) {
            Log.debug("[BagGUI] " + "within");
        	if(Main.weight.getBool("enabled") == false) return;
			if(clickedItem == null) return;
            Log.debug("[BagGUI] " + "enabled");
            List<ItemStack> cont = new ArrayList<ItemStack>();
            for(int i = 0; i < inv.getSize(); i++) {
        		cont.add(inv.getItem(i));
        	}
            //Log.Debug(Main.plugin, HavenBags.CanCarry(clickedItem, bagItem, cont) + "");
        	if(!BagWeight.canCarry(clickedItem, bagItem, cont)) {
				ItemStack clone = clickedItem.clone();
        		e.setCancelled(true);
				try {
					//e.getWhoClicked().sendMessage(Lang.Get("prefix") + Lang.Parse(Main.weight.GetString("bag-cant-carry")));
					List<Placeholder> placeholders = new ArrayList<Placeholder>();
					placeholders.add(new Placeholder("%item%", Main.translator.translate(clone.getTranslationKey())));
					placeholders.add(new Placeholder("%weight%", BagWeight.itemWeight(clone) * clone.getAmount() + ""));
					placeholders.add(new Placeholder("%remaining%", (PDC.getDouble(bagItem, "weight-limit") - BagWeight.getWeight(cont)) + ""));
					e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.parse(Main.weight.getString("bag-cant-carry"), placeholders, player));
					return;
				}catch (Exception ex) {
					return;
				}
        	}
        }
    }
    
  /**
   * Handles drag interactions in this bag inventory.
   *
   * @param event inventory drag event
   */
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!event.getInventory().equals(inv)) return;
        // Cancel the event to prevent splitting stacks by dragging
    	if(Main.weight.getBool("enabled") == false) return;
        event.setCancelled(true);
    }

  /**
   * Handles inventory close and persists bag content when not in preview mode.
   *
   * @param e inventory close event
   */
    @EventHandler
    public void onInventoryClose(final InventoryCloseEvent e) {
        if (!e.getInventory().equals(inv)) return;
        if(!preview) close(false);
    }
    
  /**
   * Closes this bag session and saves current content.
   *
   * @param forced whether closure is forced (anti-dupe/safety path)
   * @return {@code true} when bag was open and close/save logic executed
   */
    public boolean close(boolean forced) {
    	if(forced) {
    		Log.warning(String.format("%s forcefully closed! Attempting to save it and return it to %s!", bag, player.getName()));
    		player.closeInventory();
    	}
    	
    	for(ItemStack item : player.getInventory().getContents()) {
			if(ItemFactory.isBag(item)) {
				if(uuid.equalsIgnoreCase(ItemFactory.getBagUUID(item))) {
					bagItem = item;
				}
			}
		}
    	
    	//if(!HavenBags.IsBagOpen(bagItem)) return;
    	if(!Database.isBagOpen(uuid, bagItem)) return false;

    	Sound sound = new Sound(Main.config.getString("sound.close.key"),
    			Main.config.getDouble("sound.close.volume"),
    			Main.config.getDouble("sound.close.pitch"));
    	sound.play(player);
    	
        Log.debug("[BagGUI] " + "Bag closed, attempting to save bag. (" + bag + ")");
    	
        List<ItemStack> cont = new ArrayList<ItemStack>();
        for(int i = 0; i < inv.getSize(); i++) {
    		cont.add(inv.getItem(i));
    	}
        
        Main.scheduleSyncDelayedTask(() -> ItemFactory.updateBagItem(bagItem, player), 1L);

		try {
			Database.updateBag(bagItem, cont);
		}catch(Exception e) {
			Database.updateBag(uuid, cont);
			Log.error(String.format("Failed to update bag data completely for %s (Viewer: %s)", uuid, player.getName()));
		}

		Database.markBagClosed(uuid);
		Log.debug("[BagGUI] " + "Remaining Open Bags: " + Database.getOpenBags().size());
    	Log.debug("[BagGUI] Unregistering listener for " + player.getName());
		//Unregister this GUI from listening to events.
		Main.unregisterListener(this);
		
		HavenEvents.callEvent(new BagCloseEvent(inv, player, bagItem, Database.getBag(uuid), forced));
		EventCommands.onBagClose(player);
		
		//UpdateTimestamp();
		return true;
    }
    
    /*void UpdateTimestamp() {
    	Log.Debug(plugin, "Updating timestamp for " + bag);
    	Main.timeTable.Set(
    		String.format("%s/%s", PDC.GetString(bagItem, "bag-owner"), PDC.GetString(bagItem, "bag-uuid")),
    			System.currentTimeMillis() / 1000L);
    	Main.timeTable.SaveConfig();
    }*/
    
    // Obsolete, removed feature.
    /*void GivePlayerBagBack() {
    	if(!Main.config.GetBool("keep-bags")){ 
    		HavenBags.ReturnBag(bagItem, player);
    	}
    }*/
    
    
  /**
   * Prevents dropping bag items while they are currently marked open.
   *
   * @param event player drop item event
   */
    @EventHandler
    public void onItemDrop(PlayerDropItemEvent event) {
        Item droppedItem = event.getItemDrop();
        ItemStack item = droppedItem.getItemStack();
        if(ItemFactory.isBag(item)) {
        	if(Database.isBagOpen(item)) {
        		event.setCancelled(true);
        	}
        }
    }
}
