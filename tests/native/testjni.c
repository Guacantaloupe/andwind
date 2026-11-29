#include <jni.h>

jint Java_com_andwind_test_Native_add(JNIEnv *env, jclass clazz, jint a, jint b) {
    (void) env;
    (void) clazz;
    return a + b;
}

jlong Java_com_andwind_test_Native_fib(JNIEnv *env, jclass clazz, jlong n) {
    (void) env;
    (void) clazz;
    jlong a = 0;
    jlong b = 1;
    for (jlong i = 0; i < n; i++) {
        jlong t = a + b;
        a = b;
        b = t;
    }
    return a;
}
