package android.content;

import android.os.Bundle;

public abstract class BroadcastReceiver {
    public abstract void onReceive(Context context, Intent intent);
    public final PendingResult goAsync() { return new PendingResult(); }
    public void abortBroadcast() {}
    public boolean isOrderedBroadcast() { return false; }
    public boolean isInitialStickyBroadcast() { return false; }
    public void setResultCode(int code) {}
    public int getResultCode() { return 0; }
    public void setResultData(String data) {}
    public String getResultData() { return null; }
    public void setResultExtras(Bundle extras) {}
    public Bundle getResultExtras(boolean makeMap) { return new Bundle(); }
    public static class PendingResult {
        PendingResult() {}
        public final void finish() {}
        public final void setResultCode(int code) {}
        public final void setResultData(String data) {}
        public final void setResultExtras(Bundle extras) {}
    }
}
