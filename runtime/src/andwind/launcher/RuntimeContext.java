package andwind.launcher;

import java.io.File;
import java.nio.file.Path;

import android.os.Looper;

public final class RuntimeContext {
    private static volatile String packageName = "unknown";
    private static volatile Path appDir;
    private static volatile Path appRoot;
    private static volatile Looper mainLooper;

    private RuntimeContext() {}

    public static void init(String pkg, Path dir) {
        packageName = pkg;
        appDir = dir;
    }

    public static void setAppRoot(Path root) {
        appRoot = root;
    }

    public static Path getAppRoot() {
        if (appRoot == null) {
            return Path.of(".");
        }
        return appRoot;
    }

    public static String getPackageName() {
        return packageName;
    }

    public static File getAppDir() {
        if (appDir == null) {
            return new File(".");
        }
        File f = appDir.toFile();
        f.mkdirs();
        return f;
    }

    public static void setMainLooper(Looper looper) {
        mainLooper = looper;
    }

    public static Looper getMainLooper() {
        return mainLooper;
    }

    public static Object getSystemService(String name) {
        return null;
    }

    public static android.content.Context createStubContext() {
        return new android.content.Context();
    }
}
