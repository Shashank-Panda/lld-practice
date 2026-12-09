package dll.node;

public class Node<K, V> {
    public final K key;
    public V value;

    public long expiresAtNanos;
    public long version = 0;

    public Node<K, V> prev;
    public Node<K, V> next;

    public Node(K key, V value, long expiresAtNanos) {
        this.key = key;
        this.value = value;
        this.expiresAtNanos = expiresAtNanos;
    }
}
