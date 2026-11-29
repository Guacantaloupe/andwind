package android.animation;

import android.os.Handler;
import android.os.Looper;

public class ValueAnimator extends Animator {
    public interface AnimatorUpdateListener { void onAnimationUpdate(ValueAnimator animation); }
    public interface DurationScaleChangeListener { void onChanged(float scale); }

    private long mDuration = 300;
    private boolean mRunning;
    private float mAnimatedValue;
    private AnimatorUpdateListener mUpdateListener;
    private Animator.AnimatorListener mListener;

    public static ValueAnimator ofFloat(float... values) { return new ValueAnimator(); }
    public static ValueAnimator ofInt(int... values) { return new ValueAnimator(); }
    public static ValueAnimator ofObject(TypeEvaluator evaluator, Object... values) { return new ValueAnimator(); }
    public static ValueAnimator ofArgb(int... values) { return new ValueAnimator(); }
    public static ValueAnimator ofPropertyValuesHolder(PropertyValuesHolder... values) { return new ValueAnimator(); }

    @Override public long getDuration() { return mDuration; }
    @Override public ValueAnimator setDuration(long duration) { mDuration = duration; return this; }
    @Override public boolean isRunning() { return mRunning; }

    @Override public void start() {
        mRunning = true;
        if (mListener != null) mListener.onAnimationStart(this);
        Handler h = new Handler(Looper.myLooper() != null ? Looper.myLooper() : Looper.getMainLooper());
        long step = Math.max(16, mDuration / 10);
        for (long t = 0; t <= mDuration; t += step) {
            final long at = t;
            h.postDelayed(() -> {
                if (!mRunning) return;
                mAnimatedValue = at / (float) mDuration;
                if (mUpdateListener != null) mUpdateListener.onAnimationUpdate(this);
                if (at >= mDuration) {
                    mRunning = false;
                    if (mListener != null) mListener.onAnimationEnd(this);
                }
            }, t);
        }
    }

    @Override public void cancel() {
        mRunning = false;
        if (mListener != null) mListener.onAnimationCancel(this);
    }

    public void addUpdateListener(AnimatorUpdateListener listener) { mUpdateListener = listener; }
    public void removeUpdateListener(AnimatorUpdateListener listener) { if (mUpdateListener == listener) mUpdateListener = null; }
    public void removeAllUpdateListeners() { mUpdateListener = null; }
    public Object getAnimatedValue() { return mAnimatedValue; }
    public float getAnimatedFraction() { return mAnimatedValue; }
    public void setRepeatCount(int value) {}
    public void setRepeatMode(int value) {}
    public void setInterpolator(TimeInterpolator value) {}
    public TimeInterpolator getInterpolator() { return t -> t; }
    public void setEvaluator(TypeEvaluator value) {}
    public void setStartDelay(long startDelay) {}
    public long getStartDelay() { return 0; }
    public void setCurrentFraction(float fraction) {}
    public void setCurrentPlayTime(long playTime) {}
    public long getCurrentPlayTime() { return 0; }
    public static float getDurationScale() { return 1.0f; }
    public static void setDurationScale(float scale) {}
    public static void registerDurationScaleChangeListener(DurationScaleChangeListener listener) {}
    public static boolean unregisterDurationScaleChangeListener(DurationScaleChangeListener listener) { return true; }
}
