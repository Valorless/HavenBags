package valorless.havenbags.hooks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.earth2me.essentials.User;
import net.ess3.api.IEssentials;

import valorless.havenbags.logging.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Integration helper for interacting with EssentialsX APIs.
 */
public class EssentialsHook {
	
	static IEssentials instance = null;

	/**
	 * Gets the current EssentialsX plugin instance if hooked.
	 *
	 * @return hooked Essentials instance, or {@code null}
	 */
	public static IEssentials getInstance() {
		return instance;
	}
	
	/**
	 * Attempts to hook into EssentialsX when available.
	 */
	public static void hook() {
		Log.debug("Attempting to hook Essentials.");
		
		if (Bukkit.getPluginManager().getPlugin("Essentials") != null) {
			Plugin ess = Bukkit.getPluginManager().getPlugin("Essentials");
			if (ess instanceof IEssentials) {
				instance = (IEssentials) ess;
			}
			Log.info("Essentials integrated!");
		}else {
			Log.debug("Essentials not detected.");
		}
	}
	
	/**
	 * Checks whether EssentialsX integration is active.
	 *
	 * @return {@code true} when Essentials is hooked
	 */
	public static boolean isHooked() {
        return instance != null;
	}

	/**
	 * Gets a list of all online players who are not vanished.
	 * <p>
	 * This method filters out players who are in vanish mode through EssentialsX,
	 * providing only the list of visible players.
	 *
	 * @return a list of visible (non-vanished) online players
	 */
	public static List<Player> visiblePlayers(){
		List<Player> players = new ArrayList<>();
		for(Player player : Bukkit.getOnlinePlayers()) {
			User pl = EssentialsHook.getInstance().getUser(player);
			if(!pl.isVanished()) players.add(pl.getBase());
		}
		return players;
	}

	///**
	// * Gets the EssentialsX IUser instance for a player.
	// * <p>
	// * The IUser interface provides access to EssentialsX player data and methods.
	// *
	// * @param player the player to get the IUser for
	// * @return the IUser instance for the specified player
	// */
	//public static IUser getIUser(Player player) {
	//	return instance.getUser(player);
	//}

	/**
	 * Gets the EssentialsX User instance for a player.
	 * <p>
	 * The User class provides access to EssentialsX player data and methods.
	 *
	 * @param player the player to get the User for
	 * @return the User instance for the specified player
	 */
	public static User getUser(Player player) {
		return instance.getUser(player);
	}

	/**
	 * Checks if a player is currently AFK (Away From Keyboard).
	 * <p>
	 * Uses EssentialsX's AFK detection to determine if the player is marked as away.
	 *
	 * @param player the player to check
	 * @return {@code true} if the player is AFK, {@code false} otherwise
	 */
	public static boolean isAfk(Player player) {
		return EssentialsHook.getInstance().getUser(player).isAfk();
	}
}
