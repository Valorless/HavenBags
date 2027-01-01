package valorless.havenbags.utils;

import org.bukkit.Location;

/**
 * Miscellaneous utility class providing common helper methods.
 * <p>
 * This class contains various utility functions that don't fit into more specific
 * utility classes, including string formatting and probability calculations.
 * All methods are static and the class cannot be instantiated.
 * </p>
 */
public interface TextUtils {

	/**
	 * Converts an object to a String, formatting Doubles to two decimal places.
	 * <p>
	 * Example: 3.14159 -> "3.14"; other objects use String.valueOf semantics.
	 * </p>
	 *
	 * @param obj the object to stringify
	 * @return a string representation; for null returns "null"
	 */
	static String toString(Object obj) {
		if(obj instanceof Double d) {
			return String.format("%.2f", d);
		}
		return "" + obj;
	}

	/**
	 * Converts a string to title case, capitalizing the first letter of each word.
	 * <p>
	 * Underscores are converted to spaces, and the first letter of each word
	 * (separated by spaces or other non-letter characters) is capitalized while
	 * all other letters are lowercased.
	 * </p>
	 * <p>
	 * Example: "DIAMOND_SWORD" becomes "Diamond Sword"
	 * </p>
	 *
	 * @param string the input string to format
	 * @return the formatted string with each word capitalized
	 */
	static String uppercaseFirstLetter(String string) {
		char[] charArray = string
				.replace('_', ' ')
				.replace(':', ' ')
				.toCharArray();
		boolean foundSpace = true;
		for(int i = 0; i < charArray.length; i++) {
			charArray[i] = Character.toLowerCase(charArray[i]);
			if(Character.isLetter(charArray[i])) {
				if(foundSpace) {
					charArray[i] = Character.toUpperCase(charArray[i]);
					foundSpace = false;
				}
			}
			else {
				foundSpace = true;
			}
		}
		return String.valueOf(charArray);
	}

	/**
	 * Formats a Location object into a string based on a provided format template.
	 * <p>
	 * The format string can contain the following placeholders:
	 * <ul>
	 *   <li>%w - world name</li>
	 *   <li>%x - X coordinate (formatted to 2 decimal places)</li>
	 *   <li>%y - Y coordinate (formatted to 2 decimal places)</li>
	 *   <li>%z - Z coordinate (formatted to 2 decimal places)</li>
	 * </ul>
	 * Example: formatLocation(loc, "%w: %x, %y, %z") might return "world: 100.00, 64.00, -50.00".
	 *
	 * @param loc the Location to format
	 * @param format the format string containing placeholders for world and coordinates
	 * @return the formatted location string with placeholders replaced by actual values
	 */
	static String formatLocation(Location loc, String format) {
		return format.replace("%w", loc.getWorld().getName())
				.replace("%x", String.format("%.2f", loc.getX()))
				.replace("%y", String.format("%.2f", loc.getY()))
				.replace("%z", String.format("%.2f", loc.getZ()));
	}
	static String formatLocation(Location loc) {
		return formatLocation(loc, "%w: %x, %y, %z");
	}

	/**
	 * Formats a Number object into a string with appropriate formatting based on its type.
	 * <p>
	 * - Integer and Long values are formatted with commas as thousands separators.
	 * - Double and Float values are formatted to two decimal places with commas as thousands separators.
	 * - Other Number types are converted to strings using their default toString() method.
	 * </p>
	 *
	 * Example: 1234567.89 = 1,234,567.89
	 *
	 * @param number the Number to format
	 * @return the formatted number string
	 */
	static String formatNumber(Number number) {
		return switch (number.getClass().getSimpleName()) {
            case "Integer" -> String.format("%,d", number.intValue());
            case "Double" -> String.format("%,.2f", number.doubleValue());
            case "Float" -> String.format("%,.2f", number.floatValue());
            case "Long" -> String.format("%,d", number.longValue());
            default -> String.format("%s", number);
        };
	}
}
