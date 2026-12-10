package valorless.havenbags.utils;

import java.util.Map;

/**
 * Utility to check whether a world/time-of-day falls into a named or custom range.
 *
 * - Works with a raw tick time (long time) in 0..23999 (will be normalized mod 24000).
 * - Supports named ranges: SUNRISE, DAY, SUNSET, NIGHT (case-insensitive).
 * - Supports custom ranges expressed as "start-end", for example "0-18000".
 *   If start {@code <=} end the range is start..end inclusive.
 *   If start {@code >} end the range wraps around midnight and means start..23999 OR 0..end.
 *
 * Example defaults used here:
 * - SUNRISE: 23000-1000 (wraps: late night -> early morning)
 * - DAY:     1000-12000
 * - SUNSET:  12000-13000
 * - NIGHT:   13000-23000
 *
 * Adjust the namedRanges map if you want different defaults.
 */
public interface TimeUtils {

    // default mappings for common named periods (ticks)
    Map<String, String> NAMED_RANGES = Map.of(
        "SUNRISE", "23000-1000",
        "DAY",     "1000-12000",
        "SUNSET",  "12000-13000",
        "NIGHT",   "13000-23000"
    );

    int CYCLE = 24000;

    /**
     * Check whether the given tick time is inside the provided range or named period.
     *
     * @param time world time in ticks (will be normalized mod 24000)
     * @param rangeOrName either a named range (SUNRISE, DAY, SUNSET, NIGHT) or a custom "start-end" string
     * @return true when time is inside the range; false if parsing fails or not in range
     */
    static boolean isTimeOfDay(long time, String rangeOrName) {
        if (rangeOrName == null) return false;
        String key = rangeOrName.toUpperCase();

        // resolve named range -> "start-end"
        String range = NAMED_RANGES.getOrDefault(key, rangeOrName);

        // parse start and end
        String[] parts = range.split("-");
        if (parts.length != 2) return false;

        try {
            int start = Integer.parseInt(parts[0].trim()) % CYCLE;
            if (start < 0) start += CYCLE;
            int end = Integer.parseInt(parts[1].trim()) % CYCLE;
            if (end < 0) end += CYCLE;

            long t = ((time % CYCLE) + CYCLE) % CYCLE; // normalize time to [0,23999]

            if (start <= end) {
                return t >= start && t <= end;
            } else {
                // wrapped range: start..23999 OR 0..end
                return t >= start || t <= end;
            }
        } catch (NumberFormatException e) {
            return false;
        }
    }
}