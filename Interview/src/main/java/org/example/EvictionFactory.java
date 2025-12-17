package org.example;

public class EvictionFactory {
    public static Evictor getEvictor(EvictionStrategy evictionStrategy, int capacity) {
        if (EvictionStrategy.LRU.equals(evictionStrategy)) {
            return LRUEvictor.builder().capacity(capacity).build();
        }
        throw new RuntimeException("Invalid eviction strategy");
    }

}
