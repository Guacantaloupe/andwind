package android.view;

public class WindowManager {
    public WindowManager() {}

    public static class LayoutParams {
        public int width = -1;
        public int height = -1;
        public int x;
        public int y;
        public int type;
        public int flags;
        public int softInputMode;
        public int gravity;
        public int format = -1;
        public int windowAnimations;
        public int screenBrightness = -1.0f != 0 ? -1 : -1;
        public int softInputAdjustMode;
        public String packageName;
        public android.os.IBinder token;

        public LayoutParams() {}
    }

    public void addView(android.view.View view, Object params) {}

    public void updateViewLayout(android.view.View view, Object params) {}

    public void removeView(android.view.View view) {}

    public android.view.Display getDefaultDisplay() {
        return new android.view.Display();
    }

    public interface OnGestureListener {
    }
}
