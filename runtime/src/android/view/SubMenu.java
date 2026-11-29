package android.view;

public interface SubMenu extends Menu {
    SubMenu setHeaderTitle(int titleRes);
    SubMenu setHeaderTitle(CharSequence title);
    SubMenu setHeaderIcon(int iconRes);
    SubMenu setHeaderIcon(android.graphics.drawable.Drawable icon);
    SubMenu setHeaderView(View view);
    void clearHeader();
    MenuItem getItem();
    SubMenu setIcon(int iconRes);
    SubMenu setIcon(android.graphics.drawable.Drawable icon);
}
