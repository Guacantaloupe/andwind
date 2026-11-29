package android.os;

public final class Process {
    private static final int PID = 20001;
    private static final int UID = 10001;

    private Process() {}

    public static int myPid() {
        return PID;
    }

    public static int myTid() {
        return (int) Thread.currentThread().threadId();
    }

    public static int myUid() {
        return UID;
    }

    public static boolean is64Bit() {
        return true;
    }

    public static boolean isIsolated() {
        return false;
    }

    public static int getUidForName(String name) {
        return UID;
    }

    public static int getPidForName(String name) {
        return -1;
    }

    public static void killProcess(int pid) {
        android.util.Log.i("Andwind", "killProcess(" + pid + ")");
    }

    public static void sendSignal(int pid, int signal) {
    }

    public static long getStartElapsedRealtime() {
        return 0;
    }

    public static long getStartUptimeMillis() {
        return 0;
    }
}
