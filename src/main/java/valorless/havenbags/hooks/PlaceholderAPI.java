package valorless.havenbags.hooks;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import valorless.havenbags.Database;
import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.BagListener;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.features.BagCarryLimit;
import valorless.havenbags.items.ItemFactory;

/**
 * PlaceholderAPI expansion exposing HavenBags values.
 */
public class PlaceholderAPI extends PlaceholderExpansion{
	
	/**
	 * Keeps this expansion registered across PlaceholderAPI reloads.
	 *
	 * @return always {@code true}
	 */
	@Override
	public boolean persist() {
		return true;
	}

	/**
	 * Returns the plugin author list for PlaceholderAPI metadata.
	 *
	 * @return author string
	 */
	@Override
	public String getAuthor() {
		return Main.plugin.getDescription().getAuthors().toString();
	}

	/**
	 * Returns the PlaceholderAPI identifier for this expansion.
	 *
	 * @return identifier key
	 */
	@Override
	public String getIdentifier() {
		return "havenbags";
	}

	/**
	 * Returns the expansion version.
	 *
	 * @return plugin version
	 */
	@Override
	public String getVersion() {
		return Main.plugin.getDescription().getVersion();
	}

	/**
	 * This is the method called when a placeholder with our identifier is found and
	 * needs a value. <br>
	 * We specify the value identifier in this method. <br>
	 * Since version 2.9.1 can you use OfflinePlayers in your requests.
	 *
	 * @param player     An {@link org.bukkit.OfflinePlayer OfflinePlayer}.
	 * @param identifier A String containing the identifier/value.
	 *
	 * @return possibly-null String of the requested identifier.
	 */
	@Override
	public String onRequest(OfflinePlayer player, @NotNull String identifier) {
				
		if(identifier.contains("bags_current")) {
			return "" + Database.getBags(player.getUniqueId().toString()).size();
		}
		
		if(identifier.contains("bags_max")) {
			if(player instanceof Player pl) return "" + BagListener.getPlayerBagLimit(pl);
			else return "N/A";
		}

		if(identifier.contains("bags_items_")) {
			if(player instanceof Player pl) {
				try {
					String[] split = identifier.split("_", 3);
					String material = split[2];
					int count = 0;

					for(String bag : Database.getBags(pl.getUniqueId().toString())) {
						Bag data = Database.getBag(bag);
						count += HavenBags.countItems(data.getContent(), Material.valueOf(material.toUpperCase()));
					}

					return "" + count;
				}catch(Exception e) {
					return "0";
				}
			}
			else return "N/A";
		}

		if(identifier.contains("bags_inv_items_")) {
			if(player instanceof Player pl) {
				try {
					String[] split = identifier.split("_", 4);
					String material = split[3];
					int count = 0;

					for(BagSimple bag : HavenBags.getBagsDataInInventory(pl)) {
						count += HavenBags.countItems(bag.content, Material.valueOf(material.toUpperCase()));
					}

					return "" + count;
				}catch(Exception e) {
					return "0";
				}
			}
			else return "N/A";
		}

		if(identifier.contains("player_has_bag")) {
			return !Database.getBags(player.getUniqueId().toString()).isEmpty() ? "true" : "false";
		}

		if(identifier.contains("carry_max")) {
			if(player instanceof Player pl) {
				return "" + BagCarryLimit.getBagCarryLimit(pl);
			}
			else return "N/A";
		}

		if(identifier.contains("carry")) {
			if(player instanceof Player pl) {
				return "" + HavenBags.getAmountBagsInInventory(pl);
			}
			else return "N/A";
		}

		if(identifier.contains("bags_slots_total")) {
			if(player instanceof Player pl) {
				try {
					return "" + HavenBags.getBagsDataInInventory(pl).stream()
							.mapToInt(bag -> Database.getBag(ItemFactory.getBagUUID(bag.item)).getSize())
							.sum();
				}catch(Exception e) {
					return "0";
				}
			}
			else return "N/A";
		}

		if(identifier.contains("bags_slots_used")) {
			if(player instanceof Player pl) {
				try {
					int count = 0;

					for(BagSimple bag : HavenBags.getBagsDataInInventory(pl)) {
						for(ItemStack item : bag.content) {
							if(item != null && item.getType() != Material.AIR) {
								count += 1;
							}
						}
					}

					return "" + count;
				}catch(Exception e) {
					return "0";
				}
			}
			else return "N/A";
		}

		if(identifier.contains("bags_slots_free")) {
			if(player instanceof Player pl) {
				try {
					int used = 0;

					for(BagSimple bag : HavenBags.getBagsDataInInventory(pl)) {
						for(ItemStack item : bag.content) {
							if(item != null && item.getType() != Material.AIR) {
								used += 1;
							}
						}
					}

					return "" + (HavenBags.getBagSlotsInInventory(pl) - used);
				}catch(Exception e) {
					return "0";
				}
			}
			else return "N/A";
		}

		if(identifier.contains("bags_others")) {
			if(player instanceof Player pl) {
				return "" + HavenBags.hasOthersBag(pl);
			}
			else return "N/A";
		}
		
		


		// We return null if an invalid placeholder (f.e. %someplugin_placeholder3%)
		// was provided
		return null;
	}

}
