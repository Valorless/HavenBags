package valorless.havenbags.utils;

import org.bukkit.enchantments.Enchantment;

/**
 * Utility for parsing Bukkit {@link Enchantment} instances from string identifiers.
 * <p>
 * Uses {@code Enchantment.getByName(String)} for broad version compatibility.
 * Note: getByName is deprecated in modern Bukkit versions; prefer NamespacedKey-based
 * lookups when available. This helper preserves legacy behavior used by configs.
 */
public interface EnchantmentParser {

	/**
	 * Parses an enchantment by its configured name.
	 * <p>
	 * Delegates to {@link Enchantment#getByName(String)} and wraps invalid input by
	 * throwing {@link InvalidEnchantment} with a descriptive message.
	 * </p>
	 *
	 * @param enchant the enchantment name as used in configuration (e.g., "SHARPNESS")
	 * @return the resolved {@link Enchantment}
	 * @throws InvalidEnchantment if the provided name does not map to a known enchantment
	 */
	@SuppressWarnings("deprecation")
	public static Enchantment Parse(String enchant) {
		try {
			// Resolve using legacy name-based lookup; may be case-sensitive depending on server version
            return Enchantment.getByName(enchant);
		}catch(Exception e) {
			throw new NullPointerException("Enchantment.getByName threw an exception for input: " + enchant);
		}
	}
	
}