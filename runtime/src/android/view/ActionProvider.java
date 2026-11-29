package android.view;

public abstract class ActionProvider {
    public ActionProvider() {}
    public abstract android.view.View onCreateActionView();
    public boolean onPerformDefaultAction() { return false; }
    public boolean hasSubMenu() { return false; }
    public void onPrepareSubMenu(SubMenu subMenu) {}
    public interface VisibilityListener { void onActionProviderVisibilityChanged(boolean isVisible); }
}
