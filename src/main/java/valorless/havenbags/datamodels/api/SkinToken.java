package valorless.havenbags.datamodels.api;

import org.bukkit.inventory.ItemStack;
import valorless.havenbags.enums.TokenType;

/**
 * Associates a skin token item with a skin value and type.
 */
public class SkinToken {

    private final ItemStack itemStack;
    private final String skin;
    private final TokenType type;

    /**
     * Creates a skin token model.
     *
     * @param itemStack the item representing the token
     * @param skin the skin value associated with the token
     * @param type the type of skin value
     */
    public SkinToken(ItemStack itemStack, String skin, TokenType type) {
        this.itemStack = itemStack;
        this.skin = skin;
        this.type = type;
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
     * Gets the skin value associated with the token.
     *
     * @return the skin value
     */
    public String getSkin() {
        return skin;
    }

    /**
     * Gets the type of skin value.
     *
     * @return the skin type
     */
    public TokenType getType() {
        return type;
    }
}
