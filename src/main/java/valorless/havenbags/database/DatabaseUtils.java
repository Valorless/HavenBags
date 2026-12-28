package valorless.havenbags.database;

import java.util.*;
import java.util.stream.Collectors;

import com.google.gson.JsonObject;
import org.bukkit.JukeboxSong;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.pairs.Pair;
import valorless.havenbags.enums.BagSource;
import valorless.havenbags.logging.ErrorLog;
import valorless.havenbags.logging.Log;
import valorless.havenbags.utils.EnchantmentJsonUtil;
import valorless.havenbags.utils.FoodComponentFixer;
import valorless.havenbags.utils.JukeboxJsonUtil;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.json.JsonUtils;
import valorless.valorlessutils.utils.Utils;

/**
 * Utility methods for serializing/deserializing bag data and parsing extra bag metadata.
 * <p>
 * This class also sanitizes incompatible item JSON components (such as unknown enchantments
 * and jukebox songs) to avoid hard failures while loading persisted bag content.
 * </p>
 */
public class DatabaseUtils {

	/**
	 * Deserializes bag item content from JSON while attempting to recover from invalid components.
	 *
	 * @param jsonString serialized bag content JSON array
	 * @param uuid bag UUID used for error reporting
	 * @return deserialized item list; invalid elements are skipped and logged
	 */
	public static List<ItemStack> loadContent(String jsonString, String uuid) {
		List<JsonObject> json = Database.deserializeItemStackList(jsonString);
		boolean error = false;

		List<ItemStack> items = new ArrayList<>();
		for(JsonObject e : json) {
			if(e == null) {
				items.add(null);
				continue;
			}

			String entry = e.toString();
			entry = entry.replace("◊", "'");
			if(entry.equalsIgnoreCase("null")) {
				items.add(null);
				continue;
			}

			try {
				String fixedEntry = entry;
				if(Server.versionHigherOrEqualTo(Server.Version.v1_21_4)) {
					fixedEntry = FoodComponentFixer.fixFoodJson(entry);
				}

				Pair<String, Boolean> e_result = stripInvalidEnchantments(fixedEntry, uuid);
				fixedEntry = e_result.getKey();
				if(e_result.getValue()) {
					error = true;
				}

				Pair<String, Boolean> m_result = stripInvalidMusic(fixedEntry, uuid);
				fixedEntry = m_result.getKey();
				if(m_result.getValue()) {
					error = true;
				}

				items.add(JsonUtils.fromJson(fixedEntry));
			} catch (Throwable ex) {
				error = true;
				ErrorLog.addLog("Failed to load bag content for bag UUID: " + uuid + ". Invalid entry was removed. Error: " + ex.getMessage());
				// Drop invalid elements instead of failing bag loading.
			}
		}

		if(error) {
			Log.error("Something failed to load from bag UUID: " + uuid + ". Please check the /HavenBags/data_error.log for details.");
		}
		return items;
	}

	/**
	 * Removes enchantments that are not present in the current enchantment registry.
	 *
	 * @param entry serialized item JSON
	 * @param uuid bag UUID used for error reporting
	 * @return pair containing the sanitized JSON and whether any invalid enchantment was removed
	 */
	public static Pair<String, Boolean> stripInvalidEnchantments(String entry, String uuid) {
		String fixedEntry = entry;
		boolean error = false;
		Set<String> validEnchantments = Registry.ENCHANTMENT.stream()
				.map(Enchantment::getKey)
				.map(key -> key.getNamespace() + ":" + key.getKey())
				.collect(Collectors.toSet());

		Set<String> enchants = EnchantmentJsonUtil.extractEnchantmentKeys(entry);
		for(String enchantmentKey : enchants) {
			if(!validEnchantments.contains(enchantmentKey)) {
				fixedEntry = EnchantmentJsonUtil.removeEnchantment(fixedEntry, enchantmentKey);
				ErrorLog.addLog("Failed to get missing enchantment for bag UUID: " + uuid + ". Invalid enchantment '" + enchantmentKey + "' was removed from the bag content.");
				error = true;
			}
		}

		return new Pair<>(fixedEntry, error);
	}

	/**
	 * Removes jukebox song references that are not present in the current jukebox song registry.
	 *
	 * @param entry serialized item JSON
	 * @param uuid bag UUID used for error reporting
	 * @return pair containing the sanitized JSON and whether invalid music was removed
	 */
	public static Pair<String, Boolean> stripInvalidMusic(String entry, String uuid) {
		String fixedEntry = entry;
		boolean error = false;
		Set<String> valid = Registry.JUKEBOX_SONG.stream()
				.map(JukeboxSong::getKey)
				.map(key -> key.getNamespace() + ":" + key.getKey())
				.collect(Collectors.toSet());

		String music = JukeboxJsonUtil.extractSong(entry);
		if(music != null && !valid.contains(music)) {
			fixedEntry = JukeboxJsonUtil.removeSong(fixedEntry, music);
			ErrorLog.addLog("Failed to get missing music for bag UUID: " + uuid + ". Invalid music '" + music + "' was removed from the bag content.");
			error = true;
		}

		return new Pair<>(fixedEntry, error);
	}

