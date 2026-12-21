package valorless.havenbags.config;

import com.nexomc.nexo.api.NexoItems;
import io.th0rgal.oraxen.api.OraxenItems;
import net.momirealms.craftengine.bukkit.api.CraftEngineItems;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import valorless.havenbags.ConfigValidation2;
import valorless.havenbags.Main;
import valorless.havenbags.annotations.Nullable;
import valorless.havenbags.datamodels.pairs.Pair;
import valorless.havenbags.enums.CustomItem;
import valorless.havenbags.hooks.ItemsAdderHook;

import java.util.List;

/**
 * HavenBags config wrapper with validation helpers and custom item parsing.
 */
public class Config extends valorless.valorlessutils.config.Config {

    private final String file;

    /**
     * Creates a config wrapper bound to a file in the plugin data folder.
     *
     * @param file config file name
     */
    public Config(String file) {
        super(Main.plugin, file);
        this.file = file;
    }

    /**
     * Returns the base config wrapper instance for this file.
     *
     * @return base config wrapper instance
     */
    public valorless.valorlessutils.config.Config getBase() {
        return this;
    }

    /**
     * Validates this config by delegating to
     * {@link ConfigValidation2#validateAndGetConfig(String)}.
     * <p>
     * Use this when you want HavenBags to re-check the file against the current
     * expected schema (required keys, value shape, and internal migration/repair
     * logic implemented by the validator) and then return the refreshed config
     * instance to continue reading from.
     * </p>
     *
     * @return validated and reloaded config instance for this file
     */
    public Config checkValidity() {
        return ConfigValidation2.validateAndGetConfig(file);
    }

    /**
     * Validates this config while skipping selected key paths by delegating to
     * {@link ConfigValidation2#validateAndGetConfig(String, List)}.
     * <p>
     * This is useful for files that intentionally contain dynamic or user-defined
     * sections that should not be treated as validation failures. The validator
     * still checks the rest of the schema, and returns a refreshed config instance
     * after validation completes.
     * </p>
     *
     * @param ignoredKeys key paths to exclude from strict validation checks
     * @return validated and reloaded config instance for this file
     */
    public Config checkValidity(List<String> ignoredKeys) {
        return ConfigValidation2.validateAndGetConfig(file, ignoredKeys);

    }

    /**
     * Resolves an item from config text using no default fallback material.
     *
     * @param key config key to read
     * @return resolved item stack, or {@code null} when parsing fails
     */
    public ItemStack getCustomItem(String key) {
        return getCustomItem(key, null);
    }

    /**
     * Resolves an item from config text.
     * <p>
     * Supported formats are plugin item ids ({@code nexo:...}, {@code oraxen:...},
     * {@code craftengine:...}) and Bukkit material names.
     * </p>
     *
     * @param key          config key to read
     * @param defaultValue fallback material when parsing fails; {@code null} returns {@code null}
     * @return resolved item stack or fallback stack when provided
     */
    public ItemStack getCustomItem(String key, @Nullable Material defaultValue) {
        String value = getString(key);
        Pair<CustomItem, String> custom = CustomItem.fromKeyAsPair(value);
        try {
            return switch (custom.getKey()) {
                case Nexo -> NexoItems.itemFromId(custom.getValue()).build();
                case Oraxen -> OraxenItems.getItemById(custom.getValue()).build();
                case ItemsAdder -> ItemsAdderHook.getItem(custom.getValue());
                case CraftEngine -> CraftEngineItems.byId(custom.getValue()).buildBukkitItem();
                default -> new ItemStack(Material.valueOf(value.toUpperCase()));
            };
        } catch (Exception e) {
            e.printStackTrace();
            return defaultValue == null ? null : new ItemStack(defaultValue);
        }
    }
}
