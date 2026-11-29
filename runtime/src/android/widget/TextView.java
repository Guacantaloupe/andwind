package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class TextView extends View {
    private CharSequence mText = "";
    private float mTextSize = 14f;
    private int mTextColor = 0xFF000000;
    private boolean mCentered;

    public TextView(Context context) {
        super(context);
    }

    public void setText(CharSequence text) {
        mText = text == null ? "" : text;
        invalidate();
    }

    public CharSequence getText() {
        return mText;
    }

    public void setTextSize(float size) {
        mTextSize = size;
        invalidate();
    }

    public void setTextColor(int color) {
        mTextColor = color;
        invalidate();
    }

    public void setGravity(int gravity) {
        mCentered = (gravity & 0x11) == 0x11;
    }

    @Override
    protected void onDraw(android.graphics.Canvas canvas) {
        if (mText.length() == 0) {
            return;
        }
        String s = mText.toString();
        int cx = mLeft + mWidth / 2;
        int cy = mTop + mHeight / 2;
        String[] lines = s.split("\n", -1);
        float lineH = mTextSize * 1.35f;
        int startY = (int) (cy - (lineH * (lines.length - 1)) / 2);
        for (int i = 0; i < lines.length; i++) {
            canvas.drawText(lines[i], cx, startY + Math.round(i * lineH),
                    mTextColor, mTextSize, mCentered);
        }
    }
}
