package android.app;

import android.content.ContextWrapper;
import android.content.Intent;
import android.os.IBinder;

public abstract class Service extends ContextWrapper {
    public Service() {}
    public void onCreate() {}
    public int onStartCommand(Intent intent, int flags, int startId) { return 0; }
    public void onDestroy() {}
    public IBinder onBind(Intent intent) { return null; }
    public boolean onUnbind(Intent intent) { return false; }
    public void onRebind(Intent intent) {}
    public final void stopSelf() {}
    public final void stopSelf(int startId) {}
    public final boolean stopSelfResult(int startId) { return true; }
}
