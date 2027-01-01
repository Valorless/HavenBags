package valorless.havenbags.enums;

import org.bukkit.inventory.ItemStack;
import valorless.havenbags.Database;
import valorless.havenbags.items.ItemFactory;

/**
 * Identifies the source associated with a bag.
 * <p>
 * The source can be used to determine whether the bag's lore should be updated
 * automatically and which behavior to use for that update.
 */
public enum BagSource {
	/** No source is specified or known. */
	NULL,
	/** Indicates that automatic lore updates should be skipped. */
	NOUPDATE,
	/** A bag obtained through the regular bag flow. */
	REGULAR,
	/** A bag obtained through the custom bag flow. */
	CUSTOM;

	public static BagSource get(String source) {
		if(source == null) return NULL;
		try {
			return valueOf(source);
		}catch(Exception e) {
			return NULL;
		}
	}
}