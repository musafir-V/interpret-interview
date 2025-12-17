package org.example;

public interface Evictor<K, V> {
    void handleGet(K key);
    void handleSet(K key, V value);
    void remove(K key);
}
