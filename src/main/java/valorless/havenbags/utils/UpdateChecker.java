package valorless.havenbags.utils;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import valorless.havenbags.logging.Log;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Scanner;
import java.util.function.Consumer;

// From: https://www.spigotmc.org/wiki/creating-an-update-checker-that-checks-for-updates
/**
 * Lightweight async checker for latest Spigot resource version.
 */
public class UpdateChecker {

	private final JavaPlugin plugin;
	private final int resourceId;

	/**
	 * Creates a new update checker for a specific Spigot resource id.
	 *
	 * @param plugin plugin instance used for scheduler access
	 * @param resourceId Spigot resource id
	 */
	public UpdateChecker(JavaPlugin plugin, int resourceId) {
		this.plugin = plugin;
		this.resourceId = resourceId;
	}

	/**
	 * Fetches the latest published version string asynchronously.
	 *
	 * @param consumer callback receiving the fetched version
	 */
	public void getVersion(final Consumer<String> consumer) {
		Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
			try (InputStream inputStream = new URL(
					"https://api.spigotmc.org/legacy/update.php?resource=" + this.resourceId).openStream();
					Scanner scanner = new Scanner(inputStream)) {
				if (scanner.hasNext()) {
					consumer.accept(scanner.next());
				}
			} catch (IOException exception) {
				Log.info("Unable to check for updates: " + exception.getMessage());
			}
		});
	}
}