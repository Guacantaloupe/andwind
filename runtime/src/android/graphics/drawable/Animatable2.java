package android.graphics.drawable;

public interface Animatable2 extends Animatable {
    void registerAnimationCallback(Animatable2Callback callback);
    boolean unregisterAnimationCallback(Animatable2Callback callback);
    void clearAnimationCallbacks();

    interface Animatable2Callback {
        void onAnimationStart(Drawable drawable);
        void onAnimationEnd(Drawable drawable);
    }
}
