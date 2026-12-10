package valorless.havenbags.events;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

/**
 * Utility for dispatching Bukkit events from HavenBags.
 */
public class HavenEvents {

    /**
     * Calls a Bukkit event through the plugin manager.
     *
     * @param event event instance to dispatch
     */
    public static void callEvent(Event event){
        Bukkit.getPluginManager().callEvent(event);
    }
}
