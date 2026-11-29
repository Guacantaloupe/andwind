package android.os;

public final class Trace {
    private Trace() {}
    public static void beginSection(String sectionName) {}
    public static void endSection() {}
    public static boolean isEnabled() { return false; }
}
