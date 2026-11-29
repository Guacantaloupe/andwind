package android.util;

public final class DisplayMetrics {
    public static final int DENSITY_DEFAULT = 160;
    public static final int DENSITY_LOW = 120;
    public static final int DENSITY_MEDIUM = 160;
    public static final int DENSITY_HIGH = 240;
    public static final int DENSITY_XHIGH = 320;
    public static final int DENSITY_XXHIGH = 480;
    public static final int DENSITY_XXXHIGH = 640;

    public float density;
    public int densityDpi;
    public int heightPixels;
    public float scaledDensity;
    public int widthPixels;
    public float xdpi;
    public float ydpi;

    public DisplayMetrics() {}

    public void setTo(DisplayMetrics o) {
        density = o.density;
        densityDpi = o.densityDpi;
        heightPixels = o.heightPixels;
        scaledDensity = o.scaledDensity;
        widthPixels = o.widthPixels;
        xdpi = o.xdpi;
        ydpi = o.ydpi;
    }
}
