package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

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
