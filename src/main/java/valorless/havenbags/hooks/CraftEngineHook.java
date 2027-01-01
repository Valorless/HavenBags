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
 * Provides plugin detection and access to CraftEngine custom items.
 */
public class CraftEngineHook {
	
	/** Attempts to detect CraftEngine and logs whether it is present. */
	public static void Hook() {
		Log.debug("Attempting to hook CraftEngine.");
		if (Bukkit.getPluginManager().getPlugin("CraftEngine") != null) {
    		Log.info("CraftEngine integrated!");
		}else {
			Log.debug("CraftEngine not detected.");
		}
	}
	
	/**
	 * Checks whether CraftEngine is present on the server.
	 * @return {@code true} if CraftEngine is registered
	 */
	public static boolean isHooked() {
		return Bukkit.getPluginManager().getPlugin("CraftEngine") != null;
	}
	
	/**
	 * Gets the CraftEngine plugin instance.
	 * @return the plugin instance, or {@code null} if it is not present
	 */
	public static JavaPlugin getPlugin() {
		return (JavaPlugin) Bukkit.getPluginManager().getPlugin("CraftEngine");
	}
	
	/**
	 * Checks whether an item is a CraftEngine custom item.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item is custom
	 */
	public static Boolean isCraftEngineItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CraftEngineItems.isCustomItem(item);
	}
	
	/**
	 * Gets the CraftEngine identifier of an item.
	 * @param item item to inspect
	 * @return the custom item identifier, or {@code null} if unavailable or not custom
	 */
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return CraftEngineItems.byItemStack(item) != null ? CraftEngineItems.byItemStack(item).id().toString() : null;
	}
	
	/**
	 * Builds a CraftEngine item from its identifier.
	 * @param id custom item identifier
	 * @return the built item stack
	 * @throws Exception if CraftEngine is not present
	 */
	public static ItemStack getItem(String id) throws Exception {
		if (!isHooked()) {
			throw new Exception("CraftEngineHook.getItem() called but CraftEngine is not hooked.");
		}
		return CraftEngineItems.byId(id).buildBukkitItem();
	}
}