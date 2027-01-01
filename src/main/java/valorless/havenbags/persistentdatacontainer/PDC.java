package valorless.havenbags.persistentdatacontainer;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import valorless.havenbags.Main;
import valorless.valorlessutils.tags.Tags;
import valorless.valorlessutils.utils.Utils;

/**
 * Convenience wrapper around item persistent data operations.
 */
public class PDC {
	
  /**
   * Checks whether a key exists on an item.
   *
   * @param item item to inspect
   * @param key key name
   * @return {@code true} when the key is present
   */
	public static Boolean has(ItemStack item, String key) {
		if(item == null){
			return false;
		}
	    //if (!item.hasItemMeta()) return false;
	    try {
	    	return Tags.Has(Main.plugin, item, key);
	    } catch (Exception e) {
	    	//e.printStackTrace();
	    	return false;
	    }
	}
	
  /**
   * Removes a key from an item's persistent data.
   *
   * @param item item to modify
   * @param key key name
   * @return {@code true} on success
   */
	public static Boolean remove(ItemStack item, String key) {
	    if (!item.hasItemMeta()) return false;
        try {
        	ItemMeta meta = item.getItemMeta();
        	PersistentDataContainer container = meta.getPersistentDataContainer();
            container.remove(new NamespacedKey(Main.plugin, key));
            item.setItemMeta(meta);
        } catch (Exception e) {
        	e.printStackTrace();
        	return false;
        }
        return true;
    }

    // ===== STRING =====
    /**
     * Stores a string value.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setString(ItemStack item, String key, String value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetString(Main.plugin, item, key, value);
    }

    /**
     * Gets a string value.
     *
     * @param item item to read
     * @param key key name
     * @return stored value or {@code null}
     */
    public static String getString(ItemStack item, String key) {
        return Tags.GetString(Main.plugin, item, key);
    }

    /**
     * Stores a list of strings.
     *
     * @param item item to modify
     * @param key key name
     * @param value values to store, or {@code null} to remove key
     */
    public static void setStringList(ItemStack item, String key, List<String> value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetStringList(Main.plugin, item, key, value);
    }

    /**
     * Gets a list of strings.
     *
     * @param item item to read
     * @param key key name
     * @return stored list or an empty list
     */
    public static List<String> getStringList(ItemStack item, String key) {
    	List<String> value = null;
    	try {
    		value = Tags.GetStringList(Main.plugin, item, key);
    	}catch(IllegalArgumentException e) { // In case the data is not a valid json array.
    		return new ArrayList<>();
    	}
        return value == null ? new ArrayList<>() : value;
    }

    // ===== INTEGER =====
    /**
     * Stores an integer value.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setInteger(ItemStack item, String key, Integer value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetInteger(Main.plugin, item, key, value);
    }

    /**
     * Gets an integer value.
     *
     * @param item item to read
     * @param key key name
     * @return stored value or {@code null}
     */
    public static Integer getInteger(ItemStack item, String key) {
        return Tags.GetInteger(Main.plugin, item, key);
    }

    /**
     * Stores a list of integers.
     *
     * @param item item to modify
     * @param key key name
     * @param value values to store, or {@code null} to remove key
     */
    public static void setIntegerList(ItemStack item, String key, List<Integer> value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetIntegerList(Main.plugin, item, key, value);
    }

    /**
     * Gets a list of integers.
     *
     * @param item item to read
     * @param key key name
     * @return stored list or an empty list
     */
    public static List<Integer> getIntegerList(ItemStack item, String key) {
    	List<Integer> value = Tags.GetIntegerList(Main.plugin, item, key);
        return value == null ? new ArrayList<>() : value;
    }

    // ===== DOUBLE =====
    /**
     * Stores a double value.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setDouble(ItemStack item, String key, Double value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetDouble(Main.plugin, item, key, value);
    }

    /**
     * Gets a double value.
     *
     * @param item item to read
     * @param key key name
     * @return stored value or {@code null}
     */
    public static Double getDouble(ItemStack item, String key) {
        return Tags.GetDouble(Main.plugin, item, key);
    }

    /**
     * Stores a list of doubles.
     *
     * @param item item to modify
     * @param key key name
     * @param value values to store, or {@code null} to remove key
     */
    public static void setDoubleList(ItemStack item, String key, List<Double> value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetDoubleList(Main.plugin, item, key, value);
    }

