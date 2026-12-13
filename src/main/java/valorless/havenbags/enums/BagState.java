package valorless.havenbags.enums;

import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.items.ItemFactory;

/**
 * Represents the persisted state of a bag item.
 */
public enum BagState {
	/** Item is null/not a bag or state cannot be determined. */
	NULL,
	/** Bag item exists but no backing database entry is found yet. */
	NEW,
	/** Bag item has a backing database entry. */
	USED;

	/**
	 * Resolves the bag state for an item.
	 *
	 * @param item item to evaluate
	 * @return resolved bag state
	 */
	public static BagState getState(ItemStack item) {
		if(item == null) return NULL;
		if(ItemFactory.isBag(item)) {
			if(!Database.bagExists(ItemFactory.getBagUUID(item))) {
				return NEW;
			}else {
				return USED;
			}
		}
		return NULL;
	}
}