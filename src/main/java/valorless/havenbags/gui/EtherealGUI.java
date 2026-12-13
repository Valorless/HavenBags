package valorless.havenbags.gui;

import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.*;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.datamodels.EtherealBagSettings;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.features.bag.AutoSorter;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;


/**
 * Inventory GUI wrapper for viewing and editing one ethereal bag.
 */
public class EtherealGUI implements Listener {
	private final String key;
	private Inventory inv;
	/** Raw ethereal bag identifier for this GUI session. */
	public final String bagId;
	/** Current bag inventory contents being edited in the GUI. */
	public List<ItemStack> content;
	/** Owner player of the ethereal bag. */
	public Player player;
	/** Slot capacity of the bag inventory. */
	public int size;
	
	/** Mutable per-bag feature settings. */
	public EtherealBagSettings settings;
	
	/**
	 * Creates an ethereal bag GUI instance and prepares its inventory state.
	 *
	 * @param player owner of the ethereal bag
	 * @param bagId raw ethereal bag id
	 * @param viewer player who triggered the open action
	 */
    public EtherealGUI(Player player, String bagId, Player viewer) {
		this.key = EtherealBags.formatBagId(player.getUniqueId(), bagId);
		Main.registerListener(this);
		
		//Log.Info(Main.plugin, player.getName());
		//Log.Info(Main.plugin, bagId);
    	
    	Log.debug("[EtherealGUI] " + "Attempting to create and open ethereal bag " + this.key);
    	this.bagId = bagId;
    	this.player = player;
    	this.content = EtherealBags.getBagContentsOrNull(player.getUniqueId(), bagId);
    	if(this.content == null) {
    		viewer.sendMessage(Lang.parse(Lang.get("bag-does-not-exist"), viewer));
			Main.unregisterListener(this);
			return;
		}
    	this.size = this.content.size();
    	this.settings = EtherealBags.getBagSettings(player.getUniqueId(), bagId);
    	Log.debug("[EtherealGUI] " + "Ethereal bag settings: " + settings.toString());
    	
    	EtherealBags.openGUIs.add(this);
    	
    	inv = Bukkit.createInventory(player, size, bagId);

    	initializeItems();
    	
		//OpenInventory(player);
		
		//SFX.Play(Main.config.GetString("sound.open.key"), 
		//		Main.config.GetDouble("sound.open.volume").floatValue(), 
		//		Main.config.GetDouble("sound.open.pitch").floatValue(), player);
		
		Sound sound = new Sound(Main.config.getString("sound.open.key"),
    			Main.config.getDouble("sound.open.volume"),
    			Main.config.getDouble("sound.open.pitch"));
    	sound.play(player);
    }
    
	/**
	 * Populates the GUI inventory with the stored bag content list.
	 */
	public void initializeItems() {
		Log.debug("[EtherealGUI] " + "Attempting to initialize ethereal bag items");
		for(int i = 0; i < content.size(); i++) {
			inv.setItem(i, content.get(i));
		}
    }

    /**
	 * Opens this inventory for the target entity.
	 *
	 * @param ent inventory viewer
	 */
    public void openInventory(final HumanEntity ent) {
    	try {
    		ent.openInventory(inv);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
    
    /**
	 * Handles clicks in this ethereal bag inventory.
	 *
	 * @param e inventory click event
	 */
    @EventHandler
    public void onInventoryClick(final InventoryClickEvent e) {
        if (!e.getInventory().equals(inv)) return;
        if(e.getRawSlot() == -999) return;
        if(e.getHotbarButton() != -1) {
        	e.setCancelled(true);
        	return;
        }
        
        ItemStack clickedItem = e.getCurrentItem();
        ItemStack cursorItem = e.getCursor();
    	
    	boolean holdingBag = ItemFactory.isBag(cursorItem);
    	boolean clickedBag = ItemFactory.isBag(clickedItem);
    	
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
        
        
        //if (Main.config.GetBool("bags-in-bags") == true) return;
    	if(e.getRawSlot() < inv.getSize() && HavenBags.isItemBlacklisted(cursorItem)) {
        	e.setCancelled(true);
    		e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.parse(Lang.get("item-blacklisted"), player));
    		return;
    	}
		else if(e.getRawSlot() > inv.getSize() && e.isShiftClick() && HavenBags.isItemBlacklisted(clickedItem)){
            e.getWhoClicked().sendMessage(Lang.get("prefix") + Lang.get("bag-in-bag-error"));
            e.setCancelled(true);
        }

    }
    
    /**
	 * Handles inventory close and persists GUI state.
	 *
	 * @param e inventory close event
	 */
    @EventHandler
    public void onInventoryClose(final InventoryCloseEvent e) {
        if (!e.getInventory().equals(inv)) return;
        close(false);
    }
    
    /**
	 * Closes this GUI and saves current content to ethereal storage.
	 *
	 * @param forced whether closure is forced by plugin logic
	 */
    public void close(boolean forced) {
    	if(forced) {
    		Log.warning(String.format("[EtherealGUI] %s forcefully closed!", key));
    		player.closeInventory();
    	}

		//SFX.Play(Main.config.GetString("sound.close.key"), 
		//		Main.config.GetDouble("sound.close.volume").floatValue(), 
		//		Main.config.GetDouble("sound.close.pitch").floatValue(), player);
		
		Sound sound = new Sound(Main.config.getString("sound.close.key"),
    			Main.config.getDouble("sound.close.volume"),
    			Main.config.getDouble("sound.close.pitch"));
    	sound.play(player);
    	
        Log.debug("[EtherealGUI] " + "Bag closed, attempting to save ethereal bag. (" + key + ")");
        
        if(settings.autoSort) {
			Log.debug("[EtherealGUI] " + "Auto-sorting enabled, sorting bag contents. (" + key + ")");
			List<ItemStack> sorted = AutoSorter.sortInventory(Arrays.asList(inv.getContents()));
			inv.setContents(sorted.toArray(new ItemStack[0]));
		}
        
        if(!EtherealBags.updateBagContents(player.getUniqueId(), bagId, Arrays.asList(inv.getContents()))) {
			Log.error("[EtherealGUI] " + "Failed to save ethereal bag contents! (" + key + ")");
		} else {
			Log.debug("[EtherealGUI] " + "Successfully saved ethereal bag contents. (" + key + ")");
		}
		
        //Unregister this GUI from listening to event.
    	Log.debug("[EtherealGUI] Unregistering listener for " + player.getName());
		Main.unregisterListener(this);
		
		EtherealBags.openGUIs.remove(this);
    }
    
}
