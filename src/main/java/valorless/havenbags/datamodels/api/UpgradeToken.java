package valorless.havenbags.datamodels.api;

import org.bukkit.inventory.ItemStack;

/**
 * Associates an upgrade token item with its bag size value.
 */
public class UpgradeToken {

    private final ItemStack itemStack;
    private final int size;

    /**
     * Creates an upgrade token model.
     *
     * @param itemStack the item representing the token
     * @param size the bag size value associated with the token
     */
    public UpgradeToken(ItemStack itemStack, int size) {
        this.itemStack = itemStack;
        this.size = size;
    }

    /**
     * Gets the item representing the token.
     *
     * @return the token item
     */
    public ItemStack getItemStack() {
        return itemStack;
    }

    /**
     * Gets the bag size value associated with the token.
     *
     * @return the size value
     */
    public int getSize() {
        return size;
    }
}
