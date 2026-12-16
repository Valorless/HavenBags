package valorless.havenbags;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import valorless.havenbags.config.Config;

import java.util.ArrayList;
import java.util.List;

public class EventCommands {

    public static class Return {
        public final boolean cancelled;
        public Return(boolean cancelled) {
            this.cancelled = cancelled;
        }
    }

    public static Return onBagOpen(Player player) {
        if(!Main.eventCommands.getBool("event-commands.enabled"))
            return new Return(false);
        final boolean shift = player.isSneaking();
        final String key = "onBagOpen" + (shift ? "-shift" : "");
        boolean cancelled = runCommands(commands(key), player);

        return new Return(cancelled);
    }

    public static void onBagClose(Player player) {
        if(!Main.eventCommands.getBool("event-commands.enabled")) return;
        runCommands(commands("onBagClose"), player);
    }

    public static void onBagUpgrade(Player player) {
        if(!Main.eventCommands.getBool("event-commands.enabled")) return;
        runCommands(commands("onBagUpgrade"), player);
    }

    public static void onBagSkin(Player player) {
        if(!Main.eventCommands.getBool("event-commands.enabled")) return;
        runCommands(commands("onBagSkin"), player);
    }

    public static void onBagEffect(Player player) {
        if(!Main.eventCommands.getBool("event-commands.enabled")) return;
        runCommands(commands("onBagEffect"), player);
    }

    static List<String> commands(String key){
        return Main.eventCommands.hasKey("event-commands." + key) ?
                Main.eventCommands.getStringList("event-commands." + key) : new ArrayList<>();
    }

    static boolean runCommands(List<String> commands, Player player){
        if(commands.isEmpty()) return false;
        boolean cancelled = false;
        for(String cmd : commands){
            String[] parts = cmd.split(":", 2);
            String type = parts[0];
            String value = parts[1];

            if(type.equalsIgnoreCase("action")){
                if(value.equalsIgnoreCase("cancel")){
                    cancelled = true;
                }
            }
            else if(type.startsWith("command@")){
                String sender = type.substring(8); // Get the sender type after "command@"
                String command = Lang.parsePlaceholderAPI(value.replace("%player%", player.getName()), player);
                switch(sender){
                    case "console" -> {
                        Bukkit.getServer().dispatchCommand(Bukkit.getConsoleSender(), command);
                    }
                    case "player" -> {
                        player.performCommand(command);
                    }
                }
            }
        }
        return cancelled;
    }
}
