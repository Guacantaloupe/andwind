package android.view.animation;

public class LinearInterpolator implements Interpolator {
    public LinearInterpolator() {}
    @Override public float getInterpolation(float input) { return input; }
}
