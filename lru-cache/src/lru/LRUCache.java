package lru;

import java.util.Map;
import java.util.PriorityQueue;
import java.util.HashMap;
import java.util.Map;
import java.util.Comparator;

import dll.node.Node;
import dll.DoublyLinkedList;
import lru.ExpiryRecord;

public class LRUCache<K, V> {

    private final int capacity;

    private final Map<K, Node<K, V>> map;

    private final DoublyLinkedList<K, V> list;

    private final PriorityQueue<ExpiryRecord<K, V>> expiryQueue;

    public LRUCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                "Capacity must be positive"
            );
        }

        this.capacity = capacity;
        this.map = new HashMap<>();
        this.list = new DoublyLinkedList<>();

        // Min Heap: earliest expiration at the root
        this.expiryQueue = new PriorityQueue<>(
            (a, b) -> Long.compare(
                a.expiresAtNanos() - b.expiresAtNanos(),
                0L
            )
        );
    }

    // Retrieve an entry
    public V get(K key) {

        Node<K, V> node = map.get(key);

        if (node == null) {
            return null;
        }

        // Never return an expired entry
        if (isExpired(node.expiresAtNanos)) {
            remove(key);
            return null;
        }

        // Successful access makes it MRU
        list.moveToFront(node);

        return node.value;
    }

    // Insert or update an entry
    public void put(K key, V value, long ttlMillis) {

        if (ttlMillis <= 0) {
            throw new IllegalArgumentException(
                "TTL must be positive"
            );
        }

        // Remove expired entries before considering eviction
        purgeExpired();

        long ttlNanos =
            Math.multiplyExact(ttlMillis, 1_000_000L);

        long expiresAt = System.nanoTime() + ttlNanos;

        Node<K, V> existing = map.get(key);

        // Update existing entry
        if (existing != null) {

            existing.value = value;
            existing.expiresAtNanos = expiresAt;

            // Invalidate previous expiration records
            existing.version++;

            list.moveToFront(existing);

            expiryQueue.offer(
                new ExpiryRecord<>(
                    existing,
                    expiresAt,
                    existing.version
                )
            );

            return;
        }

        // Evict LRU if capacity is reached
        if (map.size() >= capacity) {
            evictLRU();
        }

        // New Node starts with version 0
        Node<K, V> node =
            new Node<>(key, value, expiresAt);

        map.put(key, node);

        list.addToFront(node);

        expiryQueue.offer(
            new ExpiryRecord<>(
                node,
                expiresAt,
                node.version
            )
        );
    }

    // Remove a particular entry
    public void remove(K key) {

        Node<K, V> node = map.remove(key);

        if (node == null) {
            return;
        }

        list.remove(node);
    }

    // Evict least recently used entry
    private void evictLRU() {

        Node<K, V> node = list.removeLRU();

        if (node != null) {
            map.remove(node.key);
        }
    }

    // Check whether a deadline has passed
    private boolean isExpired(long expiresAtNanos) {

        return System.nanoTime() - expiresAtNanos >= 0;
    }

    // Remove expired entries using the Min Heap
    private void purgeExpired() {

        while (!expiryQueue.isEmpty()
                && isExpired(
                    expiryQueue.peek().expiresAtNanos()
                )) {

            ExpiryRecord<K, V> record = expiryQueue.poll();

            Node<K, V> currentNode =
                map.get(record.node().key);

            // Entry was removed or the key was reinserted
            if (currentNode != record.node()) {
                continue;
            }

            // Expiration record belongs to an older update
            if (currentNode.version != record.version()) {
                continue;
            }

            remove(currentNode.key);
        }
    }

    // Return the number of live entries
    public int size() {

        purgeExpired();

        return map.size();
    }
}
