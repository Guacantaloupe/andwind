package android.app;

import android.content.Context;

/**
 * ActivityThread 最小桩：提供进程级单例与应用上下文。
 * 真实实现是 Android 框架的进程主线程；这里由 launcher 在启动时注册 Application。
 */
public final class ActivityThread {
    private static volatile ActivityThread sInstance;
    private static volatile Application sApplication;

    private ActivityThread() {}

    public static ActivityThread currentActivityThread() {
        ActivityThread t = sInstance;
        if (t == null) {
            synchronized (ActivityThread.class) {
                t = sInstance;
                if (t == null) {
                    t = new ActivityThread();
                    sInstance = t;
                }
            }
        }
        return t;
    }

    public static Application currentApplication() {
        return sApplication;
    }

    public Application getApplication() {
        return sApplication;
    }

    public static void registerApplication(Application app) {
        sApplication = app;
    }

    public Context getSystemContext() {
        return andwind.launcher.RuntimeContext.createStubContext();
    }
}
