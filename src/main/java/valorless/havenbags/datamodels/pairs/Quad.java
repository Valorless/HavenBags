package valorless.havenbags.datamodels.pairs;

public class Quad<K, V, A, B> {

    private K key;
    private V value;
    private A a;
    private B b;

    public Quad() {}

    public Quad(K key, V value, A a, B b) {
        this.key = key;
        this.value = value;
        this.a = a;
        this.b = b;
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

    public A getA() {
        return a;
    }

    public void setA(A a) {
        this.a = a;
    }

    public B getB() {
        return b;
    }

    public void setB(B b) {
        this.b = b;
    }

    @Override
    public String toString() {
        return "Quad{" + "key=" + key + ", value=" + value + ", a=" + a + ", b=" + b + '}';
    }
}
