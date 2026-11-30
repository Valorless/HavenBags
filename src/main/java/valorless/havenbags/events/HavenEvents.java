package valorless.havenbags.events;

import org.bukkit.Bukkit;
import org.bukkit.event.Event;

public class HavenEvents {

    public static void callEvent(Event event){
        Bukkit.getPluginManager().callEvent(event);
    }
}
