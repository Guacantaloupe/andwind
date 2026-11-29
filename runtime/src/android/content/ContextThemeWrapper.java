package android.content;

public class ContextThemeWrapper extends ContextWrapper {
    public ContextThemeWrapper() {}
    public ContextThemeWrapper(Context base, int themeResId) { super(base); }
    protected void onApplyThemeResource(android.content.res.Resources.Theme theme, int resid, boolean first) {}
    public void setTheme(int resid) {}
    public int getThemeResId() { return 0; }
}
