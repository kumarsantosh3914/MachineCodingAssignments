package LFU;

/**
 * Driver class to demonstrate the functionality of the LFU Cache implementation.
 */
public class Main {
    public static void main(String[] args) {
        // Create a new LFU cache with capacity of 2
        System.out.println("Creating LFU Cache with capacity 2");
        LFUCache<Integer, Character> cache = new LFUCache<>(2);

        // Put some initial values
        System.out.println("\nPutting initial values:");
        System.out.println("Put (1, \"A\")");
        cache.put(1, 'A');
        System.out.println("Put (2, \"B\")");
        cache.put(2, 'B');

        // Access a value to increase its frequency
        System.out.println("\nAccessing key 1 twice:");
        System.out.println("Get(1) = " + cache.get(1));
        System.out.println("Get(1) = " + cache.get(1));

        // Try to add a new value when cache is full
        // This should evict key 2 as it has been accessed less frequently
        System.out.println("\nPutting new value when cache is full:");
        System.out.println("Put (3, \"C\")");
        cache.put(3, 'C');

        System.out.println("\nAccessing key 1 twice:");
        System.out.println("Get(2) = " + cache.get(2));
    }
}
