package org.example;

import lombok.Builder;
import java.util.HashMap;
import java.util.Map;

@Builder
public class LRUEvictor<K, V> implements Evictor {
    private int capacity;
    private Map<K, Integer> keyToTimestamp;
    private Map<Integer, K> timestampToKey;
    private int currentTime;
    private Cache<K, V> cache;

    public LRUEvictor(int capacity) {
        this.capacity = capacity;
        this.keyToTimestamp = new HashMap<>();
        this.timestampToKey = new HashMap<>();
        this.currentTime = 0;
    }

    public void setCache(Cache<K, V> cache) {
        this.cache = cache;
    }

    @Override
    public void handleGet(Object key) {
        K k = (K) key;
        updateAccessTime(k);
    }

    @Override
    public void handleSet(Object key, Object value) {
        K k = (K) key;
        V v = (V) value;

        if (keyToTimestamp.containsKey(k)) {
            updateAccessTime(k);
            return;
        }

        if (keyToTimestamp.size() >= capacity) {
            evictLRU();
        }

        updateAccessTime(k);
    }

    @Override
    public void remove(Object key) {
        K k = (K) key;
        Integer timestamp = keyToTimestamp.remove(k);
        if (timestamp != null) {
            timestampToKey.remove(timestamp);
        }
    }

    private void updateAccessTime(K key) {
        Integer oldTimestamp = keyToTimestamp.get(key);
        if (oldTimestamp != null) {
            timestampToKey.remove(oldTimestamp);
        }

        currentTime++;
        keyToTimestamp.put(key, currentTime);
        timestampToKey.put(currentTime, key);
    }

    private void evictLRU() {
        if (timestampToKey.isEmpty()) {
            return;
        }

        Integer minTimestamp = timestampToKey.keySet().iterator().next();
        for (Integer timestamp : timestampToKey.keySet()) {
            if (timestamp < minTimestamp) {
                minTimestamp = timestamp;
            }
        }

        K lruKey = timestampToKey.get(minTimestamp);
        keyToTimestamp.remove(lruKey);
        timestampToKey.remove(minTimestamp);

        if (cache != null) {
            cache.remove(lruKey);
        }
    }
}