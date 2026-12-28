package valorless.havenbags.items;

import java.util.*;

import com.google.gson.Gson;
import com.nexomc.nexo.api.NexoItems;
import io.th0rgal.oraxen.api.OraxenItems;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import valorless.havenbags.Database;
import valorless.havenbags.Main;
import valorless.havenbags.annotations.Nullable;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.datamodels.pairs.Pair;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.enums.CustomItem;
import valorless.havenbags.enums.TokenType;
import valorless.havenbags.features.BagWeight;
import valorless.havenbags.features.CustomBags;
import valorless.havenbags.features.CustomData;
import valorless.havenbags.features.bag.AutoCraft;
import valorless.havenbags.features.bag.AutoPickup;
import valorless.havenbags.features.bag.AutoSorter;
import valorless.havenbags.features.bag.BagEffects;
import valorless.havenbags.hooks.CraftEngineHook;
import valorless.havenbags.hooks.ItemsAdderHook;
import valorless.havenbags.hooks.NexoHook;
import valorless.havenbags.hooks.OraxenHook;
import valorless.havenbags.mods.HavenBagsPreview;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.utils.Base64Validator;
import valorless.havenbags.utils.HeadCreator;
import valorless.havenbags.Lang;
import valorless.havenbags.annotations.NotNull;
import valorless.havenbags.utils.TextFeatures;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.items.ItemUtils;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.nbt.NBT;
import valorless.valorlessutils.utils.Utils;

/**
 * Central factory and updater for HavenBags item representations.
 * <p>
 * This utility is responsible for creating new bag/token items, rebuilding
 * bag metadata and lore from persisted data, and exposing common bag-item
 * checks used across listeners and commands.
 * </p>
 */
public final class ItemFactory {

    /** Shared Gson instance used for preview/mod payload serialization. */
    private static final Gson gson = new Gson();

    /**
     * Create an ItemStack representing the given bag data.
     * - Uses Data.material if set; otherwise uses a player head with Data.texture if present; otherwise defaults to CHEST.
     * - Applies name, custom model data, and a concise lore.
     * - Stores identifying information in the PersistentDataContainer for later retrieval.
     *
     * @param bag Data instance
     * @return ItemStack representing the bag
     */
    public static ItemStack toItemStack(@NotNull Bag bag) {
        ItemStack base;
        if (bag.getMaterial() != null) {
            base = new ItemStack(bag.getMaterial());
        } else if (bag.getTexture() != null && !bag.getTexture().isEmpty()) {
            base = HeadCreator.itemFromBase64(bag.getTexture());
        } else {
            base = new ItemStack(Material.CHEST); // Fallback material
        }

        OfflinePlayer owner = resolveOwner(bag.getOwner());

        ItemMeta meta = base.getItemMeta();

        // Display name
        String displayName = "";
        if(bag.getName() != null && !bag.getName().isEmpty() && owner != null) {
            displayName = bag.getName();
        }
        else if(!bag.getUuid().equalsIgnoreCase("null")) {
            displayName = bag.getOwner().equalsIgnoreCase("ownerless") ? Lang.get("bag-ownerless-used") : Lang.get("bag-bound-name", owner);
        }else {
            displayName = bag.getOwner().equalsIgnoreCase("ownerless") ? Lang.get("bag-ownerless-unused") : Lang.get("bag-unbound-name");
        }
        meta.setDisplayName(displayName);

        // Let HavenBags manage lore and dynamic fields; avoid setting lore here.
        base.setItemMeta(meta);

        // Tag with our PDC helper for runtime identification
        PDC.setString(base, "uuid", bag.getUuid()); // Only uuid, the rest is automatically resolved.

        updatePDC(base, bag);
        updateBagItem(base, owner);

        return base;
    }

    /**
     * Resolves an owner UUID string into an offline player reference.
     *
     * @param owner owner UUID string
     * @return matching offline player, or {@code null} if owner is invalid/non-UUID
     */
    private static OfflinePlayer resolveOwner(String owner) {
        try {
            return Bukkit.getOfflinePlayer(UUID.fromString(owner));
        } catch (Exception e) {
            // ownerless or invalid;
            return null;
        }
    }

