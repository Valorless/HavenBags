package valorless.havenbags.hooks;

import org.bukkit.Bukkit;

import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;

public class PvPManagerHook {
	
	public static void hook() {
		if(!Main.plugins.getBool("plugins.PvPManager.enabled")) return;

		Log.debug("[DI-189] " + "Attempting to hook PvPManager.");
		if (Bukkit.getPluginManager().getPlugin("PvPManager") != null) {
    		Log.info("PvPManager integrated!");
		}else {
			Log.debug("[DI-190] " + "PvPManager not detected.");
		}
	}
	
	public static boolean isHooked() {
        return Bukkit.getPluginManager().getPlugin("PvPManager") != null;
	}

}
