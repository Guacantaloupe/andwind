package android.os;

public final class SystemClock {
    private static final long T0 = System.currentTimeMillis();

    private SystemClock() {}

    public static long currentThreadTimeMillis() {
        return System.currentTimeMillis();
    }

    public static long elapsedRealtime() {
        return System.currentTimeMillis() - T0;
    }

    public static long elapsedRealtimeNanos() {
        return (System.currentTimeMillis() - T0) * 1000000L;
    }

    public static long uptimeMillis() {
        return System.currentTimeMillis() - T0;
    }

    public static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static boolean setCurrentTimeMillis(long millis) {
        return false;
    }
}
