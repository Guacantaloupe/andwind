package android.animation;

public abstract class Animator {
    public abstract long getDuration();
    public abstract Animator setDuration(long duration);
    public abstract boolean isRunning();
    public boolean isStarted() { return isRunning(); }
    public void start() {}
    public void cancel() {}
    public void end() {}
    public void pause() {}
    public void resume() {}
    public void addListener(AnimatorListener listener) {}
    public void removeListener(AnimatorListener listener) {}
    public void removeAllListeners() {}
    public Animator clone() { return this; }
    public interface AnimatorListener {
        void onAnimationStart(Animator animation);
        void onAnimationEnd(Animator animation);
        void onAnimationCancel(Animator animation);
        void onAnimationRepeat(Animator animation);
    }
    public static class AnimatorListenerAdapter implements AnimatorListener {
        @Override public void onAnimationStart(Animator animation) {}
        @Override public void onAnimationEnd(Animator animation) {}
        @Override public void onAnimationCancel(Animator animation) {}
        @Override public void onAnimationRepeat(Animator animation) {}
    }
}
