package valorless.havenbags.utils;

import com.google.gson.*;

/**
 * Compatibility helper that strips legacy food effect payloads from item JSON.
 */
public class FoodComponentFixer {
    /**
     * Removes deprecated food effect serialization markers from item JSON.
     *
     * @param json raw item JSON
     * @return normalized JSON string
     */
    public static String fixFoodJson(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        if (root.has("meta")) {
            JsonObject meta = root.getAsJsonObject("meta");

            if (meta.has("food")) {
                JsonObject food = meta.getAsJsonObject("food");

                if (food.has("effects")) {
                    JsonArray oldEffects = food.getAsJsonArray("effects");

                    // Convert each FoodEffect into ConsumableEffect
                    for (JsonElement effectElement : oldEffects) {
                        JsonObject effectObj = effectElement.getAsJsonObject();

                        if (effectObj.has("==") && "FoodEffect".equals(effectObj.get("==").getAsString())) {
                            effectObj.remove("=="); // Remove old class identifier
                        }
                    }

                    // Remove effects from food
                    food.remove("effects");
                }
            }
        }

        return root.toString();
    }
}
