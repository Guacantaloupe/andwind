package android.view;

import android.content.Context;
import android.util.Log;

public abstract class LayoutInflater {
    protected LayoutInflater() {}

    public static LayoutInflater from(Context context) {
        return new AndwindInflater();
    }

    public static LayoutInflater from(android.view.View view) {
        return new AndwindInflater();
    }

    public View inflate(int resource, ViewGroup root) {
        return inflate(resource, root, root != null);
    }

    public View inflate(int resource, ViewGroup root, boolean attachToRoot) {
        Context ctx = root != null ? root.getContext() : andwind.launcher.RuntimeContext.createStubContext();
        try {
            View v = andwind.res.ResourceStore.inflateLayout(resource, ctx);
            if (attachToRoot && root != null) {
                root.addView(v);
                return root;
            }
            return v;
        } catch (Exception e) {
            Log.e("Andwind", "inflate(0x" + Integer.toHexString(resource) + ") 失败", e);
            return new View(ctx);
        }
    }

    public void setFactory2(Factory2 factory) {}

    public void setFactory(Factory factory) {}

    public interface Factory {
        View onCreateView(String name, Context context, android.util.AttributeSet attrs);
    }

    public interface Factory2 {
        View onCreateView(View parent, String name, Context context, android.util.AttributeSet attrs);
    }

    private static final class AndwindInflater extends LayoutInflater {
    }
}
