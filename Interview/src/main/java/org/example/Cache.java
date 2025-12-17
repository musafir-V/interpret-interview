package org.example;

import java.util.HashMap;

public class Cache<K, V> {
    private HashMap<K, V> map = new HashMap<>();
    private int capacity;
    private Evictor evictionStrategy;

    Cache(int capacity, EvictionStrategy e) {
        this.capacity = capacity;
        this.evictionStrategy = EvictionFactory.getEvictor(e, capacity);
    }

    public V get(K key) {
        if (!map.containsKey(key)) {
            return null;
        }
        this.evictionStrategy.handleGet(key);
        return this.map.get(key);
    }

    public void set(K key, V value) {
        map.put(key, value);
        this.evictionStrategy.handleSet(key, value);
    }

    public void remove(K key) {
        map.remove(key);
        this.evictionStrategy.remove(key);
        return;
    }

}
