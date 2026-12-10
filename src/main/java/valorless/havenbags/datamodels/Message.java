package valorless.havenbags.datamodels;

import org.bukkit.entity.Player;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import valorless.havenbags.Lang;

/**
 * Wrapper for building and sending Bungee chat component messages.
 */
public class Message {
	
	/** Root component representing this message. */
	public TextComponent message;
	/** Optional message type; when {@code null}, default chat send is used. */
	public ChatMessageType type = null;
	
	/**
	 * Creates a parsed message component.
	 *
	 * @param message raw message text
	 */
	public Message(String message) {
		this.message = new TextComponent(Lang.parse(message, null));
	}
	
	/**
	 * Creates a parsed message component with color applied.
	 *
	 * @param message raw message text
	 * @param color component color
	 */
	public Message(String message, ChatColor color) {
		this.message = new TextComponent(Lang.parse(message, null));
		setColor(color);
	}
	
	/**
	 * Creates a parsed message component with hover text.
	 *
	 * @param message raw message text
	 * @param hover hover text content
	 */
	public Message(String message, String hover) {
		this.message = new TextComponent(Lang.parse(message, null));
		sethovertext(this.message, hover);
	}
	
	/**
	 * Creates a parsed message component with explicit send type.
	 *
	 * @param type chat message type
	 * @param message raw message text
	 */
	public Message(ChatMessageType type, String message) {
		this.message = new TextComponent(Lang.parse(message, null));
		this.type = type;
	}
	
	/**
	 * Creates a parsed message component with type and color.
	 *
	 * @param type chat message type
	 * @param message raw message text
	 * @param color component color
	 */
	public Message(ChatMessageType type, String message, ChatColor color) {
		this.message = new TextComponent(Lang.parse(message, null));
		setColor(color);
		this.type = type;
	}
	
	/**
	 * Creates a parsed message component with type and hover text.
	 *
	 * @param type chat message type
	 * @param message raw message text
	 * @param hover hover text content
	 */
	public Message(ChatMessageType type, String message, String hover) {
		this.message = new TextComponent(Lang.parse(message, null));
		sethovertext(this.message, hover);
		this.type = type;
	}
	
	/**
	 * Sends this message to a target player.
	 *
	 * @param player target player
	 */
	public void send(Player player) {
		if(type == null) {
			player.spigot().sendMessage(message);
		}
		else {
			player.spigot().sendMessage(type, message);
		}
	}
	
	/**
	 * Applies a color to the root component.
	 *
	 * @param color color to set
	 */
	public void setColor(ChatColor color) {
		message.setColor(color);
	}
	
	/**
	 * Applies hover text to a component.
	 *
	 * @param comp component to modify
	 * @param message hover text
	 * @return the same component instance
	 */
	@SuppressWarnings("deprecation")
	TextComponent sethovertext(TextComponent comp, String message) {
		comp.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Lang.parse(message, null)).create()));
		return comp;
	}

	/**
	 * Applies hover text to the root component.
	 *
	 * @param message hover text
	 */
	@SuppressWarnings("deprecation")
	public void sethovertext(String message) {
		this.message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Lang.parse(message, null)).create()));
	}
	
	/**
	 * Appends parsed text to the root component.
	 *
	 * @param message text to append
	 */
	public void addTextPart(String message) {
		this.message.addExtra(new TextComponent(Lang.parse(message, null)));
	}
	
	/**
	 * Appends parsed text with hover text to the root component.
	 *
	 * @param message text to append
	 * @param hover hover text for the appended part
	 */
	public void addTextPart(String message, String hover) {
		this.message.addExtra(
				sethovertext(new TextComponent(Lang.parse(message, null)), hover)
				);
	}
	
	/**
	 * Appends a parsed text part on a new line.
	 *
	 * @param message text to append
	 */
	public void addNewLine(String message) {
		this.message.addExtra(new TextComponent("\n" + Lang.parse(message, null)));
	}
	
	/**
	 * Appends a parsed text part with hover text on a new line.
	 *
	 * @param message text to append
	 * @param hover hover text for the appended part
	 */
	public void addNewLine(String message, String hover) {
		this.message.addExtra(
				sethovertext(new TextComponent("\n" + Lang.parse(message, null)), hover)
				);
	}
	
	/**
	 * Adds a click event that executes a command.
	 *
	 * @param command command to run
	 */
	public void addClickEvent(String command) {
		message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, command));
	}
	
	/**
	 * Adds a click event that suggests a command.
	 *
	 * @param command command to suggest
	 */
	public void addSuggestEvent(String command) {
		message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.SUGGEST_COMMAND, command));
	}
	
	/**
	 * Adds a click event that opens a URL.
	 *
	 * @param url url to open
	 */
	public void addOpenUrlEvent(String url) {
		message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.OPEN_URL, url));
	}
	
	/**
	 * Adds a click event that copies text to clipboard.
	 *
	 * @param text text to copy
	 */
	public void addCopyToClipboardEvent(String text) {
		message.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.COPY_TO_CLIPBOARD, text));
	}
	

}

