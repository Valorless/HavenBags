package valorless.havenbags.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import valorless.havenbags.Main;

/**
 * Writes data-related errors to a dedicated log file.
 */
public interface ErrorLog {

    /** Timestamp format used for lines written to the error log. */
    DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss dd MMM yyyy");
    /** Filename for persistent error logs in the plugin data folder. */
    String LOG_FILE_NAME = "data_error.log";

    /**
     * Appends an error line to the persistent error log.
     *
     * @param log message to write
     */
    static void addLog(String log) {
        Path dataFolder = Main.plugin.getDataFolder().toPath();
        Path logFile = dataFolder.resolve(LOG_FILE_NAME);
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        String line = String.format("[%s] %s%n", timestamp, log);

        try {
            Files.createDirectories(dataFolder);
            Files.writeString(logFile, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            //Log.info("Logged 1 error.");
        } catch (IOException e) {
            Log.stackTrace("Failed to write to error.log: " + e.getMessage(), e);
        }
    }
}
