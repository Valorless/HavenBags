package valorless.havenbags.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.api.UpgradeToken;

/**
 * Called for an upgrade to a HavenBag.
 * <p>
 * This event provides access to the {@link Player} involved in the upgrade,
 * the bag {@link ItemStack}, its associated {@link Bag} data, and the {@link UpgradeToken}.
 * </p>
 */
public class BagUpgradeEvent extends Event {

    /** Required HandlerList for custom Bukkit events. */
    private static final HandlerList HANDLERS = new HandlerList();

    /**
     * Required boilerplate: returns the list of handlers listening to this event.
     *
     * @return HandlerList for BagUpgradeEvent
     */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Required boilerplate: returns the static HandlerList for this event type.
     *
     * @return HandlerList for BagUpgradeEvent
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /** The player involved in the upgrade. */
    private final Player player;

    /** The ItemStack representing the bag. */
    private final ItemStack bagItem;

    /** The bag's associated data model. */
    private final Bag bagData;

    /** The upgrade token model. */
    private final UpgradeToken token;

    /**
     * Constructs a new BagUpgradeEvent.
     *
     * @param player The player involved in the upgrade
     * @param bagItem The ItemStack representing the bag
     * @param bagData The bag's associated {@link Bag}
     * @param token The upgrade token model
     */
    public BagUpgradeEvent(Player player, ItemStack bagItem, Bag bagData, UpgradeToken token) {
        this.player = player;
        this.bagItem = bagItem;
        this.bagData = bagData;
        this.token = token;
    }

    /**
     * Gets the player involved in the upgrade.
     *
     * @return The player
     */
    public Player getPlayer() {
        return player;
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

    /**
     * Gets the upgrade token model.
     *
     * @return The upgrade token
     */
    public UpgradeToken getToken() {
        return token;
    }
}
