package android.util;

public class TypedValue {
    public static final int TYPE_NULL = 0x00;
    public static final int TYPE_REFERENCE = 0x01;
    public static final int TYPE_ATTRIBUTE = 0x02;
    public static final int TYPE_STRING = 0x03;
    public static final int TYPE_FLOAT = 0x04;
    public static final int TYPE_DIMENSION = 0x05;
    public static final int TYPE_FRACTION = 0x06;
    public static final int TYPE_INT_DEC = 0x10;
    public static final int TYPE_INT_HEX = 0x11;
    public static final int TYPE_INT_BOOLEAN = 0x12;
    public static final int TYPE_FIRST_COLOR_INT = 0x1c;
    public static final int TYPE_LAST_COLOR_INT = 0x1f;

    public int type;
    public int data;
    public int resourceId;
    public CharSequence string;

    public TypedValue() {}

    public float getFloat() { return Float.intBitsToFloat(data); }
    public static float complexToFloat(int complex) { return (complex & 0xFFFFFF00) * 0.00390625f; }
    public static float complexToDimension(int data, DisplayMetrics metrics) { return complexToFloat(data); }
    public static int complexToDimensionPixelSize(int data, DisplayMetrics metrics) { return (int) (complexToFloat(data) + 0.5f); }
}
