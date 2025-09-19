package cache;

/**
 * Basic cache interface with common operations.
 */
public interface Cache<K, V> {
    V get(K key); // return null if not present
    void put(K key, V value);
    boolean containsKey(K key);
    int size = 0;

    int size();

    void clear();

    default V getOrDefault(K key, V defaultValue) {
        V v = get(key);
        return v != null ? v : defaultValue;
    }
}
