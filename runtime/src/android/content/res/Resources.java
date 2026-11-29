package android.content.res;

import android.util.Log;

public class Resources {
    private static Resources sInstance;

    public Resources() {}

    public static Resources getSystem() {
        if (sInstance == null) {
            sInstance = new Resources();
        }
        return sInstance;
    }

    public CharSequence getText(int id) {
        String s = andwind.res.ResourceStore.getString(id);
        if (s == null) {
            Log.w("Andwind", "Resources.getText: 未找到字符串 0x" + Integer.toHexString(id));
            return "";
        }
        return s;
    }

    public String getString(int id) {
        return getText(id).toString();
    }

    public String getString(int id, Object... formatArgs) {
        return String.format(getString(id), formatArgs);
    }

    public CharSequence getString(int id, CharSequence def) {
        String s = andwind.res.ResourceStore.getString(id);
        return s == null ? def : s;
    }

    public float getDimension(int id) {
        return 0;
    }

    public int getDimensionPixelSize(int id) {
        return 0;
    }

    public int getColor(int id) {
        return 0;
    }

    public int getColor(int id, android.content.res.Resources.Theme theme) {
        return 0;
    }

    public android.util.DisplayMetrics getDisplayMetrics() {
        android.util.DisplayMetrics m = new android.util.DisplayMetrics();
        m.widthPixels = andwind.ui.PlatformUI.DISPLAY_WIDTH;
        m.heightPixels = andwind.ui.PlatformUI.DISPLAY_HEIGHT;
        m.density = 1.5f;
        m.densityDpi = 240;
        m.scaledDensity = 1.5f;
        m.xdpi = 240;
        m.ydpi = 240;
        return m;
    }

    public android.content.res.AssetManager getAssets() {
        return new AssetManager();
    }

    public android.content.res.Configuration getConfiguration() {
        return new android.content.res.Configuration();
    }

    public int getIdentifier(String name, String defType, String defPackage) {
        return 0;
    }

    public static class Theme {
    }
}
