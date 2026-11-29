package android.view.animation;

public class AnimationUtils {
    public static long currentAnimationTimeMillis() { return android.os.SystemClock.uptimeMillis(); }
    public static Animation loadAnimation(android.content.Context context, int id) { return new AlphaAnimation(1.0f, 1.0f); }
}
