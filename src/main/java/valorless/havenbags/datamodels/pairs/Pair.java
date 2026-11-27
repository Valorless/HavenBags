package valorless.havenbags.datamodels.pairs;

public class Pair<K, V> {

    private K key;
    private V value;

    public Pair() {}

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public void setKey(K key) { this.key = key; }

    public V getValue() {
        return value;
    }

    public void setValue(V value) { this.value = value; }

    @Override
    public String toString() {
        return "Pair{" + "key=" + key + ", value=" + value + '}';
    }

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
