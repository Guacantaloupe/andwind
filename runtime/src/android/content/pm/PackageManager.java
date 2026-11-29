package android.content.pm;

public class PackageManager {
    public PackageManager() {}

    public ApplicationInfo getApplicationInfo(String packageName, int flags) {
        ApplicationInfo info = new ApplicationInfo();
        info.packageName = packageName;
        return info;
    }

    public PackageInfo getPackageInfo(String packageName, int flags) {
        PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.versionCode = 1;
        info.versionName = "1.0";
        return info;
    }

    public int checkPermission(String permName, String pkgName) {
        return 0;
    }

    public boolean hasSystemFeature(String name) {
        return false;
    }

    public static class NameNotFoundException extends android.util.AndroidException {
        public NameNotFoundException() {}
        public NameNotFoundException(String name) { super(name); }
    }
}
