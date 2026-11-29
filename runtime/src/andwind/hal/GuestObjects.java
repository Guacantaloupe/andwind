package andwind.hal;

import java.util.HashMap;
import java.util.Map;

public final class GuestObjects {
    private static final long HANDLE_BASE = 0x10000000L;
    private static long nextHandle = HANDLE_BASE;
    private static final Map<Long, Object> byHandle = new HashMap<>();
    private static final Map<Object, Long> byObject = new HashMap<>();

    private GuestObjects() {}

    public static synchronized long handleOf(Object o) {
        if (o == null) {
            return 0;
        }
        Long h = byObject.get(o);
        if (h != null) {
            return h;
        }
        long handle = nextHandle++;
        byHandle.put(handle, o);
        byObject.put(o, handle);
        return handle;
    }

    public static synchronized Object objectOf(long handle) {
        return byHandle.get(handle);
    }
}
