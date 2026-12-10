package valorless.havenbags.commands.admin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import net.md_5.bungee.api.ChatMessageType;
import valorless.havenbags.Database;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.datamodels.Bag;
import valorless.havenbags.datamodels.Message;
import valorless.havenbags.enums.BagState;
import valorless.havenbags.features.BagWeight;
import valorless.havenbags.persistentdatacontainer.PDC;
import valorless.havenbags.HavenBags;
import valorless.havenbags.Lang;
import valorless.havenbags.utils.TextFeatures;
import valorless.valorlessutils.utils.Utils;

/**
 * Admin command that displays detailed bag metadata for the held bag item.
 */
public class CommandInfo {

	/**
	 * Executes the info command.
	 *
	 * @param command parsed command context
	 * @param permission required permission node
	 * @return command handled state
	 */
	public static boolean run(HBCommand command, String permission) {
		if(!command.sender.hasPermission(permission)) return false;

		if(command.sender instanceof Player sender) {
			ItemStack hand = sender.getInventory().getItemInMainHand();
			ItemMeta meta = sender.getInventory().getItemInMainHand().getItemMeta();

			if(HavenBags.isBag(hand) && BagState.getState(hand) == BagState.USED) {
				Bag data = Database.getBag(HavenBags.getBagUUID(hand));

				String uuid = data.getUuid();
				String owner = data.getOwner();
				String creator = data.getCreator();
				boolean canBind = data.isBound();
				int size = data.getSize();
				String filter = data.getAutopickup();
				List<String> trust = new ArrayList<>();
				String trusted = "";
				String weight = null;
				if(uuid.equalsIgnoreCase("null")) {
					weight = "0.0";
				}else {
					weight = TextFeatures.limitDecimal(data.getWeight() + "",2);
				}
				String limit = String.valueOf(data.getWeightMax());
				List<String> lore = meta.getLore();

				String _lore = "";
				for(int i = 0; i < lore.size(); i++) { _lore = _lore + "\n    " + lore.get(i); }

				command.sender.sendMessage("§6## HavenBag Bag Information ##");

				Message message = new Message(ChatMessageType.CHAT, 
						"  §fUUID: §e" + uuid + " §7(§eClick to copy§7)"
						);
				message.sethovertext(Lang.parse("Click to copy.", sender));
				message.addCopyToClipboardEvent(uuid);
				message.send(sender);

				if(!Utils.IsStringNullOrEmpty(data.getTexture()) && hand.getType() == Material.PLAYER_HEAD) { 
					Message texture = new Message(ChatMessageType.CHAT, 
							"  §fTexture: ... §7(§eClick to copy§7)"
							);
					texture.sethovertext(Lang.parse( "Base64: " + data.getTexture(), sender));
					texture.addCopyToClipboardEvent(data.getTexture());
					texture.send(sender);
				}

				List<String> infoList = new ArrayList<>();

				String info = "";
				if(!Utils.IsStringNullOrEmpty(owner)) { 
					if (canBind) {
						try {
							Message m_owner = new Message(ChatMessageType.CHAT, 
									String.format("  §fOwner: §e%s (%s)", Bukkit.getOfflinePlayer(UUID.fromString(owner)).getName(), owner) + " §7(§eClick to copy§7)"
									);
							m_owner.sethovertext(Lang.parse("Click to copy.", sender));
							m_owner.addCopyToClipboardEvent(owner);
							m_owner.send(sender);
							//infoList.add(String.format("  §fOwner: §e%s (%s)", Bukkit.getOfflinePlayer(UUID.fromString(owner)).getName(), owner)); 
						} catch(Exception e) {
							infoList.add("  §fOwner: §4Error");
						}
					}else {
						infoList.add("  §fOwner: §e" + owner);
					}
				}
				if(!Utils.IsStringNullOrEmpty(creator) && !creator.equalsIgnoreCase("null")) {
					try {
						info = info + String.format("\n  §fCreator: §e%s (%s)", Bukkit.getOfflinePlayer(UUID.fromString(creator)).getName(), creator);
					} catch(Exception e) {
						infoList.add("  §fCreator: §4Error");
					}
				}else {
					infoList.add("  §fCreator: §enull");
				}
				infoList.add("  §fBinding: §e" + canBind);
				infoList.add("  §fSize: §e" + size);
				//if(filter != null) { infoList.add("  §fFilter: §e" + filter; }
				if(!Utils.IsStringNullOrEmpty(filter) && !"null".equalsIgnoreCase(filter)) {
					infoList.add("  §fFilter: §e" + filter);
				}else {
					infoList.add("  §fFilter: §enone");
				}

				if(!data.getTrusted().isEmpty()) {
					trust = data.getTrusted();
				}
				if(!trust.isEmpty()) {
					for(int i = 0; i < trust.size(); i++) { 
						if(i != 0) {
							trusted = trusted + ", " + trust.get(i); 
						}else {
							trusted = trust.get(i); 
						}
					}
					infoList.add("  §fTrusted: §e" + trusted);
				}else {
					infoList.add("  §fTrusted: §enone");
				}
				if(weight != null) { infoList.add("  §fWeight: §e" + weight); }
				if(limit != null) { infoList.add("  §fWeight Limit: §e" + limit); }
				if(data.getModeldata() != null && data.getModeldata() != 0) { 
					infoList.add("  §fCustom Model Data: " + data.getModeldata());
				}
				if(!Utils.IsStringNullOrEmpty(data.getItemmodel())) { 
					infoList.add("  §fItemModel: " + data.getItemmodel());
				}
				if(data.getBlacklist() != null && !data.getBlacklist().isEmpty()) {
					infoList.add("  §fBlacklist:");
					for(String blacked : data.getBlacklist()) {
						infoList.add("    §f" + blacked);
					}
					infoList.add("  §fWhitelist: " + data.isWhitelist());
				}
				
				//if(lore != null) { infoList.add("  §fLore:§r" + _lore); }
				if(data.getTooltipStyle() != null) { infoList.add("  §fTooltip Style: " + data.getTooltipStyle()); }

				sender.sendMessage(String.join("\n", infoList));
				return true;
			}
			sender.sendMessage(Lang.get("prefix") + "Cannot yet show info of unopened bags.");
		}
		return true;
	}
}
