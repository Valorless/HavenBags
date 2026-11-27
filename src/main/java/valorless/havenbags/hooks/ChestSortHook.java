package valorless.havenbags.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import valorless.havenbags.Main;
import valorless.valorlessutils.logging.Log;

@Deprecated(since = "1.37.2.2548", forRemoval = true)
public class ChestSortHook {
	
	public static void hook() {
		if(!Main.plugins.getBool("plugins.ChestSort.enabled")) return;
		JavaPlugin plugin = Main.plugin;
		
		Log.debug(plugin, "[DI-183] " + "Attempting to hook ChestSort.");
		if (Bukkit.getPluginManager().getPlugin("ChestSort") != null) {
    		Log.info(plugin, "ChestSort integrated!");
		}else {
			Log.debug(plugin, "[DI-184] " + "ChestSort not detected.");
		}
	}
	
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("ChestSort") != null;
	}

}
