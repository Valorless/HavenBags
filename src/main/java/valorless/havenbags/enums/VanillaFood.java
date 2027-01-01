package valorless.havenbags.enums;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.FoodComponent;

import java.util.EnumMap;
import java.util.Map;

/**
 * Stores nutrition and saturation values for supported vanilla food materials.
 * <p>
 * The values can be looked up by material or applied to Bukkit food metadata.
 * </p>
 */
public enum VanillaFood {
    APPLE(Material.APPLE, 4, 2.4f, false),
    BAKED_POTATO(Material.BAKED_POTATO, 5, 6.0f, false),
    BEEF(Material.BEEF, 3, 1.8f, false),
    BEETROOT(Material.BEETROOT, 1, 1.2f, false),
    BEETROOT_SOUP(Material.BEETROOT_SOUP, 6, 7.2f, false),
    BREAD(Material.BREAD, 5, 6.0f, false),
    CARROT(Material.CARROT, 3, 3.6f, false),
    CHICKEN(Material.CHICKEN, 2, 1.2f, false),
    CHORUS_FRUIT(Material.CHORUS_FRUIT, 4, 2.4f, true),
    COD(Material.COD, 2, 0.4f, false),
    COOKED_BEEF(Material.COOKED_BEEF, 8, 12.8f, false),
    COOKED_CHICKEN(Material.COOKED_CHICKEN, 6, 7.2f, false),
    COOKED_COD(Material.COOKED_COD, 5, 6.0f, false),
    COOKED_MUTTON(Material.COOKED_MUTTON, 6, 9.6f, false),
    COOKED_PORKCHOP(Material.COOKED_PORKCHOP, 8, 12.8f, false),
    COOKED_RABBIT(Material.COOKED_RABBIT, 5, 6.0f, false),
    COOKED_SALMON(Material.COOKED_SALMON, 6, 9.6f, false),
    COOKIE(Material.COOKIE, 2, 0.4f, false),
    DRIED_KELP(Material.DRIED_KELP, 1, 0.6f, false),
    ENCHANTED_GOLDEN_APPLE(Material.ENCHANTED_GOLDEN_APPLE, 4, 9.6f, true),
    GLOW_BERRIES(Material.GLOW_BERRIES, 2, 0.4f, false),
    GOLDEN_APPLE(Material.GOLDEN_APPLE, 4, 9.6f, true),
    GOLDEN_CARROT(Material.GOLDEN_CARROT, 6, 14.4f, false),
    HONEY_BOTTLE(Material.HONEY_BOTTLE, 6, 1.2f, false),
    MELON_SLICE(Material.MELON_SLICE, 2, 1.2f, false),
    MUSHROOM_STEW(Material.MUSHROOM_STEW, 6, 7.2f, false),
    MUTTON(Material.MUTTON, 2, 1.2f, false),
    POISONOUS_POTATO(Material.POISONOUS_POTATO, 2, 1.2f, false),
    PORKCHOP(Material.PORKCHOP, 3, 1.8f, false),
    POTATO(Material.POTATO, 1, 0.6f, false),
    PUFFERFISH(Material.PUFFERFISH, 1, 0.2f, false),
    PUMPKIN_PIE(Material.PUMPKIN_PIE, 8, 4.8f, false),
    RABBIT(Material.RABBIT, 3, 1.8f, false),
    RABBIT_STEW(Material.RABBIT_STEW, 10, 12.0f, false),
    ROTTEN_FLESH(Material.ROTTEN_FLESH, 4, 0.8f, false),
    SALMON(Material.SALMON, 2, 0.4f, false),
    SPIDER_EYE(Material.SPIDER_EYE, 2, 3.2f, false),
    SUSPICIOUS_STEW(Material.SUSPICIOUS_STEW, 6, 7.2f, false),
    SWEET_BERRIES(Material.SWEET_BERRIES, 2, 0.4f, false),
    TROPICAL_FISH(Material.TROPICAL_FISH, 1, 0.2f, false);

    private static final Map<Material, VanillaFood> BY_MATERIAL = new EnumMap<>(Material.class);

    static {
        for (VanillaFood food : values()) {
            BY_MATERIAL.put(food.material, food);
        }
    }

    private final Material material;
    private final int nutrition;
    private final float saturation;
    private final boolean canAlwaysEat;

    /**
     * Creates a vanilla food definition.
     *
     * @param material material represented by this definition
     * @param nutrition hunger points restored
     * @param saturation saturation points restored
     * @param canAlwaysEat whether the food can be eaten when hunger is full
     */
    VanillaFood(Material material, int nutrition, float saturation, boolean canAlwaysEat) {
        this.material = material;
        this.nutrition = nutrition;
        this.saturation = saturation;
        this.canAlwaysEat = canAlwaysEat;
    }

    /**
     * Gets the material associated with this food definition.
     *
     * @return the food material
     */
    public Material getMaterial() { return material; }

    /**
     * Gets the hunger points restored by this food.
     *
     * @return nutrition value
     */
    public int getNutrition() { return nutrition; }

    /**
     * Gets the saturation points restored by this food.
     *
     * @return saturation value
     */
    public float getSaturation() { return saturation; }

    /**
     * Checks whether this food can be eaten when the hunger bar is full.
     *
     * @return {@code true} if it can always be eaten
     */
    public boolean canAlwaysEat() { return canAlwaysEat; }

    /**
     * Looks up the vanilla food definition for a material.
     *
     * @param material material to look up
     * @return matching food definition, or {@code null} if the material is not supported food
     */
    public static VanillaFood of(Material material) {
        return BY_MATERIAL.get(material);
    }

    /**
     * Creates a Bukkit food component containing this definition's vanilla values.
     *
     * @return a food component with this entry's nutrition, saturation, and always-eat setting
     */
    public FoodComponent asFoodComponent() {
        ItemStack stack = new ItemStack(material);
        FoodComponent component = stack.getItemMeta().getFood();
        component.setNutrition(nutrition);
        component.setSaturation(saturation);
        component.setCanAlwaysEat(canAlwaysEat);
        stack.getItemMeta().setFood(component);
        return component;
    }

    /**
     * Applies this definition's nutrition, saturation, and always-eat setting to item metadata.
     *
     * @param meta metadata to update
     */
    public void applyTo(ItemMeta meta) {
        FoodComponent component = meta.getFood();
        component.setNutrition(nutrition);
        component.setSaturation(saturation);
        component.setCanAlwaysEat(canAlwaysEat);
        meta.setFood(component);
    }
}