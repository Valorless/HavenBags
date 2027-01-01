package valorless.havenbags.commands.debug;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.NoteBlock;
import org.bukkit.entity.Player;
import org.bukkit.util.BlockIterator;
import valorless.havenbags.Lang;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.utils.NoteBlockUtils;

/**
 * Debug command that reports information about a targeted note block.
 */
public class CommandGetNote {

	/**
	 * Sends note-block information to the player when they are targeting a note block.
	 *
	 * @param command parsed command context
	 * @return {@code true} after the command is handled
	 */
	public static boolean run(HBCommand command) {
		if(command.sender instanceof Player player){
			Block targetBlock = getTargetBlock(player, 5);
			if(targetBlock == null) return true;
			if(targetBlock.getType() == Material.NOTE_BLOCK){
				if(targetBlock.getBlockData() instanceof NoteBlock noteBlock){
					player.sendMessage(Lang.get("prefix") + NoteBlockUtils.getNoteBlockInfo(noteBlock));
				}
			}
		}

		return true;
	}

	/**
	 * Finds the first non-air block along the player's line of sight, or the last
	 * block visited if no non-air block is found.
	 *
	 * @param player player whose line of sight is checked
	 * @param range maximum distance to scan in blocks
	 * @return the first non-air block, or the last block visited
	 */
	public static Block getTargetBlock(Player player, int range) {
		BlockIterator iter = new BlockIterator(player, range);
		Block lastBlock = iter.next();
		while (iter.hasNext()) {
			lastBlock = iter.next();
			if (lastBlock.getType() == Material.AIR) {
				continue;
			}
			break;
		}
		return lastBlock;
	}
}
