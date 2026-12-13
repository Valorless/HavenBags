package valorless.havenbags.prevention;

import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.inventory.ItemStack;

import valorless.havenbags.Database;
import valorless.havenbags.Main;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.features.BagHealth;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.logging.Log;

/**
 * Prevents or controls dropped-bag damage/despawn behavior based on protection and hardcore rules.
 */
public class BagDamagePrevention implements Listener{

	/**
	 * Registers this prevention listener.
	 */
	public static void init() {
		Log.debug("Registering BagDamagePrevention");
		Main.registerListener(new BagDamagePrevention());
	}

	/**
	 * Handles damage to dropped item entities and applies bag protection/hardcore logic.
	 *
	 * @param e entity damage event
	 */
	@EventHandler
	public void onEntityDamage(EntityDamageEvent e) {
		if(e.getEntity().getType() == EntityType.ITEM) {
			if(e.getEntity() instanceof Item dropped){
				ItemStack item = dropped.getItemStack();
				if(Main.config.getBool("protect-bags.enabled")) {
					if(ItemFactory.isBag(item)) {
						boolean safe = true;
						boolean protect = false;

						// If bag health is enabled, the bag is only considered "safe" if its current health is above 0.
						// If bag health is disabled, all bags are considered safe.
						if(BagHealth.isEnabled()) {
							safe = BagHealth.isBagSafe(dropped);
						}

						if(Main.config.getBool("protect-bags.unbound") && BagState.getState(item) == BagState.NEW &&
								PDC.getBoolean(item, "binding") == true) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								protect = true;
							}
						}
						if(Main.config.getBool("protect-bags.bound") && BagState.getState(item) == BagState.USED &&
								PDC.getBoolean(item, "binding") == true) {
							if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								protect = true;
							}
						}
						if(Main.config.getBool("protect-bags.unused") && BagState.getState(item) == BagState.NEW &&
								PDC.getBoolean(item, "binding") == false) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								protect = true;
							}
						}
						if(Main.config.getBool("protect-bags.used") && BagState.getState(item) == BagState.USED &&
								PDC.getBoolean(item, "binding") == false) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
								protect = true;
							}
						}

						if(protect && safe) { // safe is considered true if either bag health is disabled or the bag's current health is above 0
							e.setCancelled(true);
							return;
						}
						// If the bag is not protected, it will be allowed to take damage as normal, and if bag health is enabled, it will lose durability as normal. If the bag's health reaches 0, it will be considered "broken" and will be deleted on drop/despawn regardless of protection settings.
					}

					// Bags that are not protected will be deleted immediately on drop/despawn if hardcore bags is enabled, regardless of their health.
					// This is to prevent players from dropping unprotected bags and leaving them to despawn, which would allow them to bypass the protection settings.
					if(Main.config.getBool("hardcore-bags.enabled")) {
						String bagID = ItemFactory.getBagUUID(item);
						if(Main.config.getBool("hardcore-bags.unbound") && BagState.getState(item) == BagState.NEW &&
								PDC.getBoolean(item, "binding") == true) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								Database.deleteBag(bagID);
								return;
							}
						}
						if(Main.config.getBool("hardcore-bags.bound") && BagState.getState(item) == BagState.USED &&
								PDC.getBoolean(item, "binding") == true) {
							if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								Database.deleteBag(bagID);
								return;
							}
						}
						if(Main.config.getBool("hardcore-bags.unused") && BagState.getState(item) == BagState.NEW &&
								PDC.getBoolean(item, "binding") == false) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
								Database.deleteBag(bagID);
								return;
							}
						}
						if(Main.config.getBool("hardcore-bags.used") && BagState.getState(item) == BagState.USED &&
								PDC.getBoolean(item, "binding") == false) {
							if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
								Database.deleteBag(bagID);
								return;
							}
						}
					}
				}
			}
		}
	}

	/**
	 * Handles despawn of dropped items and applies bag protection/hardcore logic.
	 *
	 * @param e item despawn event
	 */
	@EventHandler
	public void onItemDespawn(ItemDespawnEvent e) {
		if(e.getEntity().getType() == EntityType.ITEM) {
			if(Main.config.getBool("protect-bags.enabled")) {
			Item dropped = e.getEntity();
			ItemStack item = dropped.getItemStack();
				if(ItemFactory.isBag(item)) {
					boolean safe = true;
					boolean protect = false;

					// If bag health is enabled, the bag is only considered "safe" if its current health is above 0.
					// If bag health is disabled, all bags are considered safe.
					if(BagHealth.isEnabled()) {
						safe = BagHealth.isBagSafe(dropped);
					}

					if(Main.config.getBool("protect-bags.unbound") && BagState.getState(item) == BagState.NEW &&
							PDC.getBoolean(item, "binding") == true) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							protect = true;
						}
					}
					if(Main.config.getBool("protect-bags.bound") && BagState.getState(item) == BagState.USED &&
							PDC.getBoolean(item, "binding") == true) {
						if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							protect = true;
						}
					}
					if(Main.config.getBool("protect-bags.unused") && BagState.getState(item) == BagState.NEW &&
							PDC.getBoolean(item, "binding") == false) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							protect = true;
						}
					}
					if(Main.config.getBool("protect-bags.used") && BagState.getState(item) == BagState.USED &&
							PDC.getBoolean(item, "binding") == false) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
							protect = true;
						}
					}

					if(protect && safe) { // safe is considered true if either bag health is disabled or the bag's current health is above 0
						// Prevent the bag from despawning by cancelling the event.
						e.setCancelled(true);
						return;
					}
					// If the bag is not protected, it will be allowed to take damage as normal, and if bag health is enabled, it will lose durability as normal. If the bag's health reaches 0, it will be considered "broken" and will be deleted on drop/despawn regardless of protection settings.
				}

				// Bags that are not protected will be deleted immediately on drop/despawn if hardcore bags is enabled, regardless of their health.
				// This is to prevent players from dropping unprotected bags and leaving them to despawn, which would allow them to bypass the protection settings.
				if(Main.config.getBool("hardcore-bags.enabled")) {
					String bagID = ItemFactory.getBagUUID(item);
					if(Main.config.getBool("hardcore-bags.unbound") && BagState.getState(item) == BagState.NEW &&
							PDC.getBoolean(item, "binding") == true) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							Database.deleteBag(bagID);
							return;
						}
					}
					if(Main.config.getBool("hardcore-bags.bound") && BagState.getState(item) == BagState.USED &&
							PDC.getBoolean(item, "binding") == true) {
						if(!PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							Database.deleteBag(bagID);
							return;
						}
					}
					if(Main.config.getBool("hardcore-bags.unused") && BagState.getState(item) == BagState.NEW &&
							PDC.getBoolean(item, "binding") == false) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("null")) {
							Database.deleteBag(bagID);
							return;
						}
					}
					if(Main.config.getBool("hardcore-bags.used") && BagState.getState(item) == BagState.USED &&
							PDC.getBoolean(item, "binding") == false) {
						if(PDC.getString(item, "owner").equalsIgnoreCase("ownerless")) {
							Database.deleteBag(bagID);
							return;
						}
					}
				}
			}

		}
	}

}