	/**
	 * Serializes optional bag metadata into the compact {@code extra{...}} format.
	 *
	 * @param data source bag data
	 * @return serialized extra metadata string
	 */
	public static String extra(Bag data) {
		String text = "extra{";
		
		text += String.format("autosort:%s", data.hasAutoSort());
		if(data.getMaterial() != null) text += String.format(", material:%s", data.getMaterial());
		//if(data.getName() != null) text += String.format(", name:%s", data.getName());
		if(!Utils.IsStringNullOrEmpty(data.getName())) {
			String safeName = "\"" + data.getName().replace("\"", "\\\"") + "\"";
			text += String.format(", name:%s", safeName);
		}
		
		if(data.getBlacklist() != null) {
			text += String.format(", blacklist:%s", formatList(data.getBlacklist()));
			text += String.format(", whitelist:%s", data.isWhitelist());
			text += String.format(", ignoreglobalblacklist:%s", data.isIngoreGlobalBlacklist());
		}
		
		text += String.format(", magnet:%s", data.hasMagnet());
		text += String.format(", refill:%s", data.hasRefill());
		text += String.format(", effect:%s", data.getEffect());
		text += String.format(", tooltip:%s", formatNamespacedKey(data.getTooltipStyle()));
		text += String.format(", autocraft:%s", data.hasAutoCraft());
		if(!Utils.IsStringNullOrEmpty(data.getGuiTitle())) {
			String safe = "\"" + data.getGuiTitle().replace("\"", "\\\"") + "\"";
			text += String.format(", guititle:%s", safe);
		}
		text += String.format(", voided:%s", JsonUtils.toJson(data.getVoided()));
		text += String.format(", food:%s", JsonUtils.toJson(data.getFood()));
		text += String.format(", source:%s", JsonUtils.toJson(data.getSource().toString()));

		text += "}";
		//Log.Info(Main.plugin, text);
		return text;
	}
	
	/**
	 * Applies serialized {@code extra{...}} metadata values to a bag instance.
	 *
	 * @param data target bag to mutate
	 * @param datastring serialized extra metadata
	 */
	public static void applyExtra(Bag data, String datastring) {
		Map<String, Object> extra = DatabaseUtils.ParseExtra(datastring);
        if(extra.containsKey("autosort")) data.setAutoSort((Boolean) extra.get("autosort"));
        if(extra.containsKey("material")) data.setMaterial((String) extra.get("material"));
        if(extra.containsKey("name")) data.setName((String) extra.get("name"));
        if(extra.containsKey("blacklist")) data.setBlacklist(parseList((String) extra.get("blacklist")));
        if(extra.containsKey("whitelist")) data.setWhitelist((Boolean) extra.get("whitelist"));
        if(extra.containsKey("ignoreglobalblacklist")) data.setIgnoreGlobalBlacklist((Boolean) extra.get("ignoreglobalblacklist"));
        if(extra.containsKey("magnet")) data.setMagnet((Boolean) extra.get("magnet"));
        if(extra.containsKey("refill")) data.setRefill((Boolean) extra.get("refill"));
        if(extra.containsKey("effect")) data.setEffect((String) extra.get("effect"));
        if(extra.containsKey("tooltip")) data.setTooltipStyle(parseNamespacedKey((String) extra.get("tooltip")));
		if(extra.containsKey("autocraft")) data.setAutoCraft((Boolean) extra.get("autocraft"));
		if(extra.containsKey("guititle")) data.setGuiTitle((String) extra.get("guititle"));
		if(extra.containsKey("voided")) data.setVoided(loadContent((String) extra.get("voided"), data.getUuid()));
		if(extra.containsKey("food")) data.setFood(loadContent((String) extra.get("food"), data.getUuid()));
		if(extra.containsKey("source")) data.setSource(BagSource.get((String) extra.get("source")));
	}
	
	/**
	 * Formats a string list for the legacy extra-data format.
	 *
	 * @param list values to format
	 * @return {@code []} for an empty list, otherwise a {@code =}-joined string
	 */
	public static Object formatList(List<String> list) {
		if(list.isEmpty()) return "[]";
		return String.join("=", list);
	}
	
	/**
	 * Parses a list formatted by {@link #formatList(List)}.
	 *
	 * @param text serialized list text
	 * @return parsed list; empty list when input is {@code []}
	 */
	public static List<String> parseList(String text){
		if(text.equalsIgnoreCase("[]")) return new ArrayList<>();
		//List<String> blacklist = new ArrayList<>();
		//for(String entry : text.split("=")) {
		//	blacklist.add(entry);
		//}
		//return blacklist;
		return new ArrayList<>(Arrays.asList(text.split("=")));
	}

