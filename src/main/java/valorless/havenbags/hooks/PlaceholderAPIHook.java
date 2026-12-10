package valorless.havenbags.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

/**
 * Helper for optional PlaceholderAPI integration checks.
 */
public class PlaceholderAPIHook {
	
	/**
	 * Attempts to hook PlaceholderAPI when enabled in config.
	 *
	 * @return {@code true} if PlaceholderAPI was detected and enabled
	 */
	public static boolean hook() {
		if(!Main.plugins.getBool("plugins.PlaceholderAPI.enabled")) return false;

		Log.debug("Attempting to hook PlaceholderAPI.");
		if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
    		Log.info("PlaceholderAPI integrated!");
    		return true;
		}else {
			Log.debug("PlaceholderAPI not detected.");
			return false;
		}
	}
	
	/**
	 * Checks whether PlaceholderAPI is currently available.
	 *
	 * @return {@code true} if PlaceholderAPI is installed
	 */
	public static boolean isHooked() {
		return (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null);
	}
	
}