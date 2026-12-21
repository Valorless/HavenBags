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
 * Provides detection, logging, and access to the plugin instance.
 */
public class ItemsAdderHook {
	
	/** Attempts to detect ItemsAdder and logs whether integration is active. */
	public static void Hook() {
		Log.debug("Attempting to hook ItemsAdder.");
		if (Bukkit.getPluginManager().getPlugin("ItemsAdder") != null) {
    		Log.info("ItemsAdder integrated!");
		}else {
			Log.debug("ItemsAdder not detected.");
		}
	}
	
	/** Returns true when ItemsAdder is present on the server. */
	public static boolean isHooked() {
		return Bukkit.getPluginManager().getPlugin("ItemsAdder") != null;
	}
	
	/** Returns the ItemsAdder plugin instance. */
	public static JavaPlugin getPlugin() {
		return (JavaPlugin) Bukkit.getPluginManager().getPlugin("ItemsAdder");
	}
	
	/** Checks if the given item is a ItemsAdder custom item. */
	public static Boolean isItemsAdderItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CustomStack.byItemStack(item) != null;
	}
	
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return CustomStack.byItemStack(item) != null ? CustomStack.byItemStack(item).getId() : null;
	}
	
	/** Checks if the given item is a ItemsAdder custom block. */
	public static Boolean isItemsAdderBlock(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return CustomBlock.byItemStack(item) != null;
	}
	
	/** Checks if the given block is a ItemsAdder custom block. */
	public static Boolean isItemsAdderBlock(Block block) {
		if (!isHooked()) {
			return false;
		}
		return CustomBlock.byAlreadyPlaced(block) != null;
	}
	
	/** Returns a ItemsAdder item ItemStack from its id. */
	public static ItemStack getItem(String id) {
		if (!isHooked()) {
			return null;
		}
		return CustomStack.getInstance(id).getItemStack();
	}
	
	/** Returns BlockData for a ItemsAdder block id. */
	public static BlockData getBlockData(String id) {
		if (!isHooked()) {
			return null;
		}
		return CustomBlock.getInstance(id).getBaseBlockData();
	}
	
	/** Returns the place sound key for a ItemsAdder note block mechanic id. */
	@SuppressWarnings("deprecation")
	public static String getBlockPlaceSound(String id) {
		if (!isHooked()) {
			return null;
		}
		return CustomBlock.getInstance(id).getBaseBlockData().getSoundGroup().getPlaceSound().getKey().toString();
	}
	
	/** Places a ItemsAdder block at the specified location. */
	public static void placeBlock(String id, Block block) {
		if (!isHooked()) {
			return;
		}
		CustomBlock.place(id, block.getLocation());
	}
}