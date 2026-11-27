package valorless.havenbags.utils;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import valorless.havenbags.hooks.EssentialsHook;

import java.util.UUID;

public interface PlayerUtils {

    public static String getDisplayName(UUID player) {
        OfflinePlayer p = Bukkit.getOfflinePlayer(player);
        if(EssentialsHook.isHooked()) {
            return EssentialsHook.getInstance().getUser(player).getFormattedNickname() != null ?
                    EssentialsHook.getInstance().getUser(player).getFormattedNickname() : p.getName();
        }
        else return p.getName();
    }

    public static String getName(UUID player) {
        return Bukkit.getOfflinePlayer(player).getName();
    }
}
