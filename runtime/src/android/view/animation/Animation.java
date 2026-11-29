package android.view.animation;

public abstract class Animation {
    public Animation() {}
    public void start() {}
    public void cancel() {}
    public void reset() {}
    public boolean isInitialized() { return true; }
    public void initialize(int width, int height, int parentWidth, int parentHeight) {}
    public void setDuration(long durationMillis) {}
    public long getDuration() { return 0; }
    public void setStartOffset(long startOffset) {}
    public void setRepeatMode(int repeatMode) {}
    public void setRepeatCount(int repeatCount) {}
    public void setFillAfter(boolean fillAfter) {}
    public void setFillBefore(boolean fillBefore) {}
    public void setInterpolator(Interpolator interpolator) {}
    public void setAnimationListener(AnimationListener listener) {}
    public interface AnimationListener {
        void onAnimationStart(Animation animation);
        void onAnimationEnd(Animation animation);
        void onAnimationRepeat(Animation animation);
    }
}
