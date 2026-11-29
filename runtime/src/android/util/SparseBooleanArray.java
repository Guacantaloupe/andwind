package android.util;

public class SparseBooleanArray {
    private final java.util.HashMap<Integer, Boolean> map = new java.util.HashMap<>();
    public SparseBooleanArray() {}
    public void put(int key, boolean value) { map.put(key, value); }
    public boolean get(int key) { return map.getOrDefault(key, false); }
    public boolean get(int key, boolean def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public void clear() { map.clear(); }
}
