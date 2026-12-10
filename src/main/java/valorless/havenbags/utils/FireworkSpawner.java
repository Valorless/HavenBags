package valorless.havenbags.utils;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Firework;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import valorless.havenbags.Main;

import java.util.Random;

/**
 * Spawns randomized fireworks for visual effects.
 * <p>
 * Provides helpers to spawn one or more fireworks with randomized colors, types,
 * and flags (flicker/trail). Fireworks are scheduled on the server thread using
 * BukkitRunnable and the plugin instance stored in {@link Main#plugin}.
 */
public interface FireworkSpawner {

    /**
     * Random number generator for firework properties.
     */
    Random random = new Random();

    /**
     * Spawns multiple random fireworks with a delay between each.
     * <p>
     * The fireworks spawn at the triggering entity's current location and are
     * configured with a random effect and power. The task stops after spawning
     * the requested count.
     * </p>
     *
     * @param location the location used for spawning
     * @param count the number of fireworks to spawn
     * @param delay the delay between each firework in ticks (20 ticks = 1 second)
     */
    static void spawnRandomFireworksWithDelay(Location location, int count, int delay) {
        World world = location.getWorld();
        Main.runTaskTimer(
                new BukkitRunnable() {
                    int fireworksSpawned = 0;

                    @Override
                    public void run() {
                        if (fireworksSpawned >= count) {
                            this.cancel(); // Stop when the desired number of fireworks are spawned
                            return;
                        }

                        // Spawn a firework
                        Firework firework = (Firework) world.spawnEntity(location, EntityType.FIREWORK_ROCKET);

                        // Customize the firework with random effects
                        FireworkMeta fireworkMeta = firework.getFireworkMeta();
                        fireworkMeta.addEffect(createRandomFireworkEffect());
                        fireworkMeta.setPower(1 + random.nextInt(2)); // Random power (1-2 for height)
                        firework.setFireworkMeta(fireworkMeta);

                        // Make the firework shoot straight up
                        firework.setVelocity(new Vector(0, 1, 0));

                        fireworksSpawned++;
                    }
                },
                delay,
                delay
        );// Schedule task with the specified delay
    }

    /**
     * Creates a random firework effect with random colors, flicker, and trail.
     *
     * @return a randomly generated FireworkEffect
     */
    static FireworkEffect createRandomFireworkEffect() {
        // Randomize color
        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, Color.PURPLE, Color.ORANGE, Color.WHITE};
        Color color1 = colors[random.nextInt(colors.length)];
        Color color2 = colors[random.nextInt(colors.length)];

        // Randomize firework type
        FireworkEffect.Type[] types = FireworkEffect.Type.values();
        FireworkEffect.Type type = types[random.nextInt(types.length)];

        // Randomize flicker and trail
        boolean flicker = random.nextBoolean();
        boolean trail = random.nextBoolean();

        return FireworkEffect.builder()
                .withColor(color1)
                .withFade(color2)
                .with(type)
                .flicker(flicker)
                .trail(trail)
                .build();
    }
}