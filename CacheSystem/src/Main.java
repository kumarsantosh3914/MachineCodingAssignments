import LRU.LRUCache;
import cache.EvicationPolicy;
import cache.PolicySwitchingCache;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
//        LRUCache<Integer, Character> cache = new LRUCache<>(2);
//        cache.put(1, 'A');
//        cache.put(2, 'B');
//
//        System.out.println("Cache: " + cache);
//        // Access key 1
//        System.out.println("Get key 1 " + cache.get(1));
//        System.out.println("Get key 2 " + cache.put(3, 'C'));
//
//        System.out.println("Cache: " + cache);
//
//        System.out.println("Access key 2 " + cache.get(2));
        PolicySwitchingCache<Integer, Character> cache = new PolicySwitchingCache<>(2, EvicationPolicy.LRU);
        cache.put(1, 'A');
        cache.put(2, 'B');
        System.out.println("LRU cache: " + cache);
        System.out.println("get(1) = " + cache.get(1));
        cache.put(3, 'C'); // evicts 2 under LRU
        System.out.println("LRU after put(3): " + cache);
        System.out.println("contains 2? " + cache.containsKey(2));

        cache.switchPolicy(EvicationPolicy.LFU);
        System.out.println("Switched to LFU: " + cache);
        cache.get(1); // increase frequency of 1
        cache.put(4, 'D'); // should evict least-frequent
        System.out.println("LFU after accesses and put(4): " + cache);
    }
}