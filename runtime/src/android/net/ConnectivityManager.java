package android.net;

import android.content.Context;

public class ConnectivityManager {
    public ConnectivityManager() {}
    public NetworkInfo getActiveNetworkInfo() { return new NetworkInfo(); }
    public Network getActiveNetwork() { return new Network(); }
    public boolean isActiveNetworkMetered() { return false; }
    public static ConnectivityManager from(Context context) { return new ConnectivityManager(); }
}
