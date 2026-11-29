package android.widget;

import android.content.Context;
import android.view.ViewGroup;
import android.view.View;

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
