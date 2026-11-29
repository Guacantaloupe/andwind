"""批量生成框架桩类文件。用法: python tools/gen_framework_stubs.py"""
import os

CLASSES = {
"android/graphics/Rect.java": '''package android.graphics;

public class Rect {
    public int left, top, right, bottom;
    public Rect() {}
    public Rect(int left, int top, int right, int bottom) { this.left=left; this.top=top; this.right=right; this.bottom=bottom; }
    public int width() { return right - left; }
    public int height() { return bottom - top; }
    public boolean contains(int x, int y) { return x >= left && x < right && y >= top && y < bottom; }
    public void set(int l, int t, int r, int b) { left=l; top=t; right=r; bottom=b; }
    public void set(Rect r) { set(r.left, r.top, r.right, r.bottom); }
    public boolean isEmpty() { return left >= right || top >= bottom; }
    public String toString() { return "Rect(" + left + "," + top + "," + right + "," + bottom + ")"; }
}
''',
"android/graphics/RectF.java": '''package android.graphics;

public class RectF {
    public float left, top, right, bottom;
    public RectF() {}
    public RectF(float l, float t, float r, float b) { left=l; top=t; right=r; bottom=b; }
    public float width() { return right - left; }
    public float height() { return bottom - top; }
    public void set(float l, float t, float r, float b) { left=l; top=t; right=r; bottom=b; }
    public boolean contains(float x, float y) { return x >= left && x < right && y >= top && y < bottom; }
}
''',
"android/graphics/PointF.java": '''package android.graphics;

public class PointF {
    public float x, y;
    public PointF() {}
    public PointF(float x, float y) { this.x=x; this.y=y; }
    public void set(float x, float y) { this.x=x; this.y=y; }
}
''',
"android/graphics/Bitmap.java": '''package android.graphics;

public final class Bitmap {
    public enum Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, HARDWARE, RGBA_F16 }
    private final int w, h;
    private Bitmap(int w, int h) { this.w=w; this.h=h; }
    public static Bitmap createBitmap(int width, int height, Config config) { return new Bitmap(width, height); }
    public int getWidth() { return w; }
    public int getHeight() { return h; }
    public static Bitmap createBitmap(Bitmap src) { return src; }
    public static Bitmap createBitmap(Bitmap src, int x, int y, int width, int height) { return new Bitmap(width, height); }
    public static Bitmap createBitmap(Bitmap src, int x, int y, int width, int height, Matrix m, boolean filter) { return new Bitmap(width, height); }
    public static Bitmap createScaledBitmap(Bitmap src, int dstWidth, int dstHeight, boolean filter) { return new Bitmap(dstWidth, dstHeight); }
    public void recycle() {}
    public boolean isRecycled() { return false; }
    public int getByteCount() { return w * h * 4; }
}
''',
"android/graphics/Matrix.java": '''package android.graphics;

public class Matrix {
    public Matrix() {}
    public void reset() {}
    public void set(Matrix m) {}
    public boolean isIdentity() { return true; }
    public void postScale(float sx, float sy) {}
    public void postTranslate(float dx, float dy) {}
    public void postRotate(float degrees) {}
    public void setScale(float sx, float sy) {}
    public void setTranslate(float dx, float dy) {}
}
''',
"android/graphics/Path.java": '''package android.graphics;

public class Path {
    public Path() {}
    public void reset() {}
    public void moveTo(float x, float y) {}
    public void lineTo(float x, float y) {}
    public void quadTo(float x1, float y1, float x2, float y2) {}
    public void close() {}
}
''',
"android/graphics/Paint.java": '''package android.graphics;

public class Paint {
    public enum Style { FILL, STROKE, FILL_AND_STROKE }
    public enum Cap { BUTT, ROUND, SQUARE }
    public enum Join { MITER, ROUND, BEVEL }
    public enum Align { LEFT, CENTER, RIGHT }
    private int color = 0xFF000000;
    private float textSize = 14;
    private boolean antiAlias = true;
    public Paint() {}
    public void setColor(int c) { color = c; }
    public int getColor() { return color; }
    public void setTextSize(float s) { textSize = s; }
    public float getTextSize() { return textSize; }
    public void setAntiAlias(boolean b) { antiAlias = b; }
    public boolean isAntiAlias() { return antiAlias; }
    public void setStyle(Style s) {}
    public float measureText(String text) { return text == null ? 0 : text.length() * textSize * 0.5f; }
    public void setAlpha(int a) { color = (color & 0x00FFFFFF) | ((a & 0xFF) << 24); }
    public int getAlpha() { return (color >>> 24) & 0xFF; }
}
''',
"android/graphics/Typeface.java": '''package android.graphics;

public class Typeface {
    public static final int NORMAL = 0;
    public static final int BOLD = 1;
    public static final int ITALIC = 2;
    public static final int BOLD_ITALIC = 3;
    private Typeface() {}
    public static final Typeface DEFAULT = new Typeface();
    public static final Typeface DEFAULT_BOLD = new Typeface();
    public static final Typeface SANS_SERIF = new Typeface();
    public static final Typeface SERIF = new Typeface();
    public static final Typeface MONOSPACE = new Typeface();
    public static Typeface create(Typeface family, int style) { return DEFAULT; }
    public static Typeface create(String familyName, int style) { return DEFAULT; }
}
''',
"android/graphics/PorterDuff.java": '''package android.graphics;

public class PorterDuff {
    public enum Mode { CLEAR, SRC, DST, SRC_OVER, DST_OVER, SRC_IN, DST_IN, SRC_OUT, DST_OUT, SRC_ATOP, DST_ATOP, XOR, DARKEN, LIGHTEN, MULTIPLY, SCREEN, ADD, OVERLAY }
}
''',
"android/graphics/ColorFilter.java": '''package android.graphics;

public class ColorFilter {
    public ColorFilter() {}
}
''',
"android/util/SparseArray.java": '''package android.util;

public class SparseArray<E> {
    private final java.util.HashMap<Integer, E> map = new java.util.HashMap<>();
    public SparseArray() {}
    public void put(int key, E value) { map.put(key, value); }
    public E get(int key) { return map.get(key); }
    public E get(int key, E def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public void remove(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new java.util.ArrayList<>(map.keySet()).get(index); }
    public E valueAt(int index) { return new java.util.ArrayList<>(map.values()).get(index); }
    public int indexOfKey(int key) { return new java.util.ArrayList<>(map.keySet()).indexOf(key); }
    public void clear() { map.clear(); }
    public boolean containsKey(int key) { return map.containsKey(key); }
}
''',
"android/util/SparseIntArray.java": '''package android.util;

public class SparseIntArray {
    private final java.util.HashMap<Integer, Integer> map = new java.util.HashMap<>();
    public SparseIntArray() {}
    public void put(int key, int value) { map.put(key, value); }
    public int get(int key) { return map.getOrDefault(key, 0); }
    public int get(int key, int def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public int keyAt(int index) { return new java.util.ArrayList<>(map.keySet()).get(index); }
    public int valueAt(int index) { return map.get(keyAt(index)); }
    public void clear() { map.clear(); }
}
''',
"android/util/SparseBooleanArray.java": '''package android.util;

public class SparseBooleanArray {
    private final java.util.HashMap<Integer, Boolean> map = new java.util.HashMap<>();
    public SparseBooleanArray() {}
    public void put(int key, boolean value) { map.put(key, value); }
    public boolean get(int key) { return map.getOrDefault(key, false); }
    public boolean get(int key, boolean def) { return map.getOrDefault(key, def); }
    public void delete(int key) { map.remove(key); }
    public int size() { return map.size(); }
    public void clear() { map.clear(); }
}
''',
"android/content/ContextWrapper.java": '''package android.content;

public class ContextWrapper extends Context {
    private Context mBase;
    public ContextWrapper() {}
    public ContextWrapper(Context base) { mBase = base; }
    protected void attachBaseContext(Context base) { mBase = base; }
    public Context getBaseContext() { return mBase != null ? mBase : this; }
    @Override public String getPackageName() { return getBaseContext().getPackageName(); }
    @Override public java.io.File getFilesDir() { return getBaseContext().getFilesDir(); }
    @Override public java.io.File getCacheDir() { return getBaseContext().getCacheDir(); }
    @Override public java.io.File getDataDir() { return getBaseContext().getDataDir(); }
    @Override public java.io.File getCodeCacheDir() { return getBaseContext().getCodeCacheDir(); }
    @Override public java.io.File getObbDir() { return getBaseContext().getObbDir(); }
    @Override public java.io.File getNoBackupFilesDir() { return getBaseContext().getNoBackupFilesDir(); }
    @Override public java.io.File getExternalFilesDir(String t) { return getBaseContext().getExternalFilesDir(t); }
    @Override public Object getSystemService(String n) { return getBaseContext().getSystemService(n); }
    @Override public synchronized android.content.res.Resources getResources() { return getBaseContext().getResources(); }
    @Override public synchronized android.content.res.AssetManager getAssets() { return getBaseContext().getAssets(); }
    @Override public synchronized SharedPreferences getSharedPreferences(String n, int m) { return getBaseContext().getSharedPreferences(n, m); }
    @Override public ContentResolver getContentResolver() { return getBaseContext().getContentResolver(); }
    @Override public ClassLoader getClassLoader() { return getBaseContext().getClassLoader(); }
    @Override public android.content.pm.ApplicationInfo getApplicationInfo() { return getBaseContext().getApplicationInfo(); }
    @Override public android.content.pm.PackageManager getPackageManager() { return getBaseContext().getPackageManager(); }
    @Override public String getString(int id) { return getBaseContext().getString(id); }
    @Override public String getString(int id, Object... args) { return getBaseContext().getString(id, args); }
    @Override public CharSequence getText(int id) { return getBaseContext().getText(id); }
}
''',
"android/content/ContextThemeWrapper.java": '''package android.content;

public class ContextThemeWrapper extends ContextWrapper {
    public ContextThemeWrapper() {}
    public ContextThemeWrapper(Context base, int themeResId) { super(base); }
    protected void onApplyThemeResource(android.content.res.Resources.Theme theme, int resid, boolean first) {}
    public void setTheme(int resid) {}
    public int getThemeResId() { return 0; }
}
''',
"android/content/DialogInterface.java": '''package android.content;

public interface DialogInterface {
    void cancel();
    void dismiss();
    interface OnClickListener { void onClick(DialogInterface dialog, int which); }
    interface OnMultiChoiceClickListener { void onClick(DialogInterface dialog, int which, boolean isChecked); }
    interface OnDismissListener { void onDismiss(DialogInterface dialog); }
    interface OnCancelListener { void onCancel(DialogInterface dialog); }
    interface OnShowListener { void onShow(DialogInterface dialog); }
    interface OnKeyListener { boolean onKey(DialogInterface dialog, int keyCode, android.view.KeyEvent event); }
}
''',
"android/content/BroadcastReceiver.java": '''package android.content;

public abstract class BroadcastReceiver {
    public abstract void onReceive(Context context, Intent intent);
    public final PendingResult goAsync() { return new PendingResult(); }
    public void abortBroadcast() {}
    public boolean isOrderedBroadcast() { return false; }
    public boolean isInitialStickyBroadcast() { return false; }
    public void setResultCode(int code) {}
    public int getResultCode() { return 0; }
    public void setResultData(String data) {}
    public String getResultData() { return null; }
    public void setResultExtras(Bundle extras) {}
    public Bundle getResultExtras(boolean makeMap) { return new Bundle(); }
    public static class PendingResult {
        PendingResult() {}
        public final void finish() {}
        public final void setResultCode(int code) {}
        public final void setResultData(String data) {}
        public final void setResultExtras(Bundle extras) {}
    }
}
''',
"android/app/Service.java": '''package android.app;

import android.content.ContextWrapper;
import android.content.Intent;
import android.os.IBinder;

public abstract class Service extends ContextWrapper {
    public Service() {}
    public void onCreate() {}
    public int onStartCommand(Intent intent, int flags, int startId) { return 0; }
    public void onDestroy() {}
    public IBinder onBind(Intent intent) { return null; }
    public boolean onUnbind(Intent intent) { return false; }
    public void onRebind(Intent intent) {}
    public final void stopSelf() {}
    public final void stopSelf(int startId) {}
    public final boolean stopSelfResult(int startId) { return true; }
}
''',
"android/app/Dialog.java": '''package android.app;

import android.content.Context;
import android.content.DialogInterface;
import android.view.View;

public class Dialog implements DialogInterface {
    private final Context mContext;
    private boolean mShowing;
    protected Dialog(Context context) { mContext = context; }
    protected Dialog(Context context, int themeResId) { mContext = context; }
    public Context getContext() { return mContext; }
    public void setContentView(int layoutResID) {}
    public void setContentView(View view) {}
    public void setTitle(CharSequence title) {}
    public void setTitle(int titleId) {}
    public void show() { mShowing = true; }
    public void hide() { mShowing = false; }
    @Override public void dismiss() { mShowing = false; }
    @Override public void cancel() { dismiss(); }
    public boolean isShowing() { return mShowing; }
    public View findViewById(int id) { return null; }
    public void setOnDismissListener(OnDismissListener listener) {}
    public void setOnCancelListener(OnCancelListener listener) {}
    public void setOnShowListener(OnShowListener listener) {}
    public void setCanceledOnTouchOutside(boolean cancel) {}
    public void setCancelable(boolean flag) {}
    public View getWindow() { return null; }
}
''',
"android/app/AlertDialog.java": '''package android.app;

import android.content.Context;
import android.content.DialogInterface;

public class AlertDialog extends Dialog {
    protected AlertDialog(Context context) { super(context); }
    protected AlertDialog(Context context, boolean cancelable, OnCancelListener cancelListener) { super(context); }
    public static class Builder {
        private final Context mContext;
        public Builder(Context context) { mContext = context; }
        public Builder setTitle(CharSequence title) { return this; }
        public Builder setTitle(int titleId) { return this; }
        public Builder setMessage(CharSequence message) { return this; }
        public Builder setMessage(int messageId) { return this; }
        public Builder setPositiveButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setNegativeButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setNeutralButton(CharSequence text, OnClickListener listener) { return this; }
        public Builder setPositiveButton(int textId, OnClickListener listener) { return this; }
        public Builder setNegativeButton(int textId, OnClickListener listener) { return this; }
        public Builder setNeutralButton(int textId, OnClickListener listener) { return this; }
        public Builder setCancelable(boolean cancelable) { return this; }
        public Builder setOnCancelListener(OnCancelListener onCancelListener) { return this; }
        public Builder setOnDismissListener(OnDismissListener onDismissListener) { return this; }
        public Builder setView(android.view.View view) { return this; }
        public AlertDialog create() { return new AlertDialog(mContext); }
        public AlertDialog show() { AlertDialog d = create(); d.show(); return d; }
    }
}
''',
"android/app/PendingIntent.java": '''package android.app;

import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;

public final class PendingIntent implements Parcelable {
    private PendingIntent() {}
    public static PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags, android.os.Bundle options) { return new PendingIntent(); }
    public static PendingIntent getBroadcast(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getService(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getForegroundService(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public void send() {}
    public void send(int code) {}
    public int describeContents() { return 0; }
    public void writeToParcel(android.os.Parcel dest, int flags) {}
}
''',
"android/os/HandlerThread.java": '''package android.os;

public class HandlerThread extends Thread {
    private Looper mLooper;
    public HandlerThread(String name) { super(name); }
    public HandlerThread(String name, int priority) { super(name); }
    @Override public void run() {
        Looper.prepare();
        synchronized (this) { mLooper = Looper.myLooper(); notifyAll(); }
        Looper.loop();
    }
    public Looper getLooper() {
        synchronized (this) {
            while (mLooper == null && isAlive()) {
                try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
            return mLooper;
        }
    }
    public boolean quit() { if (mLooper != null) { mLooper.quit(); return true; } return false; }
    public boolean quitSafely() { return quit(); }
}
''',
"android/animation/Animator.java": '''package android.animation;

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
''',
"android/animation/ValueAnimator.java": '''package android.animation;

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
''',
"android/animation/AnimatorSet.java": '''package android.animation;

public class AnimatorSet extends Animator {
    @Override public long getDuration() { return 0; }
    @Override public Animator setDuration(long duration) { return this; }
    @Override public boolean isRunning() { return false; }
    public void playTogether(Animator... items) {}
    public void playSequentially(Animator... items) {}
    public Builder play(Animator anim) { return new Builder(); }
    public static class Builder {
        public Builder with(Animator anim) { return this; }
        public Builder before(Animator anim) { return this; }
        public Builder after(Animator anim) { return this; }
        public Builder after(long delay) { return this; }
    }
}
''',
"android/animation/ObjectAnimator.java": '''package android.animation;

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
''',
"android/animation/TypeEvaluator.java": '''package android.animation;

public interface TypeEvaluator<T> {
    T evaluate(float fraction, T startValue, T endValue);
}
''',
"android/animation/TimeInterpolator.java": '''package android.animation;

public interface TimeInterpolator {
    float getInterpolation(float input);
}
''',
"android/animation/PropertyValuesHolder.java": '''package android.animation;

public class PropertyValuesHolder {
    private PropertyValuesHolder() {}
    public static PropertyValuesHolder ofFloat(String propertyName, float... values) { return new PropertyValuesHolder(); }
    public static PropertyValuesHolder ofInt(String propertyName, int... values) { return new PropertyValuesHolder(); }
    public static PropertyValuesHolder ofObject(String propertyName, TypeEvaluator evaluator, Object... values) { return new PropertyValuesHolder(); }
    public void setEvaluator(TypeEvaluator evaluator) {}
}
''',
"android/text/Editable.java": '''package android.text;

public interface Editable extends CharSequence {
    Editable replace(int st, int en, CharSequence text, int start, int end);
    Editable replace(int st, int en, CharSequence text);
    Editable insert(int where, CharSequence text, int start, int end);
    Editable insert(int where, CharSequence text);
    Editable delete(int st, int en);
    Editable append(CharSequence text);
    Editable append(CharSequence text, int start, int end);
    Editable append(char text);
    void clear();
    void clearSpans();
    void setFilters(InputFilter[] filters);
    InputFilter[] getFilters();
    interface Factory {
        Editable newEditable(CharSequence source);
    }
}
''',
"android/text/InputFilter.java": '''package android.text;

public interface InputFilter {
    CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend);
    interface AllCaps extends InputFilter {}
}
''',
"android/text/Spanned.java": '''package android.text;

public interface Spanned extends CharSequence {
    int SPAN_EXCLUSIVE_EXCLUSIVE = 0;
    int SPAN_EXCLUSIVE_INCLUSIVE = 1;
    int SPAN_INCLUSIVE_EXCLUSIVE = 2;
    int SPAN_INCLUSIVE_INCLUSIVE = 3;
    <T> T[] getSpans(int start, int end, Class<T> type);
    int getSpanStart(Object tag);
    int getSpanEnd(Object tag);
    int getSpanFlags(Object tag);
    int nextSpanTransition(int start, int limit, Class type);
}
''',
"android/text/Spannable.java": '''package android.text;

public interface Spannable extends Spanned {
    void setSpan(Object what, int start, int end, int flags);
    void removeSpan(Object what);
    interface Factory {
        Spannable newSpannable(CharSequence source);
    }
}
''',
"android/text/SpannableStringBuilder.java": '''package android.text;

public class SpannableStringBuilder implements CharSequence, GetChars, Spannable, Editable {
    private final StringBuilder sb = new StringBuilder();
    public SpannableStringBuilder() {}
    public SpannableStringBuilder(CharSequence text) { if (text != null) sb.append(text); }
    @Override public int length() { return sb.length(); }
    @Override public char charAt(int index) { return sb.charAt(index); }
    @Override public CharSequence subSequence(int start, int end) { return sb.subSequence(start, end); }
    @Override public String toString() { return sb.toString(); }
    @Override public void getChars(int start, int end, char[] dest, int destoff) { sb.getChars(start, end, dest, destoff); }
    @Override public Editable replace(int st, int en, CharSequence text, int start, int end) { sb.replace(st, en, text.subSequence(start, end).toString()); return this; }
    @Override public Editable replace(int st, int en, CharSequence text) { sb.replace(st, en, text == null ? "" : text.toString()); return this; }
    @Override public Editable insert(int where, CharSequence text, int start, int end) { sb.insert(where, text.subSequence(start, end).toString()); return this; }
    @Override public Editable insert(int where, CharSequence text) { sb.insert(where, text); return this; }
    @Override public Editable delete(int st, int en) { sb.delete(st, en); return this; }
    @Override public Editable append(CharSequence text) { sb.append(text); return this; }
    @Override public Editable append(CharSequence text, int start, int end) { sb.append(text.subSequence(start, end)); return this; }
    @Override public Editable append(char text) { sb.append(text); return this; }
    @Override public void clear() { sb.setLength(0); }
    @Override public void clearSpans() {}
    @Override public void setFilters(InputFilter[] filters) {}
    @Override public InputFilter[] getFilters() { return new InputFilter[0]; }
    @Override public void setSpan(Object what, int start, int end, int flags) {}
    @Override public void removeSpan(Object what) {}
    @Override public <T> T[] getSpans(int start, int end, Class<T> type) { return null; }
    @Override public int getSpanStart(Object tag) { return 0; }
    @Override public int getSpanEnd(Object tag) { return 0; }
    @Override public int getSpanFlags(Object tag) { return 0; }
    @Override public int nextSpanTransition(int start, int limit, Class type) { return limit; }
}
''',
"android/text/GetChars.java": '''package android.text;

public interface GetChars {
    void getChars(int start, int end, char[] dest, int destoff);
}
''',
"android/text/TextPaint.java": '''package android.text;

public class TextPaint extends android.graphics.Paint {
    public TextPaint() { super(); }
    public TextPaint(int flags) { super(); }
}
''',
"android/text/TextWatcher.java": '''package android.text;

public interface TextWatcher {
    void beforeTextChanged(CharSequence s, int start, int count, int after);
    void onTextChanged(CharSequence s, int start, int before, int count);
    void afterTextChanged(Editable s);
}
''',
"android/text/method/MovementMethod.java": '''package android.text.method;

import android.text.Spannable;
import android.view.KeyEvent;
import android.view.MotionEvent;

public interface MovementMethod {
    boolean onKeyDown(android.widget.TextView widget, Spannable buffer, int keyCode, KeyEvent event);
    boolean onKeyUp(android.widget.TextView widget, Spannable buffer, int keyCode, KeyEvent event);
    boolean onKeyOther(android.widget.TextView widget, Spannable buffer, KeyEvent event);
    void onTakeFocus(android.widget.TextView widget, Spannable text, int direction);
    boolean onTrackballEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    boolean onTouchEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    boolean onGenericMotionEvent(android.widget.TextView widget, Spannable text, MotionEvent event);
    void initialize(android.widget.TextView widget, Spannable text);
    boolean canSelectArbitrarily();
}
''',
"android/text/method/KeyListener.java": '''package android.text.method;

import android.text.Editable;
import android.view.KeyEvent;
import android.view.View;

public interface KeyListener {
    int getInputType();
    boolean onKeyDown(View view, Editable text, int keyCode, KeyEvent event);
    boolean onKeyUp(View view, Editable text, int keyCode, KeyEvent event);
    boolean onKeyOther(View view, Editable text, KeyEvent event);
    void clearMetaKeyState(View view, Editable content, int states);
}
''',
"android/net/NetworkInfo.java": '''package android.net;

public class NetworkInfo {
    public enum State { CONNECTING, CONNECTED, SUSPENDED, DISCONNECTING, DISCONNECTED, UNKNOWN }
    public enum DetailedState { IDLE, SCANNING, CONNECTING, AUTHENTICATING, OBTAINING_IPADDR, CONNECTED, SUSPENDED, DISCONNECTING, DISCONNECTED, FAILED, BLOCKED, VERIFYING_POOR_LINK, CAPTIVE_PORTAL_CHECK }
    public NetworkInfo() {}
    public boolean isConnected() { return true; }
    public boolean isAvailable() { return true; }
    public State getState() { return State.CONNECTED; }
    public DetailedState getDetailedState() { return DetailedState.CONNECTED; }
    public int getType() { return 0; }
    public String getTypeName() { return "WIFI"; }
    public String getSubtypeName() { return ""; }
    public String getReason() { return null; }
    public String getExtraInfo() { return null; }
    public boolean isConnectedOrConnecting() { return true; }
    public boolean isFailover() { return false; }
    public boolean isRoaming() { return false; }
}
''',
"android/net/Network.java": '''package android.net;

public class Network {
    public Network() {}
    public int describeContents() { return 0; }
}
''',
"android/net/ConnectivityManager.java": '''package android.net;

import android.content.Context;

public class ConnectivityManager {
    public ConnectivityManager() {}
    public NetworkInfo getActiveNetworkInfo() { return new NetworkInfo(); }
    public Network getActiveNetwork() { return new Network(); }
    public boolean isActiveNetworkMetered() { return false; }
    public static ConnectivityManager from(Context context) { return new ConnectivityManager(); }
}
''',
"android/webkit/WebView.java": '''package android.webkit;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

public class WebView extends View {
    public WebView(Context context) { super(context); }
    public WebView(Context context, AttributeSet attrs) { super(context, attrs); }
    public void loadUrl(String url) {}
    public void loadData(String data, String mimeType, String encoding) {}
    public void loadDataWithBaseURL(String baseUrl, String data, String mimeType, String encoding, String historyUrl) {}
    public void setWebViewClient(WebViewClient client) {}
    public void setWebChromeClient(WebChromeClient client) {}
    public String getUrl() { return null; }
    public void reload() {}
    public void stopLoading() {}
    public boolean canGoBack() { return false; }
    public void goBack() {}
    public void evaluateJavascript(String script, ValueCallback<String> resultCallback) {}
    public void addJavascriptInterface(Object object, String name) {}
    public void removeJavascriptInterface(String name) {}
    public void clearCache(boolean includeDiskFiles) {}
    public WebSettings getSettings() { return new WebSettings(); }
    public interface ValueCallback<T> { void onReceiveValue(T value); }
}
''',
"android/webkit/WebViewClient.java": '''package android.webkit;

public class WebViewClient {
    public WebViewClient() {}
    public boolean shouldOverrideUrlLoading(WebView view, String url) { return false; }
    public void onPageFinished(WebView view, String url) {}
    public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {}
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {}
}
''',
"android/webkit/WebChromeClient.java": '''package android.webkit;

public class WebChromeClient {
    public WebChromeClient() {}
    public void onProgressChanged(WebView view, int newProgress) {}
    public void onReceivedTitle(WebView view, String title) {}
}
''',
"android/webkit/WebSettings.java": '''package android.webkit;

public class WebSettings {
    WebSettings() {}
    public void setJavaScriptEnabled(boolean flag) {}
    public void setDomStorageEnabled(boolean flag) {}
    public void setCacheMode(int mode) {}
    public void setUserAgentString(String ua) {}
    public String getUserAgentString() { return "Andwind WebView"; }
}
''',
"android/media/MediaPlayer.java": '''package android.media;

public class MediaPlayer {
    public MediaPlayer() {}
    public void setDataSource(String path) {}
    public void setDataSource(android.content.Context context, android.net.Uri uri) {}
    public void prepare() {}
    public void prepareAsync() {}
    public void start() {}
    public void pause() {}
    public void stop() {}
    public void reset() {}
    public void release() {}
    public boolean isPlaying() { return false; }
    public void seekTo(int msec) {}
    public int getCurrentPosition() { return 0; }
    public int getDuration() { return 0; }
    public void setVolume(float leftVolume, float rightVolume) {}
    public void setLooping(boolean looping) {}
    public void setOnPreparedListener(OnPreparedListener listener) {}
    public void setOnCompletionListener(OnCompletionListener listener) {}
    public void setOnErrorListener(OnErrorListener listener) {}
    public interface OnPreparedListener { void onPrepared(MediaPlayer mp); }
    public interface OnCompletionListener { void onCompletion(MediaPlayer mp); }
    public interface OnErrorListener { boolean onError(MediaPlayer mp, int what, int extra); }
}
''',
"android/content/res/TypedArray.java": '''package android.content.res;

public class TypedArray {
    TypedArray() {}
    public int getInt(int index, int defValue) { return defValue; }
    public float getFloat(int index, float defValue) { return defValue; }
    public boolean getBoolean(int index, boolean defValue) { return defValue; }
    public int getColor(int index, int defValue) { return defValue; }
    public String getString(int index) { return null; }
    public CharSequence getText(int index) { return null; }
    public int getDimensionPixelSize(int index, int defValue) { return defValue; }
    public int getDimensionPixelOffset(int index, int defValue) { return defValue; }
    public float getDimension(int index, float defValue) { return defValue; }
    public int getResourceId(int index, int defValue) { return defValue; }
    public int length() { return 0; }
    public int getIndexCount() { return 0; }
    public int getIndex(int at) { return 0; }
    public boolean hasValue(int index) { return false; }
    public boolean getValue(int index, android.util.TypedValue outValue) { return false; }
    public void recycle() {}
}
''',
"android/content/res/ColorStateList.java": '''package android.content.res;

public class ColorStateList {
    private final int mDefaultColor;
    private ColorStateList(int color) { mDefaultColor = color; }
    public static ColorStateList valueOf(int color) { return new ColorStateList(color); }
    public int getDefaultColor() { return mDefaultColor; }
    public int getColorForState(int[] stateSet, int defaultColor) { return mDefaultColor; }
    public boolean isStateful() { return false; }
}
''',
"android/util/TypedValue.java": '''package android.util;

public class TypedValue {
    public static final int TYPE_NULL = 0x00;
    public static final int TYPE_REFERENCE = 0x01;
    public static final int TYPE_ATTRIBUTE = 0x02;
    public static final int TYPE_STRING = 0x03;
    public static final int TYPE_FLOAT = 0x04;
    public static final int TYPE_DIMENSION = 0x05;
    public static final int TYPE_FRACTION = 0x06;
    public static final int TYPE_INT_DEC = 0x10;
    public static final int TYPE_INT_HEX = 0x11;
    public static final int TYPE_INT_BOOLEAN = 0x12;
    public static final int TYPE_FIRST_COLOR_INT = 0x1c;
    public static final int TYPE_LAST_COLOR_INT = 0x1f;

    public int type;
    public int data;
    public int resourceId;
    public CharSequence string;

    public TypedValue() {}

    public float getFloat() { return Float.intBitsToFloat(data); }
    public static float complexToFloat(int complex) { return (complex & 0xFFFFFF00) * 0.00390625f; }
    public static float complexToDimension(int data, DisplayMetrics metrics) { return complexToFloat(data); }
    public static int complexToDimensionPixelSize(int data, DisplayMetrics metrics) { return (int) (complexToFloat(data) + 0.5f); }
}
''',
"android/view/ViewConfiguration.java": '''package android.view;

public class ViewConfiguration {
    private static final ViewConfiguration INSTANCE = new ViewConfiguration();
    public ViewConfiguration() {}
    public static ViewConfiguration get(android.content.Context context) { return INSTANCE; }
    public int getScaledTouchSlop() { return 16; }
    public int getScaledDoubleTapSlop() { return 100; }
    public int getScaledMinimumFlingVelocity() { return 50; }
    public int getScaledMaximumFlingVelocity() { return 8000; }
    public int getScaledScrollBarSize() { return 10; }
    public int getScaledPagingTouchSlop() { return 32; }
    public long getScrollBarFadeDuration() { return 250; }
    public int getScrollDefaultDelay() { return 300; }
    public static int getLongPressTimeout() { return 500; }
    public static int getTapTimeout() { return 100; }
    public static int getJumpTapTimeout() { return 500; }
    public static int getDoubleTapTimeout() { return 300; }
    public static int getKeyRepeatTimeout() { return getLongPressTimeout(); }
    public static int getKeyRepeatDelay() { return 50; }
    public static int getHoverTapTimeout() { return 150; }
    public static int getHoverTapSlop() { return 20; }
}
''',
"android/view/ViewTreeObserver.java": '''package android.view;

public final class ViewTreeObserver {
    ViewTreeObserver() {}
    public void addOnGlobalLayoutListener(OnGlobalLayoutListener listener) {}
    public void removeOnGlobalLayoutListener(OnGlobalLayoutListener listener) {}
    public void removeGlobalOnLayoutListener(OnGlobalLayoutListener listener) {}
    public void addOnPreDrawListener(OnPreDrawListener listener) {}
    public void removeOnPreDrawListener(OnPreDrawListener listener) {}
    public void addOnScrollChangedListener(OnScrollChangedListener listener) {}
    public void removeOnScrollChangedListener(OnScrollChangedListener listener) {}
    public void addOnTouchModeChangeListener(OnTouchModeChangeListener listener) {}
    public void removeOnTouchModeChangeListener(OnTouchModeChangeListener listener) {}
    public void addOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}
    public void removeOnWindowFocusChangeListener(OnWindowFocusChangeListener listener) {}
    public void addOnGlobalFocusChangeListener(OnGlobalFocusChangeListener listener) {}
    public void removeOnGlobalFocusChangeListener(OnGlobalFocusChangeListener listener) {}
    public void dispatchOnGlobalLayout() {}
    public boolean dispatchOnPreDraw() { return true; }
    public boolean isAlive() { return true; }
    public interface OnGlobalLayoutListener { void onGlobalLayout(); }
    public interface OnPreDrawListener { boolean onPreDraw(); }
    public interface OnScrollChangedListener { void onScrollChanged(); }
    public interface OnTouchModeChangeListener { void onTouchModeChanged(boolean isInTouchMode); }
    public interface OnWindowFocusChangeListener { void onWindowFocusChanged(boolean hasFocus); }
    public interface OnGlobalFocusChangeListener { void onGlobalFocusChanged(View oldFocus, View newFocus); }
    public interface OnWindowAttachListener { void onWindowAttached(); void onWindowDetached(); }
}
''',
"android/view/Surface.java": '''package android.view;

public class Surface {
    public Surface() {}
    public boolean isValid() { return false; }
    public void release() {}
}
''',
"android/view/animation/Animation.java": '''package android.view.animation;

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
''',
"android/view/animation/Interpolator.java": '''package android.view.animation;

import android.animation.TimeInterpolator;

public interface Interpolator extends TimeInterpolator {
}
''',
"android/view/animation/LinearInterpolator.java": '''package android.view.animation;

public class LinearInterpolator implements Interpolator {
    public LinearInterpolator() {}
    @Override public float getInterpolation(float input) { return input; }
}
''',
"android/view/animation/AccelerateDecelerateInterpolator.java": '''package android.view.animation;

public class AccelerateDecelerateInterpolator implements Interpolator {
    public AccelerateDecelerateInterpolator() {}
    @Override public float getInterpolation(float input) { return (float) (Math.cos((input + 1) * Math.PI) / 2.0f) + 0.5f; }
}
''',
"android/view/animation/AlphaAnimation.java": '''package android.view.animation;

public class AlphaAnimation extends Animation {
    public AlphaAnimation(float fromAlpha, float toAlpha) {}
}
''',
"android/view/animation/TranslateAnimation.java": '''package android.view.animation;

public class TranslateAnimation extends Animation {
    public TranslateAnimation(float fromXDelta, float toXDelta, float fromYDelta, float toYDelta) {}
}
''',
"android/view/animation/ScaleAnimation.java": '''package android.view.animation;

public class ScaleAnimation extends Animation {
    public ScaleAnimation(float fromX, float toX, float fromY, float toY) {}
}
''',
"android/view/animation/RotateAnimation.java": '''package android.view.animation;

public class RotateAnimation extends Animation {
    public RotateAnimation(float fromDegrees, float toDegrees) {}
}
''',
"android/view/animation/AnimationSet.java": '''package android.view.animation;

public class AnimationSet extends Animation {
    public AnimationSet(boolean shareInterpolator) {}
    public void addAnimation(Animation a) {}
}
''',
"android/view/animation/AnimationUtils.java": '''package android.view.animation;

public class AnimationUtils {
    public static long currentAnimationTimeMillis() { return android.os.SystemClock.uptimeMillis(); }
    public static Animation loadAnimation(android.content.Context context, int id) { return new AlphaAnimation(1.0f, 1.0f); }
}
''',
"android/view/ViewPropertyAnimator.java": '''package android.view;

public class ViewPropertyAnimator {
    ViewPropertyAnimator() {}
    public ViewPropertyAnimator alpha(float value) { return this; }
    public ViewPropertyAnimator alphaBy(float value) { return this; }
    public ViewPropertyAnimator translationX(float value) { return this; }
    public ViewPropertyAnimator translationY(float value) { return this; }
    public ViewPropertyAnimator translationXBy(float value) { return this; }
    public ViewPropertyAnimator translationYBy(float value) { return this; }
    public ViewPropertyAnimator scaleX(float value) { return this; }
    public ViewPropertyAnimator scaleY(float value) { return this; }
    public ViewPropertyAnimator scaleXBy(float value) { return this; }
    public ViewPropertyAnimator scaleYBy(float value) { return this; }
    public ViewPropertyAnimator rotation(float value) { return this; }
    public ViewPropertyAnimator rotationX(float value) { return this; }
    public ViewPropertyAnimator rotationY(float value) { return this; }
    public ViewPropertyAnimator x(float value) { return this; }
    public ViewPropertyAnimator y(float value) { return this; }
    public ViewPropertyAnimator xBy(float value) { return this; }
    public ViewPropertyAnimator yBy(float value) { return this; }
    public ViewPropertyAnimator setDuration(long duration) { return this; }
    public ViewPropertyAnimator setStartDelay(long startDelay) { return this; }
    public ViewPropertyAnimator setInterpolator(android.animation.TimeInterpolator interpolator) { return this; }
    public ViewPropertyAnimator setListener(android.animation.Animator.AnimatorListener listener) { return this; }
    public ViewPropertyAnimator setUpdateListener(android.animation.ValueAnimator.AnimatorUpdateListener listener) { return this; }
    public ViewPropertyAnimator withLayer() { return this; }
    public ViewPropertyAnimator withStartAction(Runnable runnable) { return this; }
    public ViewPropertyAnimator withEndAction(Runnable runnable) { return this; }
    public void start() {}
    public void cancel() {}
}
''',
"android/widget/EditText.java": '''package android.widget;

import android.content.Context;

public class EditText extends TextView {
    public EditText(Context context) { super(context); }
    public void setHint(CharSequence hint) {}
    public void setSelection(int index) {}
    public void setSelection(int start, int stop) {}
    public android.text.Editable getText() { return new android.text.SpannableStringBuilder(super.getText()); }
    public void setInputType(int type) {}
    public int getInputType() { return 0; }
    public void setImeOptions(int imeOptions) {}
    public void setOnEditorActionListener(OnEditorActionListener l) {}
    public interface OnEditorActionListener { boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event); }
    public void setError(CharSequence error) {}
    public void setError(CharSequence error, android.graphics.drawable.Drawable icon) {}
}
''',
"android/widget/ProgressBar.java": '''package android.widget;

import android.content.Context;

public class ProgressBar extends View {
    public ProgressBar(Context context) { super(context); }
    public void setProgress(int progress) {}
    public int getProgress() { return 0; }
    public void setMax(int max) {}
    public int getMax() { return 100; }
    public void setIndeterminate(boolean indeterminate) {}
    public boolean isIndeterminate() { return false; }
    public void setSecondaryProgress(int secondaryProgress) {}
    public int getSecondaryProgress() { return 0; }
}
''',
"android/widget/PopupWindow.java": '''package android.widget;

import android.view.View;

public class PopupWindow {
    public PopupWindow() {}
    public PopupWindow(View contentView) {}
    public PopupWindow(int width, int height) {}
    public void setContentView(View contentView) {}
    public View getContentView() { return null; }
    public void setWidth(int width) {}
    public void setHeight(int height) {}
    public int getWidth() { return 0; }
    public int getHeight() { return 0; }
    public void showAsDropDown(View anchor) {}
    public void showAsDropDown(View anchor, int xoff, int yoff) {}
    public void showAtLocation(View parent, int gravity, int x, int y) {}
    public void dismiss() {}
    public void setFocusable(boolean focusable) {}
    public boolean isShowing() { return false; }
    public void setOutsideTouchable(boolean touchable) {}
    public void setTouchable(boolean touchable) {}
    public void setBackgroundDrawable(android.graphics.drawable.Drawable background) {}
    public void setAnimationStyle(int animationStyle) {}
    public void setClippingEnabled(boolean enabled) {}
    public void setOnDismissListener(OnDismissListener onDismissListener) {}
    public interface OnDismissListener { void onDismiss(); }
}
''',
"android/widget/CompoundButton.java": '''package android.widget;

import android.content.Context;

public abstract class CompoundButton extends Button {
    public CompoundButton(Context context) { super(context); }
    public boolean isChecked() { return false; }
    public void setChecked(boolean checked) {}
    public void toggle() {}
    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {}
    public interface OnCheckedChangeListener { void onCheckedChanged(CompoundButton buttonView, boolean isChecked); }
}
''',
"android/widget/CheckBox.java": '''package android.widget;

import android.content.Context;

public class CheckBox extends CompoundButton {
    public CheckBox(Context context) { super(context); }
}
''',
"android/widget/RadioButton.java": '''package android.widget;

import android.content.Context;

public class RadioButton extends CompoundButton {
    public RadioButton(Context context) { super(context); }
}
''',
"android/view/ViewParent.java": '''package android.view;

public interface ViewParent {
    void requestLayout();
    boolean isLayoutRequested();
    void requestTransparentRegion(View child);
    void invalidateChild(View child, android.graphics.Rect r);
    void invalidateChildInParent(int[] location, android.graphics.Rect r);
    ViewParent getParent();
    void requestChildFocus(View child, View focused);
    void clearChildFocus(View child);
    boolean getChildVisibleRect(View child, android.graphics.Rect r, android.graphics.Point offset);
    View focusSearch(View v, int direction);
    View findFocus();
    void bringChildToFront(View child);
    void focusableViewAvailable(View v);
    boolean showContextMenuForChild(View originalView);
    boolean showContextMenuForChild(View originalView, float x, float y);
    void createContextMenu(ContextMenu menu);
    void childDrawableStateChanged(View child);
    void requestDisallowInterceptTouchEvent(boolean disallowIntercept);
    boolean requestChildRectangleOnScreen(View child, android.graphics.Rect rectangle, boolean immediate);
}
''',
"android/view/ContextMenu.java": '''package android.view;

public interface ContextMenu extends Menu {
    ContextMenu setHeaderTitle(int titleRes);
    ContextMenu setHeaderTitle(CharSequence title);
    ContextMenu setHeaderIcon(int iconRes);
    ContextMenu setHeaderIcon(android.graphics.drawable.Drawable icon);
    ContextMenu setHeaderView(View view);
    void clearHeader();
    ContextMenuInfo getContextMenuInfo();
    interface ContextMenuInfo {}
}
''',
"android/view/Menu.java": '''package android.view;

public interface Menu {
    MenuItem add(CharSequence title);
    MenuItem add(int groupId, int itemId, int order, CharSequence title);
    MenuItem add(int titleRes);
    MenuItem add(int groupId, int itemId, int order, int titleRes);
    MenuItem addSubMenu(CharSequence title);
    MenuItem addSubMenu(int groupId, int itemId, int order, CharSequence title);
    SubMenu addSubMenu(int titleRes);
    SubMenu addSubMenu(int groupId, int itemId, int order, int titleRes);
    int addIntentOptions(int groupId, int itemId, int order, android.content.ComponentName caller, android.content.Intent[] specifics, android.content.Intent intent, int flags, MenuItem[] outSpecificItems);
    void removeItem(int id);
    void removeGroup(int groupId);
    void clear();
    void setGroupCheckable(int group, boolean checkable, boolean exclusive);
    void setGroupVisible(int group, boolean visible);
    void setGroupEnabled(int group, boolean enabled);
    boolean hasVisibleItems();
    MenuItem findItem(int id);
    int size();
    MenuItem getItem(int index);
    void close();
    boolean performShortcut(int keyCode, KeyEvent event, int flags);
    boolean isShortcutKey(int keyCode, KeyEvent event);
    boolean performIdentifierAction(int id, int flags);
    void setQwertyMode(boolean isQwerty);
}
''',
"android/view/SubMenu.java": '''package android.view;

public interface SubMenu extends Menu {
    SubMenu setHeaderTitle(int titleRes);
    SubMenu setHeaderTitle(CharSequence title);
    SubMenu setHeaderIcon(int iconRes);
    SubMenu setHeaderIcon(android.graphics.drawable.Drawable icon);
    SubMenu setHeaderView(View view);
    void clearHeader();
    MenuItem getItem();
    SubMenu setIcon(int iconRes);
    SubMenu setIcon(android.graphics.drawable.Drawable icon);
}
''',
"android/view/MenuItem.java": '''package android.view;

public interface MenuItem {
    int getItemId();
    int getGroupId();
    int getOrder();
    MenuItem setTitle(CharSequence title);
    MenuItem setTitle(int title);
    CharSequence getTitle();
    MenuItem setTitleCondensed(CharSequence title);
    CharSequence getTitleCondensed();
    MenuItem setIcon(android.graphics.drawable.Drawable icon);
    MenuItem setIcon(int iconRes);
    android.graphics.drawable.Drawable getIcon();
    MenuItem setIntent(android.content.Intent intent);
    android.content.Intent getIntent();
    MenuItem setShortcut(char numericChar, char alphaChar);
    MenuItem setShortcut(char numericChar, char alphaChar, int numericModifiers, int alphaModifiers);
    MenuItem setNumericShortcut(char numericChar);
    char getNumericShortcut();
    MenuItem setNumericShortcut(char numericChar, int numericModifiers);
    int getNumericModifiers();
    MenuItem setAlphabeticShortcut(char alphaChar);
    char getAlphabeticShortcut();
    MenuItem setAlphabeticShortcut(char alphaChar, int alphaModifiers);
    int getAlphabeticModifiers();
    MenuItem setCheckable(boolean checkable);
    boolean isCheckable();
    MenuItem setChecked(boolean checked);
    boolean isChecked();
    MenuItem setVisible(boolean visible);
    boolean isVisible();
    MenuItem setEnabled(boolean enabled);
    boolean isEnabled();
    boolean hasSubMenu();
    SubMenu getSubMenu();
    MenuItem setOnMenuItemClickListener(OnMenuItemClickListener menuItemClickListener);
    interface OnMenuItemClickListener { boolean onMenuItemClick(MenuItem item); }
    MenuItem setActionView(android.view.View actionView);
    android.view.View getActionView();
    MenuItem setActionView(int resId);
    MenuItem setActionProvider(android.view.ActionProvider actionProvider);
    android.view.ActionProvider getActionProvider();
    boolean expandActionView();
    boolean collapseActionView();
    boolean isActionViewExpanded();
    MenuItem setOnActionExpandListener(OnActionExpandListener listener);
    interface OnActionExpandListener {
        boolean onMenuItemActionExpand(MenuItem item);
        boolean onMenuItemActionCollapse(MenuItem item);
    }
    void setShowAsAction(int actionEnum);
    MenuItem setShowAsActionFlags(int actionEnum);
    int getShowAsAction();
}
''',
"android/view/ActionProvider.java": '''package android.view;

public abstract class ActionProvider {
    public ActionProvider() {}
    public abstract android.view.View onCreateActionView();
    public boolean onPerformDefaultAction() { return false; }
    public boolean hasSubMenu() { return false; }
    public void onPrepareSubMenu(SubMenu subMenu) {}
    public interface VisibilityListener { void onActionProviderVisibilityChanged(boolean isVisible); }
}
''',
"android/view/ViewStub.java": '''package android.view;

import android.content.Context;
import android.util.AttributeSet;

public final class ViewStub extends View {
    public ViewStub(Context context) { super(context); }
    public ViewStub(Context context, AttributeSet attrs) { super(context, attrs); }
    public ViewStub(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs); }
    public void setLayoutResource(int layoutResource) {}
    public int getLayoutResource() { return 0; }
    public void setInflatedId(int inflatedId) {}
    public int getInflatedId() { return 0; }
    public View inflate() { return this; }
    public void setOnInflateListener(OnInflateListener inflateListener) {}
    public interface OnInflateListener { void onInflate(ViewStub stub, View inflated); }
}
''',
"android/widget/Toast.java": '''package android.widget;

import android.content.Context;

public class Toast {
    public static final int LENGTH_SHORT = 0;
    public static final int LENGTH_LONG = 1;
    private final Context mContext;
    private Toast(Context context) { mContext = context; }
    public static Toast makeText(Context context, CharSequence text, int duration) { return new Toast(context); }
    public static Toast makeText(Context context, int resId, int duration) { return new Toast(context); }
    public void show() {}
    public void cancel() {}
    public void setText(CharSequence s) {}
    public void setText(int resId) {}
    public void setDuration(int duration) {}
    public int getDuration() { return 0; }
    public void setGravity(int gravity, int xOffset, int yOffset) {}
    public void setMargin(float horizontalMargin, float verticalMargin) {}
    public android.view.View getView() { return null; }
    public void setView(android.view.View view) {}
}
''',
"android/widget/ListView.java": '''package android.widget;

import android.content.Context;

public class ListView extends ViewGroup {
    public ListView(Context context) { super(context); }
    public void setAdapter(ListAdapter adapter) {}
    public ListAdapter getAdapter() { return null; }
    public void setOnItemClickListener(AdapterView.OnItemClickListener listener) {}
    public void setOnItemLongClickListener(AdapterView.OnItemLongClickListener listener) {}
    public void setSelection(int position) {}
    public int getFirstVisiblePosition() { return 0; }
    public int getLastVisiblePosition() { return 0; }
    public void smoothScrollToPosition(int position) {}
    public void setDivider(android.graphics.drawable.Drawable divider) {}
    public void setDividerHeight(int height) {}
}
''',
"android/widget/AdapterView.java": '''package android.widget;

import android.content.Context;
import android.view.ViewGroup;

public abstract class AdapterView<T extends Adapter> extends ViewGroup {
    public AdapterView(Context context) { super(context); }
    public T getAdapter() { return null; }
    public void setAdapter(T adapter) {}
    public int getSelectedItemPosition() { return 0; }
    public Object getSelectedItem() { return null; }
    public void setOnItemClickListener(OnItemClickListener listener) {}
    public void setOnItemLongClickListener(OnItemLongClickListener listener) {}
    public void setOnItemSelectedListener(OnItemSelectedListener listener) {}
    public interface OnItemClickListener { void onItemClick(AdapterView<?> parent, android.view.View view, int position, long id); }
    public interface OnItemLongClickListener { boolean onItemLongClick(AdapterView<?> parent, android.view.View view, int position, long id); }
    public interface OnItemSelectedListener { void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id); void onNothingSelected(AdapterView<?> parent); }
}
''',
"android/widget/Adapter.java": '''package android.widget;

public interface Adapter {
    void registerDataSetObserver(DataSetObserver observer);
    void unregisterDataSetObserver(DataSetObserver observer);
    int getCount();
    Object getItem(int position);
    long getItemId(int position);
    boolean hasStableIds();
    android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent);
    int getItemViewType(int position);
    int getViewTypeCount();
    boolean isEmpty();
    CharSequence[] getAutofillOptions();
    interface DataSetObserver { void onChanged(); void onInvalidated(); }
}
''',
"android/widget/ListAdapter.java": '''package android.widget;

public interface ListAdapter extends Adapter {
    boolean areAllItemsEnabled();
    boolean isEnabled(int position);
}
''',
"android/os/Trace.java": '''package android.os;

public final class Trace {
    private Trace() {}
    public static void beginSection(String sectionName) {}
    public static void endSection() {}
    public static boolean isEnabled() { return false; }
}
''',
"android/util/Base64.java": '''package android.util;

public class Base64 {
    private Base64() {}
    public static String encodeToString(byte[] input, int flags) { return java.util.Base64.getEncoder().encodeToString(input); }
    public static byte[] decode(String str, int flags) { return java.util.Base64.getDecoder().decode(str); }
    public static byte[] decode(byte[] input, int flags) { return java.util.Base64.getDecoder().decode(input); }
    public static byte[] encode(byte[] input, int flags) { return java.util.Base64.getEncoder().encode(input); }
    public static final int DEFAULT = 0;
    public static final int NO_PADDING = 1;
    public static final int NO_WRAP = 2;
    public static final int CRLF = 4;
    public static final int URL_SAFE = 8;
    public static final int NO_CLOSE = 16;
}
''',
"android/util/ArrayMap.java": '''package android.util;

import java.util.HashMap;

public class ArrayMap<K, V> extends HashMap<K, V> {
    public ArrayMap() {}
    public ArrayMap(int capacity) {}
    public ArrayMap(ArrayMap<K, V> map) { super(map); }
}
''',
"android/util/ArraySet.java": '''package android.util;

import java.util.HashSet;

public class ArraySet<E> extends HashSet<E> {
    public ArraySet() {}
    public ArraySet(int capacity) {}
    public ArraySet(ArraySet<E> set) { super(set); }
    public E valueAt(int index) { return new java.util.ArrayList<>(this).get(index); }
    public int indexOf(Object key) { return new java.util.ArrayList<>(this).indexOf(key); }
    public void append(E value) { add(value); }
}
''',
"android/util/LruCache.java": '''package android.util;

import java.util.LinkedHashMap;

public class LruCache<K, V> {
    private final LinkedHashMap<K, V> map = new LinkedHashMap<>(0, 0.75f, true);
    private final int maxSize;
    public LruCache(int maxSize) { this.maxSize = maxSize; }
    public V get(K key) { return map.get(key); }
    public V put(K key, V value) { return map.put(key, value); }
    public V remove(K key) { return map.remove(key); }
    public void evictAll() { map.clear(); }
    public int size() { return map.size(); }
    public int maxSize() { return maxSize; }
    public int hitCount() { return 0; }
    public int missCount() { return 0; }
    public int createCount() { return 0; }
    public int putCount() { return 0; }
    public int evictionCount() { return 0; }
    protected int sizeOf(K key, V value) { return 1; }
    protected void entryRemoved(boolean evicted, K key, V oldValue, V newValue) {}
    protected V create(K key) { return null; }
}
''',
"android/util/Patterns.java": '''package android.util;

import java.util.regex.Pattern;

public class Patterns {
    private Patterns() {}
    public static final Pattern WEB_URL = Pattern.compile("(?i)\\b(?:https?://|www\\.)\\S+");
    public static final Pattern IP_ADDRESS = Pattern.compile("(?i)\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b");
    public static final Pattern DOMAIN_NAME = Pattern.compile("(?i)\\b[a-z0-9.-]+\\.[a-z]{2,}\\b");
    public static final Pattern EMAIL_ADDRESS = Pattern.compile("(?i)\\b[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}\\b");
    public static final Pattern PHONE = Pattern.compile("(?i)\\b\\+?\\d[\\d -]{7,}\\d\\b");
}
''',
"android/util/Pair.java": '''package android.util;

public class Pair<F, S> {
    public final F first;
    public final S second;
    private Pair(F first, S second) { this.first = first; this.second = second; }
    public static <F, S> Pair<F, S> create(F f, S s) { return new Pair<>(f, s); }
    @Override public boolean equals(Object o) { return false; }
    @Override public int hashCode() { return 0; }
}
''',
"android/util/Size.java": '''package android.util;

public class Size {
    private final int width, height;
    public Size(int width, int height) { this.width = width; this.height = height; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    @Override public boolean equals(Object obj) { return false; }
    @Override public int hashCode() { return width * 32713 + height; }
    @Override public String toString() { return width + "x" + height; }
}
''',
"android/util/AttributeSet.java": '''package android.util;

public interface AttributeSet {
    int getAttributeCount();
    String getAttributeName(int index);
    String getAttributeValue(int index);
    String getAttributeValue(String namespace, String name);
    String getPositionDescription();
    int getAttributeNameResource(int index);
    int getAttributeResourceValue(int index, int defaultValue);
    boolean getAttributeBooleanValue(int index, boolean defaultValue);
    int getAttributeIntValue(int index, int defaultValue);
    float getAttributeFloatValue(int index, float defaultValue);
    int getAttributeListValue(int index, String[] options, int defaultValue);
    String getIdAttribute();
    String getClassAttribute();
    int getIdAttributeResourceValue(int defaultValue);
    int getStyleAttribute();
}
''',
"android/annotation/TargetApi.java": '''package android.annotation;

public @interface TargetApi {
    int value();
}
''',
"android/annotation/SuppressLint.java": '''package android.annotation;

public @interface SuppressLint {
    String[] value();
}
''',
"android/annotation/Nullable.java": '''package android.annotation;

public @interface Nullable {}
''',
"android/annotation/NonNull.java": '''package android.annotation;

public @interface NonNull {}
''',
"android/annotation/RequiresApi.java": '''package android.annotation;

public @interface RequiresApi {
    int value() default 1;
    int api() default 1;
}
''',
"android/annotation/UiThread.java": '''package android.annotation;

public @interface UiThread {}
''',
"android/annotation/WorkerThread.java": '''package android.annotation;

public @interface WorkerThread {}
''',
"android/annotation/MainThread.java": '''package android.annotation;

public @interface MainThread {}
''',
"android/annotation/ColorInt.java": '''package android.annotation;

public @interface ColorInt {}
''',
"android/annotation/Keep.java": '''package android.annotation;

public @interface Keep {}
''',
"android/annotation/RequiresPermission.java": '''package android.annotation;

public @interface RequiresPermission {
    String value() default "";
    String[] allOf() default {};
    String[] anyOf() default {};
    boolean conditional() default false;
}
''',
"android/annotation/IntRange.java": '''package android.annotation;

public @interface IntRange {
    long from() default Long.MIN_VALUE;
    long to() default Long.MAX_VALUE;
}
''',
"android/annotation/FloatRange.java": '''package android.annotation;

public @interface FloatRange {
    double from() default Double.NEGATIVE_INFINITY;
    double to() default Double.POSITIVE_INFINITY;
    boolean fromInclusive() default true;
    boolean toInclusive() default true;
}
''',
"android/annotation/Size.java": '''package android.annotation;

public @interface Size {
    long value() default -1;
    long min() default Long.MIN_VALUE;
    long max() default Long.MAX_VALUE;
    long multiple() default 1;
}
''',
"android/annotation/Discouraged.java": '''package android.annotation;

public @interface Discouraged {
    String message();
}
''',
"android/annotation/OptIn.java": '''package android.annotation;

public @interface OptIn {
    Class<?>[] markerClass();
}
''',
"android/annotation/RequiresOptIn.java": '''package android.annotation;

public @interface RequiresOptIn {
    String level() default "error";
    String message() default "";
}
''',
}

def main():
    root = 'runtime/src'
    n = 0
    for path, content in CLASSES.items():
        full = os.path.join(root, path)
        os.makedirs(os.path.dirname(full), exist_ok=True)
        with open(full, 'w', encoding='utf-8') as f:
            f.write(content)
        n += 1
    print(f'written {n} framework classes')

if __name__ == '__main__':
    main()
