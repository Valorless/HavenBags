package valorless.havenbags.features;

import dev.lone.itemsadder.api.CustomStack;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.yaml.snakeyaml.Yaml;
import valorless.havenbags.Database;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.PluginTags;
import valorless.havenbags.logging.Log;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.valorlessutils.tags.TagType;
import valorless.valorlessutils.tags.Tags;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.*;

public class BagWeight {

    static HashMap<Material, Double> regular = new HashMap<>();
    static HashMap<String, Double> custom = new HashMap<>();
    static List<String> ignored = List.of(
            "weight-limit", "weight-size-9", "weight-size-18", "weight-size-27",
            "weight-size-36", "weight-size-45", "weight-size-54", "bar-length"
    );

    public static void init() {
        regular.clear();
        custom.clear();

        try {
            InputStream inputStream = new FileInputStream(new File(Main.plugin.getDataFolder(), "weight.yml"));
            Yaml yaml = new Yaml();
            Map<String, Object> data = yaml.load(inputStream);
            Set<String> keys = data.keySet();

            //ConfigurationSection root = Main.weight.getFile().getRoot().getKeys(false);

            //Set<String> keys = Main.weight.getFile().getRoot().getKeys(false);
            if (keys.isEmpty()) {
                Log.warning("[BagWeight] No weight entries found. Expected numeric keys at root of weight.yml or under 'weights:'.");
            }

            for (String key : keys) {
                Object valueRaw = Main.weight.get(key);
                if (!(valueRaw instanceof Number number)) continue; // Ignore non-weight config keys.
                if(ignored.contains(key)) continue;

                double value = number.doubleValue();
                if (key.contains(":") || key.contains("-")) {
                    custom.put(key.toLowerCase(Locale.ROOT), value);
                    Log.debug("[BagWeight] Added custom weight for " + key + ": " + value);
                    continue;
                }

                Material mat = Material.matchMaterial(key);
                if (mat != null) {
                    regular.put(mat, value);
                    //Log.debug("[BagWeight] Added weight for " + mat + ": " + value);
                    continue;
                }

                Log.error("[BagWeight] '" + key + "' is not a valid material or custom item id.");
            }
            Log.info("Loaded " + (regular.size() + custom.size()) + " weights.");
        } catch (Exception e) {
            Log.error("[BagWeight] Error loading weights from weight.yml: " + e.getMessage());
        }
    }

    public static double itemWeight(ItemStack item){
        if(item == null) return 0.0;
        Double pluginWeight = checkPlugins(item);
        if(pluginWeight != null) return pluginWeight;
        return regular.getOrDefault(item.getType(), 0.0);
    }

    // Check for items from other plugins, like Nexo, Oraxen, etc.
    public static Double checkPlugins(ItemStack item) {
        // Assuming plugins use PDC.
        List<PluginTags> pluginTags = List.of(
                new PluginTags("Nexo", "nexo:", "id"),
                new PluginTags("Oraxen", "oraxen:", "id")
        );

        for(PluginTags plugin : pluginTags) {
            if(Main.plugins.getBool("plugins." + plugin.name + ".enabled")) {
                if(Bukkit.getPluginManager().getPlugin(plugin.name) != null) {
                    JavaPlugin jplugin = (JavaPlugin)Bukkit.getPluginManager().getPlugin(plugin.name);
                    try {
                        return custom.get((plugin.namespace + ":" + Tags.Get(jplugin, item.getItemMeta().getPersistentDataContainer(), plugin.pdcKey, TagType.STRING)).toLowerCase(Locale.ROOT));
                    }catch (Exception e) {} // Ignore. Faster than checking if it has the itemmeta or tag first.
                }
            }
        }

        if(Main.plugins.getBool("plugins.ItemsAdder.enabled")) {
            if(Bukkit.getPluginManager().getPlugin("ItemsAdder") != null) {
                CustomStack citem = CustomStack.byItemStack(item);
                if(citem != null) {
                    return custom.get(("itemsadder:" + citem.getId()).toLowerCase(Locale.ROOT));
                }
            }
        }

        if(Main.plugins.getBool("plugins.CraftEngine.enabled")) {
            if(Bukkit.getPluginManager().getPlugin("CraftEngine") != null) {
                BukkitItemDefinition citem = CraftEngineItems.byItemStack(item);
                if(citem != null) {
                    return custom.get(("craftengine:" + citem.id().toString()).toLowerCase(Locale.ROOT));
                }
            }
        }

        if(item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
            int cmd = item.getItemMeta().getCustomModelData();
            return custom.get((item.getType() + "-" + cmd).toLowerCase(Locale.ROOT));
        }

        return null;
    }

