package valorless.havenbags.utils;

import org.bukkit.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Utilities for parsing and resolving Bukkit {@link Color} instances.
 * <p>
 * Supports multiple input formats:
 * <ul>
 *   <li>Named colors (case-insensitive): red, blue, green, yellow, purple, white, black, gray, aqua, fuchsia, lime, maroon, navy, olive, orange, silver, teal</li>
 *   <li>Hex colors: #RRGGBB or RRGGBB</li>
 *   <li>RGB triplets: "R,G,B" (0-255 each)</li>
 * </ul>
 */
public interface ColorUtils {
    /** Map of predefined colors keyed by upper-case names. */
    static final Map<String, Color> predefinedColors = new HashMap<>(){
        {
            put("RED", Color.RED);
            put("BLUE", Color.BLUE);
            put("GREEN", Color.GREEN);
            put("WHITE", Color.WHITE);
            put("BLACK", Color.BLACK);
            put("PURPLE", Color.PURPLE);
            put("YELLOW", Color.YELLOW);
            put("AQUA", Color.AQUA);
            put("FUCHSIA", Color.FUCHSIA);
            put("GRAY", Color.GRAY);
            put("LIME", Color.LIME);
            put("MAROON", Color.MAROON);
            put("NAVY", Color.NAVY);
            put("OLIVE", Color.OLIVE);
            put("ORANGE", Color.ORANGE);
            put("SILVER", Color.SILVER);
            put("TEAL", Color.TEAL);
        }
    };

    /**
     * Retrieves a predefined Color by its name.
     *
     * @param name The name of the color (case-insensitive).
     * @return The Color object, or null if no match is found.
     * @throws IllegalArgumentException if name is null
     */
    public static Color valueOf(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Color name cannot be null");
        }

        // Return the color if it exists, ignoring case
        return predefinedColors.get(name.toUpperCase());
    }
    
    /**
     * Parses a Color from a human-friendly string.
     * <p>
     * Accepted formats (case-insensitive):
     * <ul>
     *   <li>Named colors: red, blue, green, yellow, purple, white, black, gray, aqua, fuchsia, lime, maroon, navy, olive, orange, silver, teal</li>
     *   <li>Hex: #RRGGBB or RRGGBB</li>
     *   <li>RGB: "R,G,B" with each component 0-255</li>
     * </ul>
     * </p>
     *
     * @param input the input string to parse (trimmed, case-insensitive)
     * @return the parsed Color
     * @throws IllegalArgumentException if the input format is unknown or invalid
     */
    public static Color getColorFromString(String input) {
        input = input.trim().toLowerCase(); // Normalize the input

        // Handle predefined color names
        Color predefinedColor = predefinedColors.get(input.toUpperCase());
        if (predefinedColor != null) {
            return predefinedColor;
        }

        // Handle HEX color format (e.g., #FF5733 or FF5733)
        if (input.matches("^#?[0-9a-f]{6}$")) {
            // Remove the '#' if present
            if (input.startsWith("#")) {
                input = input.substring(1);
            }
            try {
                int red = Integer.parseInt(input.substring(0, 2), 16);
                int green = Integer.parseInt(input.substring(2, 4), 16);
                int blue = Integer.parseInt(input.substring(4, 6), 16);
                return Color.fromRGB(red, green, blue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid HEX color: " + input);
            }
        }

        // Handle RGB format (e.g., "255,0,0")
        if (input.matches("\\d{1,3},\\d{1,3},\\d{1,3}")) {
            String[] rgb = input.split(",");
            try {
                int red = Integer.parseInt(rgb[0].trim());
                int green = Integer.parseInt(rgb[1].trim());
                int blue = Integer.parseInt(rgb[2].trim());
                return Color.fromRGB(red, green, blue);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid RGB values: " + input);
            }
        }

        // If no match is found, throw an exception
        throw new IllegalArgumentException("Unknown color: " + input);
    }
}