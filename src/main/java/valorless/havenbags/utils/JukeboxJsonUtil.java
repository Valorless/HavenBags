package valorless.havenbags.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Utility methods for inspecting and removing the jukebox playable item component.
 */
public final class JukeboxJsonUtil {

    private static final String COMPONENTS = "components";
    private static final String JUKEBOX_PLAYABLE = "minecraft:jukebox_playable";

    private static final Gson GSON = new GsonBuilder()
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create();

    /**
     * Returns the song key of the item (e.g. "minecraft:music.lit_by_fire-ontario"),
     * or null if the item has no jukebox_playable component.
     *
     * @param itemJson serialized item json
     * @return song key when present, otherwise {@code null}
     */
    public static String extractSong(String itemJson) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();
        return readSong(item);
    }

    /**
     * Removes the jukebox_playable component if its song matches the given key.
     * Returns the updated json, or the unchanged (re-serialized) json if it didn't match.
     *
     * @param itemJson serialized item json
     * @param songKey song key that must match before removal
     * @return updated serialized item json
     */
    public static String removeSong(String itemJson, String songKey) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();

        if (songKey.equals(readSong(item))) {
            item.getAsJsonObject(COMPONENTS).remove(JUKEBOX_PLAYABLE);
        }
        return GSON.toJson(item);
    }

    /**
     * Removes the jukebox_playable component whatever the song is.
     *
     * @param itemJson serialized item json
     * @return updated serialized item json
     */
    public static String removeAnySong(String itemJson) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();

        JsonObject components = item.getAsJsonObject(COMPONENTS);
        if (components != null) {
            components.remove(JUKEBOX_PLAYABLE);
        }
        return GSON.toJson(item);
    }

    /**
     * Reads the song key from the jukebox playable component.
     *
     * @param item parsed item json object
     * @return song key when present, otherwise {@code null}
     */
    private static String readSong(JsonObject item) {
        JsonObject components = item.getAsJsonObject(COMPONENTS);
        if (components == null || !components.has(JUKEBOX_PLAYABLE)) {
            return null;
        }

        // The value is a string containing json ("\"minecraft:music.x\""), so parse it a second time
        String raw = components.get(JUKEBOX_PLAYABLE).getAsString();
        return JsonParser.parseString(raw).getAsString();
    }
}