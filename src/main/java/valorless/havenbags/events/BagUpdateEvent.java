package valorless.havenbags.events;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.datamodels.Bag;

/**
 * Called when a HavenBag is updated.
 * <p>
 * This event provides access to the bag {@link ItemStack} and its associated {@link Bag} data.
 * </p>
 * <p><b>Note: This event is called very often; listeners should avoid expensive work or use only for monitoring purposes.</b></p>
 */
public class BagUpdateEvent extends Event {

    /** Required HandlerList for custom Bukkit events. */
    private static final HandlerList HANDLERS = new HandlerList();

    /**
     * Required boilerplate: returns the list of handlers listening to this event.
     *
     * @return HandlerList for BagUpdateEvent
     */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Required boilerplate: returns the static HandlerList for this event type.
     *
     * @return HandlerList for BagUpdateEvent
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /** The ItemStack representing the bag. */
    private final ItemStack bagItem;

    /** The bag's associated data model. */
    private final Bag bagData;

    /**
     * Constructs a new BagUpdateEvent.
     *
     * @param bagItem The ItemStack representing the bag
     * @param bagData The bag's associated {@link Bag}
     */
    public BagUpdateEvent(ItemStack bagItem, Bag bagData) {
        this.bagItem = bagItem;
        this.bagData = bagData;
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
