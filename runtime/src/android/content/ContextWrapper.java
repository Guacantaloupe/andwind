package android.content;

public class ContextWrapper extends Context {
    private Context mBase;
    private static Context sFallbackBase;
    public ContextWrapper() {}
    public ContextWrapper(Context base) { mBase = base; }
    protected void attachBaseContext(Context base) { mBase = base; }
    public Context getBaseContext() {
        if (mBase != null) {
            return mBase;
        }
        if (sFallbackBase == null) {
            sFallbackBase = new Context();
        }
        return sFallbackBase;
    }
    @Override public String getPackageName() { return getBaseContext().getPackageName(); }
    @Override public java.io.File getFilesDir() { return getBaseContext().getFilesDir(); }
    @Override public java.io.File getCacheDir() { return getBaseContext().getCacheDir(); }
    @Override public java.io.File getDataDir() { return getBaseContext().getDataDir(); }
    @Override public java.io.File getCodeCacheDir() { return getBaseContext().getCodeCacheDir(); }
    @Override public java.io.File getObbDir() { return getBaseContext().getObbDir(); }
    @Override public java.io.File getNoBackupFilesDir() { return getBaseContext().getNoBackupFilesDir(); }
    @Override public java.io.File getExternalFilesDir(String t) { return getBaseContext().getExternalFilesDir(t); }
    @Override public Object getSystemService(String n) { return getBaseContext().getSystemService(n); }
    @Override public synchronized android.content.res.Resources getResources() { return getBaseContext().getResources(); }
    @Override public synchronized android.content.res.AssetManager getAssets() { return getBaseContext().getAssets(); }
    @Override public synchronized SharedPreferences getSharedPreferences(String n, int m) { return getBaseContext().getSharedPreferences(n, m); }
    @Override public ContentResolver getContentResolver() { return getBaseContext().getContentResolver(); }
    @Override public ClassLoader getClassLoader() { return getBaseContext().getClassLoader(); }
    @Override public android.content.pm.ApplicationInfo getApplicationInfo() { return getBaseContext().getApplicationInfo(); }
    @Override public android.content.pm.PackageManager getPackageManager() { return getBaseContext().getPackageManager(); }
    @Override public String getString(int id) { return getBaseContext().getString(id); }
    @Override public String getString(int id, Object... args) { return getBaseContext().getString(id, args); }
    @Override public CharSequence getText(int id) { return getBaseContext().getText(id); }
}
