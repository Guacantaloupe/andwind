package android.view;

public interface ContextMenu extends Menu {
    ContextMenu setHeaderTitle(int titleRes);
    ContextMenu setHeaderTitle(CharSequence title);
    ContextMenu setHeaderIcon(int iconRes);
    ContextMenu setHeaderIcon(android.graphics.drawable.Drawable icon);
    ContextMenu setHeaderView(View view);
    void clearHeader();
    ContextMenuInfo getContextMenuInfo();
    interface ContextMenuInfo {}
}
