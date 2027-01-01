package valorless.havenbags.hooks;

import com.nexomc.nexo.api.NexoBlocks;
import com.nexomc.nexo.api.NexoItems;
import com.nexomc.nexo.api.events.NexoItemsLoadedEvent;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.Main;
import valorless.havenbags.features.CustomBags;
import valorless.havenbags.config.Config;
import valorless.havenbags.logging.Log;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Integration hook for the Nexo plugin.
 * <p>
 * Nexo is a custom items and blocks plugin that allows server owners to create
 * unique items with custom textures, properties, and behaviors. This hook enables
 * HavenBags to work with Nexo's custom items and blocks.
 * </p><p>
 * The hook is registered when Nexo is present on the server.
 * Additionally, this hook implements {@link Listener} to track when Nexo items
 * are fully loaded and ready for use.
 */
public class NexoHook implements Listener {

	private static boolean hooked = false;
	private static JavaPlugin plugin = null;

	/**
	 * Indicates whether Nexo items have been loaded and are ready for use.
	 * <p>
	 * This flag is set to {@code true} when the {@link NexoItemsLoadedEvent} is fired,
	 * signaling that all Nexo custom items are available.
	 */
	public static boolean ready = false;

	/**
	 * Event handler for Nexo items loaded event.
	 * <p>
	 * This method is called when Nexo finishes loading all custom items.
	 * It sets the {@link #ready} flag and initializes custom bag templates.
	 *
	 * @param event the NexoItemsLoadedEvent triggered when items are loaded
	 */
	@EventHandler
	public void onItemsLoaded(NexoItemsLoadedEvent event) {
		Log.info("Nexo Ready.");
		ready = true;
		CustomBags.init();
	}
	
	/**
	 * Attempts to hook into Nexo.
	 * <p>
	 * Checks if Nexo is installed and logs the integration status.
	 * The hook is active only when the plugin is detected.
	 * </p><p>
	 * Note: Even after hooking, items may not be immediately available.
	 * Check the {@link #ready} flag to ensure items are loaded.
	 */
	public NexoHook() {
		Log.debug("Attempting to hook Nexo.");
		if (Bukkit.getPluginManager().getPlugin("Nexo") != null) {
			plugin = (JavaPlugin)Bukkit.getPluginManager().getPlugin("Nexo");
			Log.info("Nexo integrated!");
			hooked = true;
			Main.plugin.getServer().getPluginManager().registerEvents(this, Main.plugin);
		} else {
			Log.debug("Nexo not detected.");
		}

	}

	/**
	 * Checks if Nexo is currently hooked.
	 * <p>
	 * This method verifies whether Nexo is present and available for integration.
	 * 
	 * @return {@code true} if Nexo was detected when the hook was constructed
	 */
	public static boolean isHooked() {
		return hooked;
	}

	/**
	 * Gets the Nexo plugin instance.
	 * <p>
	 * This instance can be used to access Nexo functionality directly.
	 * 
	 * @return the Nexo plugin instance as a JavaPlugin, or {@code null} if not hooked
	 */
	public static JavaPlugin getPlugin() {
		return plugin;
	}

	/**
	 * Retrieves all recipe configuration sections from a Nexo config file.
	 * <p>
	 * This method extracts all top-level configuration sections from the provided
	 * config twice, which typically represent individual recipes in Nexo's format.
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
	 * Checks whether an item is a Nexo custom item.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item is custom
	 */
	public static Boolean isNexoItem(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return NexoItems.idFromItem(item) != null;
	}

	/**
	 * Gets the Nexo identifier of an item.
	 * @param item item to inspect
	 * @return the custom item identifier, or {@code null} if unavailable or not custom
	 */
	public static String getItemId(ItemStack item) {
		if (!isHooked()) {
			return null;
		}
		return NexoItems.idFromItem(item);
	}

	/**
	 * Checks whether an item represents a Nexo custom block.
	 * @param item item to check
	 * @return {@code true} if the hook is available and the item represents a custom block
	 */
	public static Boolean isNexoBlock(ItemStack item) {
		if (!isHooked()) {
			return false;
		}
		return NexoBlocks.isCustomBlock(item);
	}

	/**
	 * Checks whether a placed block is a Nexo custom block.
	 * @param block block to check
	 * @return {@code true} if the hook is available and the block is custom
	 */
	public static Boolean isNexoBlock(Block block) {
		if (!isHooked()) {
			return false;
		}
		return NexoBlocks.isCustomBlock(block);
	}

	/**
	 * Builds a Nexo item from its identifier.
	 * @param id custom item identifier
	 * @return the built item stack
	 * @throws Exception if Nexo was not detected
	 */
	public static ItemStack getItem(String id) throws Exception {
		if (!isHooked()) {
			throw new Exception("NexoHook.getItem() called but Nexo is not hooked.");
		}
		return NexoItems.itemFromId(id).build();
	}

	/**
	 * Gets the block data for a Nexo block identifier.
	 * @param id custom block identifier
	 * @return the block data, or {@code null} if the hook is unavailable
	 */
	public static BlockData getBlockData(String id) {
		if (!isHooked()) {
			return null;
		}
		return NexoBlocks.blockData(id);
	}

	/**
	 * Gets the placement sound key for a Nexo note block mechanic.
	 * @param id custom block identifier
	 * @return the placement sound key, or {@code null} if the hook is unavailable
	 */
	public static String getBlockPlaceSound(String id) {
		if (!isHooked()) {
			return null;
		}
		return NexoBlocks.noteBlockMechanic(id).getBlockSounds().getPlaceSound();
	}

	/**
	 * Places a Nexo block at the given block's location if the hook is available.
	 * @param id custom block identifier
	 * @param block block whose location will be used
	 */
	public static void placeBlock(String id, Block block) {
		if (!isHooked()) {
			return;
		}
		NexoBlocks.place(id, block.getLocation());
	}

}