    /**
     * Creates a new bag item with the specified properties.
     * - If binding is true, the bag is considered bound to a player; otherwise it's ownerless.
     * - The size determines the capacity and may affect the texture/model used.
     * - Player parameter is used for placeholder parsing in lore and may influence texture/model selection if configured.
     *
     * @param binding Whether the bag should be bound to a player
     * @param size The size/capacity of the bag (e.g., 9, 18, 27, etc.)
     * @param player Optional player context for placeholder parsing placeholders.
     * @return A new ItemStack representing the bag with the specified properties
     */
    @SuppressWarnings("deprecation")
    public static ItemStack createBagItem(boolean binding, int size, @Nullable Player player){
        List<Placeholder> placeholders = new ArrayList<Placeholder>(); // Old and stupid
        String bagTexture = Main.config.getString("bag.texture");
        ItemStack bagItem = Main.config.getCustomItem("bag.material", null);

        if(bagItem == null) {
            if (Main.config.getString("bag.type").equalsIgnoreCase("HEAD")) {
                if (Main.config.getBool("bag-textures.enabled")) {
                    for (int s = 9; s <= 54; s += 9) {
                        if (size == s) {
                            bagItem = HeadCreator.itemFromBase64(binding ?
                                    Main.config.getString("bag-textures.size-" + size) :
                                    Main.config.getString("bag-textures.size-ownerless-" + size));
                        }
                    }
                } else {
                    bagItem = HeadCreator.itemFromBase64(bagTexture);
                }
            } else if (Main.config.getString("bag.type").equalsIgnoreCase("ITEM")) {
                bagItem = new ItemStack(Main.config.getMaterial("bag.material"));
            } else {
                Log.error("Invalid bag type in config: " + Main.config.getString("bag.type"));
                bagItem = new ItemStack(Material.PLAYER_HEAD);
            }
        }
        ItemMeta bagMeta = bagItem.getItemMeta();
        if(Main.config.getInt("bag.modeldata") != 0 && Main.config.getString("bag.type").equalsIgnoreCase("ITEM")) {
            bagMeta.setCustomModelData(Main.config.getInt("bag.modeldata"));
        }

        if(Main.config.getString("bag.type").equalsIgnoreCase("ITEM")) {
            if(Main.config.getBool("bag-custom-model-datas.enabled")) {
                for(int s = 9; s <= 54; s += 9) {
                    try {
                        if (size == s) {
                            int bound = Main.config.getInt("bag-custom-model-datas.size-" + size);
                            int ownerless = Main.config.getInt("bag-custom-model-datas.size-ownerless-" + size);
                            if (binding && bound != 0) bagMeta.setCustomModelData(bound);
                            if (!binding && ownerless != 0) bagMeta.setCustomModelData(ownerless);
                        }
                    }catch (Exception e) {}
                }
            }
        }

        bagMeta.setDisplayName(binding ? Lang.get("bag-unbound-name") : Lang.get("bag-ownerless-unused"));
        List<String> lore = new ArrayList<String>();
        for (String l : Lang.lang.getStringList("bag-lore")) {
            if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
        }
        placeholders.add(new Placeholder("%size%", size));
        lore.add(Lang.parse(Lang.get("bag-size"), placeholders, player));
        bagMeta.setLore(lore);

        bagMeta.setTooltipStyle(NamespacedKey.fromString(Main.config.getString("bag.tooltip-style")));

        bagItem.setItemMeta(bagMeta);

        modifyMaxStack(bagItem, 1);

        if (Main.config.getBool("bag-custom-model-datas.enabled")) {
            for (int s = 9; s <= 54; s += 9) {
                if (size == s) {
                    if (!Utils.IsStringNullOrEmpty(Main.config.getString("bag-custom-model-datas.size-" + size)) &&
                            !Main.config.getString("bag-custom-model-datas.size-" + size).matches("-?\\d+(\\.\\d+)?")) {
                        ItemUtils.SetItemModel(bagItem, Main.config.getString("bag-custom-model-datas.size-" + size));
                    }
                }
            }
        }

        if (!Utils.IsStringNullOrEmpty(Main.config.getString("bag.itemmodel"))) {
            ItemUtils.SetItemModel(bagItem, Main.config.getString("bag.itemmodel"));
        }

        if(!isPowerOfNine(size)) {
            // Cannot upgrade non-9 bags.
            PDC.setBoolean(bagItem, "upgrade", false);
        }

        PDC.setString(bagItem, "uuid", "null");
        PDC.setString(bagItem, "owner", "null");
        PDC.setInteger(bagItem, "size", size);
        PDC.setBoolean(bagItem, "binding", binding);
        return bagItem;
    }

