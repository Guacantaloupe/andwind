package andwind.res;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

public final class LayoutInflater {
    private static final Map<String, String> WIDGETS = new HashMap<>();

    static {
        WIDGETS.put("LinearLayout", "android.widget.LinearLayout");
        WIDGETS.put("FrameLayout", "android.widget.FrameLayout");
        WIDGETS.put("RelativeLayout", "android.widget.RelativeLayout");
        WIDGETS.put("ScrollView", "android.widget.ScrollView");
        WIDGETS.put("TextView", "android.widget.TextView");
        WIDGETS.put("Button", "android.widget.Button");
        WIDGETS.put("ImageView", "android.widget.ImageView");
        WIDGETS.put("View", "android.view.View");
    }

    private LayoutInflater() {}

    public static View inflate(AxmlReader.Node node, Context context) {
        View view = create(node.name, context);
        applyGeneric(view, node);
        applySpecific(view, node);
        if (node.text != null && view instanceof android.widget.TextView) {
            ((android.widget.TextView) view).setText(node.text);
        }
        if (view instanceof ViewGroup) {
            for (AxmlReader.Node child : node.children) {
                View cv = inflate(child, context);
                ((ViewGroup) view).addView(cv);
            }
        }
        return view;
    }

    private static View create(String name, Context context) {
        String clsName = WIDGETS.get(name);
        if (clsName == null) {
            if (name.contains(".")) {
                clsName = name;
            } else {
                Log.w("Andwind", "未知控件 " + name + "，以 View 兜底");
                return new View(context);
            }
        }
        try {
            Class<?> cls = Class.forName(clsName, true, LayoutInflater.class.getClassLoader());
            try {
                Constructor<?> ctor = cls.getConstructor(Context.class);
                return (View) ctor.newInstance(context);
            } catch (NoSuchMethodException e) {
                return (View) cls.getDeclaredConstructor().newInstance();
            }
        } catch (Exception e) {
            Log.w("Andwind", "控件 " + clsName + " 创建失败: " + e + "，以 View 兜底");
            return new View(context);
        }
    }

    private static void applyGeneric(View view, AxmlReader.Node node) {
        for (AxmlReader.Attr a : node.attrs) {
            if (!AxmlReader.ANDROID_NS.equals(a.ns)) {
                continue;
            }
            switch (a.name) {
                case "id":
                    if (a.dataType == 0x01) {
                        view.setId(a.data);
                    }
                    break;
                case "background":
                    if (a.dataType >= 0x1c && a.dataType <= 0x1f) {
                        view.setBackgroundColor(a.data);
                    }
                    break;
                case "padding":
                    int p = toPx(a);
                    view.setPadding(p, p, p, p);
                    break;
                case "paddingLeft":
                    view.setPadding(toPx(a), view.mPaddingTop, view.mPaddingRight, view.mPaddingBottom);
                    break;
                case "paddingTop":
                    view.setPadding(view.mPaddingLeft, toPx(a), view.mPaddingRight, view.mPaddingBottom);
                    break;
                case "visibility":
                    view.setVisibility(a.data);
                    break;
                default:
                    break;
            }
        }
    }

    private static void applySpecific(View view, AxmlReader.Node node) {
        if (!(view instanceof android.widget.TextView)) {
            return;
        }
        android.widget.TextView tv = (android.widget.TextView) view;
        for (AxmlReader.Attr a : node.attrs) {
            if (!AxmlReader.ANDROID_NS.equals(a.ns)) {
                continue;
            }
            switch (a.name) {
                case "text":
                    tv.setText(resolveText(a));
                    break;
                case "textColor":
                    if (a.dataType >= 0x1c && a.dataType <= 0x1f) {
                        tv.setTextColor(a.data);
                    }
                    break;
                case "textSize":
                    tv.setTextSize(toFloat(a));
                    break;
                case "gravity":
                    tv.setGravity(a.data);
                    break;
                default:
                    break;
            }
        }
    }

    private static CharSequence resolveText(AxmlReader.Attr a) {
        if (a.dataType == 0x03) {
            return a.rawValue != -1 ? rawString(a) : null;
        }
        if (a.dataType == 0x01) {
            String s = ResourceStore.getString(a.data);
            if (s != null) {
                return s;
            }
        }
        return a.rawValue != -1 ? rawString(a) : "";
    }

    private static String rawString(AxmlReader.Attr a) {
        return a.rawStr != null ? a.rawStr : "";
    }

    private static int toPx(AxmlReader.Attr a) {
        return Math.round(toFloat(a));
    }

    private static float toFloat(AxmlReader.Attr a) {
        if (a.dataType == 0x05) {
            return complexToFloat(a.data);
        }
        return (float) a.data;
    }

    private static float complexToFloat(int complex) {
        float mantissa = (complex & 0xffffff00);
        int radix = (complex >> 4) & 0x3;
        final float[] mults = {1.0f / 256, 1.0f / 65536, 1.0f / 16777216, 1.0f / 4294967296L};
        return mantissa * mults[radix];
    }
}
