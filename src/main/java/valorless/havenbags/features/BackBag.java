package valorless.havenbags.features;

import java.util.HashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitTask;

import valorless.havenbags.Main;
import valorless.havenbags.datamodels.BagArmorStand;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.tags.TagType;
import valorless.valorlessutils.tags.Tags;

/**
 * Manages visual back-bag armor stands for online players.
 */
public class BackBag implements Listener {
	
	/** Active player-to-armor-stand trackers. */
	public static HashMap<Player, BagArmorStand> tracking = new HashMap<Player, BagArmorStand>();
	/** Periodic cleanup task that removes rogue armor stands. */
	public static BukkitTask cleantask;

	/**
	 * Registers this feature and restores trackers for currently online players.
	 */
	public static void init() {
		if(!Main.config.getBool("back-bag.enabled")) return;
		Log.debug("Registering BackBag");
		Main.registerListener(new BackBag());
		
		Restore();
		CleanupTask();
	}
	
	/**
	 * Starts tracking back-bag visuals for a player when they join.
	 *
	 * @param event join event
	 */
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		if(!Main.config.getBool("back-bag.enabled")) return;
		
		Player player = event.getPlayer();

		BagArmorStand tracker = new BagArmorStand(player, Main.plugin);
		tracking.put(player, tracker);
	}
	
	private static void Restore() {
		for(Player player : Bukkit.getOnlinePlayers()) {
			BagArmorStand tracker = new BagArmorStand(player, Main.plugin);
			tracking.put(player, tracker);
		}
	}

	private static void CleanupTask() {
		cleantask = Bukkit.getScheduler().runTaskTimer(Main.plugin, () -> {
	        Bukkit.getWorlds().forEach(world -> {
	            world.getEntitiesByClass(ArmorStand.class).forEach(stand -> {
	                // Not tagged with HavenBags
	                if (Tags.Has(
	                        Main.plugin, 
	                        stand.getPersistentDataContainer(), 
	                        "HavenBags", 
	                        TagType.STRING)) {

	                    boolean tracked = tracking.values().stream()
	                        .anyMatch(tracker -> tracker.getStand() != null && tracker.getStand().equals(stand));

	                    if (!tracked) {
	                        stand.remove();
	                        Log.debug("Removed rogue armor stand: " + stand.getUniqueId());
	                    }
	                }
	            });
	        });
	    }, 100L, 100L); // 5-second delay and repeat
	}
}
