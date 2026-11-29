package android.util;

import java.util.LinkedHashMap;

public class LruCache<K, V> {
    private final LinkedHashMap<K, V> map = new LinkedHashMap<>(0, 0.75f, true);
    private final int maxSize;
    public LruCache(int maxSize) { this.maxSize = maxSize; }
    public V get(K key) { return map.get(key); }
    public V put(K key, V value) { return map.put(key, value); }
    public V remove(K key) { return map.remove(key); }
    public void evictAll() { map.clear(); }
    public int size() { return map.size(); }
    public int maxSize() { return maxSize; }
    public int hitCount() { return 0; }
    public int missCount() { return 0; }
    public int createCount() { return 0; }
    public int putCount() { return 0; }
    public int evictionCount() { return 0; }
    protected int sizeOf(K key, V value) { return 1; }
    protected void entryRemoved(boolean evicted, K key, V oldValue, V newValue) {}
    protected V create(K key) { return null; }
}
