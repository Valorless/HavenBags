package valorless.havenbags.datamodels.api;

import org.bukkit.inventory.ItemStack;

/**
 * Associates an effect token item with an effect value.
 */
public class EffectToken {

    private final ItemStack itemStack;
    private final String effect;

    /**
     * Creates an effect token model.
     *
     * @param itemStack the item representing the token
     * @param effect the effect value associated with the token
     */
    public EffectToken(ItemStack itemStack, String effect) {
        this.itemStack = itemStack;
        this.effect = effect;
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
     * Gets the effect value associated with the token.
     *
     * @return the effect value
     */
    public String getEffect() {
        return effect;
    }
}
