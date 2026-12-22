package valorless.havenbags.hooks;

import dev.lone.itemsadder.api.CustomBlock;
import dev.lone.itemsadder.api.CustomStack;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

/**
 * Integration helper for ItemsAdder.
 * Provides plugin detection and access to ItemsAdder custom items and blocks.
 */
public class ItemsAdderHook {
	
	/** Attempts to detect ItemsAdder and logs whether it is present. */
	public static void Hook() {
		Log.debug("Attempting to hook ItemsAdder.");
		if (Bukkit.getPluginManager().getPlugin("ItemsAdder") != null) {
    		Log.info("ItemsAdder integrated!");
		}else {
			Log.debug("ItemsAdder not detected.");
		}
	}
	
	/**
	 * Checks whether ItemsAdder is present on the server.
	 * @return {@code true} if ItemsAdder is registered
	 */
	public static boolean isHooked() {
		return Bukkit.getPluginManager().getPlugin("ItemsAdder") != null;
	}
	
	/**
	 * Gets the ItemsAdder plugin instance.
	 * @return the plugin instance, or {@code null} if it is not present
	 */
	public static JavaPlugin getPlugin() {
		return (JavaPlugin) Bukkit.getPluginManager().getPlugin("ItemsAdder");
	}
	
	/**
	 * Checks whether an item is an ItemsAdder custom item.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item is custom
	 */
	public static Boolean isItemsAdderItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CustomStack.byItemStack(item) != null;
	}
	
	/**
	 * Gets the ItemsAdder identifier of an item.
	 * @param item item to inspect
	 * @return the custom item identifier, or {@code null} if unavailable or not custom
	 */
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return CustomStack.byItemStack(item) != null ? CustomStack.byItemStack(item).getId() : null;
	}
	
	/**
	 * Checks whether an item represents an ItemsAdder custom block.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item represents a custom block
	 */
	public static Boolean isItemsAdderBlock(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CustomBlock.byItemStack(item) != null;
	}
	
	/**
	 * Checks whether a placed block is an ItemsAdder custom block.
	 * @param block block to check
	 * @return {@code true} if the hook is available and the block is custom
	 */
	public static Boolean isItemsAdderBlock(Block block) {
		if (!isHooked()) {
			return false;
		}
		return CustomBlock.byAlreadyPlaced(block) != null;
	}
	
	/**
	 * Gets an ItemsAdder item from its identifier.
	 * @param id custom item identifier
	 * @return the item stack
	 * @throws Exception if ItemsAdder is not present
	 */
	public static ItemStack getItem(String id) throws Exception {
		if (!isHooked()) {
			throw new Exception("ItemsAdderHook.getItem() called but ItemsAdder is not hooked.");
		}
		return CustomStack.getInstance(id).getItemStack();
	}
	
	/**
	 * Gets the base block data for an ItemsAdder block identifier.
	 * @param id custom block identifier
	 * @return the base block data, or {@code null} if ItemsAdder is not present
	 */
	public static BlockData getBlockData(String id) {
		if (!isHooked()) {
			return null;
		}
		return CustomBlock.getInstance(id).getBaseBlockData();
	}
	
	/**
	 * Gets the placement sound key for an ItemsAdder block's base block data.
	 * @param id custom block identifier
	 * @return the placement sound key, or {@code null} if ItemsAdder is not present
	 */
	@SuppressWarnings("deprecation")
	public static String getBlockPlaceSound(String id) {
		if (!isHooked()) {
			return null;
		}
		return CustomBlock.getInstance(id).getBaseBlockData().getSoundGroup().getPlaceSound().getKey().toString();
	}
	
	/**
	 * Places an ItemsAdder block at the given block's location if the hook is available.
	 * @param id custom block identifier
	 * @param block block whose location will be used
	 */
	public static void placeBlock(String id, Block block) {
		if (!isHooked()) {
			return;
		}
		CustomBlock.place(id, block.getLocation());
	}
}