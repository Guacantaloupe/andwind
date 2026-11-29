package android.os;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class BaseBundle {
    protected final Map<String, Object> map = new HashMap<>();

    public BaseBundle() {}

    public BaseBundle(Bundle b) {
        if (b != null) {
            map.putAll(b.map);
        }
    }

    public BaseBundle(int capacity) {}

    public void putAll(Bundle bundle) {
        if (bundle != null) {
            map.putAll(bundle.map);
        }
    }

    public void putBoolean(String key, boolean value) { map.put(key, value); }
    public void putByte(String key, byte value) { map.put(key, value); }
    public void putChar(String key, char value) { map.put(key, value); }
    public void putShort(String key, short value) { map.put(key, value); }
    public void putInt(String key, int value) { map.put(key, value); }
    public void putLong(String key, long value) { map.put(key, value); }
    public void putFloat(String key, float value) { map.put(key, value); }
    public void putDouble(String key, double value) { map.put(key, value); }
    public void putString(String key, String value) { map.put(key, value); }
    public void putCharSequence(String key, CharSequence value) { map.put(key, value); }
    public void putSerializable(String key, Serializable value) { map.put(key, value); }
    public void putBundle(String key, Bundle value) { map.put(key, value); }
    public void putParcelable(String key, Parcelable value) { map.put(key, value); }
    public void putBooleanArray(String key, boolean[] value) { map.put(key, value); }
    public void putByteArray(String key, byte[] value) { map.put(key, value); }
    public void putCharArray(String key, char[] value) { map.put(key, value); }
    public void putShortArray(String key, short[] value) { map.put(key, value); }
    public void putIntArray(String key, int[] value) { map.put(key, value); }
    public void putLongArray(String key, long[] value) { map.put(key, value); }
    public void putFloatArray(String key, float[] value) { map.put(key, value); }
    public void putDoubleArray(String key, double[] value) { map.put(key, value); }
    public void putStringArray(String key, String[] value) { map.put(key, value); }
    public void putCharSequenceArray(String key, CharSequence[] value) { map.put(key, value); }
    public void putStringArrayList(String key, java.util.ArrayList<String> value) { map.put(key, value); }
    public void putIntegerArrayList(String key, java.util.ArrayList<Integer> value) { map.put(key, value); }
    public void putParcelableArrayList(String key, java.util.ArrayList<? extends Parcelable> value) { map.put(key, value); }

    public boolean getBoolean(String key) { Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : false; }
    public boolean getBoolean(String key, boolean def) { Object v = map.get(key); return v instanceof Boolean ? (Boolean) v : def; }
    public byte getByte(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).byteValue() : 0; }
    public byte getByte(String key, byte def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).byteValue() : def; }
    public char getChar(String key) { Object v = map.get(key); return v instanceof Character ? (Character) v : 0; }
    public char getChar(String key, char def) { Object v = map.get(key); return v instanceof Character ? (Character) v : def; }
    public short getShort(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).shortValue() : 0; }
    public short getShort(String key, short def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).shortValue() : def; }
    public int getInt(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).intValue() : 0; }
    public int getInt(String key, int def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).intValue() : def; }
    public long getLong(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).longValue() : 0; }
    public long getLong(String key, long def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).longValue() : def; }
    public float getFloat(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).floatValue() : 0; }
    public float getFloat(String key, float def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).floatValue() : def; }
    public double getDouble(String key) { Object v = map.get(key); return v instanceof Number ? ((Number) v).doubleValue() : 0; }
    public double getDouble(String key, double def) { Object v = map.get(key); return v instanceof Number ? ((Number) v).doubleValue() : def; }
    public String getString(String key) { Object v = map.get(key); return v == null ? null : v.toString(); }
    public String getString(String key, String def) { Object v = map.get(key); return v == null ? def : v.toString(); }
    public CharSequence getCharSequence(String key) { Object v = map.get(key); return v instanceof CharSequence ? (CharSequence) v : null; }
    public CharSequence getCharSequence(String key, CharSequence def) { Object v = map.get(key); return v instanceof CharSequence ? (CharSequence) v : def; }
    public Serializable getSerializable(String key) { Object v = map.get(key); return v instanceof Serializable ? (Serializable) v : null; }
    public Bundle getBundle(String key) { Object v = map.get(key); return v instanceof Bundle ? (Bundle) v : null; }
    public Parcelable getParcelable(String key) { Object v = map.get(key); return v instanceof Parcelable ? (Parcelable) v : null; }
    public boolean[] getBooleanArray(String key) { Object v = map.get(key); return v instanceof boolean[] ? (boolean[]) v : null; }
    public byte[] getByteArray(String key) { Object v = map.get(key); return v instanceof byte[] ? (byte[]) v : null; }
    public char[] getCharArray(String key) { Object v = map.get(key); return v instanceof char[] ? (char[]) v : null; }
    public short[] getShortArray(String key) { Object v = map.get(key); return v instanceof short[] ? (short[]) v : null; }
    public int[] getIntArray(String key) { Object v = map.get(key); return v instanceof int[] ? (int[]) v : null; }
    public long[] getLongArray(String key) { Object v = map.get(key); return v instanceof long[] ? (long[]) v : null; }
    public float[] getFloatArray(String key) { Object v = map.get(key); return v instanceof float[] ? (float[]) v : null; }
    public double[] getDoubleArray(String key) { Object v = map.get(key); return v instanceof double[] ? (double[]) v : null; }
    public String[] getStringArray(String key) { Object v = map.get(key); return v instanceof String[] ? (String[]) v : null; }
    public CharSequence[] getCharSequenceArray(String key) { Object v = map.get(key); return v instanceof CharSequence[] ? (CharSequence[]) v : null; }
    @SuppressWarnings("unchecked")
    public java.util.ArrayList<String> getStringArrayList(String key) { Object v = map.get(key); return v instanceof java.util.ArrayList ? (java.util.ArrayList<String>) v : null; }
    @SuppressWarnings("unchecked")
    public java.util.ArrayList<Integer> getIntegerArrayList(String key) { Object v = map.get(key); return v instanceof java.util.ArrayList ? (java.util.ArrayList<Integer>) v : null; }
    @SuppressWarnings("unchecked")
    public <T extends Parcelable> java.util.ArrayList<T> getParcelableArrayList(String key) { Object v = map.get(key); return v instanceof java.util.ArrayList ? (java.util.ArrayList<T>) v : null; }

    public boolean containsKey(String key) { return map.containsKey(key); }
    public void remove(String key) { map.remove(key); }
    public int size() { return map.size(); }
    public boolean isEmpty() { return map.isEmpty(); }
    public Set<String> keySet() { return map.keySet(); }
    public void clear() { map.clear(); }

}
