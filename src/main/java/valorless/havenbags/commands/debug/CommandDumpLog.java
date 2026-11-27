package valorless.havenbags.commands.debug;

import org.bukkit.Bukkit;
import valorless.havenbags.Main;
import valorless.havenbags.commands.HBCommand;
import valorless.havenbags.debug.MclogsClient;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class CommandDumpLog {
	private static final int MAX_LINES = 25_000;

	public static boolean run(HBCommand command) {
		command.sender.sendMessage("Uploading log...");

		Bukkit.getScheduler().runTaskAsynchronously(Main.plugin, () -> {
			try {
				File logFile = new File(Bukkit.getWorldContainer(), "logs/latest.log");
				List<String> lines = Files.readAllLines(logFile.toPath(), StandardCharsets.UTF_8);

				if (lines.size() > MAX_LINES) {
					lines = lines.subList(lines.size() - MAX_LINES, lines.size());
				}
				String content = String.join("\n", lines);

				MclogsClient.upload(content, Main.plugin.getName()).whenComplete((json, err) ->
						Bukkit.getScheduler().runTask(Main.plugin, () -> {
							if (err != null) {
								command.sender.sendMessage("Upload failed: " + err.getMessage());
							} else if (!json.get("success").getAsBoolean()) {
								command.sender.sendMessage("mclo.gs error: " + json.get("error").getAsString());
							} else {
								command.sender.sendMessage("Log uploaded: " + json.get("url").getAsString());
							}
						}));
			} catch (Exception e) {
				Bukkit.getScheduler().runTask(Main.plugin,
						() -> command.sender.sendMessage("Could not read log: " + e.getMessage()));
			}
		});
		return true;
	}
}
