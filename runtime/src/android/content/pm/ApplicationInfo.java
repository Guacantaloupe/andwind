package android.content.pm;

public class ApplicationInfo {
    public String packageName;
    public String name;
    public String dataDir;
    public String sourceDir;
    public String processName;
    public int targetSdkVersion;
    public int minSdkVersion;
    public int versionCode;
    public long longVersionCode;
    public int flags;
    public int uid;
    public boolean enabled = true;

    public ApplicationInfo() {}
}
