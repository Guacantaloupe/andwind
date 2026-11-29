package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

public class ProgressBar extends View {
    public ProgressBar(Context context) { super(context); }
    public void setProgress(int progress) {}
    public int getProgress() { return 0; }
    public void setMax(int max) {}
    public int getMax() { return 100; }
    public void setIndeterminate(boolean indeterminate) {}
    public boolean isIndeterminate() { return false; }
    public void setSecondaryProgress(int secondaryProgress) {}
    public int getSecondaryProgress() { return 0; }
}
