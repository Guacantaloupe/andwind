package android.os;

public final class MessageQueue {
    private Message head;
    private boolean quitting;

    MessageQueue() {}

    Message next() {
        synchronized (this) {
            for (;;) {
                if (head == null) {
                    if (quitting) {
                        return null;
                    }
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                    continue;
                }
                long now = System.currentTimeMillis();
                long delay = head.when - now;
                if (delay > 0) {
                    try {
                        wait(delay);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return null;
                    }
                    continue;
                }
                Message m = head;
                head = m.next;
                m.next = null;
                return m;
            }
        }
    }

    void enqueue(Message m) {
        synchronized (this) {
            if (quitting) {
                return;
            }
            m.when = Math.max(m.when, System.currentTimeMillis());
            if (head == null || m.when < head.when) {
                m.next = head;
                head = m;
            } else {
                Message cur = head;
                while (cur.next != null && cur.next.when <= m.when) {
                    cur = cur.next;
                }
                m.next = cur.next;
                cur.next = m;
            }
            notifyAll();
        }
    }

    void quit() {
        synchronized (this) {
            quitting = true;
            notifyAll();
        }
    }
}
