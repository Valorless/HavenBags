package valorless.havenbags.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.api.SkinToken;

/**
 * Called for a skin applied to a HavenBag.
 * <p>
 * This event provides access to the {@link Player} involved, the bag
 * {@link ItemStack}, its associated {@link Bag} data, and the {@link SkinToken}.
 * </p>
 */
public class BagSkinEvent extends Event {

    /** Required HandlerList for custom Bukkit events. */
    private static final HandlerList HANDLERS = new HandlerList();

    /**
     * Required boilerplate: returns the list of handlers listening to this event.
     *
     * @return HandlerList for BagSkinEvent
     */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Required boilerplate: returns the static HandlerList for this event type.
     *
     * @return HandlerList for BagSkinEvent
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /** The player involved in applying the skin. */
    private final Player player;

    /** The ItemStack representing the bag. */
    private final ItemStack bagItem;

    /** The bag's associated data model. */
    private final Bag bagData;

    /** The skin token model. */
    private final SkinToken token;

    /**
     * Constructs a new BagSkinEvent.
     *
     * @param player The player involved in applying the skin
     * @param bagItem The ItemStack representing the bag
     * @param bagData The bag's associated {@link Bag}
     * @param token The skin token model
     */
    public BagSkinEvent(Player player, ItemStack bagItem, Bag bagData, SkinToken token) {
        this.player = player;
        this.bagItem = bagItem;
        this.bagData = bagData;
        this.token = token;
    }

    /**
     * Gets the player involved in applying the skin.
     *
     * @return The player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the skin token model.
     *
     * @return The skin token
     */
    public SkinToken getToken() {
        return token;
    }

    /**
     * Gets the ItemStack representing the bag.
     *
     * @return The bag ItemStack
     */
    public ItemStack getBagItem() {
        return bagItem;
    }

    /**
     * Gets the {@link Bag} associated with the bag.
     *
     * @return The bag data
     */
    public Bag getBagData() {
        return bagData;
    }
}
