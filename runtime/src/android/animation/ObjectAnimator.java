package android.animation;

public class ObjectAnimator extends ValueAnimator {
    public static ObjectAnimator ofFloat(Object target, String propertyName, float... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofInt(Object target, String propertyName, int... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofObject(Object target, String propertyName, TypeEvaluator evaluator, Object... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofPropertyValuesHolder(Object target, PropertyValuesHolder... values) { return new ObjectAnimator(); }
    public static ObjectAnimator ofArgb(Object target, String propertyName, int... values) { return new ObjectAnimator(); }
    public void setPropertyName(String propertyName) {}
    public String getPropertyName() { return null; }
    public void setTarget(Object target) {}
}
