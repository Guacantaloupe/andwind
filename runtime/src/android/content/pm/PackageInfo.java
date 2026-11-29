package android.content.pm;

public class PackageInfo {
    public String packageName;
    public int versionCode;
    public long longVersionCode;
    public String versionName;
    public ApplicationInfo applicationInfo = new ApplicationInfo();

    public PackageInfo() {}
}