    public static Double getWeight(ItemStack bag) {
        if(HavenBags.isBag(bag)) {
            return Database.getBag(HavenBags.getBagUUID(bag)).getWeight();
        }
        return 0.0;

        //try {
        //    double weight = 0.0;
        //    String uuid = PDC.getString(bag, "uuid");
        //    List<ItemStack> content = Database.getBag(uuid).getContent();
        //    for(ItemStack item : content) {
        //        if(item == null) continue;
        //        weight += itemWeight(item) * item.getAmount();
        //        //weight += (Main.weight.getDouble(item.getType().toString()) * item.getAmount());
        //    }
        //    PDC.setDouble(bag, "weight", weight);
        //    Database.getBag(uuid).setWeight(weight);
        //    return weight;
        //} catch(Exception e) {
        //    return (double) 0;
        //}
    }

    public static Double getWeight(List<ItemStack> content) {
        double weight = 0.0;
        for(ItemStack item : content) {
            if(item == null) continue;
            weight += itemWeight(item) * item.getAmount();
            //if(item.hasItemMeta() && item.getItemMeta().hasCustomModelData()) {
            //    int cmd = item.getItemMeta().getCustomModelData();
            //    if(Main.weight.hasKey(item.getType() + "-" + cmd)) {
            //        try {
            //            weight += (Main.weight.getDouble(item.getType() + "-" + cmd) * item.getAmount());
            //        } catch(Exception e) {}
            //    }else {
            //        try {
            //            weight += (Main.weight.getDouble(item.getType().toString()) * item.getAmount());
            //        } catch(Exception e) {}
            //    }
            //}else {
            //    try {
            //        weight += (Main.weight.getDouble(item.getType().toString()) * item.getAmount());
            //    } catch(Exception e) {}
            //}
        }
        return weight;
    }

    public static boolean canCarry(ItemStack item, ItemStack bag) {
        Log.debug("[HavenBags] " + "Can carry?");
        hasWeightLimit(bag);
        double maxWeight = PDC.getDouble(bag, "weight-limit");
        double weight = getWeight(bag);
        double itemWeight = itemWeight(item) * item.getAmount();

        Log.debug("[HavenBags] " + (weight + itemWeight) + "");
        if(weight + itemWeight <= maxWeight) {
            Log.debug("[HavenBags] " + "true");
            return true;
        }else {
            Log.debug("[HavenBags] " + "false");
            return false;
        }
    }

    public static boolean canCarry(ItemStack item, ItemStack bag, List<ItemStack> content) {
        Log.debug("[HavenBags] " + "Can carry?");
        if(bag == null) return false;
        hasWeightLimit(bag);
        double maxWeight = PDC.getDouble(bag, "weight-limit");
        double weight = getWeight(content);
        double itemWeight = itemWeight(item) * item.getAmount();

        Log.debug("[HavenBags] " + (weight + itemWeight));
        if(weight + itemWeight <= maxWeight) {
            Log.debug("[HavenBags] " + "true");
            return true;
        }else {
            Log.debug("[HavenBags] " + "false");
            return false;
        }
    }

    public static boolean hasWeightLimit(ItemStack bag) {
        if(!HavenBags.isBag(bag)) return false;
        if(Database.getBag(HavenBags.getBagUUID(bag)).getWeightMax() > 0.0) {
            return true;
        }else {
            if(Main.weight.getBool("weight-per-size")) {
                PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size")));
                Database.getBag(HavenBags.getBagUUID(bag)).setWeightMax(Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size")));
            }else {
                PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
                Database.getBag(HavenBags.getBagUUID(bag)).setWeightMax(Main.weight.getDouble("weight-limit"));
            }
        }
        return false;
    }

}
