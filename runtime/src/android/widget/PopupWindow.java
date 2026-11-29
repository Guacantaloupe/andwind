package android.widget;

import android.view.View;
import android.view.ViewGroup;

public class PopupWindow {
    public PopupWindow() {}
    public PopupWindow(View contentView) {}
    public PopupWindow(int width, int height) {}
    public void setContentView(View contentView) {}
    public View getContentView() { return null; }
    public void setWidth(int width) {}
    public void setHeight(int height) {}
    public int getWidth() { return 0; }
    public int getHeight() { return 0; }
    public void showAsDropDown(View anchor) {}
    public void showAsDropDown(View anchor, int xoff, int yoff) {}
    public void showAtLocation(View parent, int gravity, int x, int y) {}
    public void dismiss() {}
    public void setFocusable(boolean focusable) {}
    public boolean isShowing() { return false; }
    public void setOutsideTouchable(boolean touchable) {}
    public void setTouchable(boolean touchable) {}
    public void setBackgroundDrawable(android.graphics.drawable.Drawable background) {}
    public void setAnimationStyle(int animationStyle) {}
    public void setClippingEnabled(boolean enabled) {}
    public void setOnDismissListener(OnDismissListener onDismissListener) {}
    public interface OnDismissListener { void onDismiss(); }
}
