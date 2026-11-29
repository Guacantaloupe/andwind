package android.util;

import java.util.HashSet;

public class ArraySet<E> extends HashSet<E> {
    public ArraySet() {}
    public ArraySet(int capacity) {}
    public ArraySet(ArraySet<E> set) { super(set); }
    public E valueAt(int index) { return new java.util.ArrayList<>(this).get(index); }
    public int indexOf(Object key) { return new java.util.ArrayList<>(this).indexOf(key); }
    public void append(E value) { add(value); }
}
