package android.net;

public class NetworkInfo {
    public enum State { CONNECTING, CONNECTED, SUSPENDED, DISCONNECTING, DISCONNECTED, UNKNOWN }
    public enum DetailedState { IDLE, SCANNING, CONNECTING, AUTHENTICATING, OBTAINING_IPADDR, CONNECTED, SUSPENDED, DISCONNECTING, DISCONNECTED, FAILED, BLOCKED, VERIFYING_POOR_LINK, CAPTIVE_PORTAL_CHECK }
    public NetworkInfo() {}
    public boolean isConnected() { return true; }
    public boolean isAvailable() { return true; }
    public State getState() { return State.CONNECTED; }
    public DetailedState getDetailedState() { return DetailedState.CONNECTED; }
    public int getType() { return 0; }
    public String getTypeName() { return "WIFI"; }
    public String getSubtypeName() { return ""; }
    public String getReason() { return null; }
    public String getExtraInfo() { return null; }
    public boolean isConnectedOrConnecting() { return true; }
    public boolean isFailover() { return false; }
    public boolean isRoaming() { return false; }
}
