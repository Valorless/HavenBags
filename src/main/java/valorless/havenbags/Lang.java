package valorless.havenbags;

import valorless.valorlessutils.config.Config;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import me.clip.placeholderapi.PlaceholderAPI;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.hooks.PlaceholderAPIHook;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.utils.Utils;

/**
 * Language and text formatting utilities used by HavenBags.
 */
public class Lang {
	
	/** Loaded language configuration. */
	public static Config lang;
	//public static String plugin = "§7[§aHaven§bBags§7]§r";

	/**
	 * Parses a text using default placeholder context.
	 *
	 * @param text source text
	 * @return parsed text
	 */
	public static String parse(String text) {
		return parse(text, null);
	}
	
	/**
	 * Parses placeholders and formatting codes for a text.
	 *
	 * @param text source text
	 * @param player optional player context
	 * @return parsed text
	 */
	public static String parse(String text, OfflinePlayer player) {
		if(!Utils.IsStringNullOrEmpty(text)) {
			text = parsePlaceholderAPI(text, player);
			text = hex(text);
			text = text.replace("&", "§");
			text = text.replace("\\n", "\n");
			if(player != null) {
				text = text.replace("%player%", player.getName());
			}
		}
		return text;
	}
	
	/**
	 * Applies custom placeholders and then parses formatting/placeholder-api content.
	 *
	 * @param text source text
	 * @param placeholders placeholders to replace before parsing
	 * @param player optional player context array; first value is used when present
	 * @return parsed text
	 */
	public static String parse(String text, List<Placeholder> placeholders, OfflinePlayer... player) {
		for(Placeholder ph : placeholders) {
			text = text.replace(ph.getKey(), ph.getValue());
		}
		// Parse once after applying placeholders
		if(player.length != 0) {
			text = parse(text, player[0]);
		}else {
			text = parse(text, null);
		}
		return text;
	}
	
	/* Old Code
	public static String Parse(String text, String player) {
		if(!Utils.IsStringNullOrEmpty(text)) {		
			text = hex(text);
			text = text.replace("&", "§");
			text = text.replace("\\n", "\n");
			if(!Utils.IsStringNullOrEmpty(player)) {
				text = text.replace("%player%", player);
				text = text.replace("%s", player);
			}
		}
		return text;
	}
	*/
	
	/**
	 * Gets and parses a translation value from the language config.
	 *
	 * @param key translation key
	 * @param player optional player context array; first value is used when present
	 * @return parsed language value, or error marker when key is missing
	 */
	public static String get(String key, OfflinePlayer... player) {
		if(lang.get(key) == null) {
			Log.error(String.format("Lang.yml is missing the key '%s'!", key));
			return "§4error";
		}
		
		if(player != null && player.length > 0) {
			return parse(lang.getString(key), player[0]);
		}
		else {
			return parse(lang.getString(key), null);
		}
		
		//return player == null ? Parse(lang.GetString(key), null) : Parse(lang.GetString(key), player[0]);
	}

	/* Old Code
	public static String Get(String key) {
		if(lang.Get(key) == null) {
			Log.Error(Main.plugin, String.format("Lang.yml is missing the key '%s'!", key));
			return "§4error";
		}
		if(lang.GetString(key).contains("%player%")) {
			return lang.GetString(key);
		}else {
			return Parse(lang.GetString(key));
		}
	}
	
	public static String Get(String key, Object arg) {
		if(lang.Get(key) == null) {
			Log.Error(Main.plugin, String.format("Lang.yml is missing the key '%s'!", key));
			return "§4error";
		}
		if(lang.GetString(key).contains("%player%")) {
			return Parse(lang.GetString(key), arg.toString());
		}else {
			return Parse(String.format(lang.GetString(key), arg.toString()));
		}
	}
	
	public static String Get(String key, Object arg1, Object arg2) {
		if(lang.Get(key) == null) {
			Log.Error(Main.plugin, String.format("Lang.yml is missing the key '%s'!", key));
			return "§4error";
		}
		return Parse(String.format(lang.GetString(key), arg1.toString(), arg2.toString()));
	}
	*/
	
	/**
	 * Converts hex color literals and legacy color codes to Bukkit colorized text.
	 *
	 * @param message source text
	 * @return colorized text
	 */
	public static String hex(String message) {
        Pattern pattern = Pattern.compile("#[a-fA-F0-9]{6}");
        Matcher matcher = pattern.matcher(message);
        while (matcher.find()) {
            String hexCode = message.substring(matcher.start(), matcher.end());
            String replaceSharp = hexCode.replace('#', 'x');
           
            char[] ch = replaceSharp.toCharArray();
            StringBuilder builder = new StringBuilder("");
            for (char c : ch) {
                builder.append("&" + c);
            }
           
            message = message.replace(hexCode, builder.toString());
            matcher = pattern.matcher(message);
        }
        return ChatColor.translateAlternateColorCodes('&', message);
    }
	
