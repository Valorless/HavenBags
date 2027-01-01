package valorless.havenbags.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility for reading and mutating enchantment components in item JSON payloads.
 */
public final class EnchantmentJsonUtil {

    private static final String COMPONENTS = "components";
    private static final String LEVELS = "levels";
    private static final List<String> ENCHANT_COMPONENTS = List.of(
            "minecraft:enchantments",
            "minecraft:stored_enchantments"
    );

    private static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create();

    private static final Gson COMPACT_GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .create();

    private EnchantmentJsonUtil() {}

    /**
     * Extracts all enchantment keys from supported enchantment components.
     *
     * @param itemJson serialized item JSON
     * @return ordered set of enchantment namespaced keys
     */
    public static Set<String> extractEnchantmentKeys(String itemJson) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();
        Set<String> keys = new LinkedHashSet<>();

        for (String component : ENCHANT_COMPONENTS) {
            JsonObject enchants = readEnchantments(item, component);
            if (enchants != null) {
                keys.addAll(levelsOf(enchants).keySet());
            }
        }
        return keys;
    }

    /**
     * Removes a specific enchantment key from all supported enchantment components.
     *
     * @param itemJson serialized item JSON
     * @param enchantmentKey enchantment namespaced key to remove
     * @return updated pretty-printed item JSON
     */
    public static String removeEnchantment(String itemJson, String enchantmentKey) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();

        for (String component : ENCHANT_COMPONENTS) {
            JsonObject enchants = readEnchantments(item, component);
            if (enchants == null) continue;

            JsonObject levels = levelsOf(enchants);
            if (levels.has(enchantmentKey)) {
                levels.remove(enchantmentKey);
                // 'levels' is a live reference into 'enchants', so write the whole thing back
                item.getAsJsonObject(COMPONENTS)
                        .addProperty(component, COMPACT_GSON.toJson(enchants));
            }
        }
        return GSON.toJson(item);
    }

    private static JsonObject readEnchantments(JsonObject item, String component) {
        JsonObject components = item.getAsJsonObject(COMPONENTS);
        if (components == null || !components.has(component)) return null;

        JsonElement value = components.get(component);
        // Normally a string containing json, but handle a real object too
        return value.isJsonPrimitive()
                ? JsonParser.parseString(value.getAsString()).getAsJsonObject()
                : value.getAsJsonObject();
    }

    /** Returns the object holding the enchantment keys, unwrapping "levels" if present. */
    private static JsonObject levelsOf(JsonObject enchants) {
        JsonElement levels = enchants.get(LEVELS);
        return (levels != null && levels.isJsonObject()) ? levels.getAsJsonObject() : enchants;
    }
}