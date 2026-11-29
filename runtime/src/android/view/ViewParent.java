package android.view;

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
