package android.content;

public class Context {
    private android.content.res.Resources mResources;
    private android.content.res.AssetManager mAssets;
    private final java.util.Map<String, SharedPreferences> mPrefs = new java.util.HashMap<>();

    public Context() {}

    public String getPackageName() {
        return andwind.launcher.RuntimeContext.getPackageName();
    }

    public java.io.File getFilesDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getCacheDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getCodeCacheDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getDataDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getObbDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getNoBackupFilesDir() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public java.io.File getExternalFilesDir(String type) {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public Object getSystemService(String name) {
        return andwind.launcher.RuntimeContext.getSystemService(name);
    }

    public String getString(int resId) {
        return getResources().getString(resId);
    }

    public String getString(int resId, Object... formatArgs) {
        return getResources().getString(resId, formatArgs);
    }

    public CharSequence getText(int resId) {
        return getResources().getText(resId);
    }

    public synchronized android.content.res.Resources getResources() {
        if (mResources == null) {
            mResources = android.content.res.Resources.getSystem();
        }
        return mResources;
    }

    public synchronized android.content.res.AssetManager getAssets() {
        if (mAssets == null) {
            mAssets = new android.content.res.AssetManager();
        }
        return mAssets;
    }

    public synchronized SharedPreferences getSharedPreferences(String name, int mode) {
        return mPrefs.computeIfAbsent(name, k -> new MemorySharedPreferences());
    }

    public SharedPreferences getSharedPreferences(java.io.File file, int mode) {
        return getSharedPreferences(file.getName(), mode);
    }

    public android.content.ContentResolver getContentResolver() {
        return new android.content.ContentResolver(this) {};
    }

    public ClassLoader getClassLoader() {
        return Context.class.getClassLoader();
    }

    public String getPackageCodePath() {
        return getFilesDir().getAbsolutePath();
    }

    public String getPackageResourcePath() {
        return getFilesDir().getAbsolutePath();
    }

    public android.content.pm.ApplicationInfo getApplicationInfo() {
        android.content.pm.ApplicationInfo info = new android.content.pm.ApplicationInfo();
        info.packageName = getPackageName();
        info.dataDir = getFilesDir().getAbsolutePath();
        info.targetSdkVersion = android.os.Build.VERSION.SDK_INT;
        info.minSdkVersion = 29;
        info.versionCode = 1;
        return info;
    }

    public android.content.pm.PackageManager getPackageManager() {
        return new android.content.pm.PackageManager();
    }
}
