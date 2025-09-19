package LFU;

import java.util.HashMap;
import java.util.Map;

/**
 * LFUCache implements a Least Frequently Used (LFU) caching strategy.
 * It evicts the least frequently accessed items first, and among items with the same
 * frequency, it evicts the least recently used item first.
 *
 * The implementation uses a HashMap for O(1) access to cache entries and a FrequencyList
 * to track access frequencies and manage eviction order.
 *
 * @param <K> The type of keys in the cache
 * @param <V> The type of values in the cache
 */
public class LFUCache <K, V> {
    // Maximum number of entries the cache can hold
    private final int capacity;
    // Maps keys to their corresponding cache entries for O(1) access
    private final Map<K, CacheEntry<K, V>> cache;
    // Manages frequency-based organization of cache entries
    private final FrequencyList<K, V> frequencyList;

    /**
     * Creates a new LFU Cache with the specified capacity.
     *
     * @param capacity Maximum number of entries the cache can hold
     */
    public LFUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.frequencyList = new FrequencyList<>();
    }

    /**
     * Retrieves the value associated with the given key if it exists in the cache.
     * Also updates the access frequency of the entry.
     *
     * @param key The key to look up
     * @return The value associated with the key, or null if the key doesn't exist
     */
    public V get(K key) {
        if(!cache.containsKey(key)) {
            return null; // Key not found in cache
        }

        // Update the entry's frequency
        CacheEntry<K, V> entry = cache.get(key);
        frequencyList.removeEntry(entry);
        entry.incrementFrequency();
        frequencyList.addEntry(entry);

        return entry.getValue();
    }

    /**
     * Adds a new key-value pair to the cache or updates the value if the key exists.
     * If the cache is at capacity and a new entry is added, the least frequently used
     * entry is evicted.
     *
     * @param key The key to add or update
     * @param value The value to associate with the key
     */
    public void put(K key, V value) {
        if(capacity == 0) {
            return; // Cache has zero capacity, cannot add entries
        }

        // If key exists, update its value and frequency
        if(cache.containsKey(key)) {
            CacheEntry<K, V> entry = cache.get(key);
            entry.setValue(value);
            get(key); // Reuse get to update frequency
            return;
        }

        // If cache is full, evict least frequently used entry
        if(cache.size() >= capacity) {
            CacheEntry<K, V> lfuEntry = frequencyList.evictLFUEntry();
            cache.remove(lfuEntry.getKey());
        }

        // Add new entry
        CacheEntry<K, V> newEntry = new CacheEntry<>(key, value);
        cache.put(key, newEntry);
        frequencyList.addEntry(newEntry);
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }

    public int size() {
        return cache.size();
    }

    public void clear() {
        cache.clear();
    }

    /**
     * Returns a snapshot view of the current key-value mappings.
     * Note: values are copied into a new map; internal structures remain encapsulated.
     */
    public Map<K, V> toMap() {
        Map<K, V> mp = new HashMap<>();
        for(Map.Entry<K, CacheEntry<K, V>> entry : cache.entrySet()) {
            mp.put(entry.getKey(), entry.getValue().getValue());
        }
        return mp;
    }
}
