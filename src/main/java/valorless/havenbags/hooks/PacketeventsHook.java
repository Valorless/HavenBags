package valorless.havenbags.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import valorless.havenbags.Main;
import valorless.havenbags.annotations.Unused;
import valorless.havenbags.logging.Log;

/**
 * Helper for optional PacketEvents integration checks.
 */
@Unused
public class PacketeventsHook {
	
	/**
	 * Attempts to detect and report PacketEvents availability.
	 *
	 * @return {@code true} when PacketEvents is present
	 */
	public static boolean Hook() {
		Log.debug("[DI-228] " + "Attempting to hook Packetevents.");
		if (Bukkit.getPluginManager().getPlugin("packetevents") != null) {
    		Log.info("Packetevents integrated!");
    		return true;
		}else {
			Log.debug("[DI-229] " + "Packetevents not detected.");
			return false;
		}
	}
	
	/**
	 * Checks whether PacketEvents is currently available.
	 *
	 * @return {@code true} if PacketEvents is installed
	 */
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("packetevents") != null;
	}

}
