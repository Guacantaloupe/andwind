package android.content.res;

import java.util.Locale;

public final class Configuration {
    public int screenWidthDp = 360;
    public int screenHeightDp = 640;
    public int smallestScreenWidthDp = 360;
    public int densityDpi = 240;
    public int orientation = 1;
    public int screenLayout = 0x11;
    public int uiMode = 0x11;
    public Locale locale = Locale.getDefault();

    public Configuration() {}
}
