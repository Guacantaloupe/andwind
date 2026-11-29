package android.util;

import java.util.HashMap;

public class ArrayMap<K, V> extends HashMap<K, V> {
    public ArrayMap() {}
    public ArrayMap(int capacity) {}
    public ArrayMap(ArrayMap<K, V> map) { super(map); }
}
