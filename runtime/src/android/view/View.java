package android.view;

import android.content.Context;

public class View {
    protected Context mContext;
    public int mLeft;
    public int mTop;
    public int mWidth;
    public int mHeight;
    public int mPaddingLeft;
    public int mPaddingTop;
    public int mPaddingRight;
    public int mPaddingBottom;
    public int mBackgroundColor = 0;
    private int mVisibility = 0;
    public int mId = -1;

    public View() {}

    public View(Context context) {
        mContext = context;
    }

    public View(android.content.Context context, android.util.AttributeSet attrs) {
        mContext = context;
    }

    public View(android.content.Context context, android.util.AttributeSet attrs, int defStyleAttr) {
        mContext = context;
    }

    public Context getContext() {
        return mContext;
    }

    public void setVisibility(int visibility) {
        mVisibility = visibility;
    }

    public int getVisibility() {
        return mVisibility;
    }

    public void setPadding(int left, int top, int right, int bottom) {
        mPaddingLeft = left;
        mPaddingTop = top;
        mPaddingRight = right;
        mPaddingBottom = bottom;
    }

    public void setBackgroundColor(int color) {
        mBackgroundColor = color;
    }

    public final void layout(int left, int top, int right, int bottom) {
        mLeft = left;
        mTop = top;
        mWidth = Math.max(0, right - left);
        mHeight = Math.max(0, bottom - top);
        onLayout();
    }

    protected void onLayout() {}

    public int getWidth() {
        return mWidth;
    }

    public int getHeight() {
        return mHeight;
    }

    public void setId(int id) {
        mId = id;
    }

    public int getId() {
        return mId;
    }

    public View findViewById(int id) {
        if (mId == id) {
            return this;
        }
        return null;
    }

    public void invalidate() {
        andwind.ui.PlatformUI.repaint();
    }

    public void requestLayout() {
        andwind.ui.PlatformUI.relayout();
    }

    public void draw(android.graphics.Canvas canvas) {
        if (mVisibility != 0) {
            return;
        }
        if (mBackgroundColor != 0) {
            canvas.fillRect(mLeft, mTop, mWidth, mHeight, mBackgroundColor);
        }
        onDraw(canvas);
    }

    protected void onDraw(android.graphics.Canvas canvas) {}

