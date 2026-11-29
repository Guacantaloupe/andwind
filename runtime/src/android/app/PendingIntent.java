package android.app;

import android.content.Context;
import android.content.Intent;
import android.os.Parcelable;

public final class PendingIntent implements Parcelable {
    private PendingIntent() {}
    public static PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags, android.os.Bundle options) { return new PendingIntent(); }
    public static PendingIntent getBroadcast(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getService(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public static PendingIntent getForegroundService(Context context, int requestCode, Intent intent, int flags) { return new PendingIntent(); }
    public void send() {}
    public void send(int code) {}
    public int describeContents() { return 0; }
    public void writeToParcel(android.os.Parcel dest, int flags) {}
}
