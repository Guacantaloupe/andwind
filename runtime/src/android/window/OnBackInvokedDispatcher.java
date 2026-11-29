package android.window;

public interface OnBackInvokedDispatcher {
    int PRIORITY_DEFAULT = 0;
    int PRIORITY_OVERLAY = 100;
    int PRIORITY_SYSTEM = -1000;

    void registerOnBackInvokedCallback(int priority, OnBackInvokedCallback callback);

    void unregisterOnBackInvokedCallback(OnBackInvokedCallback callback);

    static OnBackInvokedDispatcher create() {
        return new OnBackInvokedDispatcher() {
            @Override
            public void registerOnBackInvokedCallback(int priority, OnBackInvokedCallback callback) {}

            @Override
            public void unregisterOnBackInvokedCallback(OnBackInvokedCallback callback) {}
        };
    }
}
