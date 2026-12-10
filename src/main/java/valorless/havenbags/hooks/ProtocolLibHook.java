package valorless.havenbags.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import valorless.havenbags.logging.Log;

/**
 * Helper for optional ProtocolLib integration checks.
 */
public class ProtocolLibHook {
	
	/**
	 * Attempts to detect ProtocolLib.
	 *
	 * @return {@code true} if ProtocolLib is installed
	 */
	public static boolean hook() {
		Log.debug("Attempting to hook ProtocolLib.");
        //Log.Info(plugin, "ProtocolLib integrated!");
        //Log.Debug(plugin, "[DI-229] " + "ProtocolLib not detected.");
        return Bukkit.getPluginManager().getPlugin("ProtocolLib") != null;
	}
	
	/**
	 * Checks whether ProtocolLib is currently available.
	 *
	 * @return {@code true} if ProtocolLib is installed
	 */
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("ProtocolLib") != null;
	}

}
