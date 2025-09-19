package LFU;

/**
 * CacheEntry represents a single entry in the LFU (Least Frequently Used) cache.
 * Each entry maintains a key-value pair along with a frequency counter that tracks
 * how often the entry has been accessed.
 *
 * @param <K> The type of the key
 * @param <V> The type of the value
 */
public class CacheEntry<K, V> {
    // The key associated with this cache entry
    private K key;
    // The value stored in this cache entry
    private V value;
    // Number of times this entry has been accessed
    private int frequency;

    /**
     * Creates a new cache entry with the given key and value.
     * Initial frequency is set to 1 for new entries.
     *
     * @param key The key for this cache entry
     * @param value The value to be stored
     */
    public CacheEntry(K key, V value) {
        this.key = key;
        this.value = value;
        this.frequency = 1; // Initial frequency is 1 for new entries
    }

    /**
     * Returns the key associated with this cache entry.
     * @return The key
     */
    public K getKey() {
        return key;
    }

    /**
     * Returns the value stored in this cache entry.
     * @return The stored value
     */
    public V getValue() {
        return value;
    }

    /**
     * Updates the value stored in this cache entry.
     * @param value The new value to store
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Returns the access frequency of this cache entry.
     * @return The number of times this entry has been accessed
     */
    public int getFrequency() {
        return frequency;
    }

    /**
     * Increments the access frequency of this cache entry.
     * Called whenever the entry is accessed via get or updated via put.
     */
    public void incrementFrequency() {
        this.frequency++;
    }
}
