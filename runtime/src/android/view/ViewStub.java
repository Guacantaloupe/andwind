package android.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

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