	// I hate Regex, I just do not understand it..
	// So I had AI do some grunt work, and I did some touch-ups to make sure it works.
	
	/**
	 * Parses the custom {@code extra{...}} payload into key/value entries. Nested
	 * objects and arrays are preserved as part of their values.
	 *
	 * @param input serialized extra payload
	 * @return map of parsed values; empty map if the payload is missing or unclosed
	 */
	public static Map<String, Object> ParseExtra(String input) {
        Map<String, Object> extraData = new HashMap<>();
		if(input == null) return extraData;

		String content = extractExtraContent(input);
		if(content == null) return extraData;

		// Split key/value pairs on commas, but only when outside quoted strings.
		List<String> tokens = splitPairs(content);
		for (String token : tokens) {
			int colonIndex = token.indexOf(':');
			if (colonIndex <= 0) continue;

			String key = token.substring(0, colonIndex).trim();
			String value = token.substring(colonIndex + 1).trim();

			// Remove surrounding quotes if present and unescape inner quotes.
			if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
				value = value.substring(1, value.length() - 1).replace("\\\"", "\"");
			}

			Object parsedValue = parseValue(value);
			extraData.put(key, parsedValue);
		}

        return extraData;
    }

	/**
	 * Extracts the contents of the first balanced {@code extra{...}} block,
	 * ignoring braces inside quoted strings.
	 *
	 * @param input serialized text containing extra metadata
	 * @return block contents, or {@code null} if no complete block is found
	 */
	private static String extractExtraContent(String input) {
		int start = input.indexOf("extra{");
		if(start < 0) return null;

		int depth = 1;
		boolean inQuotes = false;
		boolean escaping = false;
		for(int i = start + "extra{".length(); i < input.length(); i++) {
			char c = input.charAt(i);

			if(inQuotes) {
				if(escaping) {
					escaping = false;
					continue;
				}
				if(c == '\\') {
					escaping = true;
					continue;
				}
				if(c == '"') inQuotes = false;
				continue;
			}

			if(c == '"') {
				inQuotes = true;
			}else if(c == '{') {
				depth++;
			}else if(c == '}' && --depth == 0) {
				return input.substring(start + "extra{".length(), i);
			}
		}

		return null;
	}

	/**
	 * Splits comma-separated key/value pairs while respecting quoted segments,
	 * nested objects, and arrays.
	 *
	 * @param content text inside the {@code extra{...}} block
	 * @return list of raw key/value pair tokens
	 */
	private static List<String> splitPairs(String content) {
		List<String> pairs = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		boolean inQuotes = false;
		boolean escaping = false;
		int braceDepth = 0;
		int bracketDepth = 0;

		for (int i = 0; i < content.length(); i++) {
			char c = content.charAt(i);

			if (escaping) {
				current.append(c);
				escaping = false;
				continue;
			}

			if (c == '\\') {
				current.append(c);
				escaping = true;
				continue;
			}

			if (c == '"') {
				inQuotes = !inQuotes;
				current.append(c);
				continue;
			}

			if(c == '{') braceDepth++;
			else if(c == '}' && braceDepth > 0) braceDepth--;
			else if(c == '[') bracketDepth++;
			else if(c == ']' && bracketDepth > 0) bracketDepth--;

			if (c == ',' && braceDepth == 0 && bracketDepth == 0) {
				String token = current.toString().trim();
				if (!token.isEmpty()) pairs.add(token);
				current.setLength(0);
				continue;
			}

			current.append(c);
		}

		String token = current.toString().trim();
		if (!token.isEmpty()) pairs.add(token);

		return pairs;
	}

	/**
	 * Parses a scalar value from string form into boolean/number/string.
	 *
	 * @param value raw value text
	 * @return typed value when recognized; otherwise the original string
	 */
    private static Object parseValue(String value) {
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        if (value.matches("-?\\d+")) return Integer.parseInt(value);  // Integer
        if (value.matches("-?\\d+\\.\\d+")) return Double.parseDouble(value); // Double
        if (value.matches("-?\\d+[lL]")) return Long.parseLong(value.substring(0, value.length() - 1)); // Long (e.g., 12345L)
        return value; // Default to String
    }

	/**
	 * Converts a namespaced key from {@code namespace:key} to {@code namespace=key}.
	 *
	 * @param key namespaced key text
	 * @return transformed key, or {@code null} marker when input is null
	 */
	private static String formatNamespacedKey(String key) {
		if(key == null) return "null";
		return key.replace(":", "=");
	}

	/**
	 * Converts a namespaced key from {@code namespace=key} back to {@code namespace:key}.
	 *
	 * @param key encoded namespaced key text
	 * @return decoded namespaced key, or {@code null} if input represents null
	 */
	private static String parseNamespacedKey(String key) {
		if(key == null || key.equalsIgnoreCase("null")) return null;
		return key.replace("=", ":");
	}
	
}
