package valorless.havenbags;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight accessor for values in the bundled {@code plugin.yml} file.
 * <p>
 * The configuration is loaded lazily on first access and cached for subsequent reads.
 * </p>
 */
public class PluginConfig {

    private static YamlConfiguration yml;

    /**
     * Initializes the cached {@link YamlConfiguration} from {@code plugin.yml}.
     */
    private static void init(){
        InputStream in = Main.plugin.getResource("plugin.yml");
        yml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    /**
     * Indicates whether this build is marked as standalone in {@code plugin.yml}.
     *
     * @return {@code true} if the {@code standalone} key resolves to true; otherwise {@code false}
     */
    public static boolean isStandalone(){
        return Boolean.parseBoolean(get("standalone"));
    }

    /**
     * Retrieves a string value from {@code plugin.yml} by key.
     *
     * @param key the configuration path/key to read
     * @return the configured value, or {@code null} if the key is not present
     */
    public static String get(String key){
        if(yml == null) init();
        return yml.getString(key);
    }
}
