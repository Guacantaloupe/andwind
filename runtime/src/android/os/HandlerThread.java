package android.os;

public class HandlerThread extends Thread {
    private Looper mLooper;
    public HandlerThread(String name) { super(name); }
    public HandlerThread(String name, int priority) { super(name); }
    @Override public void run() {
        Looper.prepare();
        synchronized (this) { mLooper = Looper.myLooper(); notifyAll(); }
        Looper.loop();
    }
    public Looper getLooper() {
        synchronized (this) {
            while (mLooper == null && isAlive()) {
                try { wait(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
            return mLooper;
        }
    }
    public boolean quit() { if (mLooper != null) { mLooper.quit(); return true; } return false; }
    public boolean quitSafely() { return quit(); }
}
