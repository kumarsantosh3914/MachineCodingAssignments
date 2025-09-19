package LFU;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * FrequencyList manages the frequency-based organization of cache entries in the LFU cache.
 * It maintains a mapping of frequencies to sets of cache entries with that frequency.
 * This allows efficient tracking and eviction of least frequently used entries.
 *
 * @param <K> The type of keys in the cache entries
 * @param <V> The type of values in the cache entries
 */
public class FrequencyList<K, V> {
    // Maps frequency counts to sets of cache entries with that frequency
    // LinkedHashSet maintains insertion order which is important for LFU eviction
    private final Map<Integer, LinkedHashSet<CacheEntry<K, V>>> frequencyMap;
    
    // Tracks the minimum frequency across all entries for efficient LFU eviction
    private int minFrequency;

    /**
     * Creates a new FrequencyList instance.
     * Initializes with empty frequency map and minimum frequency of 1.
     */
    public FrequencyList() {
        this.frequencyMap = new HashMap<>();
        this.minFrequency = 1; // Start with minimum frequency of 1
    }

    /**
     * Adds a cache entry to the frequency list.
     * The entry is added to the set corresponding to its current frequency.
     * If no set exists for that frequency, a new one is created.
     *
     * @param entry The cache entry to add
     */
    public void addEntry(CacheEntry<K, V> entry) {
        int frequency = entry.getFrequency();
        frequencyMap.computeIfAbsent(frequency, k -> new LinkedHashSet<>()).add(entry);
    }

    /**
     * Removes a cache entry from the frequency list.
     * If the frequency set becomes empty after removal, it is removed from the map.
     * Updates minFrequency if necessary.
     *
     * @param entry The cache entry to remove
     */
    public void removeEntry(CacheEntry<K, V> entry) {
        int frequency = entry.getFrequency();
        LinkedHashSet<CacheEntry<K, V>> entries = frequencyMap.get(frequency);
        entries.remove(entry);

        // If this frequency bucket becomes empty after removal
        if(entries.isEmpty()) {
            frequencyMap.remove(frequency);
            // If we removed the minimum frequency bucket, increment minFrequency
            if(minFrequency == frequency) {
                minFrequency++; // Move to next frequency level
            }
        }
    }

    /**
     * Finds and removes the least frequently used entry.
     * Returns the entry with the lowest frequency that was added earliest.
     *
     * @return The least frequently used cache entry
     */
    public CacheEntry<K, V> evictLFUEntry() {
        LinkedHashSet<CacheEntry<K, V>> minFreqEntries = frequencyMap.get(minFrequency);
        CacheEntry<K, V> lfuEntry = minFreqEntries.getFirst(); // Get the oldest entry of min frequency
        removeEntry(lfuEntry);
        return lfuEntry;
    }

    /**
     * Returns the current minimum frequency across all entries.
     *
     * @return The minimum frequency
     */
    public int getMinFrequency() {
        return minFrequency;
    }
}
