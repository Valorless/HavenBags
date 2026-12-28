package valorless.havenbags.features.bag;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.FoodComponent;
import valorless.havenbags.Database;
import valorless.havenbags.Database.BagSimple;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Main;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Sound;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.logging.Log;
import valorless.havenbags.enums.VanillaFood;

import java.util.ArrayList;
import java.util.List;

/**
 * Automatically feeds players from food stored in their HavenBags when their
 * hunger level changes.
 */
public class AutoEat implements Listener {

	/**
	 * Registers the AutoEat event listener.
	 */
	public static void init() {
		Log.debug("Registering AutoEat");
		Main.registerListener(new AutoEat());
	}

	/**
	 * Checks the player's available bags for suitable food when their food level
	 * changes. After consuming a serving, dispatches another food-level event so
	 * the check can continue while the player remains hungry.
	 *
	 * @param event food-level change event
	 */
	@EventHandler
	public void onFoodLevelChange(FoodLevelChangeEvent event) {
		if(event.getEntity() instanceof Player player) {
			List<BagSimple> bags = HavenBags.getBagsDataInInventory(player);
			Log.debug("[AutoEat] Bags?");
			if (bags.isEmpty()) return;
			Log.debug("[AutoEat] Bags! " + bags.size());
			for (BagSimple bag : bags) {
				Bag data = Database.getBag(bag.item);
				if(data.isOpen()) continue;
				if (!data.hasFood()) continue;
				Log.debug("[AutoEat] Bag has food!");

				for(ItemStack f : data.getFood()) {
					if(f == null) continue;
					Log.debug("[AutoEat] Bag has food item " + f.getType());
					if(getFoodComponent(f) == null) continue;
					Log.debug("[AutoEat] Bag has food item " + f.getType() + " with nutrition " + getFoodComponent(f).getNutrition() + " and saturation " + getFoodComponent(f).getSaturation());
					Log.debug("[AutoEat] " + event.getFoodLevel() + " / " + (20 - getFoodComponent(f).getNutrition()));
					if(event.getFoodLevel() > 20 - getFoodComponent(f).getNutrition()) continue;
					boolean ate = false;
                    List<ItemStack> copy = new ArrayList<>(bag.content);
					for(ItemStack item : copy) {
						if(item == null) continue;
						if(item.getType() == Material.AIR) continue;
						if(f.isSimilar(item)) {
							Log.debug("[AutoEat] " + "Item " + item.getType() + " is food in bag. Eating.");
							Main.runTaskLater(() -> {
								FoodComponent food = getFoodComponent(item);
								player.setFoodLevel(Math.min(event.getFoodLevel() + food.getNutrition(), 20));
								player.setSaturation(food.getSaturation());
								if(Main.config.getBool("auto-eat.sound.enabled")) {
									Sound s = new Sound(
											Main.config.getString("auto-eat.sound.key"),
											Main.config.getDouble("auto-eat.sound.volume"),
											Main.config.getDouble("auto-eat.sound.pitch"));
									s.play(player);
								}
								FoodLevelChangeEvent again = new FoodLevelChangeEvent(player, player.getFoodLevel(), item);
								Bukkit.getServer().getPluginManager().callEvent(again);
								player.swingMainHand();
							}, 1L);
							item.setAmount(item.getAmount() - 1);
							ate = true;
						}
					}
					if(ate){
						data.setContent(copy);
						ItemFactory.updateBagLore(bag.item, player);
						return;
					}
				}
			}
		}
	}

	/**
	 * Gets the food component for an item, using the vanilla food table when the
	 * item has no custom food metadata.
	 *
	 * @param item item to inspect
	 * @return food component, or {@code null} if the item is not food
	 */
	private FoodComponent getFoodComponent(ItemStack item) {
		if(item == null) return null;
		if(item.getType() == Material.AIR) return null;
		if(!item.hasItemMeta()){
			VanillaFood food = VanillaFood.of(item.getType());
			return food != null ? food.asFoodComponent() : null;
		}
		if(!item.getItemMeta().hasFood()) return null;

		return item.getItemMeta().getFood();
	}
}
