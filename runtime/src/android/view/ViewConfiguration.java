package android.view;

public class ViewConfiguration {
    private static final ViewConfiguration INSTANCE = new ViewConfiguration();
    public ViewConfiguration() {}
    public static ViewConfiguration get(android.content.Context context) { return INSTANCE; }
    public int getScaledTouchSlop() { return 16; }
    public int getScaledDoubleTapSlop() { return 100; }
    public int getScaledMinimumFlingVelocity() { return 50; }
    public int getScaledMaximumFlingVelocity() { return 8000; }
    public int getScaledScrollBarSize() { return 10; }
    public int getScaledPagingTouchSlop() { return 32; }
    public long getScrollBarFadeDuration() { return 250; }
    public int getScrollDefaultDelay() { return 300; }
    public static int getLongPressTimeout() { return 500; }
    public static int getTapTimeout() { return 100; }
    public static int getJumpTapTimeout() { return 500; }
    public static int getDoubleTapTimeout() { return 300; }
    public static int getKeyRepeatTimeout() { return getLongPressTimeout(); }
    public static int getKeyRepeatDelay() { return 50; }
    public static int getHoverTapTimeout() { return 150; }
    public static int getHoverTapSlop() { return 20; }
}
