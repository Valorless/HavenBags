package valorless.havenbags.configconversion;

import valorless.havenbags.Main;
import valorless.havenbags.annotations.DoNotCall;
import valorless.havenbags.annotations.NotNull;
import valorless.havenbags.config.Config;
import valorless.havenbags.logging.Log;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Migrates older {@code config.yml} files to {@code config-version = 8}.
 *
 * <p>This converter is executed during plugin startup when an older
 * {@code config-version} is detected. It performs a small restructure of a
 * legacy quiver settings into a structured section. The affected settings are:</p>
 *
 * <ul>
 *   <li>{@code quiver-bags} is moved to {@code quiver.enabled}.</li>
 *   <li>{@code quiver-shield-fix} is moved to {@code quiver.shield-fix}.</li>
 * </ul>
 *
 * <p><strong>Safety:</strong> Before any changes are written, a backup of the
 * original configuration file is created next to the file using the pattern
 * {@code <name>.backup-<build><ext>} (where {@code build} is taken from the
 * plugin version string). If the backup fails, the migration is aborted to
 * avoid destructive changes.</p>
 *
 * <p><strong>Note:</strong> The configuration changes and save are deferred by
 * one tick using a Bukkit task.</p>
 */
public class CV8_ConfigRestructure {

	/**
	 * Checks the given configuration and migrates it when its version is less
	 * than 8.
	 *
	 * <p>The migration will:</p>
	 * <ol>
	 *   <li>Create a backup copy of the existing config file; abort if the backup
	 *       cannot be created.</li>
	 *   <li>Read the legacy quiver settings and their comments.</li>
	 *   <li>On the next tick, set {@code config-version} to {@code 8}, remove
	 *       {@code quiver-bags} and {@code quiver-shield-fix}, then write their
	 *       values and comments to {@code quiver.enabled} and
	 *       {@code quiver.shield-fix}.</li>
	 *   <li>Save the updated configuration.</li>
	 * </ol>
	 *
	 * <p>This method is intended for internal use during startup only and should
	 * not be called directly. No migration is performed when the current version
	 * is already 8 or greater.</p>
	 *
	 * @param config configuration wrapper to migrate
	 */
	@DoNotCall("Internal Use Only")
	public static void check(@NotNull Config config) {
		int current = config.getInt("config-version");
		if (current < 8) {
			Log.warning(String.format("Old configuration found, updating configs! %s -> 8", current));

			String ver = Main.plugin.getDescription().getVersion();
			Log.debug("[CV8] " + ver);
			String build = ver.split("[.]")[3];

			// Create a backup of the current config before making changes
			try {
				File original = config.getFile().getFile();
				File parent = original.getParentFile();
				String name = original.getName();
				String base = name;
				String ext = "";
				int dot = name.lastIndexOf('.');
				if (dot != -1) {
					base = name.substring(0, dot);
					ext = name.substring(dot); // includes dot
				}
				String backupName = base + ".backup-" + build + ext;
				File backup = new File(parent, backupName);
				Files.copy(original.toPath(), backup.toPath(), StandardCopyOption.REPLACE_EXISTING);
				Log.info("Backed up config to: " + backup.getName());
			} catch (IOException ex) {
				Log.error("Failed to backup config before restructure: " + ex.getMessage());
				return; // Abort restructure if backup fails
			}

			// Start restructuring
			boolean quiver = config.getBool("quiver-bags");
			List<String> qComments = config.getComments("quiver-bags");
			int shieldFix = config.getInt("quiver-shield-fix");
			List<String> sfComments = config.getComments("quiver-shield-fix");

			// Set 1 tick later to correctly fetch old values.
			Main.runTaskLater(() -> {
				config.set("config-version", 8);
				config.set("quiver-bags", null);
				config.set("quiver-shield-fix", null);
				config.set("quiver.enabled", quiver);
				config.setComments("quiver.enabled", qComments);
				config.set("quiver.shield-fix", shieldFix);
				config.setComments("quiver.shield-fix", sfComments);
				config.saveConfig();
				Log.info("Configuration update complete!");
			}, 1L);

			// Bonus
			Main.weight.setBool("update-bags", false);
		}
	}
}