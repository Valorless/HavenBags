package valorless.havenbags.utils;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import valorless.havenbags.Main;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.Server;
import valorless.valorlessutils.Server.Version;

/**
 * Utility class for handling Bukkit Attributes with version compatibility.
 * <p>
 * This class provides a method to retrieve Bukkit Attributes by name,
 * accommodating differences in how attributes are referenced across different
 * Minecraft server versions.
 * </p>
 */
public interface Attributes {
	
	/**
	 * Retrieves a Bukkit Attribute by its name, handling version differences.
	 * <p>
	 * For versions 1.21.3 and earlier, it attempts to find the attribute directly by name,
	 * falling back to "GENERIC_" prefix if not found. For versions 1.21.4 and later,
	 * it uses NamespacedKey to look up the attribute, converting underscores to dots
	 * for names that contain them.
	 * </p>
	 * @param name The name of the attribute (e.g., "GENERIC_MAX_HEALTH" or "generic.max_health").
	 * @return The corresponding Attribute, or null if not found or if the server version is unrecognized.
	 * @throws IllegalStateException If the server version is unrecognized.
	 */
	@SuppressWarnings("removal")
	public static Attribute getAttributeByName(String name) {
		try {
			if(Server.versionLowerOrEqualTo(Version.v1_21_3)) {
				try {
					return Attribute.valueOf(name);
				}catch(Exception e) {
					return Attribute.valueOf("GENERIC_" + name);
				}
			}
			else if(Server.versionHigherOrEqualTo(Version.v1_21_4)) {
				if(name.contains(".")) {
					try {
						String key = name.replace("GENERIC_", "generic.").toLowerCase();
						return Registry.ATTRIBUTE.get(new NamespacedKey("minecraft", key));
					}catch(Exception e) {

					}
				}else {
					return Registry.ATTRIBUTE.get(new NamespacedKey("minecraft", name.toLowerCase()));
				}
			}
			else {
				throw new IllegalStateException("Unrecognized server version: " + Main.plugin.getServer().getVersion());
			}
			return null;
		}catch(Exception e) {
			Log.stackTrace("Error retrieving attribute '" + name + "': " + e.getMessage(), e);
			return null;
		}
	}
}
