package android.util;

public final class Log {
    private Log() {}

    public static int v(String tag, String msg) { return println("V", tag, msg); }
    public static int d(String tag, String msg) { return println("D", tag, msg); }
    public static int i(String tag, String msg) { return println("I", tag, msg); }
    public static int w(String tag, String msg) { return println("W", tag, msg); }
    public static int e(String tag, String msg) { return println("E", tag, msg); }

    public static int e(String tag, String msg, Throwable tr) {
        println("E", tag, msg);
        tr.printStackTrace(System.out);
        return 0;
    }

    private static int println(String level, String tag, String msg) {
        System.out.println(level + "/" + tag + ": " + msg);
        return 0;
    }
}
