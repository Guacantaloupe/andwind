package android.app;

import android.content.Context;
import android.content.ContextWrapper;

public class Application extends ContextWrapper {
    private volatile Context mBaseContext;

    public Application() {}

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        mBaseContext = base;
    }

    public Context getBaseContext() {
        if (mBaseContext != null) {
            return mBaseContext;
        }
        return andwind.launcher.RuntimeContext.createStubContext();
    }

    public void onCreate() {}

    public void onTerminate() {}

    public void onLowMemory() {}

    public void onTrimMemory(int level) {}

    public static String getProcessName() {
        return andwind.launcher.RuntimeContext.getPackageName();
    }

    public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {}

    public void unregisterActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {}

    public void registerComponentCallbacks(Object callback) {}

    public void unregisterComponentCallbacks(Object callback) {}

    public interface ActivityLifecycleCallbacks {
        void onActivityCreated(Activity activity, android.os.Bundle savedInstanceState);
        void onActivityStarted(Activity activity);
        void onActivityResumed(Activity activity);
        void onActivityPaused(Activity activity);
        void onActivityStopped(Activity activity);
        void onActivitySaveInstanceState(Activity activity, android.os.Bundle outState);
        void onActivityDestroyed(Activity activity);
    }

    public interface OnProvideAssistDataListener {
        void onProvideAssistData(Activity activity, android.os.Bundle data);
    }
}
