package valorless.havenbags.utils;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import valorless.havenbags.hooks.EssentialsHook;

import java.util.UUID;

/**
 * Utility helpers for resolving player names and display names.
 */
public interface PlayerUtils {

    /**
     * Resolves a display name for a player UUID, using Essentials nickname when available.
     *
     * @param player player UUID
     * @return formatted nickname or fallback account name
     */
    public static String getDisplayName(UUID player) {
        OfflinePlayer p = Bukkit.getOfflinePlayer(player);
        if(EssentialsHook.isHooked()) {
            return EssentialsHook.getInstance().getUser(player).getFormattedNickname() != null ?
                    EssentialsHook.getInstance().getUser(player).getFormattedNickname() : p.getName();
        }
        else return p.getName();
    }

    /**
     * Resolves the account name for a player UUID.
     *
     * @param player player UUID
     * @return account name, or {@code null}
     */
    public static String getName(UUID player) {
        return Bukkit.getOfflinePlayer(player).getName();
    }
}
