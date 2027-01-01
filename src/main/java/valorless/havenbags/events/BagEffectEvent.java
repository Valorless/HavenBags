package valorless.havenbags.events;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.api.EffectToken;
import valorless.havenbags.datamodels.api.SkinToken;

/**
 * Called for an effect applied to a HavenBag.
 * <p>
 * This event provides access to the {@link Player} involved, the bag
 * {@link ItemStack}, its associated {@link Bag} data, and the {@link EffectToken}.
 * </p>
 */
public class BagEffectEvent extends Event {

    /** Required HandlerList for custom Bukkit events. */
    private static final HandlerList HANDLERS = new HandlerList();

    /**
     * Required boilerplate: returns the list of handlers listening to this event.
     *
     * @return HandlerList for BagEffectEvent
     */
    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /**
     * Required boilerplate: returns the static HandlerList for this event type.
     *
     * @return HandlerList for BagEffectEvent
     */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    /** The player involved in applying the effect. */
    private final Player player;

    /** The ItemStack representing the bag. */
    private final ItemStack bagItem;

    /** The bag's associated data model. */
    private final Bag bagData;

    /** The effect token model. */
    private final EffectToken token;

    /**
     * Constructs a new BagEffectEvent.
     *
     * @param player The player involved in applying the effect
     * @param bagItem The ItemStack representing the bag
     * @param bagData The bag's associated {@link Bag}
     * @param token The effect token model
     */
    public BagEffectEvent(Player player, ItemStack bagItem, Bag bagData, EffectToken token) {
        this.player = player;
        this.bagItem = bagItem;
        this.bagData = bagData;
        this.token = token;
    }

    /**
     * Gets the player involved in applying the effect.
     *
     * @return The player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the effect token model.
     *
     * @return The effect token
     */
    public EffectToken getToken() {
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
