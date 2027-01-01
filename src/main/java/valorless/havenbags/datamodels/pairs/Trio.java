package valorless.havenbags.datamodels.pairs;

/**
 * Generic three-value container.
 *
 * @param <K> key type
 * @param <V> value type
 * @param <E> extra type
 */
public class Trio<K, V, E> {

    private K key;
    private V value;
    private E extra;

    /** Creates an empty trio. */
    public Trio() {}

    /**
     * Creates a trio with initial values.
     *
     * @param key key value
     * @param value value value
     * @param extra extra value
     */
    public Trio(K key, V value, E extra) {
        this.key = key;
        this.value = value;
        this.extra = extra;
    }

    /** @return key value */
    public K getKey() {
        return key;
    }

    /**
     * Sets the key value.
     *
     * @param key new key
     */
    public void setKey(K key) {
        this.key = key;
    }

    /** @return value value */
    public V getValue() {
        return value;
    }

    /**
     * Sets the value value.
     *
     * @param value new value
     */
    public void setValue(V value) {
        this.value = value;
    }

    /** @return extra value */
    public E getExtra() {
        return extra;
    }

    /**
     * Sets the extra value.
     *
     * @param extra new extra value
     */
    public void setExtra(E extra) {
        this.extra = extra;
    }

    @Override
    public String toString() {
        return "Trio{" + "key=" + key + ", value=" + value + ", extra=" + extra + '}';
    }
}