    /**
     * Gets a list of doubles.
     *
     * @param item item to read
     * @param key key name
     * @return stored list or an empty list
     */
    public static List<Double> getDoubleList(ItemStack item, String key) {
    	List<Double> value = Tags.GetDoubleList(Main.plugin, item, key);
        return value == null ? new ArrayList<>() : value;
    }

    // ===== FLOAT =====
    /**
     * Stores a float value.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setFloat(ItemStack item, String key, Float value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetFloat(Main.plugin, item, key, value);
    }

    /**
     * Gets a float value.
     *
     * @param item item to read
     * @param key key name
     * @return stored value or {@code null}
     */
    public static Float getFloat(ItemStack item, String key) {
        return Tags.GetFloat(Main.plugin, item, key);
    }

    /**
     * Stores a list of floats.
     *
     * @param item item to modify
     * @param key key name
     * @param value values to store, or {@code null} to remove key
     */
    public static void setFloatList(ItemStack item, String key, List<Float> value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
        Tags.SetFloatList(Main.plugin, item, key, value);
    }

    /**
     * Gets a list of floats.
     *
     * @param item item to read
     * @param key key name
     * @return stored list or an empty list
     */
    public static List<Float> getFloatList(ItemStack item, String key) {
    	List<Float> value = Tags.GetFloatList(Main.plugin, item, key);
        return value == null ? new ArrayList<>() : value;
    }

    // ===== BOOLEAN =====
    /**
     * Stores a boolean value using integer fallback for legacy compatibility.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setBoolean(ItemStack item, String key, Boolean value) {
    	if(value == null) {
    		remove(item, key);
    		return;
    	}
    	Tags.SetInteger(Main.plugin, item, key, Utils.Bool.ToValue(value));
    	// Using int to support 1.18, as PersistentDataType.BOOLEAN doesn't exist then.
    }

    /**
     * Gets a boolean value from persistent data.
     *
     * @param item item to read
     * @param key key name
     * @return stored value or {@code null}
     */
    public static Boolean getBoolean(ItemStack item, String key) {
    	try {
            PersistentDataContainer container = item.getItemMeta().getPersistentDataContainer();
            return container.get(new NamespacedKey(Main.plugin, key), PersistentDataType.BYTE) == (byte) 1;
    	}catch(Exception e) {}
    	
    	return (Tags.GetInteger(Main.plugin, item, key) != null) ? 
    			Utils.Bool.FromValue(Tags.GetInteger(Main.plugin, item, key)) : null;
    }

    /**
     * Stores a boolean value using integer fallback for legacy compatibility.
     *
     * @param item item to modify
     * @param key key name
     * @param value value to store, or {@code null} to remove key
     */
    public static void setBooleanList(ItemStack item, String key, List<Boolean> value) {
        if(value == null) {
            remove(item, key);
            return;
        }
        List<Integer> i = value.stream().map(Utils.Bool::ToValue).collect(Collectors.toList());
        Tags.SetIntegerList(Main.plugin, item, key, i);
    }

    /**
     * Gets a list of booleans from persistent data using integer fallback for legacy compatibility.
     * @param item item to read
     * @param key key name
     * @return stored list or an empty list
     */
    public static List<Boolean> getBooleanList(ItemStack item, String key) {
        List<Integer> value = Tags.GetIntegerList(Main.plugin, item, key);
        return value == null ? new ArrayList<>() : value.stream().map(Utils.Bool::FromValue).collect(Collectors.toList());
    }

    // ===== UUID =====
  /**
   * Stores a UUID value as string.
   *
   * @param item item to modify
   * @param key key name
   * @param uuid uuid to store, or {@code null} to remove key
   */
	public static void setUUID(ItemStack item, String key, UUID uuid) {
    	if(uuid == null) {
    		remove(item, key);
    		return;
    	}
		Tags.SetString(Main.plugin, item, key, uuid.toString());
	}
	
  /**
   * Gets a UUID value.
   *
   * @param item item to read
   * @param key key name
   * @return stored uuid or {@code null}
   */
	public static UUID getUUID(ItemStack item, String key) {
	    String value = Tags.GetString(Main.plugin, item, key);
	    if (value == null || value.equalsIgnoreCase("null")) {
	        return null;
	    }
	    return UUID.fromString(value);
	}
	
	
	
  /**
   * Converts a boolean value to a byte representation.
   *
   * @param bool boolean value
   * @return {@code 1} for true, {@code 0} for false
   */
	public static byte convertBoolean(Boolean bool) {
		if(bool) return (byte) 1;
		else return (byte) 0;
	}
}
