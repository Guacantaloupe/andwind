package andwind.res;

import java.util.HashMap;
import java.util.Map;

public final class ArscReader {
    public final Map<Integer, String> strings = new HashMap<>();
    public final Map<Integer, String> layoutPaths = new HashMap<>();

    public static ArscReader parse(byte[] d) {
        ArscReader r = new ArscReader();
        r.read(d);
        return r;
    }

    private ArscReader() {}

    private void read(byte[] d) {
        if (u16(d, 0) != 0x0002) {
            throw new IllegalStateException("不是 resources.arsc");
        }
        String[] globalPool = null;
        int pos = 12;
        while (pos < d.length) {
            int type = u16(d, pos);
            int headerSize = u16(d, pos + 2);
            int chunkSize = u32(d, pos + 4);
            if (chunkSize <= 0) {
                break;
            }
            if (type == 0x0001 && globalPool == null) {
                globalPool = stringPool(d, pos);
            } else if (type == 0x0200) {
                readPackage(d, pos, globalPool);
            }
            pos += chunkSize;
        }
    }

    private void readPackage(byte[] d, int pkgStart, String[] globalPool) {
        int pkgId = d[pkgStart + 8] & 0xff;
        int typeStringsOff = u32(d, pkgStart + 268);
        int keyStringsOff = u32(d, pkgStart + 276);

        String[] typeNames = stringPool(d, pkgStart + typeStringsOff);
        String[] keyNames = stringPool(d, pkgStart + keyStringsOff);

        int pos = pkgStart + headerSizeOf(d, pkgStart);
        while (pos < d.length) {
            int type = u16(d, pos);
            if (type == 0x0200) {
                break;
            }
            int size = u32(d, pos + 4);
            if (size <= 0) {
                break;
            }
            if (type == 0x0201) {
                readTypeChunk(d, pos, pkgId, typeNames, keyNames, globalPool);
            }
            pos += size;
        }
    }

    private int headerSizeOf(byte[] d, int pos) {
        return u16(d, pos + 2);
    }

    private void readTypeChunk(byte[] d, int tPos, int pkgId, String[] typeNames,
                               String[] keyNames, String[] globalPool) {
        int typeId = d[tPos + 8] & 0xff;
        int entryCount = u32(d, tPos + 12);
        int entriesStart = u32(d, tPos + 16);
        int headerSize = u16(d, tPos + 2);
        String typeName = typeId - 1 < typeNames.length ? typeNames[typeId - 1] : ("type" + typeId);

        int offsetsBase = tPos + headerSize;
        int entriesBase = tPos + entriesStart;

        for (int i = 0; i < entryCount; i++) {
            int off = u32(d, offsetsBase + i * 4);
            if (off == -1) {
                continue;
            }
            int e = entriesBase + off;
            int flags = u16(d, e + 2);
            if ((flags & 0x0001) != 0) {
                continue;
            }
            int keyIdx = u32(d, e + 4);
            int v = e + u16(d, e);
            int valueType = d[v + 3] & 0xff;
            int data = u32(d, v + 4);
            if (valueType != 0x03) {
                continue;
            }
            String value = data >= 0 && data < globalPool.length ? globalPool[data] : null;
            if (value == null) {
                continue;
            }
            int resId = (pkgId << 24) | (typeId << 16) | i;
            if ("layout".equals(typeName)) {
                layoutPaths.put(resId, value);
            } else if ("string".equals(typeName)) {
                strings.put(resId, value);
            }
        }
    }

    private String[] stringPool(byte[] d, int pos) {
        int count = u32(d, pos + 8);
        int flags = u32(d, pos + 16);
        int stringsStart = u32(d, pos + 20);
        boolean utf8 = (flags & 0x100) != 0;
        String[] pool = new String[count];
        int base = pos + stringsStart;
        for (int i = 0; i < count; i++) {
            int off = u32(d, pos + 28 + i * 4);
            pool[i] = utf8 ? utf8At(d, base + off) : utf16At(d, base + off);
        }
        return pool;
    }

    private String utf8At(byte[] d, int p) {
        int b = d[p++] & 0xff;
        if ((b & 0x80) != 0) {
            p++;
        }
        int byteLen = d[p++] & 0xff;
        if ((byteLen & 0x80) != 0) {
            p++;
            byteLen = ((byteLen & 0x7f) << 8) | (d[p - 1] & 0xff);
        }
        return new String(d, p, byteLen, java.nio.charset.StandardCharsets.UTF_8);
    }

    private String utf16At(byte[] d, int p) {
        int u0 = u16(d, p);
        p += 2;
        int len;
        if ((u0 & 0x8000) != 0) {
            len = ((u0 & 0x7fff) << 16) | u16(d, p);
            p += 2;
        } else {
            len = u0;
        }
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append((char) u16(d, p));
            p += 2;
        }
        return sb.toString();
    }

    private int u16(byte[] d, int off) {
        return (d[off] & 0xff) | ((d[off + 1] & 0xff) << 8);
    }

    private int u32(byte[] d, int off) {
        return (d[off] & 0xff) | ((d[off + 1] & 0xff) << 8)
                | ((d[off + 2] & 0xff) << 16) | ((d[off + 3] & 0xff) << 24);
    }
}
