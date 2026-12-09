import lru.LRUCache;

import java.util.Objects;

public class App {
    private static void checkEquals(
            String description,
            Object expected,
            Object actual) {

        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                description +
                " | Expected: " + expected +
                ", Actual: " + actual
            );
        }

        System.out.println("PASS: " + description);
    }

    private static void check(
            String description,
            boolean condition) {

        if (!condition) {
            throw new AssertionError(description);
        }

        System.out.println("PASS: " + description);
    }

    public static void main(String[] args) throws InterruptedException {

        // ==========================================
        // TEST 1: Basic insertion and retrieval
        // ==========================================

        System.out.println("\n--- TEST 1: Basic Operations ---");

        LRUCache<String, Integer> cache =
            new LRUCache<>(2);

        cache.put("A", 100, 10_000);
        cache.put("B", 200, 10_000);

        checkEquals("Get A", 100, cache.get("A"));
        checkEquals("Get B", 200, cache.get("B"));
        checkEquals("Cache size", 2, cache.size());


        // ==========================================
        // TEST 2: LRU eviction
        // ==========================================

        System.out.println("\n--- TEST 2: LRU Eviction ---");

        LRUCache<String, Integer> lruCache =
            new LRUCache<>(2);

        lruCache.put("A", 100, 10_000);
        lruCache.put("B", 200, 10_000);

        // A becomes MRU
        lruCache.get("A");

        // Cache is full. B should be evicted.
        lruCache.put("C", 300, 10_000);

        checkEquals("A should still exist", 100, lruCache.get("A"));
        checkEquals("B should be evicted", null, lruCache.get("B"));
        checkEquals("C should exist", 300, lruCache.get("C"));
        checkEquals("Cache size should remain 2", 2, lruCache.size());


        // ==========================================
        // TEST 3: TTL expiration
        // ==========================================

        System.out.println("\n--- TEST 3: TTL Expiration ---");

        LRUCache<String, Integer> ttlCache =
            new LRUCache<>(2);

        ttlCache.put("X", 500, 200);

        checkEquals("X exists before expiration", 500, ttlCache.get("X"));

        Thread.sleep(300);

        checkEquals("X should expire", null, ttlCache.get("X"));
        checkEquals("Cache should be empty", 0, ttlCache.size());


        // ==========================================
        // TEST 4: Updating an entry resets TTL
        // ==========================================

        System.out.println("\n--- TEST 4: TTL Reset on Update ---");

        LRUCache<String, Integer> updateCache =
            new LRUCache<>(2);

        updateCache.put("A", 100, 200);

        Thread.sleep(100);

        // Updates value and resets TTL to 1000ms
        updateCache.put("A", 200, 1_000);

        // Original expiration deadline has passed
        Thread.sleep(200);

        checkEquals(
            "Updated A should survive its original expiry",
            200,
            updateCache.get("A")
        );

        checkEquals("Updated A should remain in cache", 1, updateCache.size());


        // ==========================================
        // TEST 5: Stale expiration record validation
        // ==========================================

        System.out.println("\n--- TEST 5: Stale Expiration Records ---");

        LRUCache<String, Integer> staleCache =
            new LRUCache<>(2);

        staleCache.put("A", 100, 200);

        Thread.sleep(100);

        // Same node, new version and expiration
        staleCache.put("A", 200, 1_000);

        Thread.sleep(200);

        // Old expiration record should not delete A
        checkEquals("Stale record must be ignored", 200, staleCache.get("A"));

        // Force heap cleanup
        checkEquals("A should still exist after cleanup", 1, staleCache.size());


        // ==========================================
        // TEST 6: Delete and reinsert same key
        // ==========================================

        System.out.println("\n--- TEST 6: Delete and Reinsert ---");

        LRUCache<String, Integer> reinsertionCache =
            new LRUCache<>(2);

        reinsertionCache.put("A", 100, 200);

        // Delete original Node
        reinsertionCache.remove("A");

        // Insert same key with a new Node
        reinsertionCache.put("A", 200, 1_000);

        // Old Node's expiration has passed
        Thread.sleep(300);

        // Old expiration record must not delete new Node
        checkEquals("Reinserted A should survive", 200, reinsertionCache.get("A"));

        // Process stale expiration record
        checkEquals("New A should remain after cleanup", 1, reinsertionCache.size());


        // ==========================================
        // TEST 7: Cleanup before LRU eviction
        // ==========================================

        System.out.println("\n--- TEST 7: Expiration Before LRU Eviction ---");

        LRUCache<String, Integer> cleanupCache =
            new LRUCache<>(2);

        cleanupCache.put("A", 100, 200);
        cleanupCache.put("B", 200, 10_000);

        Thread.sleep(300);

        // A has expired. It should be cleaned up before eviction.
        cleanupCache.put("C", 300, 10_000);

        checkEquals("Expired A should be absent", null, cleanupCache.get("A"));
        checkEquals("B should not be evicted", 200, cleanupCache.get("B"));
        checkEquals("C should be inserted", 300, cleanupCache.get("C"));
        checkEquals("Cache should have two live entries", 2, cleanupCache.size());


        // ==========================================
        // ALL TESTS COMPLETED
        // ==========================================

        System.out.println("\n================================");
        System.out.println(" ALL TESTS PASSED SUCCESSFULLY!");
        System.out.println("================================");
    }
}

/*
1. The LRU cache should support the following operations:
2. put(key, value): Insert a key-value pair into the cache. If the cache is at capacity, remove the least recently used item before inserting the new item.
3. get(key): Get the value associated with the given key. If the key exists in the cache, move it to the front of the cache (most recently used) and return its value. If the key does not exist, return -1.
4. The cache should have a fixed capacity, specified during initialization.
5. The cache should be thread-safe, allowing concurrent access from multiple threads.
6. The cache should be efficient in terms of time complexity for both put and get operations, ideally O(1).
*/