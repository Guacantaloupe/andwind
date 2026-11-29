package android.view;

public class Display {
    public Display() {}

    public int getWidth() {
        return andwind.ui.PlatformUI.DISPLAY_WIDTH;
    }

    public int getHeight() {
        return andwind.ui.PlatformUI.DISPLAY_HEIGHT;
    }

    public int getRotation() {
        return 0;
    }

    public float getRefreshRate() {
        return 60.0f;
    }

    public long getAppVsyncOffsetNanos() {
        return 0;
    }

    public void getRealMetrics(android.util.DisplayMetrics outMetrics) {
        outMetrics.widthPixels = getWidth();
        outMetrics.heightPixels = getHeight();
    }

    public void getMetrics(android.util.DisplayMetrics outMetrics) {
        getRealMetrics(outMetrics);
    }

    public void getSize(android.graphics.Point outSize) {
        outSize.x = getWidth();
        outSize.y = getHeight();
    }

    public void getRealSize(android.graphics.Point outSize) {
        getSize(outSize);
    }
}
