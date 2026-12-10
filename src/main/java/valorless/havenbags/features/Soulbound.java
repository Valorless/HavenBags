package valorless.havenbags.features;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

/**
 * Preserves bag items across death and restores them on respawn.
 */
public class Soulbound implements Listener {
    private final Map<UUID, List<ItemStack>> savedItems = new HashMap<>();
	
  /**
   * Registers this listener.
   */
	public static void init() {
		Log.debug("Registering Soulbound");
        Main.registerListener(new Soulbound());
	}

  /**
   * Captures bag drops on death so they can be returned after respawn.
   *
   * @param event player death event
   */
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
    	if(!Main.config.getBool("soulbound")) return;
        Player player = event.getEntity();
        if(player.getWorld().getGameRuleValue(GameRule.KEEP_INVENTORY)) return;
        UUID playerId = player.getUniqueId();
        List<ItemStack> toKeep = new ArrayList<>();

        Iterator<ItemStack> iterator = event.getDrops().iterator();
        while (iterator.hasNext()) {
            ItemStack item = iterator.next();

            if (HavenBags.isBag(item)) {
                toKeep.add(item.clone()); // Save item for respawn
                iterator.remove(); // Prevent dropping
            }
        }

        if (!toKeep.isEmpty()) {
            savedItems.put(playerId, toKeep);
        }
    }

  /**
   * Restores saved bag items after player respawn.
   *
   * @param event player respawn event
   */
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
    	if(!Main.config.getBool("soulbound")) return;
        Player player = event.getPlayer();
        if(player.getWorld().getGameRuleValue(GameRule.KEEP_INVENTORY)) return;
        UUID playerId = player.getUniqueId();

        if (savedItems.containsKey(playerId)) {
            List<ItemStack> items = savedItems.remove(playerId);
            for (ItemStack item : items) {
                player.getInventory().addItem(item); // Give item back on respawn
            }
        }
    }
}
