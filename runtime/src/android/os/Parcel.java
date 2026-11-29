package android.os;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Parcel {
    private final List<Object> data = new ArrayList<>();
    private int pos;

    public Parcel() {}

    public static Parcel obtain() {
        return new Parcel();
    }

    public void recycle() {
        data.clear();
        pos = 0;
    }

    public int dataSize() {
        return data.size();
    }

    public void writeInt(int v) { data.add(v); }
    public void writeLong(long v) { data.add(v); }
    public void writeFloat(float v) { data.add(v); }
    public void writeDouble(double v) { data.add(v); }
    public void writeString(String v) { data.add(v); }
    public void writeBoolean(boolean v) { data.add(v); }
    public void writeByte(byte v) { data.add(v); }
    public void writeSerializable(Serializable v) { data.add(v); }
    public void writeBundle(Bundle v) { data.add(v); }
    public void writeParcelable(Parcelable v, int flags) { data.add(v); }
    public void writeMap(Map v) { data.add(new HashMap(v)); }
    public void writeList(List v) { data.add(new ArrayList(v)); }
    public void writeValue(Object v) { data.add(v); }
    public void writeStrongBinder(IBinder b) { data.add(b); }

    private Object next() {
        if (pos >= data.size()) {
            return null;
        }
        return data.get(pos++);
    }

    public int readInt() { Object v = next(); return v instanceof Number ? ((Number) v).intValue() : 0; }
    public long readLong() { Object v = next(); return v instanceof Number ? ((Number) v).longValue() : 0; }
    public float readFloat() { Object v = next(); return v instanceof Number ? ((Number) v).floatValue() : 0; }
    public double readDouble() { Object v = next(); return v instanceof Number ? ((Number) v).doubleValue() : 0; }
    public String readString() { Object v = next(); return v == null ? null : v.toString(); }
    public boolean readBoolean() { Object v = next(); return v instanceof Boolean && (Boolean) v; }
    public byte readByte() { Object v = next(); return v instanceof Number ? ((Number) v).byteValue() : 0; }
    public Serializable readSerializable() { Object v = next(); return v instanceof Serializable ? (Serializable) v : null; }
    public Bundle readBundle() { Object v = next(); return v instanceof Bundle ? (Bundle) v : null; }
    public Bundle readBundle(ClassLoader loader) { return readBundle(); }
    public Parcelable readParcelable(ClassLoader loader) { Object v = next(); return v instanceof Parcelable ? (Parcelable) v : null; }
    public HashMap readHashMap(ClassLoader loader) { Object v = next(); return v instanceof HashMap ? (HashMap) v : new HashMap(); }
    public ArrayList readArrayList(ClassLoader loader) { Object v = next(); return v instanceof ArrayList ? (ArrayList) v : new ArrayList(); }
    public Object readValue(ClassLoader loader) { return next(); }
    public IBinder readStrongBinder() { Object v = next(); return v instanceof IBinder ? (IBinder) v : null; }

    public int dataPosition() { return pos; }
    public void setDataPosition(int p) { pos = p; }
    public void setDataCapacity(int size) {}
    public void setDataSize(int size) {}
}
