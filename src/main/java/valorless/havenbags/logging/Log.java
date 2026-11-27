package valorless.havenbags.logging;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;
import valorless.valorlessutils.ValorlessUtils;
import valorless.valorlessutils.color.McToAnsi;
import valorless.valorlessutils.config.Config;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for writing plugin-prefixed messages to the Minecraft logger.
 * <p>
 * Each logging method preprocesses text by parsing language/placeholders via
 * {@link ValorlessUtils#getLang()} and converting Minecraft formatting to ANSI
 * with {@link McToAnsi#convert(String)} before delegating to
 * {@link Logger#getLogger(String)}.
 * </p>
 * <p>
 * This class provides convenience wrappers for info, warning, error, and
 * debug logging. Debug logging is controlled per plugin through
 * {@code config.yml} using the {@code debug} boolean key.
 */
public interface Log {

    /**
     * Logs an informational message for the calling plugin.
     * <p>
     * The message is parsed using the shared language parser and then converted
     * to ANSI before being emitted at {@link Level#INFO}.
     * </p>
     *
     * @param caller the plugin sending the log
     * @param msg the message to write
     */
    public static void info(String msg) {
        msg = McToAnsi.convert(Lang.parse(msg));
        Logger.getLogger("Minecraft").log(Level.INFO, "[" + Main.plugin.getName() + "] " + msg);
    }

    /**
     * Logs a warning message for the calling plugin.
     * <p>
     * The message is parsed using the shared language parser and then converted
     * to ANSI before being emitted at {@link Level#WARNING}.
     * </p>
     *
     * @param caller the plugin sending the log
     * @param msg the message to write
     */
    public static void warning(String msg) {
        msg = McToAnsi.convert(Lang.parse(msg));
        Logger.getLogger("Minecraft").log(Level.WARNING, "[" + Main.plugin.getName() + "] " + msg);
    }

    /**
     * Logs an error message for the calling plugin.
     * <p>
     * The message is parsed using the shared language parser and then converted
     * to ANSI before being emitted at {@link Level#SEVERE}.
     * </p>
     *
     * @param caller the plugin sending the log
     * @param msg the message to write
     */
    public static void error(String msg) {
        msg = McToAnsi.convert(Lang.parse(msg));
        Logger.getLogger("Minecraft").log(Level.SEVERE, "[" + Main.plugin.getName() + "] " + msg);
    }

    /**
     * Logs an error message and stack trace for the calling plugin.
     * <p>
     * The message is parsed using the shared language parser and then converted
     * to ANSI before being emitted at {@link Level#SEVERE}. The exception's
     * stack trace is printed to the console.
     * </p>
     *
     * @param caller the plugin sending the log
     * @param msg the message to write
     * @param e the exception to log
     */
    public static void stackTrace(String msg, Exception e) {
        msg = McToAnsi.convert(Lang.parse(msg));
        Logger.getLogger("Minecraft").log(Level.SEVERE, "[" + Main.plugin.getName() + "] " + msg);
        e.printStackTrace();
    }

    /**
     * Logs a debug message when the plugin has {@code debug: true} in
     * {@code config.yml}.
     *
     * <p>
     * When {@code debug} is enabled, the message is parsed and converted to
     * ANSI before being emitted at {@link Level#WARNING} with a
     * {@code [DEBUG]} prefix.
     * </p>
     * <p>
     * This method uses {@link Config#getBool(String)} to evaluate the debug
     * toggle.
     *
     * @param msg the debug message to write
     */
    public static void debug(String msg) {
        if(Main.config == null){
            Log.warning("Log.debug called before the config was loaded.");
            msg = McToAnsi.convert(Lang.parse(msg));
            Logger.getLogger("Minecraft").log(Level.WARNING, "[DEBUG][" + Main.plugin.getName() + "] " + msg);
            return;
        }
        if (Main.config.getBool("debug")) {
            msg = McToAnsi.convert(Lang.parse(msg));
            Logger.getLogger("Minecraft").log(Level.WARNING, "[DEBUG][" + Main.plugin.getName() + "] " + msg);
        }
    }
}