package org.design.LRUcache;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCacheMap<K, V> {

    private final int MAX_CACHE_SIZE = 100;
    private Map<K, V> cache;

    public LRUCacheMap() {
        this.cache = new LinkedHashMap<>(MAX_CACHE_SIZE * 4 / 3, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > MAX_CACHE_SIZE; // remove eldest if size exceeds limit
            }
        };
    }

    public void put(K key, V value) {
        cache.put(key, value);
    }

    public V get(K key) {
        return cache.getOrDefault(key, null);
    }

    public boolean isEmpty() {
        return cache.isEmpty();
    }

    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }

    public int size() {
        return cache.size();
    }

    public void remove(K key) {
        cache.remove(key);
    }

    public void clear() {
        cache.clear();
    }
}