    /**
     * Creates a skin token item for texture, item-model, or custom-model-data skins.
     *
     * @param value token payload value
     * @param type skin token type
     * @return generated token item
     */
    public static ItemStack createSkinToken(String value, TokenType type) {
        String name = Main.config.getString("token.skin.displayname");
        String material = Main.config.getString("token.skin.material");
        int cmd = Main.config.getInt("token.skin.custommodeldata");
        String itemModel = Main.config.getString("token.skin.itemmodel");
        boolean useTokenSkin = Main.config.getBool("token.skin.use-token-skin");
        String skin = null;
        List<String> lore = Main.config.getStringList("token.skin.lore");
        List<Placeholder> ph = new ArrayList<>();
        boolean isBase64 = (long) value.length() > 30;
        if(!isBase64) {
            skin = Main.textures.getString(String.format("textures.%s", value));
        }
        if(type == TokenType.ItemModel &&
                Main.textures.hasKey(String.format("itemmodels.%s", value))) {
            skin = Main.textures.getString(String.format("itemmodels.%s", value));
        }
        //Log.Info(Main.plugin, "Creating skin token with value: " + value + " and resolved skin: " + skin);

        //ItemStack item = new ItemStack(material);
        ItemStack item = Main.config.getCustomItem("token.skin.material", Material.AIR);
        //ItemStack item = material.startsWith("nexo:") ?
        //        NexoItems.itemFromId(material.replace("nexo:", "")).build() :
        //        material.startsWith("oraxen:") ?
        //                OraxenItems.getItemById(material.replace("oraxen:", "")).build() :
        //                material.startsWith("craftengine:") ?
        //                        CraftEngineItems.byId(material.replace("craftengine:", "")).buildBukkitItem() :
        //                        new ItemStack(Material.valueOf(material.toUpperCase()));

        // Set this first to give the item ItemMeta
        PDC.setString(item, "token-skin", skin != null ? skin : value);
        PDC.setString(item, "token-type", type.toString());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(Lang.parse(name, ph));
        if(useTokenSkin) {
            if (cmd > 0) {
                meta.setCustomModelData(cmd);
            } else {
                try {
                    meta.setCustomModelData(Integer.valueOf(value));
                } catch (Exception e) {
                    try {
                        meta.setItemModel(NamespacedKey.fromString(value));
                    } catch (Exception E) {
                    }
                }
            }

            if(!Utils.IsStringNullOrEmpty(skin)) {
                meta.setItemModel(NamespacedKey.fromString(skin));
            }
        }else{
            if (cmd > 0) {
                meta.setCustomModelData(cmd);
            } else {
                try {
                    meta.setCustomModelData(Integer.valueOf(value));
                } catch (Exception e) {
                    try {
                        ItemUtils.SetItemModel(item, itemModel);
                    } catch (Exception E) {
                    }
                }
            }

            if(!Utils.IsStringNullOrEmpty(itemModel)) {
                meta.setItemModel(NamespacedKey.fromString(itemModel));
            }
        }
        List<String> l = new ArrayList<>();
        for (String line : lore) {
            if(!Utils.IsStringNullOrEmpty(line)) {
                l.add(Lang.parse(line.replace("%skin%", isBase64 ? "" : value), null));
            }
        }
        meta.setLore(l);
        item.setItemMeta(meta);

        if(Material.valueOf(material.toUpperCase()) == Material.PLAYER_HEAD &&
                type == TokenType.Texture && (isBase64 || skin != null)) {
            HeadCreator.setTextureValue(item, skin != null ? skin : value);
        }

        return item;
    }

    /**
     * Creates an effect token item.
     *
     * @param value effect identifier
     * @return generated token item
     */
    public static ItemStack createEffectToken(String value) {
        String name = Main.config.getString("token.effect.displayname");
        String material = Main.config.getString("token.effect.material");
        int cmd = Main.config.getInt("token.effect.custommodeldata");
        List<String> lore = Main.config.getStringList("token.effect.lore");
        String skin = Main.config.getString("token.effect.texture");
        String itemModel = Main.config.getString("token.effect.itemmodel");
        List<Placeholder> ph = new ArrayList<>();
        ph.add(new Placeholder("%effect%", BagEffects.getEffectDisplayname(value)));

        //ItemStack item = new ItemStack(material);
        ItemStack item = Main.config.getCustomItem("token.effect.material", Material.AIR);
        //ItemStack item = material.startsWith("nexo:") ?
        //        NexoItems.itemFromId(material.replace("nexo:", "")).build() :
        //        material.startsWith("oraxen:") ?
        //                OraxenItems.getItemById(material.replace("oraxen:", "")).build() :
        //                material.startsWith("craftengine:") ?
        //                        CraftEngineItems.byId(material.replace("craftengine:", "")).buildBukkitItem() :
        //                        new ItemStack(Material.valueOf(material.toUpperCase()));
        // Set this first to give the item ItemMeta
        PDC.setString(item, "token-effect", value);
        PDC.setString(item, "token-type", TokenType.Effect.toString());
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(Lang.parse(name, ph));
        if(cmd > 0) {
            meta.setCustomModelData(cmd);
        }
        List<String> l = new ArrayList<>();
        for (String line : lore) {
            if(!Utils.IsStringNullOrEmpty(line)) {
                l.add(Lang.parse(line, ph));
            }
        }
        meta.setLore(l);
        if(!Utils.IsStringNullOrEmpty(itemModel)) {
            meta.setItemModel(NamespacedKey.fromString(itemModel));
        }
        item.setItemMeta(meta);

        if(Material.valueOf(material.toUpperCase()) == Material.PLAYER_HEAD) {
            if(Base64Validator.isValidBase64(skin)) {
                HeadCreator.setTextureValue(item, skin);
            }else {
                Log.error("token.effect.texture is not a valid base64 skin.");
            }
        }

        return item;
    }

    /**
     * Checks whether an item is recognized as a HavenBag.
     *
     * @param item item to inspect
     * @return {@code true} when bag metadata is present
     */
    public static Boolean isBag(@NotNull ItemStack item) {
        return PDC.has(item, "uuid");
    }

    /**
     * Checks whether an item is a skin token.
     *
     * @param item item to inspect
     * @return {@code true} when token-skin metadata is present
     */
    public static Boolean isSkinToken(@NotNull ItemStack item) {
        return item.hasItemMeta() ? PDC.has(item, "token-skin") : false;
    }

