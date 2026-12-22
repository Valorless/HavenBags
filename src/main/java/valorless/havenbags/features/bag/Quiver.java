package valorless.havenbags.features.bag;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;

import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;
import valorless.havenbags.Database.BagSimple;

/**
 * Supplies arrows from bags when players use bows or crossbows.
 */
public class Quiver implements Listener {
	
	List<BagSimple> bags = new ArrayList<>();
	
  /** Projectile item types that can be drawn from quiver bags. */
  public static final List<Material> Projectiles = List.of(Material.ARROW, Material.SPECTRAL_ARROW, Material.TIPPED_ARROW);

  /**
   * Registers this listener.
   */
	public static void init() {
		Log.debug("Registering Quiver");
		Main.registerListener(new Quiver());
	}
	
  /**
   * Handles bow/crossbow interaction and inserts projectiles from bags when needed.
   *
   * @param event player interact event
   */
	@EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
		if(Main.config.getBool("quiver-bags") == false) return;
		if(!Database.isReady()) {
			return;
		}
		if(event.getAction() != Action.RIGHT_CLICK_AIR  && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();
        if(player.getGameMode() == GameMode.CREATIVE) return;
        ItemStack hand = player.getInventory().getItemInMainHand();
        if(hand.getType() != Material.BOW && hand.getType() != Material.CROSSBOW) return;
        ItemStack offhand = player.getInventory().getItemInOffHand();
        if(hand.getItemMeta() instanceof CrossbowMeta cross) {
    		if(cross.hasChargedProjectiles()) return;
    	}
    	
		Log.debug("[Quiver] Fetching bags.");
		Log.debug("[Quiver] " + player.getName());
    	bags = HavenBags.getBagsDataInInventory(player);
    	if(bags.isEmpty()) return;

    	if(Main.config.getInt("quiver-shield-fix") == 1){ // Semi-fix
    		if(offhand.getType() != Material.AIR && !hasProjectile(player)) {
    			if (offhand.getType() == Material.SHIELD && hand.getType() == Material.BOW ||
    					offhand.getType() == Material.SHIELD && hand.getType() == Material.CROSSBOW) {
    				event.setCancelled(true);
    			}
    		}
    	}
    	else if(Main.config.getInt("quiver-shield-fix") == 2){ // Disable quiver
    		if(offhand.getType() != Material.AIR) {
    			if (offhand.getType() == Material.SHIELD) {
    				return;
    			}
    		}
    	}
    	
    	if(offhand.getType() != Material.AIR) {
    		if(ItemFactory.isBag(offhand) && !hasProjectile(player)) {
				BagSimple quiver = new BagSimple(offhand, Database.getBag(ItemFactory.getBagUUID(offhand)).getContent());
				if(quiver != null) {
					if(hasFreeSpace(player)) {
						//Log.Info(Main.plugin, "Free space");
						ItemStack arrow = drawArrow(hand, quiver, player);
						//Log.Info(Main.plugin, arrow.toString());
						if(arrow == null) return;
						Map<Integer, ItemStack> leftover = player.getInventory().addItem(arrow);
						leftover.forEach((key, value) ->
								player.getWorld().dropItem(player.getLocation(), value));
						return;
					}else {
						player.sendMessage(Lang.get("prefix") + Lang.get("quiver-no-space"));
						return;
					}
				}
			}
    	}
    	if(!hasProjectile(player)) {
			if(hasFreeSpace(player)) {
				for(BagSimple bag : bags) {
					//Log.Info(Main.plugin, "Free space");
					ItemStack arrow = drawArrow(hand, bag, player);
					//Log.Info(Main.plugin, (arrow == null) ? "null" : arrow.toString());
					if(arrow == null) continue;
					Map<Integer, ItemStack> leftover = player.getInventory().addItem(arrow);
					leftover.forEach((key, value) ->
							player.getWorld().dropItem(player.getLocation(), value));
					return;
				}
			}else {
				player.sendMessage(Lang.get("prefix") + Lang.get("quiver-no-space"));
				return;
			}
		}
    }

    @SuppressWarnings("unused")
	private boolean consumeArrowFromSpecificQuiver(BagSimple bag, Player player) {
    	for(ItemStack item : bag.content) {
    		if(item == null) continue;
    		if(item.getType() == Material.ARROW) {
    			int amount = item.getAmount() -1;
    			item.setAmount(amount);
    			Database.updateBag(bag.item, bag.content);
    			ItemFactory.updateBagLore(bag.item, player);
    			return true;
    		}
    	}
    	return false;
    }

  /**
   * Checks whether a specific quiver contains at least one standard arrow.
   *
   * @param bag quiver bag to inspect
   * @return {@code true} when at least one arrow is present
   */
  @SuppressWarnings("unused")
	public boolean hasArrowInSpecificQuiver(BagSimple bag) {
    	for(ItemStack item : bag.content) {
    		if(item == null) continue;
    		if(item.getType() == Material.ARROW) return true;
    	}
    	return false;
    }

    @SuppressWarnings("unused")
	private boolean consumeArrowFromQuiver(Player player) {
    	for(BagSimple bag : bags) {
    		for(ItemStack item : bag.content) {
        		if(item == null) continue;
    			if(item.getType() == Material.ARROW) {
    				int amount = item.getAmount() -1;
    				item.setAmount(amount);
        			Database.updateBag(bag.item, bag.content);
        			ItemFactory.updateBagLore(bag.item, player);
    				return true;
    			}
    		}
    	}
    	return false;
    }

  /**
   * Checks whether any tracked quiver bag for this handler contains a standard arrow.
   *
   * @param player player context for the check
   * @return {@code true} when at least one arrow is present in any bag
   */
  @SuppressWarnings("unused")
	public boolean hasArrowInQuiver(Player player) {
    	for(BagSimple bag : bags) {
    		for(ItemStack item : bag.content) {
        		if(item == null) continue;
    			if(item.getType() == Material.ARROW) return true;
    		}
    	}
    	return false;
    }

  /**
   * Checks whether the player already has a valid projectile in inventory.
   *
   * @param player player to inspect
   * @return {@code true} when any supported projectile is found
   */
	public boolean hasProjectile(Player player) {
    	for(Material valid : Projectiles) {
    		if(player.getInventory().contains(valid)) {
    			return true;
    		}
    	}
    	return false;
    }

      /**
       * Checks whether the player inventory has space for an added projectile.
       *
       * @param player player to inspect
       * @return {@code true} when inventory contains an empty slot
       */
	public boolean hasFreeSpace(Player player) {
    	for(ItemStack item : player.getInventory().getContents()) {
    		if(item == null) return true;
    		if(item.getType() == Material.AIR) return true;
    		//if(item.getType() == Material.ARROW) return true;
    	}
    	
    	return false;
    }
    
    private ItemStack drawArrow(ItemStack hand, BagSimple bag, Player player) {
    	for(ItemStack item : bag.content) {
    		if(item == null) continue;
    		for(Material valid : Projectiles) {
    			if(item.getType() == valid) {
    				ItemStack clone = item.clone();
    				int amount = item.getAmount() -1;
    				item.setAmount(amount);
    				Database.updateBag(bag.item, bag.content);
    				ItemFactory.updateBagLore(bag.item, player);
    				//Log.Info(Main.plugin, item.toString());

    				clone.setAmount(1);
    				return clone;
    			}
    		}

    	}
    	
    	return null;
    }
}
