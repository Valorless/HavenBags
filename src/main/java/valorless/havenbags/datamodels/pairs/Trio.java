package valorless.havenbags.datamodels.pairs;

public class Trio<K, V, E> {

    private K key;
    private V value;
    private E extra;

    public Trio() {}

    public Trio(K key, V value, E extra) {
        this.key = key;
        this.value = value;
        this.extra = extra;
    }

    public K getKey() {
        return key;
    }

    public void setKey(K key) {
        this.key = key;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
    }

    public E getExtra() {
        return extra;
    }

    public void setExtra(E extra) {
        this.extra = extra;
    }

    @Override
    public String toString() {
        return "Trio{" + "key=" + key + ", value=" + value + ", extra=" + extra + '}';
    }
}
