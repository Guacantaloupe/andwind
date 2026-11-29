package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class Toast {
    public static final int LENGTH_SHORT = 0;
    public static final int LENGTH_LONG = 1;
    private final Context mContext;
    private Toast(Context context) { mContext = context; }
    public static Toast makeText(Context context, CharSequence text, int duration) { return new Toast(context); }
    public static Toast makeText(Context context, int resId, int duration) { return new Toast(context); }
    public void show() {}
    public void cancel() {}
    public void setText(CharSequence s) {}
    public void setText(int resId) {}
    public void setDuration(int duration) {}
    public int getDuration() { return 0; }
    public void setGravity(int gravity, int xOffset, int yOffset) {}
    public void setMargin(float horizontalMargin, float verticalMargin) {}
    public android.view.View getView() { return null; }
    public void setView(android.view.View view) {}
}
