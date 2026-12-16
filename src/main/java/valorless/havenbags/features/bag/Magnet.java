package valorless.havenbags.features.bag;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import valorless.havenbags.Main;
import valorless.havenbags.database.BagCache;
import valorless.havenbags.database.EtherealBags;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.utils.Utils;

/**
 * Periodically applies item-attraction behavior for bags with magnet enabled.
 */
public class Magnet {

	static boolean enabled;
	static int ticks;
	static boolean requireAutopickup;
	static boolean onlyAutopickupItems;
	static double range;
	static boolean vertical;
	static boolean instant;
	static double speed;

	/**
	 * Starts the repeating magnet task.
	 */
	public static void init() {
		Log.debug("Registering Magnet");

		enabled = Main.config.getBool("magnet.enabled");
		requireAutopickup = Main.config.getBool("magnet.require-autopickup");
		onlyAutopickupItems = Main.config.getBool("magnet.only-autopickup-items");
		vertical = Main.config.getBool("magnet.vertical");
		range = Main.config.getDouble("magnet.range");
		instant = Main.config.getBool("magnet.instant");
		speed = Main.config.getDouble("magnet.speed");
		ticks = Utils.Clamp(Main.config.getInt("magnet.tick-rate"), 1, 999);

		Main.runTaskTimer(() -> {
					if(!enabled) return; // Keep the runnable, should it be enabled, and '/bags reload' is run.
					for (Player player : Bukkit.getOnlinePlayers()) {
						for(Bag data : BagCache.getPlayerBagsFromInventory(player)) {
							if(data.isFull()) continue; // Ignore full bags
							if(!data.hasMagnet()) continue;
							if(requireAutopickup && data.getAutopickup().equalsIgnoreCase("null")) continue;

							Location playerLoc = player.getLocation();

							for (Entity entity : player.getNearbyEntities(range, range, range).stream().filter(e -> e instanceof Item).toList()) {
								Item item = (Item) entity;
								if (item.isDead() || !item.isValid()) continue;
								if (!item.isOnGround() && !vertical) continue;
								if (item.getOwner() != null && item.getOwner() != player.getUniqueId()) continue;

								if(requireAutopickup && !data.getAutopickup().equalsIgnoreCase("null")) {
									if(onlyAutopickupItems) {
										if(!AutoPickup.isItemInFilter(data.getAutopickup(), item.getItemStack())) {
											continue;
										}
									}
								}

								if(instant) {
									// Instant magnet effect
									item.teleport(playerLoc);
									continue;
								}

								Vector direction = playerLoc.toVector().subtract(item.getLocation().toVector());
								double distanceSquared = direction.lengthSquared();
								if (distanceSquared < 0.25) continue; // 0.5 blocks squared

								if(!vertical) {
									if (!item.getLocation().getBlock().isLiquid()) {
										direction.setY(0);
									}
								}

								direction.normalize().multiply(speed);

								item.setVelocity(direction);
							}
						}

						for(String ebag : EtherealBags.getPlayerBags(player.getUniqueId())) {
							if(EtherealBags.isBagFull(player.getUniqueId(), ebag)) continue; // Ignore full bags
							if(!EtherealBags.getBagMagnet(player.getUniqueId(), ebag)) continue;

							if(requireAutopickup && EtherealBags.getBagAutoPickup(player.getUniqueId(), ebag).equalsIgnoreCase("null")) continue;

							Location playerLoc = player.getLocation();

							for (Entity entity : player.getNearbyEntities(range, range, range).stream().filter(e -> e instanceof Item).toList()) {
								Item item = (Item) entity;
								if (item.isDead() || !item.isValid()) continue;
								if (!item.isOnGround() && !vertical) continue;
								if (item.getOwner() != null && item.getOwner() != player.getUniqueId()) continue;

								if(requireAutopickup && !EtherealBags.getBagAutoPickup(player.getUniqueId(), ebag).equalsIgnoreCase("null")) {
									if(onlyAutopickupItems) {
										if(!AutoPickup.isItemInFilter(EtherealBags.getBagAutoPickup(player.getUniqueId(), ebag), item.getItemStack())) {
											continue;
										}
									}
								}

								if(instant) {
									// Instant magnet effect
									item.teleport(playerLoc);
									continue;
								}

								Vector direction = playerLoc.toVector().subtract(item.getLocation().toVector());
								double distanceSquared = direction.lengthSquared();
								if (distanceSquared < 0.25) continue; // 0.5 blocks squared

								if(!vertical) {
									if (!item.getLocation().getBlock().isLiquid()) {
										direction.setY(0);
									}
								}

								direction.normalize().multiply(speed);

								item.setVelocity(direction);
							}
						}
					}
				},
				ticks, ticks);
	}
}
