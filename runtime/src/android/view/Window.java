package android.view;

public class Window {
    public interface Callback {
        boolean dispatchKeyEvent(android.view.KeyEvent event);
        boolean dispatchTouchEvent(android.view.MotionEvent event);
        void onWindowAttributesChanged(android.view.WindowManager.LayoutParams attrs);
        void onContentChanged();
    }

    private final android.app.Activity mActivity;
    private android.view.View mContentView;
    private int mStatusBarColor = 0;
    private int mNavigationBarColor = 0;

    public Window(android.app.Activity activity) {
        mActivity = activity;
    }

    public android.view.View getDecorView() {
        return mContentView;
    }

    public void setContentView(android.view.View view) {
        mContentView = view;
        if (mActivity != null) {
            mActivity.setContentView(view);
        }
    }

    public void setContentView(int layoutResID) {
        if (mActivity != null) {
            mActivity.setContentView(layoutResID);
        }
    }

    public void addContentView(android.view.View view, Object params) {
        setContentView(view);
    }

    public android.view.View getContentView() {
        return mContentView;
    }

    public void setStatusBarColor(int color) {
        mStatusBarColor = color;
    }

    public int getStatusBarColor() {
        return mStatusBarColor;
    }

    public void setNavigationBarColor(int color) {
        mNavigationBarColor = color;
    }

    public int getNavigationBarColor() {
        return mNavigationBarColor;
    }

    public void setFlags(int flags, int mask) {}

    public void addFlags(int flags) {}

    public void clearFlags(int flags) {}

    public boolean requestFeature(int featureId) {
        return true;
    }

    public boolean hasFeature(int featureId) {
        return false;
    }

    public void setBackgroundDrawable(android.graphics.drawable.Drawable drawable) {}

    public void setTitle(CharSequence title) {}

    public android.view.WindowManager getWindowManager() {
        return new android.view.WindowManager();
    }

    public android.view.View peekDecorView() {
        return mContentView;
    }

    public Object getAttributes() {
        return new android.view.WindowManager.LayoutParams();
    }

    public interface OnFrameMetricsAvailableListener {
    }
}
