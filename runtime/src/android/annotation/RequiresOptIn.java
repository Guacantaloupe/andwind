package android.annotation;

public @interface RequiresOptIn {
    String level() default "error";
    String message() default "";
}
