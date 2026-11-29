package android.view;

public interface Menu {
    MenuItem add(CharSequence title);
    MenuItem add(int groupId, int itemId, int order, CharSequence title);
    MenuItem add(int titleRes);
    MenuItem add(int groupId, int itemId, int order, int titleRes);
    MenuItem addSubMenu(CharSequence title);
    MenuItem addSubMenu(int groupId, int itemId, int order, CharSequence title);
    SubMenu addSubMenu(int titleRes);
    SubMenu addSubMenu(int groupId, int itemId, int order, int titleRes);
    int addIntentOptions(int groupId, int itemId, int order, android.content.ComponentName caller, android.content.Intent[] specifics, android.content.Intent intent, int flags, MenuItem[] outSpecificItems);
    void removeItem(int id);
    void removeGroup(int groupId);
    void clear();
    void setGroupCheckable(int group, boolean checkable, boolean exclusive);
    void setGroupVisible(int group, boolean visible);
    void setGroupEnabled(int group, boolean enabled);
    boolean hasVisibleItems();
    MenuItem findItem(int id);
    int size();
    MenuItem getItem(int index);
    void close();
    boolean performShortcut(int keyCode, KeyEvent event, int flags);
    boolean isShortcutKey(int keyCode, KeyEvent event);
    boolean performIdentifierAction(int id, int flags);
    void setQwertyMode(boolean isQwerty);
}
