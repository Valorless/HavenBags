package valorless.havenbags.utils;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;
import org.json.JSONException;
import org.json.JSONObject;

import valorless.havenbags.annotations.NotNull;
import valorless.havenbags.datamodels.Bag;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.nbtapi.iface.ReadWriteNBT;
import valorless.valorlessutils.nbtapi.iface.ReadableNBT;
import valorless.valorlessutils.nbtapi.iface.ReadableNBTList;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.Base64;
import java.util.UUID;

/**
 * Utility for creating and reading custom player-head textures.
 */
public class HeadCreator {

    private HeadCreator() {}

    /**
     * Creates a player skull item.
     *
     * @return The player skull item.
     */
    public static ItemStack createSkull() {
        return new ItemStack(Material.PLAYER_HEAD);
    }

    /**
     * Creates a player skull item with a custom texture from a base64 string.
     *
     * @param base64 The base64 string containing the texture.
     * @return The custom player head item.
     */
    public static ItemStack itemFromBase64(String base64) {
        ItemStack skull = createSkull();
        setTextureValue(skull, base64);
        return skull;
    }

    /**
     * Creates a player-head item using a player's UUID skin.
     *
     * @param id player UUID
     * @return player-head item
     */
    public static ItemStack itemFromUuid(UUID id) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        meta.setOwningPlayer(Bukkit.getOfflinePlayer(id));

        item.setItemMeta(meta);

        return item;
    }

    /**
     * Extracts the skin URL from a Base64-encoded Mojang textures payload.
     *
     * @param base64Texture Base64 textures payload
     * @return skin URL
     */
    public static String extractUrlFromBase64(String base64Texture) {
        // Decode the Base64 string back into the original JSON string
        byte[] decodedBytes = Base64.getDecoder().decode(base64Texture);
        String json = new String(decodedBytes);
        // Parse the JSON string to extract the texture URL
        JSONObject jsonObj = new JSONObject(json);
        return jsonObj
                .getJSONObject("textures")
                .getJSONObject("SKIN")
                .getString("url");
    }


    /**
     * Builds a Base64 textures payload from a skin URL.
     *
     * @param textureUrl skin URL
     * @return Base64 textures payload
     */
    public static String convertUrlToBase64(String textureUrl) {
        // Construct the JSON structure with the texture URL
        String json = "{\"textures\":{\"SKIN\":{\"url\":\"" + textureUrl + "\"}}}";

        // Encode the JSON structure to Base64
        return Base64.getEncoder().encodeToString(json.getBytes());
    }

    /**
     * Gets the stored texture value from a bag model.
     *
     * @param bag bag data model
     * @return texture value
     */
    public static String getTextureValue(Bag bag) {
        return bag.getTexture();
    }

    /**
     * Gets the texture value from a player-head item.
     *
     * @param head player-head item
     * @return Base64 textures payload
     */
    public static String getTextureValue(ItemStack head) {
        if (head == null || head.getType() != Material.PLAYER_HEAD) {
            throw new IllegalArgumentException("ItemStack must be a Player Head");
        }

        SkullMeta meta = (SkullMeta) head.getItemMeta();
        return convertUrlToBase64(meta.getOwnerProfile().getTextures().getSkin().toString());
    }

    /**
     * Applies a Base64 texture payload to a player-head item.
     *
     * @param item target head item
     * @param value Base64 textures payload
     */
    public static void setTextureValue(@NotNull ItemStack item, @NotNull String value) {
        if (item.getType() != Material.PLAYER_HEAD) return;

        //if (!(item.getItemMeta() instanceof SkullMeta meta)) return;
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        UUID uuid = UUID.nameUUIDFromBytes(value.getBytes());

        try {
            // Create a new GameProfile with a random UUID and apply the texture
            PlayerProfile profile = Bukkit.getServer().createPlayerProfile(uuid, "bag");
            PlayerTextures textures = profile.getTextures();
            try {
                textures.setSkin(new URL(extractUrlFromBase64(value)));
            }catch (JSONException e) { return; }
            profile.setTextures(textures);

            // Use the API method to set the profile (this method was introduced in recent Spigot versions)
            meta.setOwnerProfile(profile);
        }catch(Exception E) {
            E.printStackTrace();
        }

        item.setItemMeta(meta);
    }
}