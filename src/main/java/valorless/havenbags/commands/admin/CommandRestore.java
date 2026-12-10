package valorless.havenbags.commands.admin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Placeholder;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.Database;
import valorless.havenbags.commands.CommandListener;
import valorless.havenbags.utils.HeadCreator;
import valorless.havenbags.logging.Log;
import valorless.valorlessutils.utils.Utils;

/**
 * @deprecated To be removed due to the addition of {@link valorless.havenbags.gui.AdminGUI valorless.havenbags.AdminGUI},
 * and the additional of multiple database types.
 */
@Deprecated
public class CommandRestore {
	
	static String bagTexture = "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNiM2FjZGMxMWNhNzQ3YmY3MTBlNTlmNGM4ZTliM2Q5NDlmZGQzNjRjNjg2OTgzMWNhODc4ZjA3NjNkMTc4NyJ9fX0=";

	/**
	 * Executes legacy restore command flow for file-backed bag data.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean Run(HBCommand command) {

		ItemStack bagItem = new ItemStack(Material.DIRT);
		bagTexture = Main.config.GetString("bag-texture");

		if (command.args.length >= 2){ // Player Name
			List<Placeholder> placeholders = new ArrayList<Placeholder>();
			String owner = command.args[1];
			OfflinePlayer player;
			try {
				player = Bukkit.getOfflinePlayer(UUID.fromString(owner));
				placeholders.add(new Placeholder("%player%", player.getName()));
			}catch(Exception e) {
				OfflinePlayer[] offp = Bukkit.getOfflinePlayers();
				player = offp[0];
				placeholders.add(new Placeholder("%player%", command.args[1]));
			}
			String dirPath = String.format("%s/bags/%s/", Main.plugin.getDataFolder(), owner);
			File dir = new File(dirPath);
			if(!dir.exists()) {
				command.sender.sendMessage(Lang.parse(Lang.get("player-no-bags"), placeholders, player));
				return true;
			}
			if (command.args.length >= 3){ // Bag UUID
				String uuid = command.args[2];
				String path = String.format("%s/bags/%s/%s.yml", Main.plugin.getDataFolder(), owner, uuid);
				File bagData;
				Bag bag = Database.getBag(uuid);
				try {
					bagData = new File(path);
				} catch(Exception e) {
					command.sender.sendMessage(e.toString());
					e.printStackTrace();
					return true;
				}
				if(!bagData.exists()) {
					command.sender.sendMessage(Lang.get("prefix") + Lang.get("bag-not-found"));
					return true;
				}
				List<ItemStack> contSize = bag.getContent();
				if(Main.config.GetString("bag-type").equalsIgnoreCase("HEAD")){
					if(Main.config.GetBool("bag-textures.enabled")) {
						for(int s = 9; s <= 54; s += 9) {
							if(contSize.size() == s) {
								if(owner.equalsIgnoreCase("ownerless")) {
									bagItem = HeadCreator.itemFromBase64(Main.config.GetString("bag-textures.size-ownerless-" + contSize.size()));
								}else {
									bagItem = HeadCreator.itemFromBase64(Main.config.GetString("bag-textures.size-" + contSize.size()));
								}
							}
						}
					}else {
						bagItem = HeadCreator.itemFromBase64(bagTexture);
					}
				} else if(Main.config.GetString("bag-type").equalsIgnoreCase("ITEM")) {
					bagItem = new ItemStack(Main.config.GetMaterial("bag-material"));
				} else {
					command.sender.sendMessage(Lang.get("prefix") + "&cbag-type must be either HEAD or ITEM.");
					return true;
				}
				PDC.setString(bagItem, "uuid", uuid);
				PDC.setInteger(bagItem, "size", contSize.size());
				if(owner.equalsIgnoreCase("ownerless")) {
					PDC.setString(bagItem, "owner", owner);
					PDC.setBoolean(bagItem, "binding", false);
				}else {
					PDC.setString(bagItem, "owner", owner);
					PDC.setBoolean(bagItem, "binding", true);
				}
				ItemMeta bagMeta = bagItem.getItemMeta();
				if(Main.config.GetInt("bag-custom-model-data") != 0) {
					bagMeta.setCustomModelData(Main.config.GetInt("bag-custom-model-data"));
				}
				if(Main.config.GetBool("bag-custom-model-datas.enabled")) {
					for(int s = 9; s <= 54; s += 9) {
						if(contSize.size() == s) {
							if(owner.equalsIgnoreCase("ownerless")) {
								bagMeta.setCustomModelData(Main.config.GetInt("bag-custom-model-datas.size-ownerless-" + s));
							}else {
								bagMeta.setCustomModelData(Main.config.GetInt("bag-custom-model-datas.size-" + s));
							}
						}
					}
				}

				if(owner.equalsIgnoreCase("ownerless")) {
					bagMeta.setDisplayName(Lang.get("bag-ownerless-used"));
				}else {
					bagMeta.setDisplayName(Lang.parse(Lang.lang.GetString("bag-bound-name"), placeholders, player));
					
				}

				int a = 0;
					List<String> items = new ArrayList<String>();
					List<ItemStack> Content = new ArrayList<>();
					for(int i = 0; i < Content.size(); i++) {
			    		if(Content.get(i) != null) {
			    			List<Placeholder> itemph = new ArrayList<Placeholder>();
			    			if(Content.get(i).getItemMeta().hasDisplayName()) {
		    					itemph.add(new Placeholder("%item%", Content.get(i).getItemMeta().getDisplayName()));
		    					itemph.add(new Placeholder("%amount%", Content.get(i).getAmount()));
		    					if(Content.get(i).getAmount() != 1) {
		    						items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
		    					} else {
		    						items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
		    					}
			    			}else {
		    	    			itemph.add(new Placeholder("%item%", Main.translator.translate(Content.get(i).getType().getTranslationKey())));
		    	    			itemph.add(new Placeholder("%amount%", Content.get(i).getAmount()));
		    	    			if(Content.get(i).getAmount() != 1) {
		        					items.add(Lang.parse(Lang.get("bag-content-item-amount"), itemph, player));
		        				} else {
		        					items.add(Lang.parse(Lang.get("bag-content-item"), itemph, player));
		        				}
			    			}
			    			a++;
			    		}
			    	}
					List<String> lore = new ArrayList<String>();
					for (String l : Lang.lang.GetStringList("bag-lore")) {
						if(!Utils.IsStringNullOrEmpty(l)) {
							lore.add(Lang.parse(l, player));
							
						}
					}
					//if(PDC.GetBool(bagItem, "bag-canBind")) {
					//	//lore.add(Lang.Get("bound-to", owner));
					//	for (String l : Lang.lang.GetStringList("bound-to")) {
					//		if(!Utils.IsStringNullOrEmpty(l)) lore.add(Lang.Parse(String.format(l, Bukkit.getOfflinePlayer(UUID.fromString(owner)).getPlayer().getName())));
					//	}
					//}
					if(PDC.getBoolean(bagItem, "binding")) {
						placeholders.add(new Placeholder("%owner%", player.getName()));
			            lore.add(Lang.parse(Lang.get("bound-to"), placeholders, player));
			        }
					//lore.add("§7Size: " + contSize.size());
					//lore.add(Lang.Get("bag-size", contSize.size()));
					placeholders.add(new Placeholder("%size%", contSize.size()));
		            lore.add(Lang.parse(Lang.get("bag-size"), placeholders, player));
					if(a > 0) {
						//lore.add("§7Content:");
						lore.add(Lang.get("bag-content-title"));
						for(int k = 0; k < items.size(); k++) {
							if(k < 5) {
								lore.add("  " + items.get(k));
							}
						}
						if(a > 5) {
							//lore.add("  §7And more..");
							lore.add(Lang.get("bag-content-and-more"));
						}
					}
					bagMeta.setLore(lore);
				

				bagItem.setItemMeta(bagMeta);
				Bukkit.getPlayer(command.sender.getName()).getInventory().addItem(bagItem);
				Log.debug("[DI-144] " + String.format("%s restored bag: %s/%s size: %s", command.sender.getName(), owner, uuid, contSize.size()));
				//content = 
			}else {
				// No uuid
				//String owner = args[1];
				String path = String.format("%s/bags/%s/", Main.plugin.getDataFolder(), owner);
				Set<String> files = CommandListener.listFilesUsingJavaIO(path);
				String fileString = Lang.get("prefix") + Lang.parse(Lang.get("bags-of"), placeholders, player);
				List<String> fileNames = new ArrayList<String>();
				fileNames.addAll(files);
				for(int i = 0; i < files.size(); i++) {
					String f = fileNames.get(i).replace(".json", "").replace(".yml", "");
					fileString = fileString + "\n" + f;
				}
				command.sender.sendMessage(fileString);
			}
		}else {
			command.sender.sendMessage(Lang.get("prefix") + "§c /havenbags restore <player> <bag-uuid>");
		}
		return true;
	}
}
