package android.os;

public class Handler {
    final Looper looper;

    public Handler() {
        this(fallbackLooper());
    }

    private static Looper fallbackLooper() {
        Looper me = Looper.myLooper();
        if (me != null) {
            return me;
        }
        Looper main = Looper.getMainLooper();
        if (main != null) {
            return main;
        }
        throw new RuntimeException("Can't create handler inside thread that has not called Looper.prepare()");
    }

    public Handler(Looper looper) {
        if (looper == null) {
            throw new RuntimeException("Can't create handler inside thread that has not called Looper.prepare()");
        }
        this.looper = looper;
    }

    public boolean post(Runnable r) {
        return postDelayed(r, 0);
    }

    public boolean postDelayed(Runnable r, long delayMillis) {
        Message m = Message.obtain();
        m.callback = r;
        m.when = System.currentTimeMillis() + Math.max(0, delayMillis);
        m.target = this;
        looper.mQueue.enqueue(m);
        return true;
    }

    public boolean sendMessage(Message m) {
        m.target = this;
        m.when = System.currentTimeMillis();
        looper.mQueue.enqueue(m);
        return true;
    }

    public void handleMessage(Message m) {}

    void dispatchMessage(Message m) {
        if (m.callback != null) {
            m.callback.run();
        } else {
            handleMessage(m);
        }
        m.recycle();
    }
}
