package valorless.havenbags.hooks;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import net.momirealms.craftengine.bukkit.api.CraftEngineBlocks;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.logging.Log;

/**
 * Integration helper for CraftEngine.
 * Provides detection, logging, and access to the plugin instance.
 */
public class CraftEngineHook {
	
	/** Attempts to detect CraftEngine and logs whether integration is active. */
	public static void Hook() {
		Log.debug("Attempting to hook CraftEngine.");
		if (Bukkit.getPluginManager().getPlugin("CraftEngine") != null) {
    		Log.info("CraftEngine integrated!");
		}else {
			Log.debug("CraftEngine not detected.");
		}
	}
	
	/** Returns true when CraftEngine is present on the server. */
	public static boolean isHooked() {
		return Bukkit.getPluginManager().getPlugin("CraftEngine") != null;
	}
	
	/** Returns the CraftEngine plugin instance. */
	public static JavaPlugin getPlugin() {
		return (JavaPlugin) Bukkit.getPluginManager().getPlugin("CraftEngine");
	}
	
	/** Checks if the given item is a CraftEngine custom item. */
	public static Boolean isCraftEngineItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CraftEngineItems.isCustomItem(item);
	}
	
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return CraftEngineItems.byItemStack(item) != null ? CraftEngineItems.byItemStack(item).id().toString() : null;
	}
	
	/** Returns a CraftEngine item ItemStack from its id. */
	public static ItemStack getItem(String id) {
		if (!isHooked()) {
			return null;
		}
		return CraftEngineItems.byId(id).buildBukkitItem();
	}
}