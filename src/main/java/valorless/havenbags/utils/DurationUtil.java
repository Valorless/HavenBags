package valorless.havenbags.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility methods for converting compact duration strings and milliseconds.
 */
public interface DurationUtil {

    /** Pattern for tokens like 1y, 2mo, 3d, 4h, 5m, 6s. */
    static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)(y|mo|d|h|m|s)");

    /**
     * Converts a duration string (e.g., "1y 2mo 3d 4h 5m 6s") to milliseconds.
     *
     * @param input the duration string to convert
     * @return the total duration in milliseconds
     */
    public static long convertStringToLong(String input) {
        Matcher matcher = DURATION_PATTERN.matcher(input);
        long totalMillis = 0;

        while (matcher.find()) {
            long value = Long.parseLong(matcher.group(1));
            String unit = matcher.group(2);

            totalMillis += switch (unit) {
                case "y"  -> value * 365L * 24 * 60 * 60 * 1000;
                case "mo" -> value * 30L  * 24 * 60 * 60 * 1000;
                case "d"  -> value * 24L  * 60 * 60 * 1000;
                case "h"  -> value * 60L  * 60 * 1000;
                case "m"  -> value * 60L  * 1000;
                case "s"  -> value * 1000L;
                default   -> 0;
            };
        }

        return totalMillis;
    }

    /**
     * Converts a duration in milliseconds to a human-readable string format (e.g., "1y 2mo 3d 4h 5m 6s").
     *
     * @param duration the duration in milliseconds to convert
     * @return a formatted string representing the duration
     */
    public static String convertLongToString(Long duration){
        if (duration <= 0) return "0s";

        long totalSeconds = (duration + 999) / 1000; // Round up so partial seconds are still shown.
        long years   = totalSeconds / (365L * 24 * 3600);
        long months  = (totalSeconds % (365L * 24 * 3600)) / (30L * 24 * 3600);
        long days    = (totalSeconds % (30L * 24 * 3600)) / 86400;
        long hours   = (totalSeconds % 86400) / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        StringBuilder formatted = new StringBuilder();
        if (years   > 0) formatted.append(years).append("y ");
        if (months  > 0) formatted.append(months).append("mo ");
        if (days    > 0) formatted.append(days).append("d ");
        if (hours   > 0) formatted.append(hours).append("h ");
        if (minutes > 0) formatted.append(minutes).append("m ");
        if (seconds > 0) formatted.append(seconds).append("s");

        return formatted.toString().trim();
    }
}