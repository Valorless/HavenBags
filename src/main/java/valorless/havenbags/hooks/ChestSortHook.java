package valorless.havenbags.hooks;

import org.bukkit.Bukkit;

import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

@Deprecated(since = "1.37.2.2548", forRemoval = true)
public class ChestSortHook {
	
	public static void hook() {
		if(!Main.plugins.getBool("plugins.ChestSort.enabled")) return;

		Log.debug("[DI-183] " + "Attempting to hook ChestSort.");
		if (Bukkit.getPluginManager().getPlugin("ChestSort") != null) {
    		Log.info("ChestSort integrated!");
		}else {
			Log.debug("[DI-184] " + "ChestSort not detected.");
		}
	}
	
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("ChestSort") != null;
	}

}
