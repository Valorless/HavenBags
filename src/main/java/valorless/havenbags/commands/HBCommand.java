package valorless.havenbags.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

/**
 * Immutable wrapper around a Bukkit command invocation.
 */
public class HBCommand {
	
	/** Command sender that executed the command. */
	public final CommandSender sender;
	/** Bukkit command object. */
	public final Command command;
	/** Alias label used for execution. */
	public final String label;
	/** Raw command arguments. */
	public final String[] args;
	
	/**
	 * Creates a command wrapper instance.
	 *
	 * @param sender command sender
	 * @param command command object
	 * @param label command alias used
	 * @param args command arguments
	 */
	public HBCommand(CommandSender sender, Command command, String label, String[] args) {
		this.sender = sender;
		this.command = command;
		this.label = label;
		this.args = args;
	}

}
