package andwind.hal;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class NativeBridge {
    public static final long STUB_BASE = 0x8000000000000000L;

    private static Memory mem;
    private static final List<Stub> stubs = new ArrayList<>();
    private static final List<ElfModule> modules = new ArrayList<>();
    private static boolean debug = false;

    private interface StubFn {
        long apply(Cpu cpu);
    }

    private static final class Stub {
        String name;
        StubFn fn;
    }

    private NativeBridge() {}

    public static Memory mem() {
        if (mem == null) {
            mem = new Memory();
        }
        return mem;
    }

    public static void log(String msg) {
        System.out.println("[native] " + msg);
    }

    public static long stubSymbol(String name) {
        for (int i = 0; i < stubs.size(); i++) {
            if (stubs.get(i).name.equals(name)) {
                return STUB_BASE + (long) i * 8;
            }
        }
        Stub s = new Stub();
        s.name = name;
        s.fn = stubImpl(name);
        stubs.add(s);
        log("为未定义符号生成 stub: " + name);
        return STUB_BASE + (long) (stubs.size() - 1) * 8;
    }

    private static StubFn stubImpl(String name) {
        switch (name) {
            case "memcpy":
                return cpu -> {
                    long dst = cpu.x[0];
                    long src = cpu.x[1];
                    long n = cpu.x[2];
                    byte[] tmp = mem.readBytes(src, (int) n);
                    mem.writeBytes(dst, tmp);
                    return dst;
                };
            case "memset":
                return cpu -> {
                    long dst = cpu.x[0];
                    int v = (int) (cpu.x[1] & 0xff);
                    long n = cpu.x[2];
                    for (long i = 0; i < n; i++) {
                        mem.write8(dst + i, v);
                    }
                    return dst;
                };
            case "memmove":
                return cpu -> {
                    long dst = cpu.x[0];
                    long src = cpu.x[1];
                    long n = cpu.x[2];
                    byte[] tmp = mem.readBytes(src, (int) n);
                    mem.writeBytes(dst, tmp);
                    return dst;
                };
            case "strlen":
                return cpu -> {
                    long p = cpu.x[0];
                    long len = 0;
                    while (mem.read8(p + len) != 0) {
                        len++;
                    }
                    return len;
                };
            default:
                return cpu -> {
                    throw new IllegalStateException("stub 未实现: " + name);
                };
        }
    }

    public static void dispatchStub(Cpu cpu) {
        int idx = (int) ((cpu.pc - STUB_BASE) / 8);
        Stub s = stubs.get(idx);
        long ret = s.fn.apply(cpu);
        cpu.x[0] = ret;
        cpu.pc = cpu.x[30];
    }

    public static void syscall(Cpu cpu) {
        long nr = cpu.x[8];
        Memory m = mem();
        switch ((int) nr) {
            case 93:
                log("guest exit(" + cpu.x[0] + ")");
                cpu.pc = Cpu.RETURN_SENTINEL;
                break;
            case 64: {
                long fd = cpu.x[0];
                long buf = cpu.x[1];
                long len = cpu.x[2];
                byte[] data = m.readBytes(buf, (int) len);
                try {
                    if (fd == 1) {
                        System.out.write(data);
                        System.out.flush();
                    } else if (fd == 2) {
                        System.err.write(data);
                        System.err.flush();
                    }
                } catch (java.io.IOException e) {
                    throw new RuntimeException(e);
                }
                cpu.x[0] = len;
                break;
            }
            default:
                log("未实现 syscall " + nr + "，返回 -ENOSYS");
                cpu.x[0] = -38;
                break;
        }
    }

    public static ElfModule load(Path path) throws Exception {
        ElfModule m = ElfModule.load(mem(), path);
        modules.add(m);
        return m;
    }

    public static void loadLibrary(String name) {
        java.nio.file.Path root = andwind.launcher.RuntimeContext.getAppRoot();
        java.nio.file.Path p = root.resolve("lib").resolve("arm64-v8a")
                .resolve("lib" + name + ".so");
        if (!java.nio.file.Files.exists(p)) {
            p = root.resolve("lib").resolve("armeabi-v7a").resolve("lib" + name + ".so");
        }
        try {
            log("loadLibrary: " + name + " <- " + p);
            load(p);
        } catch (Exception e) {
            throw new UnsatisfiedLinkError("无法加载 " + p + ": " + e.getMessage());
        }
    }

    public static void loadPath(String path) {
        try {
            load(java.nio.file.Paths.get(path));
        } catch (Exception e) {
            throw new UnsatisfiedLinkError("无法加载 " + path + ": " + e.getMessage());
        }
    }

    public static Object invokeJava(String methodId, Object[] args, boolean isStatic) {
        int paren = methodId.indexOf('(');
        String head = methodId.substring(0, paren);
        String desc = methodId.substring(paren);
        int lastDot = head.lastIndexOf('.');
        String className = head.substring(0, lastDot);
        String method = head.substring(lastDot + 1);
        String jniShort = "Java_" + mangle(className) + "_" + mangle(method);
        String jniLong = jniShort + "__" + mangleSig(desc.substring(1, desc.lastIndexOf(')')));
        Long addr = findSymbol(jniLong);
        String used = jniLong;
        if (addr == null) {
            addr = findSymbol(jniShort);
            used = jniShort;
        }
        if (addr == null) {
            throw new UnsatisfiedLinkError("JNI 符号未找到: " + jniLong + " / " + jniShort
                    + " (from " + methodId + ")");
        }
        if (debug) {
            log("invokeJava " + methodId + " -> " + used);
        }
        int argBase = 2;
        long[] cArgs = new long[(args == null ? 0 : args.length) + argBase];
        cArgs[0] = 0;
        cArgs[1] = 0;
        for (int i = 0; i < (args == null ? 0 : args.length); i++) {
            Object a = args[i];
            long v;
            if (a == null) {
                v = 0;
            } else if (a instanceof Number) {
                v = ((Number) a).longValue();
            } else if (a instanceof Boolean) {
                v = (Boolean) a ? 1 : 0;
            } else if (a instanceof Character) {
                v = (Character) a;
            } else {
                v = GuestObjects.handleOf(a);
            }
            cArgs[i + argBase] = v;
        }
        ElfModule m = modules.get(modules.size() - 1);
        long ret = callLong(m, addr, cArgs);
        char retType = desc.charAt(desc.lastIndexOf(')') + 1);
        switch (retType) {
            case 'V': return null;
            case 'J': return ret;
            case 'I': return (int) ret;
            case 'Z': return ret != 0;
            case 'B': return (byte) ret;
            case 'S': return (short) ret;
            case 'C': return (char) ret;
            case 'F': return Float.intBitsToFloat((int) ret);
            case 'D': return Double.longBitsToDouble(ret);
            default:
                if (ret == 0) {
                    return null;
                }
                Object obj = GuestObjects.objectOf(ret);
                if (obj != null) {
                    return obj;
                }
                throw new UnsupportedOperationException(
                        "guest 返回对象句柄 0x" + Long.toHexString(ret) + " 但无映射");
        }
    }

    private static Long findSymbol(String name) {
        for (int i = modules.size() - 1; i >= 0; i--) {
            Long v = modules.get(i).find(name);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private static String mangle(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '_': sb.append("_1"); break;
                case ';': sb.append("_2"); break;
                case '[': sb.append("_3"); break;
                case '/': case '.': sb.append("_"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String mangleSig(String params) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < params.length(); i++) {
            char c = params.charAt(i);
            switch (c) {
                case '_': sb.append("_1"); break;
                case ';': sb.append("_2"); break;
                case '[': sb.append("_3"); break;
                case '/': case '.': sb.append("_"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    public static long callLong(ElfModule m, String symbol, long... args) {
        Long addr = m.find(symbol);
        if (addr == null) {
            throw new IllegalStateException("符号未找到: " + symbol);
        }
        return callLong(m, addr, args);
    }

    public static long callLong(ElfModule m, long addr, long... args) {
        Cpu cpu = new Cpu(m.mem);
        for (int i = 0; i < Math.min(args.length, 8); i++) {
            cpu.x[i] = args[i];
        }
        long sp = cpu.x[31];
        for (int i = 8; i < args.length; i++) {
            m.mem.write64(sp + (i - 8) * 8, args[i]);
        }
        cpu.x[30] = Cpu.RETURN_SENTINEL;
        if (debug) {
            log("call 0x" + Long.toHexString(addr));
        }
        return cpu.run(addr);
    }

    public static void callVoid(ElfModule m, long addr) {
        if (addr == 0) {
            return;
        }
        try {
            Cpu cpu = new Cpu(m.mem);
            cpu.x[30] = Cpu.RETURN_SENTINEL;
            cpu.run(addr);
        } catch (Throwable t) {
            log("init 函数异常: " + t);
        }
    }
}