    public interface OnClickListener { void onClick(View v); }
    public interface OnLongClickListener { boolean onLongClick(View v); }
    public interface OnTouchListener { boolean onTouch(View v, MotionEvent event); }
    public interface OnAttachStateChangeListener {
        void onViewAttachedToWindow(View v);
        void onViewDetachedFromWindow(View v);
    }
    public interface OnLayoutChangeListener {
        void onLayoutChange(View v, int left, int top, int right, int bottom,
                            int oldLeft, int oldTop, int oldRight, int oldBottom);
    }
    public interface OnScrollChangeListener { void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY); }
    public interface OnCreateContextMenuListener { void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo); }
    public interface OnFocusChangeListener { void onFocusChange(View v, boolean hasFocus); }
    public interface OnGenericMotionListener { boolean onGenericMotion(View v, MotionEvent event); }
    public interface OnHoverListener { boolean onHover(View v, MotionEvent event); }
    public interface OnDragListener { boolean onDrag(View v, Object event); }
    public interface OnSystemUiVisibilityChangeListener { void onSystemUiVisibilityChange(int visibility); }
    public interface OnApplyWindowInsetsListener { Object onApplyWindowInsets(View v, Object insets); }
    public interface OnCapturedPointerListener { boolean onCapturedPointer(View view, MotionEvent event); }
    public interface OnUnhandledKeyEventListener { boolean onUnhandledKeyEvent(View v, KeyEvent event); }

    private OnClickListener mOnClickListener;
    private OnLongClickListener mOnLongClickListener;
    protected boolean mEnabled = true;
    protected boolean mClickable;
    private Object mTag;
    private int mMinWidth, mMinHeight;

    public void setOnClickListener(OnClickListener l) { mOnClickListener = l; mClickable = true; }
    public void setOnLongClickListener(OnLongClickListener l) { mOnLongClickListener = l; }
    public void setOnTouchListener(OnTouchListener l) {}
    public void setOnAttachStateChangeListener(OnAttachStateChangeListener l) {}
    public void addOnAttachStateChangeListener(OnAttachStateChangeListener l) {}
    public void removeOnAttachStateChangeListener(OnAttachStateChangeListener l) {}
    public void setOnLayoutChangeListener(OnLayoutChangeListener l) {}
    public void addOnLayoutChangeListener(OnLayoutChangeListener l) {}
    public void removeOnLayoutChangeListener(OnLayoutChangeListener l) {}
    public void setOnScrollChangeListener(OnScrollChangeListener l) {}
    public void setOnCreateContextMenuListener(OnCreateContextMenuListener l) {}
    public void setOnFocusChangeListener(OnFocusChangeListener l) {}
    public void setOnGenericMotionListener(OnGenericMotionListener l) {}
    public void setOnHoverListener(OnHoverListener l) {}
    public void setOnDragListener(OnDragListener l) {}
    public void setOnSystemUiVisibilityChangeListener(OnSystemUiVisibilityChangeListener l) {}
    public void setOnApplyWindowInsetsListener(OnApplyWindowInsetsListener l) {}
    public void setOnCapturedPointerListener(OnCapturedPointerListener l) {}
    public void setOnUnhandledKeyEventListener(OnUnhandledKeyEventListener l) {}
    public void removeOnUnhandledKeyEventListener(OnUnhandledKeyEventListener listener) {}

    public boolean performClick() {
        if (mOnClickListener != null) {
            mOnClickListener.onClick(this);
            return true;
        }
        return false;
    }

    public boolean callOnClick() { return performClick(); }
    public boolean performLongClick() {
        return mOnLongClickListener != null && mOnLongClickListener.onLongClick(this);
    }

    public void setEnabled(boolean enabled) { mEnabled = enabled; }
    public boolean isEnabled() { return mEnabled; }
    public void setClickable(boolean clickable) { mClickable = clickable; }
    public boolean isClickable() { return mClickable; }
    public void setLongClickable(boolean longClickable) {}
    public boolean isLongClickable() { return false; }
    public void setFocusable(boolean focusable) {}
    public boolean isFocusable() { return false; }
    public void setFocusableInTouchMode(boolean focusableInTouchMode) {}
    public boolean isFocusableInTouchMode() { return false; }
    public boolean isFocused() { return false; }
    public boolean hasFocus() { return false; }
    public void requestFocus() {}
    public void clearFocus() {}
    public boolean requestFocusFromTouch() { return false; }

    public void setTag(Object tag) { mTag = tag; }
    public void setTag(int key, Object tag) {}
    public Object getTag() { return mTag; }
    public Object getTag(int key) { return null; }

    public ViewPropertyAnimator animate() { return new ViewPropertyAnimator(); }
    public ViewTreeObserver getViewTreeObserver() { return new ViewTreeObserver(); }
    public boolean isShown() { return true; }
    public boolean isAttachedToWindow() { return true; }
    public View getRootView() { return this; }
    public ViewParent getParent() { return null; }
    public int getPaddingLeft() { return mPaddingLeft; }
    public int getPaddingTop() { return mPaddingTop; }
    public int getPaddingRight() { return mPaddingRight; }
    public int getPaddingBottom() { return mPaddingBottom; }
    public void setPaddingRelative(int start, int top, int end, int bottom) { setPadding(start, top, end, bottom); }
    public int getPaddingStart() { return mPaddingLeft; }
    public int getPaddingEnd() { return mPaddingRight; }
    public void setMinimumWidth(int minWidth) { mMinWidth = minWidth; }
    public void setMinimumHeight(int minHeight) { mMinHeight = minHeight; }
    public int getMinimumWidth() { return mMinWidth; }
    public int getMinimumHeight() { return mMinHeight; }
    public void setAlpha(float alpha) {}
    public float getAlpha() { return 1.0f; }
    public void setTranslationX(float translationX) {}
    public void setTranslationY(float translationY) {}
    public float getTranslationX() { return 0; }
    public float getTranslationY() { return 0; }
    public void setScaleX(float scaleX) {}
    public void setScaleY(float scaleY) {}
    public void setRotation(float rotation) {}
    public void setRotationX(float rotationX) {}
    public void setRotationY(float rotationY) {}
    public void setElevation(float elevation) {}
    public float getElevation() { return 0; }
    public void setZ(float z) {}
    public void setX(float x) {}
    public void setY(float y) {}
    public float getX() { return mLeft; }
    public float getY() { return mTop; }
    public void setScrollX(int value) {}
    public void setScrollY(int value) {}
    public int getScrollX() { return 0; }
    public int getScrollY() { return 0; }
    public void scrollTo(int x, int y) {}
    public void scrollBy(int x, int y) {}
    public void setLayerType(int layerType, android.graphics.Paint paint) {}
    public void setWillNotDraw(boolean willNotDraw) {}
    public boolean willNotDraw() { return false; }
    public void setDrawingCacheEnabled(boolean enabled) {}
    public void buildDrawingCache() {}
    public void buildDrawingCache(boolean autoScale) {}
    public android.graphics.Bitmap getDrawingCache() { return null; }
    public void destroyDrawingCache() {}
    public void setMeasuredDimension(int measuredWidth, int measuredHeight) { mWidth = measuredWidth; mHeight = measuredHeight; }
    public void forceLayout() {}
    public void post(Runnable action) { android.os.Handler h = new android.os.Handler(andwind.launcher.RuntimeContext.getMainLooper()); h.post(action); }
    public boolean postDelayed(Runnable action, long delayMillis) { android.os.Handler h = new android.os.Handler(andwind.launcher.RuntimeContext.getMainLooper()); return h.postDelayed(action, delayMillis); }
    public boolean removeCallbacks(Runnable action) { return true; }
    public void postInvalidate() { invalidate(); }
    public void postInvalidate(int left, int top, int right, int bottom) { invalidate(); }
    public void postInvalidateDelayed(long delayMilliseconds) { invalidate(); }
    public void postInvalidateOnAnimation() { invalidate(); }
    public void postOnAnimation(Runnable action) { post(action); }
    public void postOnAnimationDelayed(Runnable action, long delayMillis) { postDelayed(action, delayMillis); }
    public int getImportantForAccessibility() { return 0; }
    public void setImportantForAccessibility(int mode) {}
    public void setContentDescription(CharSequence contentDescription) {}
    public CharSequence getContentDescription() { return null; }
    public void setAccessibilityDelegate(Object delegate) {}
    public void setHapticFeedbackEnabled(boolean hapticFeedbackEnabled) {}
    public boolean performHapticFeedback(int feedbackConstant) { return false; }
    public boolean hasOverlappingRendering() { return false; }
    public void setNestedScrollingEnabled(boolean enabled) {}
    public boolean isNestedScrollingEnabled() { return false; }
    public boolean startNestedScroll(int axes) { return false; }
    public void stopNestedScroll() {}
    public boolean hasNestedScrollingParent() { return false; }
    public boolean dispatchNestedScroll(int dxConsumed, int dyConsumed, int dxUnconsumed, int dyUnconsumed, int[] offsetInWindow) { return false; }
    public boolean dispatchNestedPreScroll(int dx, int dy, int[] consumed, int[] offsetInWindow) { return false; }
    public boolean dispatchNestedFling(float velocityX, float velocityY, boolean consumed) { return false; }
    public boolean dispatchNestedPreFling(float velocityX, float velocityY) { return false; }
    public int getScrollBarStyle() { return 0; }
    public void setScrollBarStyle(int style) {}
    public void setVerticalScrollBarEnabled(boolean verticalScrollBarEnabled) {}
    public void setHorizontalScrollBarEnabled(boolean horizontalScrollBarEnabled) {}
    public void setScrollbarFadingEnabled(boolean fadeScrollbars) {}
    public void setOverScrollMode(int overScrollMode) {}
    public int getOverScrollMode() { return 0; }
    public void setHorizontalFadingEdgeEnabled(boolean horizontalFadingEdgeEnabled) {}
    public void setVerticalFadingEdgeEnabled(boolean verticalFadingEdgeEnabled) {}
    public void setFadingEdgeLength(int length) {}
    public void setClipToOutline(boolean clipToOutline) {}
    public void setOutlineProvider(Object provider) {}
    public void setForeground(android.graphics.drawable.Drawable foreground) {}
    public android.graphics.drawable.Drawable getForeground() { return null; }
    public void setBackground(android.graphics.drawable.Drawable background) {}
    public android.graphics.drawable.Drawable getBackground() { return null; }
    public void setBackgroundResource(int resid) {}
    public int getSolidColor() { return 0; }
    public void setActivated(boolean activated) {}
    public boolean isActivated() { return false; }
    public void setSelected(boolean selected) {}
    public boolean isSelected() { return false; }
    public void setPressed(boolean pressed) {}
    public boolean isPressed() { return false; }
    public void setHovered(boolean hovered) {}
    public boolean isHovered() { return false; }
    public void setFitsSystemWindows(boolean fitsSystemWindows) {}
    public boolean getFitsSystemWindows() { return false; }
    public void requestApplyInsets() {}
    public void setSystemUiVisibility(int visibility) {}
    public int getSystemUiVisibility() { return 0; }
    public void dispatchWindowVisibilityChanged(int visibility) {}
    public void bringToFront() {}
    public void clearAnimation() {}
    public void startAnimation(android.view.animation.Animation animation) {}
    public void setAnimation(android.view.animation.Animation animation) {}
    public android.view.animation.Animation getAnimation() { return null; }
    public boolean isInEditMode() { return false; }
    public Object getLayoutParams() { return null; }
    public void setLayoutParams(Object params) {}
}
