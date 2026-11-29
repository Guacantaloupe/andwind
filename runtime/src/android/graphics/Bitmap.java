package android.graphics;

public final class Bitmap {
    public enum Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, HARDWARE, RGBA_F16 }
    private final int w, h;
    private Bitmap(int w, int h) { this.w=w; this.h=h; }
    public static Bitmap createBitmap(int width, int height, Config config) { return new Bitmap(width, height); }
    public int getWidth() { return w; }
    public int getHeight() { return h; }
    public static Bitmap createBitmap(Bitmap src) { return src; }
    public static Bitmap createBitmap(Bitmap src, int x, int y, int width, int height) { return new Bitmap(width, height); }
    public static Bitmap createBitmap(Bitmap src, int x, int y, int width, int height, Matrix m, boolean filter) { return new Bitmap(width, height); }
    public static Bitmap createScaledBitmap(Bitmap src, int dstWidth, int dstHeight, boolean filter) { return new Bitmap(dstWidth, dstHeight); }
    public void recycle() {}
    public boolean isRecycled() { return false; }
    public int getByteCount() { return w * h * 4; }
}
