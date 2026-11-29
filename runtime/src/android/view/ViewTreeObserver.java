package android.view;

public final class ViewTreeObserver {
    ViewTreeObserver() {}
    public void addOnGlobalLayoutListener(OnGlobalLayoutListener listener) {}
    public void removeOnGlobalLayoutListener(OnGlobalLayoutListener listener) {}
    public void removeGlobalOnLayoutListener(OnGlobalLayoutListener listener) {}
    public void addOnPreDrawListener(OnPreDrawListener listener) {}
    public void removeOnPreDrawListener(OnPreDrawListener listener) {}
    public void addOnScrollChangedListener(OnScrollChangedListener listener) {}
    public void removeOnScrollChangedListener(OnScrollChangedListener listener) {}
    public void addOnTouchModeChangeListener(OnTouchModeChangeListener listener) {}
    public void removeOnTouchModeChangeListener(OnTouchModeChangeListener listener) {}
    public void addOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}
    public void removeOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}
    public void addOnGlobalFocusChangeListener(OnGlobalFocusChangeListener listener) {}
    public void removeOnGlobalFocusChangeListener(OnGlobalFocusChangeListener listener) {}
    public void dispatchOnGlobalLayout() {}
    public boolean dispatchOnPreDraw() { return true; }
    public boolean isAlive() { return true; }
    public interface OnGlobalLayoutListener { void onGlobalLayout(); }
    public interface OnPreDrawListener { boolean onPreDraw(); }
    public interface OnScrollChangedListener { void onScrollChanged(); }
    public interface OnTouchModeChangeListener { void onTouchModeChanged(boolean isInTouchMode); }
    public interface OnWindowFocusChangeListener { void onWindowFocusChanged(boolean hasFocus); }
    public interface OnGlobalFocusChangeListener { void onGlobalFocusChanged(View oldFocus, View newFocus); }
    public interface OnWindowAttachListener { void onWindowAttached(); void onWindowDetached(); }
}
