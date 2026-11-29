package andwind.res;

import java.util.ArrayList;
import java.util.List;

public final class AxmlReader {
    public static final String ANDROID_NS = "http://schemas.android.com/apk/res/android";

    public static class Attr {
        public String ns;
        public String name;
        public int rawValue;
        public String rawStr;
        public int dataType;
        public int data;
    }

    public static class Node {
        public String name;
        public final List<Attr> attrs = new ArrayList<>();
        public final List<Node> children = new ArrayList<>();
        public String text;
    }

    public static Node parse(byte[] data) {
        return new AxmlReader(data).parse();
    }

    private final byte[] d;
    private String[] strings;

    private AxmlReader(byte[] data) {
        this.d = data;
    }

    private Node parse() {
        int type = u16(0);
        if (type != 0x0003) {
            throw new IllegalStateException("不是二进制 XML (type=0x" + Integer.toHexString(type) + ")");
        }
        Node root = null;
        Node current = null;
        int pos = 8;
        while (pos < d.length) {
            int chunkType = u16(pos);
            int headerSize = u16(pos + 2);
            int chunkSize = u32(pos + 4);
            if (chunkSize <= 0) {
                break;
            }
            switch (chunkType) {
                case 0x0001:
                    strings = readStringPool(pos);
                    break;
                case 0x0102: {
                    int nameIdx = u32(pos + 20);
                    Node node = new Node();
                    node.name = str(nameIdx);
                    int attrCount = u16(pos + 28);
                    int attrStart = pos + 16 + u16(pos + 24);
                    for (int i = 0; i < attrCount; i++) {
                        int a = attrStart + i * 20;
                        Attr attr = new Attr();
                        int nsIdx = u32(a);
                        attr.ns = nsIdx == -1 ? null : str(nsIdx);
                        attr.name = str(u32(a + 4));
                        attr.rawValue = u32(a + 8);
                        attr.rawStr = attr.rawValue == -1 ? null : str(attr.rawValue);
                        attr.dataType = d[a + 15] & 0xff;
                        attr.data = u32(a + 16);
                        node.attrs.add(attr);
                    }
                    if (current != null) {
                        current.children.add(node);
                    } else {
                        root = node;
                    }
                    current = node;
                    break;
                }
                case 0x0103:
                    if (current != null) {
                        current = parentOf(root, current);
                    }
                    break;
                case 0x0104:
                    if (current != null) {
                        int textIdx = u32(pos + 16);
                        if (textIdx != -1 && textIdx != 0xFFFFFFFF) {
                            current.text = str(textIdx);
                        }
                    }
                    break;
                default:
                    break;
            }
            pos += chunkSize;
        }
        return root;
    }

    private Node parentOf(Node root, Node node) {
        if (root == node) {
            return null;
        }
        return findParent(root, node);
    }

    private Node findParent(Node parent, Node target) {
        for (Node c : parent.children) {
            if (c == target) {
                return parent;
            }
            Node r = findParent(c, target);
            if (r != null) {
                return r;
            }
        }
        return null;
    }

    private String[] readStringPool(int pos) {
        int count = u32(pos + 8);
        int flags = u32(pos + 16);
        int stringsStart = u32(pos + 20);
        boolean utf8 = (flags & 0x100) != 0;
        String[] pool = new String[count];
        int base = pos + stringsStart;
        for (int i = 0; i < count; i++) {
            int off = u32(pos + 28 + i * 4);
            pool[i] = utf8 ? utf8At(base + off) : utf16At(base + off);
        }
        return pool;
    }

    private String utf8At(int p) {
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

    private String utf16At(int p) {
        int u0 = u16(p);
        p += 2;
        int len;
        if ((u0 & 0x8000) != 0) {
            len = ((u0 & 0x7fff) << 16) | u16(p);
            p += 2;
        } else {
            len = u0;
        }
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append((char) u16(p));
            p += 2;
        }
        return sb.toString();
    }

    private String str(int idx) {
        if (idx < 0 || idx >= strings.length) {
            return null;
        }
        return strings[idx];
    }

    private int u16(int off) {
        return (d[off] & 0xff) | ((d[off + 1] & 0xff) << 8);
    }

    private int u32(int off) {
        return (d[off] & 0xff) | ((d[off + 1] & 0xff) << 8)
                | ((d[off + 2] & 0xff) << 16) | ((d[off + 3] & 0xff) << 24);
    }
}
