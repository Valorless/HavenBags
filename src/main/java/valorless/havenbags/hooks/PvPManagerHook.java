package valorless.havenbags.hooks;

import org.bukkit.Bukkit;

import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

/**
 * Helper for optional PvPManager integration checks.
 */
public class PvPManagerHook {
	
	/**
	 * Attempts to detect PvPManager when enabled in config.
	 */
	public static void hook() {
		if(!Main.plugins.getBool("plugins.PvPManager.enabled")) return;

		Log.debug("Attempting to hook PvPManager.");
		if (Bukkit.getPluginManager().getPlugin("PvPManager") != null) {
    		Log.info("PvPManager integrated!");
		}else {
			Log.debug("PvPManager not detected.");
		}
	}
	
	/**
	 * Checks whether PvPManager is currently available.
	 *
	 * @return {@code true} if PvPManager is installed
	 */
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("PvPManager") != null;
	}

}
