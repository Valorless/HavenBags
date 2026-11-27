package valorless.havenbags.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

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
     */
    public static String extractSong(String itemJson) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();
        return readSong(item);
    }

    /**
     * Removes the jukebox_playable component if its song matches the given key.
     * Returns the updated json, or the unchanged (re-serialized) json if it didn't match.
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
     */
    public static String removeAnySong(String itemJson) {
        JsonObject item = JsonParser.parseString(itemJson).getAsJsonObject();

        JsonObject components = item.getAsJsonObject(COMPONENTS);
        if (components != null) {
            components.remove(JUKEBOX_PLAYABLE);
        }
        return GSON.toJson(item);
    }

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