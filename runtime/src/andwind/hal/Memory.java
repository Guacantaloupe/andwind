package andwind.hal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class Memory {
    public static final long BASE = 0x10000000L;
    public static final long SIZE = 256L * 1024 * 1024;

    private final ByteBuffer buf;
    private long heapTop = BASE + 0x1000000L;
    private long heapEnd = BASE + SIZE - 0x1000000L;

    public Memory() {
        buf = ByteBuffer.allocateDirect((int) SIZE);
        buf.order(ByteOrder.LITTLE_ENDIAN);
    }

    public long malloc(long size) {
        long p = heapTop;
        heapTop += (size + 15) & ~15L;
        if (heapTop > heapEnd) {
            throw new IllegalStateException("guest heap 耗尽");
        }
        return p;
    }

    private int off(long addr) {
        if (addr < BASE || addr >= BASE + SIZE) {
            throw new IllegalStateException("访存越界: 0x" + Long.toHexString(addr));
        }
        return (int) (addr - BASE);
    }

    public byte read8(long addr) {
        return buf.get(off(addr));
    }

    public short read16(long addr) {
        return buf.getShort(off(addr));
    }

    public int read32(long addr) {
        return buf.getInt(off(addr));
    }

    public long read64(long addr) {
        return buf.getLong(off(addr));
    }

    public void write8(long addr, int v) {
        buf.put(off(addr), (byte) v);
    }

    public void write16(long addr, int v) {
        buf.putShort(off(addr), (short) v);
    }

    public void write32(long addr, int v) {
        buf.putInt(off(addr), v);
    }

    public void write64(long addr, long v) {
        buf.putLong(off(addr), v);
    }

    public void writeBytes(long addr, byte[] data) {
        for (int i = 0; i < data.length; i++) {
            write8(addr + i, data[i]);
        }
    }

    public byte[] readBytes(long addr, int len) {
        byte[] out = new byte[len];
        for (int i = 0; i < len; i++) {
            out[i] = read8(addr + i);
        }
        return out;
    }

    public String readCString(long addr) {
        StringBuilder sb = new StringBuilder();
        for (long p = addr; ; p++) {
            int b = read8(p) & 0xff;
            if (b == 0) {
                break;
            }
            sb.append((char) b);
        }
        return sb.toString();
    }
}
