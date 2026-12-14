package valorless.havenbags.features;

import dev.lone.itemsadder.api.CustomStack;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import net.momirealms.craftengine.bukkit.item.BukkitItemDefinition;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.yaml.snakeyaml.Yaml;
import valorless.havenbags.Database;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.PluginTags;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.valorlessutils.tags.TagType;
import valorless.valorlessutils.tags.Tags;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.*;

/**
 * Utility for loading and resolving HavenBag item weights.
 * <p>
 * This class reads `weight.yml` into two lookup tables:
 * one for vanilla {@link Material} entries and one for custom-item ids.
 * During runtime, weight lookup follows this order:
 * <ol>
 *   <li>Plugin/custom item id mappings (Nexo, Oraxen, ItemsAdder, CraftEngine, CMD fallback)</li>
 *   <li>Vanilla material mapping</li>
 *   <li>Default to {@code 0.0} when no mapping exists</li>
 * </ol>
 * Bag totals are calculated from stack weight × amount and compared to the bag limit.
 * Limits are initialized lazily through {@link #hasWeightLimit(ItemStack)} using either
 * a global value or size-based values from config.
 */
public class BagWeight {

    /**
     * Per-material weight table loaded from `weight.yml`.
     *
     * <p>Key: Bukkit {@link Material}, Value: weight for a single item.</p>
     */
    static HashMap<Material, Double> regular = new HashMap<>();

    /**
     * Custom item weight table loaded from `weight.yml`.
     *
     * <p>Expected key formats include namespaced ids like `nexo:my_item`,
     * plugin ids like `itemsadder:namespace_item`, and custom-model-data
     * fallbacks like `DIAMOND-123`.</p>
     *
     * <p>All keys are normalized to lower-case for lookups.</p>
     */
    static HashMap<String, Double> custom = new HashMap<>();

    /**
     * Non-weight config keys at the root of `weight.yml`.
     *
     * <p>These are skipped while building the lookup tables.</p>
     */
    static List<String> ignored = List.of(
            "weight-limit", "weight-size-9", "weight-size-18", "weight-size-27",
            "weight-size-36", "weight-size-45", "weight-size-54", "bar-length"
    );

    static double baseWeight = 1.0;

    /**
     * Reloads weight mappings from `weight.yml`.
     *
     * <p>Behavior:</p>
     * <ul>
     *   <li>Clears previous in-memory mappings</li>
     *   <li>Loads numeric root entries as weight definitions</li>
     *   <li>Routes namespaced/hyphenated keys to custom lookup</li>
     *   <li>Routes valid Bukkit material keys to vanilla lookup</li>
     * </ul>
     * Invalid material/custom keys are logged and skipped.
     */
    public static void init() {
        regular.clear();
        custom.clear();

        baseWeight = Main.weight.getDouble("default-weight");

        // Unable to get root keys using my regular methods, so I chose to use org.yaml.snakeyaml.Yaml directly.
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

    public static void reload(){
        init();
    }

    /**
     * Resolves the per-item weight for a stack.
     *
     * <p>Resolution order is plugin/custom mapping first, then vanilla material,
     * then {@code baseWeight} when no mapping exists.</p>
     *
     * @param item item stack to evaluate
     * @return configured weight for one item in the stack; {@code baseWeight} for null or unmapped items
     */
    public static double itemWeight(ItemStack item){
        if(item == null) return baseWeight;
        Double pluginWeight = checkPlugins(item);
        if(pluginWeight != null) return pluginWeight;
        return regular.getOrDefault(item.getType(), baseWeight);
    }

    /**
     * Attempts to resolve a custom weight using supported plugin metadata.
     *
     * <p>Currently checks Nexo, Oraxen, ItemsAdder, CraftEngine, and finally
     * a custom-model-data fallback key (`MATERIAL-cmd`).</p>
     *
     * @param item item stack to inspect
     * @return mapped custom weight, or {@code null} if no plugin/custom id matches
     */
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

    /**
     * Returns the cached/stored weight for a HavenBag from the database model.
     *
     * <p>This method does not recalculate from content; it reads the persisted
     * value associated with the bag UUID.</p>
     *
     * @param bag bag item
     * @return stored bag weight, or {@code 0.0} when the item is not a HavenBag
     */
    public static Double getWeight(ItemStack bag) {
        if(ItemFactory.isBag(bag)) {
            return Database.getBag(ItemFactory.getBagUUID(bag)).getWeight();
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

    /**
     * Calculates total weight for a content snapshot.
     *
     * <p>Each non-null stack contributes: {@code itemWeight(stack) * stack.getAmount()}.</p>
     *
     * @param content inventory content list
     * @return accumulated weight of all non-null entries
     */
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

    /**
     * Checks whether adding a stack to a bag would remain within its max weight.
     *
     * <p>Ensures a limit exists by calling {@link #hasWeightLimit(ItemStack)} first,
     * then compares current stored bag weight + incoming stack weight.</p>
     *
     * @param item stack to add
     * @param bag target bag
     * @return {@code true} if the resulting weight is less than or equal to the limit
     */
    public static boolean canCarry(ItemStack item, ItemStack bag) {
        if(item == null) return false;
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

    /**
     * Checks whether adding a stack to a bag would remain within its max weight,
     * using a provided content snapshot instead of database-backed bag weight.
     *
     * @param item stack to add
     * @param bag target bag
     * @param content snapshot used for current-weight calculation
     * @return {@code true} if the resulting weight is less than or equal to the limit
     */
    public static boolean canCarry(ItemStack item, ItemStack bag, List<ItemStack> content) {
        Log.debug("[HavenBags] " + "Can carry?");
        if(bag == null) return false;
        if(item == null) return false;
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

    /**
     * Ensures a bag has a max-weight value initialized.
     *
     * <p>If already present in the bag model, this returns {@code true}.
     * Otherwise, it initializes the limit from config (size-based or global),
     * writes it to both PDC and database, and returns {@code false}.</p>
     *
     * @param bag bag item to validate/initialize
     * @return {@code true} when a max weight already existed; {@code false} when initialized now or not a bag
     */
    public static boolean hasWeightLimit(ItemStack bag) {
        if(!ItemFactory.isBag(bag)) return false;
        if(Database.getBag(ItemFactory.getBagUUID(bag)).getWeightMax() > 0.0) {
            return true;
        }else {
            if(Main.weight.getBool("weight-per-size")) {
                PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size")));
                Database.getBag(ItemFactory.getBagUUID(bag)).setWeightMax(Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size")));
            }else {
                PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
                Database.getBag(ItemFactory.getBagUUID(bag)).setWeightMax(Main.weight.getDouble("weight-limit"));
            }
        }
        return false;
    }

}
