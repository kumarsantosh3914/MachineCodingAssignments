package cache;

import LFU.LFUCache;
import LRU.LRUCache;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PolicySwitchingCache<K, V> implements Cache<K, V> {

    private interface Internal<K, V> {
        V get(K key);
        void put(K key, V value);
        boolean containsKey(K key);
        int size();
        void clear();
        Iterable<Map.Entry<K, V>> entries(); // for migration
    }

    private static final class LRUAdapter<K, V> implements Internal<K, V> {
        private final LRUCache<K, V> lru;

        LRUAdapter(int capacity) {
            lru = new LRUCache<>(capacity);
        }

        @Override
        public V get(K key) {
            return lru.get(key);
        }

        @Override
        public void put(K key, V value) {
            lru.put(key, value);
        }

        @Override
        public boolean containsKey(K key) {
            return lru.containsKey(key);
        }

        @Override
        public int size() {
            return lru.size();
        }

        @Override
        public void clear() {
            lru.clear();
        }

        @Override
        public Iterable<Map.Entry<K, V>> entries() {
            return lru.entrySet();
        }
    }

    private static final class LFUAdapter<K, V> implements  Internal<K, V> {
        private final LFUCache<K, V> lfu;

        LFUAdapter(int capacity) {
            lfu = new LFUCache<>(capacity);
        }

        @Override
        public V get(K key) {
            return lfu.get(key);
        }

        @Override
        public void put(K key, V value) {
            lfu.put(key, value);
        }

        @Override
        public boolean containsKey(K key) {
            return lfu.containsKey(key);
        }

        @Override
        public int size() {
            return lfu.size();
        }

        @Override
        public void clear() {
            lfu.clear();
        }

        @Override
        public Iterable<Map.Entry<K, V>> entries() {
            List<Map.Entry<K, V>> list = new ArrayList<>();
            for(Map.Entry<K, V> e: lfu.toMap().entrySet()) {
                list.add(new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue()));
            }

            return list;
        }
    }

    private Internal<K, V> delegate;
    private EvicationPolicy policy;
    private final int capacity;

    public PolicySwitchingCache(int capacity, EvicationPolicy policy) {
        if(capacity < 0) {
            throw new IllegalArgumentException("Capacity has to be non-negative");
        }

        if(policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }

        this.capacity = capacity;
        this.policy = policy;
        this.delegate = create(policy, capacity);
    }

    private Internal<K, V> create(EvicationPolicy policy, int capacity) {
        switch (policy) {
            case LRU:
                return new LRUAdapter<>(capacity);
            case LFU:
                return new LFUAdapter<>(capacity);
            default:
                throw new IllegalArgumentException("Policy has to be either LRU or LFU");
        }
    }

    public EvicationPolicy getEvicationPolicy() {
        return policy;
    }

    public void switchPolicy(EvicationPolicy newPolicy) {
        if(newPolicy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }

        if(newPolicy == this.policy) {
            return;
        }

        Internal<K, V> newDelegate = create(newPolicy, capacity);
        for(Map.Entry<K, V> e: delegate.entries()) {
            newDelegate.put(e.getKey(), e.getValue());
        }

        this.delegate = newDelegate;
        this.policy = newPolicy;
    }

    @Override
    public V get(K key) {
        return delegate.get(key);
    }

    @Override
    public void put(K key, V value) {
        delegate.put(key, value);
    }

    @Override
    public boolean containsKey(K key) {
        return delegate.containsKey(key);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public void clear() {
        delegate.clear();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("PolicySwitchingCache{policy=")
                .append(policy).append(", entries=[");
        boolean first = true;
        for (Map.Entry<K, V> e: delegate.entries()) {
            if(!first) {
                sb.append(", ");
            }

            sb.append(e.getKey()).append("=").append(e.getValue());
            first = false;
        }

        sb.append("]}");
        return sb.toString();
    }
}
