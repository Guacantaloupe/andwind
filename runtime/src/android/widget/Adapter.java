package android.widget;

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
