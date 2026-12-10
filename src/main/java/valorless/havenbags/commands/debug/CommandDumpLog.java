package valorless.havenbags.commands.debug;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.debug.MclogsClient;
import valorless.havenbags.logging.Log;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * Debug command that uploads the latest server log to mclo.gs.
 */
public class CommandDumpLog {
	private static final int MAX_LINES = 25_000;

	/**
	 * Executes log upload and reports resulting URL or error.
	 *
	 * @param command parsed command context
	 * @return command handled state
	 */
	public static boolean run(HBCommand command) {
		if(command.sender instanceof ConsoleCommandSender) {
			Log.info(Lang.get("prefix") + "Uploading log...");
		}
		else command.sender.sendMessage(Lang.get("prefix") + "Uploading log...");

		Main.runAsyncTask(() -> {
			try {
				File logFile = new File(Bukkit.getWorldContainer(), "logs/latest.log");
				List<String> lines = Files.readAllLines(logFile.toPath(), StandardCharsets.UTF_8);

				if (lines.size() > MAX_LINES) {
					lines = lines.subList(lines.size() - MAX_LINES, lines.size());
				}
				String content = String.join("\n", lines);

				MclogsClient.upload(content, Main.plugin.getName()).whenComplete((json, err) ->
						Main.runTask(() -> {
							if (err != null) {
								if(command.sender instanceof ConsoleCommandSender) {
									Log.info(Lang.get("prefix") + "Upload failed: " + err.getMessage());
								}
								else command.sender.sendMessage(Lang.get("prefix") + "Upload failed: " + err.getMessage());
							} else if (!json.get("success").getAsBoolean()) {
								if(command.sender instanceof ConsoleCommandSender) {
									Log.info(Lang.get("prefix") + "mclo.gs error: " + json.get("error").getAsString());
								}
								else command.sender.sendMessage(Lang.get("prefix") + "mclo.gs error: " + json.get("error").getAsString());
							} else {
								if(command.sender instanceof ConsoleCommandSender) {
									Log.info(Lang.get("prefix") + json.get("url").getAsString());
								}
								else command.sender.sendMessage(Lang.get("prefix") + json.get("url").getAsString());
							}
						}));
			} catch (Exception e) {
				Main.runTask(() -> {
					if(command.sender instanceof ConsoleCommandSender) {
						Log.info(Lang.get("prefix") + "Could not read log: " + e.getMessage());
					}
					else command.sender.sendMessage(Lang.get("prefix") + "Could not read log: " + e.getMessage());
				});
			}
		});
		return true;
	}
}
