package android.animation;

public class PropertyValuesHolder {
    private PropertyValuesHolder() {}
    public static PropertyValuesHolder ofFloat(String propertyName, float... values) { return new PropertyValuesHolder(); }
    public static PropertyValuesHolder ofInt(String propertyName, int... values) { return new PropertyValuesHolder(); }
    public static PropertyValuesHolder ofObject(String propertyName, TypeEvaluator evaluator, Object... values) { return new PropertyValuesHolder(); }
    public void setEvaluator(TypeEvaluator evaluator) {}
}
