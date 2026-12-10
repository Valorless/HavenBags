package valorless.havenbags.utils;

import org.bukkit.Location;
import org.bukkit.World;
import valorless.havenbags.enums.Weather;

/**
 * Utility predicates for matching world weather states.
 */
public interface WeatherUtils {

	/**
	 * Checks if the weather in the given world matches the specified type.
	 *
	 * @param world  The world to check.
	 * @param type   The weather type to check against.
	 * @return true if the weather matches the specified type; false otherwise.
	 */
	static boolean weatherMatch(World world, Weather type) {
		return switch(type) {
            case CLEAR -> !world.hasStorm() && !world.isThundering();
            case RAIN -> world.hasStorm() && !world.isThundering();
			case THUNDER -> world.isThundering();
		};
	}

	/**
	 * Checks if the weather at the given location matches the specified type.
	 *
	 * @param location   The location to check.
	 * @param type       The weather type to check against.
	 * @return true if the weather matches the specified type; false otherwise.
	 */
	static boolean weatherMatch(Location location, Weather type) {
		return weatherMatch(location.getWorld(), type);
	}

}