	/**
	 * Resolves PlaceholderAPI placeholders in a text string.
	 *
	 * @param text input text that may contain placeholders using {@code {placeholder}} syntax
	 * @param player player context for placeholder resolution; may be {@code null}
	 * @return parsed text when PlaceholderAPI is available; otherwise a best-effort fallback
	 */
	public static String parsePlaceholderAPI(String text, OfflinePlayer player) {
		if(PlaceholderAPIHook.isHooked()) {
			String t = "";
			text = text.replace("{", "%");
			text = text.replace("}", "%");
			try {
				t =  PlaceholderAPI.setPlaceholders(player, text);  
        	}catch (Exception e) {
        		Log.error("Failed to get PlaceholderAPI. Is it up to date?");
        		t = text;
        	}
			return t;
		}else {
			return text;
		}
	}
	
	/**
	 * Removes legacy color formatting codes from a text string.
	 *
	 * @param text source text
	 * @return unformatted text
	 */
	public static String removeColorFormatting(String text) {
		if(!Utils.IsStringNullOrEmpty(text)) {
			text = text.replace("§§", "§");
			text = removeHex(text);
			text = text.replace("§0", "");
			text = text.replace("§1", "");
			text = text.replace("§2", "");
			text = text.replace("§3", "");
			text = text.replace("§4", "");
			text = text.replace("§5", "");
			text = text.replace("§6", "");
			text = text.replace("§7", "");
			text = text.replace("§8", "");
			text = text.replace("§9", "");
			text = text.replace("§0", "");
			text = text.replace("§a", "");
			text = text.replace("§b", "");
			text = text.replace("§c", "");
			text = text.replace("§d", "");
			text = text.replace("§e", "");
			text = text.replace("§f", "");
			text = text.replace("§o", "");
			text = text.replace("§l", "");
			text = text.replace("§k", "");
			text = text.replace("§m", "");
			text = text.replace("§n", "");
			text = text.replace("§r", "");
			text = text.replace("§A", "");
			text = text.replace("§B", "");
			text = text.replace("§C", "");
			text = text.replace("§D", "");
			text = text.replace("§E", "");
			text = text.replace("§F", "");
			text = text.replace("§x", "");
			text = text.replace("§", "");
		}
		return text;
	}
	
	/**
	 * Removes legacy hex formatting sequences from text.
	 *
	 * @param text source text
	 * @return text without legacy hex formatting sequences
	 */
	public static String removeHex(String text) {
        // Regex to match the pattern of hex color codes
    	//Log.Info(Main.plugin, text);
        String hexColorRegex = "§x(§[0-9A-Fa-f]){6}";
        return text.replaceAll(hexColorRegex, "");
    }
	
	/**
	 * Parses a PlaceholderAPI-backed placeholder into a single character.
	 *
	 * @param text placeholder text to parse
	 * @return resolved character, or {@code '?'} when result length is not 1
	 */
	public static char parsePlaceholderChar(String text) {
		String parsed = parsePlaceholderAPI(text, null);
		return parsed.length() == 1 ? parsed.charAt(0) : '?';
	}

