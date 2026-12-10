package valorless.havenbags.hooks;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import valorless.havenbags.logging.Log;

/**
 * Helper for optional Vault economy integration.
 */
public class VaultHook {
	private static Economy economy;
	
	/**
	 * Attempts to hook Vault and cache the economy provider.
	 */
	public static void hook() {
		Log.debug("Attempting to hook Vault.");
		if (setupEconomy()) {
    		Log.info("Vault integrated!");
		}else {
			Log.debug("Vault not detected.");
		}
	}

    /**
     * Checks whether a Vault economy provider is currently cached.
     *
     * @return {@code true} if Vault economy is available
     */
    public static boolean isHooked() {
        return economy != null;
    }
	
	
	private static boolean setupEconomy() {
        if (Bukkit.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }
        economy = rsp.getProvider();
        return true;
    }
	
	/**
	 * Returns the cached Vault economy provider.
	 *
	 * @return economy provider, or {@code null}
	 */
	public static Economy getEconomy() {
        return economy;
    }
	
}
