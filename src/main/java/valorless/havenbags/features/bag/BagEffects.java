package valorless.havenbags.features.bag;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Registry;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import valorless.havenbags.Database;
import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;

/**
 * Applies configured potion effects while players carry bags with active effect ids.
 */
public class BagEffects implements Listener {
	
	/**
	 * Effect descriptor containing display name and potion amplifier mapping.
	 */
	public static class BagEffect {
		/** Display name shown in GUI/config contexts. */
		public String name;
		/** Potion effects and configured amplifier levels. */
		public HashMap<PotionEffectType, Integer> potions = new HashMap<>();
		
		/**
		 * Creates a bag effect descriptor.
		 *
		 * @param name display name
		 * @param potions potion mapping and levels
		 */
		public BagEffect(String name, HashMap<PotionEffectType, Integer> potions) {
			this.name = name;
			this.potions = potions;
		}
	}
	
	/** Loaded effect definitions keyed by config id. */
	public static HashMap<String, BagEffect> effects = new HashMap<>();
	private static final HashMap<UUID, BukkitTask> tasks = new HashMap<>();

	/**
	 * Registers this feature and schedules tasks for online players.
	 */
	public static void init() {
		Log.debug("Registering BagEffects");
		Main.registerListener(new BagEffects());
		loadEffects();
		reload();
	}
	
	/**
	 * Recreates per-player effect tasks for all online players.
	 */
	public static void reload() {
		tasks.clear();
		Bukkit.getOnlinePlayers().forEach(BagEffects::createTask);
	}
	
	/**
	 * Cancels all active per-player bag effect tasks.
	 */
	public static void shutdown() {
		tasks.forEach((uuid, task) -> task.cancel());
	}
	
	/**
	 * Loads bag effect definitions from the effects configuration.
	 */
	public static void loadEffects() {
		Object[] f = Main.effects.getConfigurationSection("effects").getKeys(false).toArray();
		Log.debug("[BagEffects] " + "Effects: " + f.length);
		for(int i = 0; i < f.length; i++) {
			String id = String.valueOf(f[i]);
			String name = Lang.parse(Main.effects.getString(String.format("effects.%s.displayname", id)), null);
			HashMap<PotionEffectType, Integer> potions = new HashMap<>();
			for(Object e : Main.effects.getConfigurationSection(String.format("effects.%s.potions", id)).getKeys(false).toArray()) {
				PotionEffectType type = null;
				try {
					type = getPotionType(e.toString());
				} catch (Exception e1) {
					Log.error(e1.getMessage());
					//e1.printStackTrace();
					continue;
				}
				Integer level = Main.effects.getInt(String.format("effects.%s.potions.%s", id, e.toString()));
				potions.put(type, level);
			}
			
			BagEffect effect = new BagEffect(name, potions);
			effects.put(id, effect);

			Log.debug("[BagEffects] " + "Effect: " + id);
		}
	}
	
	/**
	 * Checks whether an effect id exists.
	 *
	 * @param id effect id
	 * @return {@code true} if loaded
	 */
	public static boolean hasEffect(String id) {
		return effects.containsKey(id);
	}
	
	/**
	 * Gets a loaded effect by id.
	 *
	 * @param id effect id
	 * @return effect descriptor, or {@code null} if missing
	 */
	public static BagEffect getEffect(String id){
		return effects.get(id);
	}
	
	/**
	 * Gets the configured display name for an effect id.
	 *
	 * @param id effect id
	 * @return display name or {@code "null"} if missing
	 */
	public static String getEffectDisplayname(String id) {
		return effects.containsKey(id) ? effects.get(id).name : "null";
	}
	
	/**
	 * Returns all loaded effect ids.
	 *
	 * @return list of effect keys
	 */
	public static List<String> getEffectNames(){
		return effects.keySet().stream().toList();
	}
	
	/**
	 * Resolves a potion effect type from legacy or namespaced keys.
	 *
	 * @param key effect key from configuration
	 * @return matching potion effect type
	 * @throws Exception when key cannot be resolved
	 */
	public static PotionEffectType getPotionType(String key) throws Exception {
		for(PotionEffectType e : PotionEffectType.values()) {
			//Log.Debug(Main.plugin, e.getName());
			if(e.getName().equalsIgnoreCase(key)) return e;
		}
		for(PotionEffectType e : Registry.EFFECT) {
			//Log.Debug(Main.plugin, e.getName());
			if(e.getKey().toString().equalsIgnoreCase(key)) return e;
		}
		PotionEffectType legacy = LegacyEffect(key);
		if(legacy != null) return legacy;
		else 
		throw new Exception(String.format("Invalid PotionEffectType '%s'.", key));
	}
	
	private static PotionEffectType LegacyEffect(String key) {
		// Just as a backup for new effect names, as HavenBags is 1.20 native,
		// and new names were set in 1.21.
		// Mainly for if you use 1.21 names while on 1.20.
        return switch (key) {
            case "RESISTANCE" -> {
                Log.debug("[BagEffects] " + "Legacy Effect: RESISTANCE - PotionEffectType.DAMAGE_RESISTANCE");
                yield PotionEffectType.RESISTANCE;
            }
            case "STRENGTH" -> {
                Log.debug("[BagEffects] " + "Legacy Effect: STRENGTH - PotionEffectType.INCREASE_DAMAGE");
                yield PotionEffectType.STRENGTH;
            }
            case "HASTE" -> {
                Log.debug("[BagEffects] " + "Legacy Effect: HASTE - PotionEffectType.FAST_DIGGING");
                yield PotionEffectType.HASTE;
            }
            case "MINING_FATIGUE" -> {
                Log.debug("[BagEffects] " + "Legacy Effect: MINING_FATIGUE - PotionEffectType.SLOW_DIGGING");
                yield PotionEffectType.MINING_FATIGUE;
            }
            case "JUMP_BOOST" -> {
                Log.debug("[BagEffects] " + "Legacy Effect: JUMP_BOOST - PotionEffectType.JUMP");
                yield PotionEffectType.JUMP_BOOST;
            }
            default -> null;
        };
    }

	/**
	 * Starts bag effect task when player joins.
	 *
	 * @param e join event
	 */
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent e) {
	    createTask(e.getPlayer());
	}
	
	/**
	 * Stops and removes bag effect task when player quits.
	 *
	 * @param e quit event
	 */
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent e) {
		BukkitTask task = tasks.get(e.getPlayer().getUniqueId());
		if(task == null) return;
		task.cancel();
		tasks.remove(e.getPlayer().getUniqueId());
	}
	
	/**
	 * Starts/ensures the player's periodic bag effect task.
	 *
	 * @param player player to attach task to
	 */
	public static void createTask(Player player) {
	    UUID uuid = player.getUniqueId();

	    // Avoid duplicate tasks, just to be sure.
	    if (tasks.containsKey(uuid)) return;

        //int duration = 105;
        int duration = Main.config.getInt("effects.refresh-rate") + 5;
	    BukkitTask task = Main.runTaskTimer(() -> {
	        for(BagSimple bag : HavenBags.getBagsDataInInventory(player)) {
	        	Bag data = Database.getBag(ItemFactory.getBagUUID(bag.item));
	        	if(data.getEffect() == null) continue;
	        	if(data.getEffect().equalsIgnoreCase("null")) continue;
	        	
	        	BagEffect effect = getEffect(data.getEffect());
				effect.potions.forEach((key, value) -> player.addPotionEffect(
						new PotionEffect(key, duration, value - 1, false, false))
				);
	        }
	    }, 0L, duration-5); // 5 extra ticks to be sure it doesn't run out.

	    tasks.put(uuid, task);
	}
	
}