	/**
	 * Converts legacy color codes ({@code &} or {@code §}) and hex color sequences into MiniMessage format.
	 * <p>
	 * This allows for better compatibility with MiniMessage-based APIs while preserving
	 * the original formatting intent. Hex colors are converted to {@code <#RRGGBB>} tags, and
	 * legacy codes are converted to their corresponding MiniMessage tags (e.g. {@code &c} to {@code <red>}).
	 * Color codes reset previous formatting as per legacy behavior.
	 * </p>
	 *
	 * @param text the text containing legacy color codes and hex sequences
	 * @return the text converted to MiniMessage format
	 */
	public static String convertToMiniMessage(final String text) {
		if (text == null || text.isEmpty()) return text;

		StringBuilder out = new StringBuilder(text.length());
		final int len = text.length();

		for (int i = 0; i < len; i++) {
			char c = text.charAt(i);

			// handle both § and & as legacy prefixes
			if ((c == '§' || c == '&') && i + 1 < len) {
				char code = Character.toLowerCase(text.charAt(i + 1));

				// Legacy hex: prefix x then six pairs of (prefix hexChar) e.g. §x§F§F§0§0§0§0
				if (code == 'x') {
					// Need 14 characters from current pos for the whole sequence:
					// prefix + x + 6 * (prefix + hexChar) => total chars = 2 + 6*2 = 14
					if (i + 13 < len) {
						StringBuilder hex = new StringBuilder(6);
						boolean ok = true;
						int p = i + 2;
						for (int h = 0; h < 6; h++) {
							if (p + 1 >= len) { ok = false; break; }
							char prefixAt = text.charAt(p);
							char hexChar = text.charAt(p + 1);
							// must have the same kind of prefix for each hex nibble (either § or &)
							if ((prefixAt != '§' && prefixAt != '&') || !isHexChar(hexChar)) {
								ok = false;
								break;
							}
							hex.append(hexChar);
							p += 2;
						}
						if (ok) {
							out.append("<#").append(hex).append(">");
							i = p - 1; // skip consumed chars
							continue;
						}
					}
					// not a valid hex sequence -> skip the 'x' marker so it isn't emitted literally
					i++; // skip the 'x' code char
					continue;
				}

				String tag = codeToTag(code);
				if (tag != null) {
					// color codes reset previous formatting in legacy behavior
					if (isColorCode(code)) {
						out.append("<reset>").append(tag);
					} else if (code == 'r') {
						out.append("<reset>");
					} else {
						out.append(tag);
					}
					i++; // consumed the code char
					continue;
				}

				// Unknown code: skip both prefix and code char (drop them)
				i++; // drop code char as well
				continue;
			}

			// normal character
			out.append(c);
		}

		return out.toString();
	}

	/**
	 * Checks if a character is a valid hexadecimal digit.
	 *
	 * @param c the character to check
	 * @return true if the character is 0-9, a-f, or A-F
	 */
	private static boolean isHexChar(final char c) {
		return (c >= '0' && c <= '9') ||
				(c >= 'a' && c <= 'f') ||
				(c >= 'A' && c <= 'F');
	}

	/**
	 * Checks if a character represents a legacy color code.
	 *
	 * @param c the character to check
	 * @return true if the character is a legacy color code (0-9, a-f)
	 */
	private static boolean isColorCode(final char c) {
		return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f');
	}

	/**
	 * Converts a legacy color/format code character to its MiniMessage tag equivalent.
	 *
	 * @param code the legacy code character (e.g., 'a', 'l', 'r')
	 * @return the corresponding MiniMessage tag (e.g., "&lt;green&gt;", "&lt;bold&gt;"), or null if unknown
	 */
	private static String codeToTag(final char code) {
		return switch (code) {
			// colors
			case '0' -> "<black>";
			case '1' -> "<dark_blue>";
			case '2' -> "<dark_green>";
			case '3' -> "<dark_aqua>";
			case '4' -> "<dark_red>";
			case '5' -> "<dark_purple>";
			case '6' -> "<gold>";
			case '7' -> "<gray>";
			case '8' -> "<dark_gray>";
			case '9' -> "<blue>";
			case 'a' -> "<green>";
			case 'b' -> "<aqua>";
			case 'c' -> "<red>";
			case 'd' -> "<light_purple>";
			case 'e' -> "<yellow>";
			case 'f' -> "<white>";

			// formatting
			case 'k' -> "<obfuscated>";
			case 'l' -> "<bold>";
			case 'm' -> "<strikethrough>";
			case 'n' -> "<underlined>";
			case 'o' -> "<italic>";

			// reset (caller handles insertion too)
			case 'r' -> "<reset>";
			default -> null;
		};
	}

	/**
	 * Removes MiniMessage tags from text while preserving the visible content.
	 * <p>
	 * Examples:
	 * <ul>
	 *   <li>{@code <red>Hello</red>} -> {@code Hello}</li>
	 *   <li>{@code <gradient:red:blue>Hi</gradient>} -> {@code Hi}</li>
	 *   <li>{@code \\<red>} -> {@code <red>}</li>
	 * </ul>
	 * Escaped angle brackets ({@code \<} and {@code \>}) are unescaped and kept as literal
	 * characters. If a {@code <} has no closing {@code >}, it is treated as normal text.
	 *
	 * @param text the text that may contain MiniMessage tags
	 * @return the input text with MiniMessage tags removed
	 */
	public static String stripMiniMessageFormatting(String text) {
		if (text == null || text.isEmpty()) {
			return text;
		}

		StringBuilder out = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);

			// Keep escaped angle brackets as visible characters.
			if (c == '\\' && i + 1 < text.length()) {
				char next = text.charAt(i + 1);
				if (next == '<' || next == '>') {
					out.append(next);
					i++;
					continue;
				}
			}

			if (c == '<') {
				int end = text.indexOf('>', i + 1);
				if (end != -1) {
					i = end;
					continue;
				}
			}

			out.append(c);
		}

		return out.toString();
	}
}