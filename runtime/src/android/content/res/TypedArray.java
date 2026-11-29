package android.content.res;

public class TypedArray {
    TypedArray() {}
    public int getInt(int index, int defValue) { return defValue; }
    public float getFloat(int index, float defValue) { return defValue; }
    public boolean getBoolean(int index, boolean defValue) { return defValue; }
    public int getColor(int index, int defValue) { return defValue; }
    public String getString(int index) { return null; }
    public CharSequence getText(int index) { return null; }
    public int getDimensionPixelSize(int index, int defValue) { return defValue; }
    public int getDimensionPixelOffset(int index, int defValue) { return defValue; }
    public float getDimension(int index, float defValue) { return defValue; }
    public int getResourceId(int index, int defValue) { return defValue; }
    public int length() { return 0; }
    public int getIndexCount() { return 0; }
    public int getIndex(int at) { return 0; }
    public boolean hasValue(int index) { return false; }
    public boolean getValue(int index, android.util.TypedValue outValue) { return false; }
    public void recycle() {}
}
