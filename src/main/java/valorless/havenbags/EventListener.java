package valorless.havenbags;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;

import org.bukkit.inventory.ItemStack;
import valorless.havenbags.api.HavenBagsAPI;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.gui.FeaturesGUI;
import valorless.havenbags.gui.UpgradeGUI;
import valorless.havenbags.items.ItemFactory;
import valorless.havenbags.utils.NoteBlockUtils;
import valorless.havenbags.logging.Log;

/**
 * Handles general player and interaction events used by HavenBags.
 */
public class EventListener implements Listener {

	/** The block type that opens the upgrade GUI when right-clicked. */
	public static Material upgradeBlock = Material.FLETCHING_TABLE; // The block that opens the upgrade GUI

	/**
	 * Registers this listener and loads the configured upgrade GUI block.
	 */
	public static void init() {
		Log.debug("Registering EventListener");
		Main.registerListener(new EventListener());

		try {
			upgradeBlock = Main.config.getMaterial("upgrade-gui.block");
		} catch (Exception e) {
			Log.error("[EventListener] Failed to get upgrade block from config, using default: " + upgradeBlock);
		}
	}

	/**
	 * Refreshes bag lore for joining players that carry used bags.
	 *
	 * @param event player join event
	 */
	//@EventHandler Unused, but kept for future reference
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if(HavenBags.inventoryContainsBag(player)) {
			for(Database.BagSimple bag : HavenBags.getBagsDataInInventory(player)) {
				ItemFactory.updateBagLore(bag.item, player);
			}
		}

	}

	/**
	 * Opens the upgrade GUI when the configured upgrade block is right-clicked.
	 *
	 * @param event player interact event
	 */
	@EventHandler
	public void onUpgradeGUI(PlayerInteractEvent event) {
		if(!Main.config.getBool("upgrade-gui.enabled")) return;
		Player player = event.getPlayer();

		if(event.getHand() != EquipmentSlot.HAND) return;
		if(event.getAction() == Action.RIGHT_CLICK_BLOCK) {
			Block block = event.getClickedBlock();
			if(block != null) {
				if(block.getType() == upgradeBlock) {
					if(upgradeBlock == Material.NOTE_BLOCK) {
						if(block.getBlockData() instanceof NoteBlock nb) {
							if(NoteBlockUtils.compareNoteBlock(nb,
									Main.config.getString("upgrade-gui.noteblock.instrument"),
									Main.config.getInt("upgrade-gui.noteblock.note"))) {
								// If the block is a Note Block with the correct instrument and note, open the upgrade GUI
								event.setCancelled(true);
								new UpgradeGUI(player);
							}
						}
					}else {
						event.setCancelled(true);
						new UpgradeGUI(player);
					}
				}
			}
		}
	}

	/**
	 * Handles inventory click events to open the features GUI when the configured item is clicked.
	 * <p>
	 * Checks if the features GUI is enabled in the config, and if the clicked item matches the configured "opens-by" item.
	 * If both conditions are met, cancels the event and opens the FeaturesGUI for the player.
	 *
	 * @param event The InventoryClickEvent triggered when a player clicks in their inventory
	 */
	@EventHandler
	public void onFeatureGUI(InventoryClickEvent event) {
		if(!Main.config.getBool("features-gui.enabled")) return;
		//if(event.getInventory().getType() != org.bukkit.event.inventory.InventoryType.PLAYER) return; // Only trigger for player inventory
		ClickType reqClick = ClickType.valueOf(Main.config.getString("features-gui.opens-by").toUpperCase());
		if(event.getClick() == reqClick) {
			Player player = (Player) event.getWhoClicked();
			ItemStack clickedItem = event.getCurrentItem();
			if (ItemFactory.isBag(clickedItem) && BagState.getState(clickedItem) == BagState.USED) {
				event.setCancelled(true);
				if(!player.hasPermission("havenbags.use")) {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), null));
					return;
				}

				if(FeaturesGUI.OpenGUIs.get(player) != null){
					FeaturesGUI.OpenGUIs.get(player).close();
					player.closeInventory();
					Bukkit.getScheduler().runTaskLater(Main.plugin, () -> {
						Bag data = HavenBagsAPI.getBag(ItemFactory.getBagUUID(clickedItem));

						if(!ItemFactory.isOwner(clickedItem, player) && !data.isPlayerTrusted(player.getName())) {
							player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), player));
							return;
						}

						new FeaturesGUI(player, clickedItem, data);
					},5L);
					return;
				}

				Bag data = HavenBagsAPI.getBag(ItemFactory.getBagUUID(clickedItem));

				if(!ItemFactory.isOwner(clickedItem, player) && !data.isPlayerTrusted(player.getName())) {
					player.sendMessage(Lang.parse(Lang.get("prefix") + Lang.get("bag-cannot-use"), player));
					return;
				}

				new FeaturesGUI(player, clickedItem, data);
			}
		}
	}

}
