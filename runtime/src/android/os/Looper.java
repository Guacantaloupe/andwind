package android.os;

public final class Looper {
    private static final ThreadLocal<Looper> sThreadLocal = new ThreadLocal<>();

    final MessageQueue mQueue = new MessageQueue();
    private final Thread mThread;

    private Looper() {
        mThread = Thread.currentThread();
    }

    public static void prepare() {
        if (sThreadLocal.get() != null) {
            throw new RuntimeException("Only one Looper may be created per thread");
        }
        sThreadLocal.set(new Looper());
    }

    public static Looper myLooper() {
        return sThreadLocal.get();
    }

    private static volatile Looper sMainLooper;

    public static Looper getMainLooper() {
        Looper m = sMainLooper;
        if (m == null) {
            m = andwind.launcher.RuntimeContext.getMainLooper();
        }
        return m;
    }

    static void markMainLooper(Looper looper) {
        sMainLooper = looper;
    }

    public Thread getThread() {
        return mThread;
    }

    public void quit() {
        mQueue.quit();
    }

    public static void loop() {
        Looper me = myLooper();
        if (me == null) {
            throw new RuntimeException("No Looper; Looper.prepare() wasn't called on this thread.");
        }
        for (;;) {
            Message msg = me.mQueue.next();
            if (msg == null) {
                return;
            }
            msg.target.dispatchMessage(msg);
        }
    }
}
