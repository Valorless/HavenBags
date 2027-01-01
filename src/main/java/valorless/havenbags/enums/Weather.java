package valorless.havenbags.enums;

import java.util.Arrays;

/**
 * Enumeration representing different weather conditions.
 */
public enum Weather {

	CLEAR,
	RAIN,
	THUNDER;
	
	/**
	 * Retrieves the Weather enum constant corresponding to the given string, ignoring case.
	 *
	 * @param str The string representation of the weather condition.
	 * @return The matching Weather enum constant, or null if no match is found.
	 */
	public static Weather get(String str) {
		return Arrays.stream(Weather.values())
				.filter(weather -> weather.name().equalsIgnoreCase(str))
				.findFirst()
				.orElse(null);
	}
}