    /**
     * Gets the bag UUID embedded on an item.
     *
     * @param item bag item
     * @return bag UUID, or {@code null} when the item is not a bag
     */
    public static String getBagUUID(@NotNull ItemStack item) {
        return isBag(item) ? PDC.getString(item, "uuid") : null;
    }

    /**
     * Refreshes bag persistent-data-container values from stored bag data.
     *
     * @param bag bag item to update
     */
    public static void updatePDC(ItemStack bag) {
        String uuid = PDC.getString(bag, "uuid");
        String id = uuid.replace(".json", "");
        Bag data = Database.getBag(id);

        if(bag.getType() == Material.PLAYER_HEAD) {
            String texture = data.getTexture();
            if(!Utils.IsStringNullOrEmpty(texture)) {
                if(!texture.contains("null")) {
                    HeadCreator.setTextureValue(bag, texture);
                }
            }
        }else {
            int cmd = data.getModeldata() != null ? data.getModeldata() : 0;
            if(cmd != 0) {
                if(bag.hasItemMeta()) {
                    bag.getItemMeta().setCustomModelData(cmd);
                }
            }

            String im = data.getItemmodel();
            if(!Utils.IsStringNullOrEmpty(im)) {
                if(bag.hasItemMeta()) {
                    ItemUtils.SetItemModel(bag, im);
                }
            }
        }

        PDC.setString(bag, "owner", data.getOwner());

        PDC.setBoolean(bag, "binding", data.isBinding());

        if(isPowerOfNine(data.getSize())) {
            PDC.setInteger(bag, "size", data.getSize());
        }

        PDC.setString(bag, "filter", !data.getAutopickup().equalsIgnoreCase("null") ?
                data.getAutopickup() : null);

        if(Main.weight.getBool("enabled")){
            if(data.getWeightMax() > 0) {
                PDC.setDouble(bag, "weight-limit", data.getWeightMax());
            }else {
                if(Main.weight.getBool("weight-per-size")) {
                    PDC.setDouble(bag, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
                    data.setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
                }else {
                    PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
                    data.setWeightMax(Main.weight.getDouble("weight-limit"));
                }
            }
        }
    }

    /**
     * Refreshes bag persistent-data-container values from provided bag data.
     *
     * @param bag bag item to update
     * @param data source bag data
     */
    public static void updatePDC(ItemStack bag, Bag data) {
        String uuid = PDC.getString(bag, "uuid");
        String id = uuid.replace(".json", "");

        if(bag.getType() == Material.PLAYER_HEAD) {
            String texture = data.getTexture();
            if(!Utils.IsStringNullOrEmpty(texture)) {
                if(!texture.contains("null")) {
                    HeadCreator.setTextureValue(bag, texture);
                }
            }
        }else {
            int cmd = data.getModeldata() != null ? data.getModeldata() : 0;
            if(cmd != 0) {
                if(bag.hasItemMeta()) {
                    bag.getItemMeta().setCustomModelData(cmd);
                }
            }

            String im = data.getItemmodel();
            if(!Utils.IsStringNullOrEmpty(im)) {
                if(bag.hasItemMeta()) {
                    ItemUtils.SetItemModel(bag, im);
                }
            }
        }

        PDC.setString(bag, "owner", data.getOwner());

        PDC.setBoolean(bag, "binding", data.isBinding());

        if(isPowerOfNine(data.getSize())) {
            PDC.setInteger(bag, "size", data.getSize());
        }

        PDC.setString(bag, "filter", !data.getAutopickup().equalsIgnoreCase("null") ?
                data.getAutopickup() : null);

        if(Main.weight.getBool("enabled")){
            if(data.getWeightMax() > 0) {
                PDC.setDouble(bag, "weight-limit", data.getWeightMax());
            }else {
                if(Main.weight.getBool("weight-per-size")) {
                    PDC.setDouble(bag, "weight-limit", Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
                    data.setWeightMax(Main.weight.getDouble(String.format("weight-size-%s", data.getSize())));
                }else {
                    PDC.setDouble(bag, "weight-limit", Main.weight.getDouble("weight-limit"));
                    data.setWeightMax(Main.weight.getDouble("weight-limit"));
                }
            }
        }
    }

    /**
     * Rebuilds bag visuals and metadata for either NEW or USED bag states.
     *
     * @param bag bag item to refresh
     * @param player related player context
     * @param preview optional flag to skip some persistent updates
     */
    public static void updateBagItem(ItemStack bag, OfflinePlayer player, boolean...preview) {
        if(bag == null || bag.getType() == Material.AIR) {
            Log.warning(String.format("Failed to update bag item for player '%s'.\n"
                    + "It's possible they have a mod allowing them to move the item away.", player.getName()));
            return;
        }

        String uuid = getBagUUID(bag);

        try {
            // Apply custom data before anything else, so that it can be used in the following methods.
            CustomData.updateBag(bag);
        } catch(Exception e) {
            Log.error("Failed to apply custom data to bag " + uuid + " for player " + player.getName());
            e.printStackTrace();
        }

        if(BagState.getState(bag) == BagState.USED) {
            if(preview.length == 0) {
                updatePDC(bag);
            }
            updateUsed(bag, Database.getBag(uuid), player);
        }else if (BagState.getState(bag) == BagState.NEW) {
            updateNew(bag, player);
        }
    }

    /**
     * Rebuilds metadata/lore for an unbound or not-yet-persisted bag item.
     *
     * @param bag bag item in NEW state
     * @param player player context for placeholder parsing
     */
    private static void updateNew(ItemStack bag, OfflinePlayer player) {
        ItemMeta meta = bag.getItemMeta();
        meta.setMaxStackSize(1);
        bag.setItemMeta(meta);

        List<Placeholder> placeholders = new ArrayList<>();

        ItemMeta bagMeta = bag.getItemMeta();

        List<String> lore = new ArrayList<>();
        for (String l : Lang.lang.getStringList("bag-lore")) {
            if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
        }
        if(PDC.has(bag, "lore")) {
            lore.clear();
            for (String l : PDC.getStringList(bag, "lore")) {
                if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
            }
        }
        if(PDC.has(bag, "size")) {
            placeholders.add(new Placeholder("%size%", PDC.getInteger(bag, "size")));
            placeholders.add(new Placeholder("%bag-size%", Lang.parse(Lang.get("bag-size"), placeholders, player)));
        }

        if(PDC.has(bag, "filter")) {
            placeholders.add(new Placeholder("%filter%", AutoPickup.getFilterDisplayname(PDC.getString(bag, "filter"))));
            placeholders.add(new Placeholder("%bag-auto-pickup%", Lang.parse(Lang.get("bag-auto-pickup"), placeholders, player)));
        }

        for(String line : Lang.lang.getStringList("bag-lore-add")) {
            if(line.contains("%bag-auto-pickup%")) {
                if(!PDC.has(bag, "filter")) continue;
                if(PDC.getString(bag, "filter").equalsIgnoreCase("null")) continue;
                lore.add(Lang.parse(line, placeholders, player));
            }
            if(line.contains("%bag-size%")) {
                lore.add(Lang.parse(line, placeholders, player));
            }
        }

        if(PDC.has(bag, "tooltip")) {
            bagMeta.setTooltipStyle(NamespacedKey.fromString(PDC.getString(bag, "tooltip")));
        }

        bagMeta.setLore(lore);
        bag.setItemMeta(bagMeta);
    }

    /**
     * Rebuilds metadata and lore for a persisted (used) bag.
     *
     * @param bag bag item
     * @param data persisted bag data
     * @param player player context for placeholder parsing
     */
    public static void updateUsed(ItemStack bag, Bag data, OfflinePlayer player) {
        ItemUtils.SetMaxStackSize(bag, 1);

        updateWeight(bag, data);

        List<ItemStack> inventory = data.getContent();
        if(data.hasAutoSort()) {
            inventory = AutoSorter.sortInventory(inventory);
        }

        if(Main.config.getBool("auto-craft.enabled")) {
            if(data.hasAutoCraft()) {
                if(player != null && player.isOnline()) {
                    AutoCraft.condenseInventory(data, player.getPlayer());
                }
            }
        }

        if(Main.plugins.getBool("mods.HavenBagsPreview.enabled")) {
            try {
                NBT.SetString(bag, "bag-preview-content", gson.toJson(new HavenBagsPreview(inventory)));
                NBT.SetString(bag, "bag-uuid", "yes");
                NBT.SetInt(bag, "bag-size", PDC.getInteger(bag, "size"));
            }catch(Exception e) {} // Moved away from NBT, but need it for the mod.
            PDC.setString(bag, "mod", gson.toJson(new HavenBagsPreview(inventory)));
        }

        List<Placeholder> placeholders = new ArrayList<>();

        ItemMeta bagMeta = bag.getItemMeta();

        List<ItemStack> cont = new ArrayList<>();
        List<String> items = new ArrayList<>();

        if(inventory != null) {
            if(!Lang.lang.getBool("bag-content-stack")) {
                for (int i = 0; i < inventory.size(); i++) {
                    if (PDC.has(inventory.get(i), "locked")) continue;
                    cont.add(inventory.get(i));
                    if (inventory.get(i) != null && inventory.get(i).getType() != Material.AIR) {
                        List<Placeholder> itemph = new ArrayList<>();
                        String itemName = Main.translator.translate(itemName(inventory.get(i)));
                        itemph.add(new Placeholder("%item%", itemName));
                        itemph.add(new Placeholder("%amount%", inventory.get(i).getAmount()));

                        if (inventory.get(i).getAmount() != 1) {
                            items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
                        } else {
                            items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
                        }
                    }
                }
            }else{
                HashMap<String, Integer> itemMap = new HashMap<>();
                for (ItemStack item : inventory) {
                    if (PDC.has(item, "locked")) continue;
                    cont.add(item);
                    if (item == null || item.getType() == Material.AIR) continue;
                    String key = Main.translator.translate(itemName(item));
                    int amount = itemMap.getOrDefault(key, 0);
                    amount += item.getAmount();
                    itemMap.put(key, amount);

                }

                for(Map.Entry<String, Integer> entry : itemMap.entrySet()) {
                    List<Placeholder> ph = List.of(
                            new Placeholder("%item%", entry.getKey()),
                            new Placeholder("%amount%", entry.getValue())
                    );
                    items.add(
                            entry.getValue() != 1 ?
                                    Lang.parse(
                                            Lang.get("bag-content-item-amount"), ph, player
                                    ) :
                                    Lang.parse(
                                            Lang.get("bag-content-item"), ph, player
                                    )
                    );
                }
            }
        }

        List<String> lore = new ArrayList<>();
        for (String l : Lang.lang.getStringList("bag-lore")) {
            if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
        }
        if(PDC.has(bag, "lore")) {
            lore.clear();
            for (String l : PDC.getStringList(bag, "lore")) {
                if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.parse(l, player));
            }
        }
        if(data.isBinding()) {
            placeholders.add(new Placeholder("%owner%", Bukkit.getOfflinePlayer(UUID.fromString(data.getOwner())).getName()));
            placeholders.add(new Placeholder("%bound-to%", Lang.parse(Lang.get("bound-to"), placeholders, player)));
        }
        if(data.getSize() > 0) {
            placeholders.add(new Placeholder("%size%", data.getSize()));
            placeholders.add(new Placeholder("%slots_used%", items.size()));
            placeholders.add(new Placeholder("%slots_free%", data.getSize() - items.size()));
            placeholders.add(new Placeholder("%bag-size%", Lang.parse(Lang.get("bag-size"), placeholders, player)));
        }

        if(data.hasAutoPickup()) {
            placeholders.add(new Placeholder("%filter%", AutoPickup.getFilterDisplayname(data.getAutopickup())));
            placeholders.add(new Placeholder("%bag-auto-pickup%", Lang.parse(Lang.get("bag-auto-pickup"), placeholders, player)));
        }

        if(data.getWeight() >= 0 && data.getWeightMax() > 0 && Main.weight.getBool("enabled")) {
            placeholders.add(new Placeholder("%bar%", TextFeatures.createBarWeight(data.getWeight(), data.getWeightMax(), Main.weight.getInt("bar-length"))));
            placeholders.add(new Placeholder("%weight%", TextFeatures.limitDecimal(String.valueOf(data.getWeight()),2)));
            placeholders.add(new Placeholder("%limit%", String.valueOf(Double.valueOf(data.getWeightMax()).intValue())));
            placeholders.add(new Placeholder("%percent%", TextFeatures.limitDecimal(String.valueOf(Utils.Percent(data.getWeight(), data.getWeightMax())), 2) + "%"));
            placeholders.add(new Placeholder("%bag-weight%", Lang.parse(Main.weight.getString("weight-lore"), placeholders, player)));
        }

        boolean hasTrust = false;
        if(!data.getTrusted().isEmpty()) {
            List<String> trust = data.getTrusted();
            String trusted = "";
            if(!trust.isEmpty()) {
                for(int i = 0; i < trust.size(); i++) {
                    if(i != 0) {
                        trusted = trusted + ", " + trust.get(i);
                    }else {
                        trusted = trust.get(i);
                    }
                }
            }
            placeholders.add(new Placeholder("%trusted%", trusted));
            placeholders.add(new Placeholder("%bag-trusted%", Lang.parse(Lang.get("bag-trusted"), placeholders, player)));

            if(!Utils.IsStringNullOrEmpty(trusted)) hasTrust = true;
        }

        if(data.hasAutoSort()) {
            placeholders.add(new Placeholder("%sorting%", Lang.parse(Lang.get("bag-autosort-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%sorting%", Lang.parse(Lang.get("bag-autosort-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-autosort%", Lang.parse(Lang.get("bag-autosort"), placeholders, player)));

        if(data.hasMagnet()) {
            placeholders.add(new Placeholder("%magnet%", Lang.parse(Lang.get("bag-magnet-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%magnet%", Lang.parse(Lang.get("bag-magnet-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-magnet%", Lang.parse(Lang.get("bag-magnet"), placeholders, player)));

        if(data.hasRefill()) {
            placeholders.add(new Placeholder("%refill%", Lang.parse(Lang.get("bag-refill-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%refill%", Lang.parse(Lang.get("bag-refill-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-refill%", Lang.parse(Lang.get("bag-refill"), placeholders, player)));

        if(data.getEffect() != null) {
            placeholders.add(new Placeholder("%effect%", Lang.parse(BagEffects.getEffectDisplayname(data.getEffect()), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-effect%", Lang.parse(Lang.get("bag-effect"), placeholders, player)));

        if(data.hasAutoCraft()) {
            placeholders.add(new Placeholder("%crafting%", Lang.parse(Lang.get("bag-autocraft-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%crafting%", Lang.parse(Lang.get("bag-autocraft-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-autocraft%", Lang.parse(Lang.get("bag-autocraft"), placeholders, player)));

        if(data.hasVoided()) {
            placeholders.add(new Placeholder("%void%", Lang.parse(Lang.get("bag-autovoid-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%void%", Lang.parse(Lang.get("bag-autovoid-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-autovoid%", Lang.parse(Lang.get("bag-autovoid"), placeholders, player)));

        if(data.hasFood()) {
            placeholders.add(new Placeholder("%food%", Lang.parse(Lang.get("bag-autoeat-on"), placeholders, player)));
        }else {
            placeholders.add(new Placeholder("%food%", Lang.parse(Lang.get("bag-autoeat-off"), placeholders, player)));
        }
        placeholders.add(new Placeholder("%bag-autoeat%", Lang.parse(Lang.get("bag-autoeat"), placeholders, player)));

        for(String line : Lang.lang.getStringList("bag-lore-add")) {
            if(line.contains("%bound-to%") && !data.isBinding()) continue;
            if(line.contains("%bag-effect%")) {
                if(Lang.lang.getBool("bag-effect-hide")) continue;
                if(data.getEffect() == null) continue;
                if(data.getEffect() != null && data.getEffect().equalsIgnoreCase("null")) continue;
            }
            if(line.contains("%bag-trusted%") && !hasTrust) continue;
            if(line.contains("%bag-auto-pickup%") && !data.hasAutoPickup()) continue;
            if(line.contains("%bag-weight%") && !Main.weight.getBool("enabled")) continue;
            if(line.contains("%bag-autosort%") && Lang.lang.getBool("bag-autosort-off-hide")) continue;
            if(line.contains("%bag-autocraft%") && Lang.lang.getBool("bag-autocraft-off-hide")) continue;
            if(line.contains("%bag-magnet%") && Lang.lang.getBool("bag-magnet-off-hide")) continue;
            if(line.contains("%bag-refill%") && Lang.lang.getBool("bag-refill-off-hide")) continue;
            if(line.contains("%bag-autovoid%") && Lang.lang.getBool("bag-autovoid-off-hide")) continue;
            if(line.contains("%bag-autoeat%") && Lang.lang.getBool("bag-autoeat-off-hide")) continue;
            lore.add(Lang.parse(line, placeholders, player));
        }

        for(int i = 0; i < lore.size(); i++) {
            if(lore.get(i).contains("%bag-weight%")) lore.remove(i);
        }

        if(!items.isEmpty() && Lang.lang.getBool("show-bag-content")) {
            lore.add(Lang.parse(Lang.get("bag-content-title"), player));
            for(int k = 0; k < items.size(); k++) {
                if(k < Lang.lang.getInt("bag-content-preview-size")) {
                    lore.add("  " + items.get(k));
                }

            }
            if(items.size() > Lang.lang.getInt("bag-content-preview-size")) {
                lore.add(Lang.get("bag-content-and-more"));
            }
        }

        if(data.getTooltipStyle() != null) {
            if(!Utils.IsStringNullOrEmpty(data.getTooltipStyle())) {
                bagMeta.setTooltipStyle(NamespacedKey.fromString(data.getTooltipStyle()));
            }
        }else {
            if(Utils.IsStringNullOrEmpty(Main.config.getString("bag.tooltip-style"))) {
                bagMeta.setTooltipStyle(NamespacedKey.fromString(Main.config.getString("bag.tooltip-style")));
            }
        }
        if(PDC.has(bag, "tooltip")) {
            bagMeta.setTooltipStyle(NamespacedKey.fromString(PDC.getString(bag, "tooltip")));
        }

        if(bagMeta.hasTooltipStyle()) {
            if(bagMeta.getTooltipStyle().toString().equalsIgnoreCase("minecraft:null") || bagMeta.getTooltipStyle().toString().equalsIgnoreCase("minecraft:minecraft")) {
                if(Utils.IsStringNullOrEmpty(Main.config.getString("bag.tooltip-style"))) {
                    bagMeta.setTooltipStyle(null);
                    data.setTooltipStyle(null);
                }
                else {
                    bagMeta.setTooltipStyle(NamespacedKey.fromString(Main.config.getString("bag.tooltip-style")));
                    data.setTooltipStyle(Main.config.getString("bag.tooltip-style"));
                }
            }
        }

        bagMeta.setLore(lore);
        bag.setItemMeta(bagMeta);
        Log.debug("[HavenBags] Updated bag lore for " + data.getUuid() + " for player " + player.getName() + ". Lore:\n" + String.join("\n", lore));
    }

    /**
     * Resolves a display-friendly item name.
     *
     * @param item item to name
     * @return display name, custom item name, or translated material key
     */
    public static String itemName(ItemStack item){
        if (item.hasItemMeta()) {
            if (item.getItemMeta().hasDisplayName()) {
                return item.getItemMeta().getDisplayName();
            }
            else if (ItemUtils.HasItemName(item)) {
                return ItemUtils.GetItemName(item);
            }
            else {
                return Main.translator.translate(item.getType().getTranslationKey());
            }
        }
        else {
            return Main.translator.translate(item.getType().getTranslationKey());
        }
    }

    /**
     * Updates bag lore and metadata while retrying once if a transient exception occurs.
     *
     * @param bag bag item
     * @param player player context
     * @param preview optional preview mode flag
     */
    public static void updateBagLore(ItemStack bag, Player player, boolean...preview) {
        try {
            updateBagItem(bag, player, preview);
        } catch (Exception e) {
            updateBagItem(bag, player, preview);
        }
    }

    /**
     * Checks whether a player can interact with a bag based on owner and bypass rules.
     *
     * @param bag bag item
     * @param player player attempting access
     * @return {@code true} when access is allowed
     */
    public static boolean isOwner(ItemStack bag, Player player) {
        String owner = PDC.getString(bag, "owner");
        return owner.equalsIgnoreCase("ownerless") ||
                player.hasPermission("havenbags.bypass") ||
                owner.equalsIgnoreCase(Bukkit.getPlayer(player.getName()).getUniqueId().toString());
    }

    /**
     * Rounds an inventory size upward to the nearest supported multiple of nine.
     *
     * @param size requested size
     * @return nearest supported size between 9 and 54
     */
    public static Integer findClosestNine(Integer size) {
        if(size <= 9) return 9;
        if(size <= 18) return 18;
        if(size <= 27) return 27;
        if(size <= 36) return 36;
        if(size <= 45) return 45;
        if(size <= 54) return 54;
        return 54;
    }

    /**
     * Checks whether a slot size is divisible by nine.
     *
     * @param size slot count
     * @return {@code true} when divisible by nine
     */
    public static boolean isPowerOfNine(int size) {
        return size % 9 == 0;
    }

    /**
     * Applies a temporary custom max stack size to an item.
     *
     * @param item item to modify
     * @param amount max stack size to apply
     */
    public static void modifyMaxStack(ItemStack item, int amount) {
        ItemUtils.SetMaxStackSize(item, amount);
    }

    /**
     * Parses a custom item string into an ItemStack, supporting Nexo, Oraxen, CraftEngine, and vanilla materials.
     *
     * @param value custom item identifier
     * @param defaultValue fallback material if parsing fails
     * @return resolved ItemStack or fallback
     */
    public static ItemStack parseCustomItem(String value, @Nullable Material defaultValue) {
        try {
            Pair<CustomItem, String> custom = CustomItem.fromKeyAsPair(value);
            return switch (custom.getKey()) {
                case Nexo -> NexoHook.getItem(custom.getValue());
                case Oraxen -> OraxenHook.getItem(custom.getValue());
                case ItemsAdder -> ItemsAdderHook.getItem(custom.getValue());
                case CraftEngine -> CraftEngineHook.getItem(custom.getValue());
                default -> new ItemStack(Material.valueOf(value.toUpperCase()));
            };
        } catch (Exception e) {
            e.printStackTrace();
            return defaultValue == null ? null : new ItemStack(defaultValue);
        }
    }

    /**
     * Checks whether an ItemStack is recognized as a custom item from supported plugins.
     *
     * @param item item to inspect
     * @return {@code true} when the item is a recognized custom item
     */
    public static boolean isCustomItem(ItemStack item) {
        if(NexoHook.isNexoItem(item) || NexoHook.isNexoBlock(item)) return true;
        if(OraxenHook.isOraxenItem(item) || OraxenHook.isOraxenBlock(item)) return true;
        if(ItemsAdderHook.isItemsAdderItem(item) || ItemsAdderHook.isItemsAdderBlock(item)) return true;
        if(CraftEngineHook.isCraftEngineItem(item)) return true;
        return false;
    }

    public static void updateWeight(ItemStack bag, Bag data){
        if(!Main.weight.getBool("enabled")) return;
        if(!Main.weight.getBool("update-bags")) return;
        switch(data.getSource()){
            case REGULAR -> {
                if(Main.weight.getBool("weight-per-size")) {
                    double limit = Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size"));
                    data.setWeightMax(limit);
                    PDC.setDouble(bag, "weight-limit", limit);
                }else {
                    double limit = Main.weight.getDouble("weight-limit");
                    data.setWeightMax(limit);
                    PDC.setDouble(bag, "weight-limit", limit);
                }
            }
            case CUSTOM -> {
                if(PDC.has(bag, "key")) {
                    String key = PDC.getString(bag, "key");
                    if(CustomBags.file.hasKey(String.format("bags.%s.properties.weight-limit", key))) {
                        Integer limit = CustomBags.file.getInt(String.format("bags.%s.properties.weight-limit", key));
                        PDC.setDouble(bag, "weight-limit", limit.doubleValue());
                        data.setWeightMax(limit);
                    }else{
                        if(Main.weight.getBool("weight-per-size")) {
                            double limit = Main.weight.getDouble("weight-size-" + PDC.getInteger(bag, "size"));
                            data.setWeightMax(limit);
                            PDC.setDouble(bag, "weight-limit", limit);
                        }else {
                            double limit = Main.weight.getDouble("weight-limit");
                            data.setWeightMax(limit);
                            PDC.setDouble(bag, "weight-limit", limit);
                        }
                    }
                }
            }
        }

    }
}