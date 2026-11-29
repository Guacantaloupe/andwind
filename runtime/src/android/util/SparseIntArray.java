package android.util;

public class SparseIntArray {
    private final java.util.HashMap<Integer, Integer> map = new java.util.HashMap<>();
    public SparseIntArray() {}
    public void put(int key, int value) { map.put(key, value); }
    public int get(int key) { return map.getOrDefault(key, 0); }
    public int get(int key, int def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new java.util.ArrayList<>(map.keySet()).get(index); }
    public int valueAt(int index) { return map.get(keyAt(index)); }
    public void clear() { map.clear(); }
}
