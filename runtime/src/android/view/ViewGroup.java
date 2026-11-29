package android.view;

import java.util.ArrayList;
import java.util.List;

public class ViewGroup extends View {
    private final List<View> mChildren = new ArrayList<>();

    public ViewGroup() {
        super();
    }

    public ViewGroup(android.content.Context context) {
        super(context);
    }

    public void addView(View child) {
        mChildren.add(child);
        requestLayout();
    }

    public int getChildCount() {
        return mChildren.size();
    }

    public View getChildAt(int index) {
        return mChildren.get(index);
    }

    protected void onLayoutChildren() {
        for (View child : mChildren) {
            child.layout(mPaddingLeft, mPaddingTop,
                    mWidth - mPaddingRight, mHeight - mPaddingBottom);
        }
    }

    @Override
    protected final void onLayout() {
        onLayoutChildren();
    }

    @Override
    public View findViewById(int id) {
        if (mId == id) {
            return this;
        }
        for (View child : mChildren) {
            View r = child.findViewById(id);
            if (r != null) {
                return r;
            }
        }
        return null;
    }

    @Override
    public void draw(android.graphics.Canvas canvas) {
        super.draw(canvas);
        for (View child : mChildren) {
            child.draw(canvas);
        }
    }

    public static class LayoutParams {
        public int width = -1;
        public int height = -1;
        public LayoutParams() {}
        public LayoutParams(int width, int height) { this.width = width; this.height = height; }
        public LayoutParams(LayoutParams source) { this.width = source.width; this.height = source.height; }
    }

    public static class MarginLayoutParams extends LayoutParams {
        public int leftMargin, topMargin, rightMargin, bottomMargin;
        public int startMargin, endMargin;
        public MarginLayoutParams() {}
        public MarginLayoutParams(int width, int height) { super(width, height); }
        public MarginLayoutParams(MarginLayoutParams source) {
            super(source);
            leftMargin = source.leftMargin;
            topMargin = source.topMargin;
            rightMargin = source.rightMargin;
            bottomMargin = source.bottomMargin;
        }
        public void setMargins(int left, int top, int right, int bottom) {
            leftMargin = left; topMargin = top; rightMargin = right; bottomMargin = bottom;
        }
        public int getMarginStart() { return startMargin != 0 ? startMargin : leftMargin; }
        public int getMarginEnd() { return endMargin != 0 ? endMargin : rightMargin; }
        public void setMarginStart(int margin) { startMargin = margin; }
        public void setMarginEnd(int margin) { endMargin = margin; }
    }
}