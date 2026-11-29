package android.os;

public final class Message {
    public int what;
    public Object obj;
    public Runnable callback;
    Handler target;
    long when;
    Message next;

    private Message() {}

    public static Message obtain() {
        return new Message();
    }

    public void recycle() {
        what = 0;
        obj = null;
        callback = null;
        target = null;
        when = 0;
        next = null;
    }
}
