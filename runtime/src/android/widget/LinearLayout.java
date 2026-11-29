package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class LinearLayout extends ViewGroup {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    private int mOrientation = HORIZONTAL;

    public LinearLayout(Context context) {
        super(context);
    }

    public void setOrientation(int orientation) {
        mOrientation = orientation;
        requestLayout();
    }

    @Override
    protected void onLayoutChildren() {
        int n = getChildCount();
        if (n == 0) {
            return;
        }
        int innerW = mWidth - mPaddingLeft - mPaddingRight;
        int innerH = mHeight - mPaddingTop - mPaddingBottom;
        if (mOrientation == VERTICAL) {
            int each = innerH / n;
            for (int i = 0; i < n; i++) {
                View c = getChildAt(i);
                c.layout(mPaddingLeft, mPaddingTop + i * each,
                        mPaddingLeft + innerW, mPaddingTop + (i + 1) * each);
            }
        } else {
            int each = innerW / n;
            for (int i = 0; i < n; i++) {
                View c = getChildAt(i);
                c.layout(mPaddingLeft + i * each, mPaddingTop,
                        mPaddingLeft + (i + 1) * each, mPaddingTop + innerH);
            }
        }
    }
}
