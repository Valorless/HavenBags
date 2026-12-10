package valorless.havenbags.prevention;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.utils.Utils;

/**
 * Splits accidentally stacked bag items into unique single-item bags to prevent clone issues.
 */
public class CloneListener implements Listener{

	/**
	 * Registers this prevention listener.
	 */
	public static void init() {
		Log.debug("Registering CloneListener");
		Main.registerListener(new CloneListener());
	}

	/**
	 * Processes player inventory after close to split stacked bags if needed.
	 *
	 * @param event inventory close event
	 */
	@EventHandler
	public void onInventoryClose(InventoryCloseEvent event){
		//Log.Debug(Main.plugin, event.getEventName());
		//Log.Debug(Main.plugin, event.getView().getPlayer().getName());
		//Log.Debug(Main.plugin, event.getPlayer().getName());
		//Log.Debug(Main.plugin, event.getInventory().getType().name());
		//for(ItemStack item : event.getPlayer().getInventory().getContents()) {
		//	if(item == null) continue;
		//	Log.Debug(Main.plugin, item.getType().name());
		//}
		Process(event.getPlayer());
    }
	
	/**
	 * Processes player inventory after clicks to split stacked bags if needed.
	 *
	 * @param event inventory click event
	 */
	@EventHandler
	public void onInventoryClick(InventoryClickEvent event) {
		//Log.Debug(Main.plugin, event.getEventName());
		//Log.Debug(Main.plugin, event.getWhoClicked().getName());
		//Log.Debug(Main.plugin, event.getInventory().getType().name());
		Process(event.getWhoClicked());
	}
	
	/**
	 * Scans an entity inventory and ensures every bag stack is split into unique UUID bags.
	 *
	 * @param entity inventory owner to process
	 */
	public void Process(HumanEntity entity) {
		Player player = (Player)entity;
		for(ItemStack item : player.getInventory().getContents()) {
			if(item == null) continue;
			if(item.getItemMeta() == null) { return; }
			
			if(PDC.has(item, "uuid")) {
				while(item.getAmount() > 1) {
					Log.debug("[CloneListener] " + "Stacked bag found!");
					
					ItemStack clone = item.clone();
					clone.setAmount(1);
					
					ItemMeta meta = clone.getItemMeta();
					
					List<Placeholder> placeholders = new ArrayList<Placeholder>();
	            	placeholders.add(new Placeholder("%size%", PDC.getInteger(clone, "size")));
					
					boolean canbind = PDC.getBoolean(clone, "binding");
					if(canbind) {
						meta.setDisplayName(Lang.get("bag-unbound-name"));
						List<String> lore = new ArrayList<String>();
						for (String l : Lang.lang.getStringList("bag-lore")) {
				        	if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
				        }
				        if(PDC.has(clone, "size")) {
				        	lore.add(Lang.parse(Lang.get("bag-size"), placeholders, player));
				        }
						meta.setLore(lore);
						clone.setItemMeta(meta);
					}else {
						meta.setDisplayName(Lang.get("bag-ownerless-unused"));
						List<String> lore = new ArrayList<String>();
						for (String l : Lang.lang.getStringList("bag-lore")) {
				        	if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
				        }
				        if(PDC.has(clone, "size")) {
				        	lore.add(Lang.parse(Lang.get("bag-size"), placeholders, player));
				        }
						meta.setLore(lore);
						clone.setItemMeta(meta);
					}
					
					
					Log.debug("[CloneListener] " + "Giving cloned bag a new id");
					PDC.setString(clone, "uuid", UUID.randomUUID().toString());
					PDC.setString(clone, "owner", "null");

					Log.debug("[CloneListener] " + "Splitting bags apart");
					item.setAmount(item.getAmount() - 1);
					player.getInventory().addItem(clone);
				}
			}
        }
	}
}
