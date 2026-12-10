package valorless.havenbags.datamodels.pairs;

/**
 * Generic two-value container.
 *
 * @param <K> key type
 * @param <V> value type
 */
public class Pair<K, V> {

    private K key;
    private V value;

    /** Creates an empty pair. */
    public Pair() {}

    /**
     * Creates a pair with initial values.
     *
     * @param key key value
     * @param value value value
     */
    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    /**
     * Gets the key value.
     *
     * @return key
     */
    public K getKey() {
        return key;
    }

    /**
     * Sets the key value.
     *
     * @param key new key
     */
    public void setKey(K key) { this.key = key; }

    /**
     * Gets the value value.
     *
     * @return value
     */
    public V getValue() {
        return value;
    }

    /**
     * Sets the value value.
     *
     * @param value new value
     */
    public void setValue(V value) { this.value = value; }

    @Override
    public String toString() {
        return "Pair{" + "key=" + key + ", value=" + value + '}';
    }

    /**
     * Parses a pair from the {@link #toString()} output format.
     *
     * @param input serialized pair text
     * @param <K> key type
     * @param <V> value type
     * @return parsed pair
     */
    public static <K, V> Pair<K, V> fromString(String input){
        if(input == null || !input.startsWith("Pair{") || !input.endsWith("}")){
            throw new IllegalArgumentException("Invalid input string for Pair: " + input);
        }
        String content = input.substring(5, input.length() - 1); // Remove "Pair{" and "}"
        String[] parts = content.split(", value=", 2);
        if(parts.length != 2){
            throw new IllegalArgumentException("Invalid input string for Pair: " + input);
        }
        String keyPart = parts[0].substring(4); // Remove "key="
        String valuePart = parts[1];
        return new Pair<K, V>((K) keyPart, (V) valuePart);
    }
}
