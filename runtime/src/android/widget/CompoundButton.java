package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public abstract class CompoundButton extends Button {
    public CompoundButton(Context context) { super(context); }
    public boolean isChecked() { return false; }
    public void setChecked(boolean checked) {}
    public void toggle() {}
    public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {}
    public interface OnCheckedChangeListener { void onCheckedChanged(CompoundButton buttonView, boolean isChecked); }
}
