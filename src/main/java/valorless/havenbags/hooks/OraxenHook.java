package valorless.havenbags.hooks;

import io.th0rgal.oraxen.api.OraxenBlocks;
import io.th0rgal.oraxen.api.OraxenItems;
import io.th0rgal.oraxen.api.events.OraxenItemsLoadedEvent;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.Main;
import valorless.havenbags.config.Config;
import valorless.havenbags.logging.Log;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Integration hook for the Oraxen plugin.
 * <p>
 * Oraxen is a custom items and blocks plugin that allows server owners to create
 * unique items with custom textures, properties, and behaviors. This hook enables
 * HavenBags to work with Oraxen's custom items and blocks.
 * </p><p>
 * The hook is registered when Oraxen is present on the server.
 * Additionally, this hook implements {@link Listener} to track when Oraxen items
 * are fully loaded and ready for use.
 */
public class OraxenHook implements Listener {

	private static boolean hooked = false;
	private static JavaPlugin plugin = null;

	/**
	 * Indicates whether Oraxen items have been loaded and are ready for use.
	 * <p>
	 * This flag is set to {@code true} when the {@link OraxenItemsLoadedEvent} is fired,
	 * signaling that all Oraxen custom items are available.
	 */
	public static boolean ready = false;

	/**
	 * Event handler for Oraxen items loaded event.
	 * <p>
	 * This method is called when Oraxen finishes loading all custom items.
	 * It sets the {@link #ready} flag to indicate that Oraxen is fully initialized.
	 *
	 * @param event the OraxenItemsLoadedEvent triggered when items are loaded
	 */
	@EventHandler
	public void onItemsLoaded(OraxenItemsLoadedEvent event) {
		Log.info("Oraxen Ready.");
		ready = true;
	}

	/**
	 * Attempts to hook into Oraxen.
	 * <p>
	 * Checks if Oraxen is installed and logs the integration status.
	 * The hook is active only when the plugin is detected.
	 * </p><p>
	 * Note: Even after hooking, items may not be immediately available.
	 * Check the {@link #ready} flag to ensure items are loaded.
	 */
	public OraxenHook() {
		Log.debug("Attempting to hook Oraxen.");
		if (Bukkit.getPluginManager().getPlugin("Oraxen") != null) {
			plugin = (JavaPlugin)Bukkit.getPluginManager().getPlugin("Oraxen");
			Log.info("Oraxen integrated!");
			hooked = true;
			Main.plugin.getServer().getPluginManager().registerEvents(this, Main.plugin);
		} else {
			Log.debug("Oraxen not detected.");
		}

	}

	/**
	 * Checks if Oraxen is currently hooked.
	 * <p>
	 * This method verifies whether Oraxen is present and available for integration.
	 * 
	 * @return {@code true} if Oraxen was detected when the hook was constructed
	 */
	public static boolean isHooked() {
		return hooked;
	}

	/**
	 * Gets the Oraxen plugin instance.
	 * <p>
	 * This instance can be used to access Oraxen functionality directly.
	 * 
	 * @return the Oraxen plugin instance as a JavaPlugin, or {@code null} if not hooked
	 */
	public static JavaPlugin getPlugin() {
		return plugin;
	}

	/**
	 * Retrieves all recipe configuration sections from a Oraxen config file.
	 * <p>
	 * This method extracts all top-level configuration sections from the provided
	 * config twice, which typically represent individual recipes in Oraxen's format.
	 *
	 * @param config the configuration file to extract recipes from
	 * @return a list containing each top-level configuration section twice
	 */
	@SuppressWarnings("rawtypes")
	public static List<ConfigurationSection> getRecipes(Config config) {
		List<ConfigurationSection> list = new ArrayList<ConfigurationSection>();
		Iterator keys = config.getFile().getConfig().getKeys(false).iterator();

		Object o;
		while(keys.hasNext()) {
			o = keys.next();
			list.add(config.getConfigurationSection(o.toString()));
		}

		keys = config.getFile().getConfig().getKeys(false).iterator();

		while(keys.hasNext()) {
			o = keys.next();
			list.add(config.getConfigurationSection(o.toString()));
		}

		return list;
	}

	/**
	 * Checks whether an item is an Oraxen custom item.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item is custom
	 */
	public static Boolean isOraxenItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return OraxenItems.exists(item);
	}

	/**
	 * Gets the Oraxen identifier of an item.
	 * @param item item to inspect
	 * @return the custom item identifier, or {@code null} if unavailable or not custom
	 */
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return OraxenItems.getIdByItem(item);
	}

	/**
	 * Checks whether an item represents an Oraxen custom block.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item represents a custom block
	 */
	public static Boolean isOraxenBlock(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return OraxenBlocks.isOraxenBlock(getItemId(item));
	}

	/**
	 * Checks whether a placed block is an Oraxen custom block.
	 * @param block block to check
	 * @return {@code true} if the hook is available and the block is custom
	 */
	public static Boolean isOraxenBlock(Block block) {
		if (!isHooked()) {
			return false;
		}
		return OraxenBlocks.isOraxenBlock(block);
	}

	/**
	 * Builds an Oraxen item from its identifier.
	 * @param id custom item identifier
	 * @return the built item stack
	 * @throws Exception if Oraxen was not detected
	 */
	public static ItemStack getItem(String id) throws Exception {
		if (!isHooked()) {
			throw new Exception("OraxenHook.getItem() called but Oraxen is not hooked.");
		}
		return OraxenItems.getItemById(id).build();
	}

	/**
	 * Gets the block data for an Oraxen block identifier.
	 * @param id custom block identifier
	 * @return the block data, or {@code null} if the hook is unavailable
	 */
	public static BlockData getBlockData(String id) {
		if (!isHooked()) {
			return null;
		}
		return OraxenBlocks.getOraxenBlockData(id);
	}

	/**
	 * Gets the placement sound key for an Oraxen block's block data.
	 * @param id custom block identifier
	 * @return the placement sound key, or {@code null} if the hook is unavailable
	 */
	@SuppressWarnings("deprecation")
	public static String getBlockPlaceSound(String id) {
		if (!isHooked()) {
			return null;
		}
		return OraxenBlocks.getOraxenBlockData(id).getSoundGroup().getPlaceSound().getKey().toString();
	}

	/**
	 * Places an Oraxen block at the given block's location if the hook is available.
	 * @param id custom block identifier
	 * @param block block whose location will be used
	 */
	public static void placeBlock(String id, Block block) {
		if (!isHooked()) {
			return;
		}
		OraxenBlocks.place(id, block.getLocation());
	}

}
