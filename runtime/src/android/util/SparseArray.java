package android.util;

public class SparseArray<E> {
    private final java.util.HashMap<Integer, E> map = new java.util.HashMap<>();
    public SparseArray() {}
    public void put(int key, E value) { map.put(key, value); }
    public E get(int key) { return map.get(key); }
    public E get(int key, E def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public void remove(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new java.util.ArrayList<>(map.keySet()).get(index); }
    public E valueAt(int index) { return new java.util.ArrayList<>(map.values()).get(index); }
    public int indexOfKey(int key) { return new java.util.ArrayList<>(map.keySet()).indexOf(key); }
    public void clear() { map.clear(); }
    public boolean containsKey(int key) { return map.containsKey(key); }
}
