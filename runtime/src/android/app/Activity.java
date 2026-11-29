package android.app;

import android.content.Context;
import android.content.ContextThemeWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;

public class Activity extends ContextThemeWrapper {
    private View mContentView;
    private Intent mIntent;
    private Window mWindow;
    private Application mApplication;

    public Activity() {}

    protected void onCreate(Bundle savedInstanceState) {}

    public void setContentView(int layoutResID) {
        try {
            setContentView(andwind.res.ResourceStore.inflateLayout(layoutResID, this));
        } catch (Exception e) {
            android.util.Log.e("Andwind", "setContentView(0x" + Integer.toHexString(layoutResID) + ") 失败", e);
        }
    }

    public void setContentView(View view) {
        mContentView = view;
        andwind.ui.PlatformUI.setContentView(view);
    }

    public void setContentView(View view, Object params) {
        setContentView(view);
    }

    public void addContentView(View view, Object params) {
        setContentView(view);
    }

    public View getContentView() {
        return mContentView;
    }

    public View findViewById(int id) {
        return mContentView == null ? null : mContentView.findViewById(id);
    }

    public View requireViewById(int id) {
        return findViewById(id);
    }

    public Window getWindow() {
        if (mWindow == null) {
            mWindow = new Window(this);
        }
        return mWindow;
    }

    public Intent getIntent() {
        return mIntent;
    }

    public void setIntent(Intent newIntent) {
        mIntent = newIntent;
    }

    public Application getApplication() {
        if (mApplication == null) {
            mApplication = new Application();
            mApplication.attachBaseContext(this);
        }
        return mApplication;
    }

    public void setTitle(CharSequence title) {
        android.util.Log.i("Andwind", "setTitle: " + title);
    }

    public void setTitle(int titleId) {}

    public void startActivity(Intent intent) {
        android.util.Log.w("Andwind", "startActivity(多 Activity 导航未实现): " + intent);
    }

    public void startActivityForResult(Intent intent, int requestCode) {
        startActivity(intent);
    }

    public void startActivityForResult(Intent intent, int requestCode, Bundle options) {
        startActivity(intent);
    }

    public boolean startActivityIfNeeded(Intent intent, int requestCode) {
        startActivity(intent);
        return true;
    }

    public void finish() {
        android.util.Log.i("Andwind", "finish() called on " + getClass().getName());
        andwind.ui.PlatformUI.closeAll();
    }

    public void finishAffinity() {
        finish();
    }

    public void overridePendingTransition(int enterAnim, int exitAnim) {}

    public void recreate() {}

    public boolean isFinishing() {
        return false;
    }

    public boolean isDestroyed() {
        return false;
    }

    protected void onResume() {}
    protected void onPause() {}
    protected void onDestroy() {}
    protected void onStart() {}
    protected void onStop() {}
    protected void onRestart() {}
    protected void onSaveInstanceState(Bundle outState) {}
    protected void onRestoreInstanceState(Bundle savedInstanceState) {}

    public void runOnUiThread(Runnable action) {
        if (android.os.Looper.myLooper() == andwind.launcher.RuntimeContext.getMainLooper()) {
            action.run();
        } else {
            android.os.Handler h = new android.os.Handler(andwind.launcher.RuntimeContext.getMainLooper());
            h.post(action);
        }
    }

    public Object getLastNonConfigurationInstance() {
        return null;
    }

    public Object onRetainNonConfigurationInstance() {
        return null;
    }

    public void requestPermissions(String[] permissions, int requestCode) {}

    public int checkSelfPermission(String permission) {
        return 0;
    }

    public boolean shouldShowRequestPermissionRationale(String permission) {
        return false;
    }

    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {}

    public void setRequestedOrientation(int requestedOrientation) {}

    public int getRequestedOrientation() {
        return 0;
    }

    public void setVisible(boolean visible) {}
}
