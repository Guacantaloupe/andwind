package android.app;

import android.content.Context;
import android.content.DialogInterface;
import android.view.View;

public class Dialog implements DialogInterface {
    private final Context mContext;
    private boolean mShowing;
    protected Dialog(Context context) { mContext = context; }
    protected Dialog(Context context, int themeResId) { mContext = context; }
    public Context getContext() { return mContext; }
    public void setContentView(int layoutResID) {}
    public void setContentView(View view) {}
    public void setTitle(CharSequence title) {}
    public void setTitle(int titleId) {}
    public void show() { mShowing = true; }
    public void hide() { mShowing = false; }
    @Override public void dismiss() { mShowing = false; }
    @Override public void cancel() { dismiss(); }
    public boolean isShowing() { return mShowing; }
    public View findViewById(int id) { return null; }
    public void setOnDismissListener(OnDismissListener listener) {}
    public void setOnCancelListener(OnCancelListener listener) {}
    public void setOnShowListener(OnShowListener listener) {}
    public void setCanceledOnTouchOutside(boolean cancel) {}
    public void setCancelable(boolean flag) {}
    public View getWindow() { return null; }
}
