package android.view;

public interface MenuItem {
    int getItemId();
    int getGroupId();
    int getOrder();
    MenuItem setTitle(CharSequence title);
    MenuItem setTitle(int title);
    CharSequence getTitle();
    MenuItem setTitleCondensed(CharSequence title);
    CharSequence getTitleCondensed();
    MenuItem setIcon(android.graphics.drawable.Drawable icon);
    MenuItem setIcon(int iconRes);
    android.graphics.drawable.Drawable getIcon();
    MenuItem setIntent(android.content.Intent intent);
    android.content.Intent getIntent();
    MenuItem setShortcut(char numericChar, char alphaChar);
    MenuItem setShortcut(char numericChar, char alphaChar, int numericModifiers, int alphaModifiers);
    MenuItem setNumericShortcut(char numericChar);
    char getNumericShortcut();
    MenuItem setNumericShortcut(char numericChar, int numericModifiers);
    int getNumericModifiers();
    MenuItem setAlphabeticShortcut(char alphaChar);
    char getAlphabeticShortcut();
    MenuItem setAlphabeticShortcut(char alphaChar, int alphaModifiers);
    int getAlphabeticModifiers();
    MenuItem setCheckable(boolean checkable);
    boolean isCheckable();
    MenuItem setChecked(boolean checked);
    boolean isChecked();
    MenuItem setVisible(boolean visible);
    boolean isVisible();
    MenuItem setEnabled(boolean enabled);
    boolean isEnabled();
    boolean hasSubMenu();
    SubMenu getSubMenu();
    MenuItem setOnMenuItemClickListener(OnMenuItemClickListener menuItemClickListener);
    interface OnMenuItemClickListener { boolean onMenuItemClick(MenuItem item); }
    MenuItem setActionView(android.view.View actionView);
    android.view.View getActionView();
    MenuItem setActionView(int resId);
    MenuItem setActionProvider(android.view.ActionProvider actionProvider);
    android.view.ActionProvider getActionProvider();
    boolean expandActionView();
    boolean collapseActionView();
    boolean isActionViewExpanded();
    MenuItem setOnActionExpandListener(OnActionExpandListener listener);
    interface OnActionExpandListener {
        boolean onMenuItemActionExpand(MenuItem item);
        boolean onMenuItemActionCollapse(MenuItem item);
    }
    void setShowAsAction(int actionEnum);
    MenuItem setShowAsActionFlags(int actionEnum);
    int getShowAsAction();
}
