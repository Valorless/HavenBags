package valorless.havenbags.datamodels.pairs;

/**
 * Generic four-value container.
 *
 * @param <K> key type
 * @param <V> value type
 * @param <A> third value type
 * @param <B> fourth value type
 */
public class Quad<K, V, A, B> {

    private K key;
    private V value;
    private A a;
    private B b;

    /** Creates an empty quad. */
    public Quad() {}

    /**
     * Creates a quad with initial values.
     *
     * @param key key value
     * @param value value value
     * @param a third value
     * @param b fourth value
     */
    public Quad(K key, V value, A a, B b) {
        this.key = key;
        this.value = value;
        this.a = a;
        this.b = b;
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

    /** @return third value */
    public A getA() {
        return a;
    }

    /**
     * Sets the third value.
     *
     * @param a new third value
     */
    public void setA(A a) {
        this.a = a;
    }

    /** @return fourth value */
    public B getB() {
        return b;
    }

    /**
     * Sets the fourth value.
     *
     * @param b new fourth value
     */
    public void setB(B b) {
        this.b = b;
    }

    @Override
    public String toString() {
        return "Quad{" + "key=" + key + ", value=" + value + ", a=" + a + ", b=" + b + '}';
    }
}
