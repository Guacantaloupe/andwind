package android.os;

import java.io.File;

public final class Environment {
    private Environment() {}

    public static File getExternalStorageDirectory() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public static File getExternalStoragePublicDirectory(String type) {
        return new File(andwind.launcher.RuntimeContext.getAppDir(), type);
    }

    public static File getDataDirectory() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public static File getDownloadCacheDirectory() {
        return andwind.launcher.RuntimeContext.getAppDir();
    }

    public static File getRootDirectory() {
        return new File("/");
    }

    public static String getExternalStorageState() {
        return "mounted";
    }

    public static File getFilesDirOf(android.content.Context context) {
        return context.getFilesDir();
    }
}
