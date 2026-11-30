package andwind.tools;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.GeneratorAdapter;
import org.objectweb.asm.commons.Method;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;

public final class NativeFix {
    private static final Type BRIDGE = Type.getObjectType("andwind/hal/NativeBridge");
    private static final Method INVOKE_JAVA = new Method("invokeJava",
            "(Ljava/lang/String;[Ljava/lang/Object;Z)Ljava/lang/Object;");
    private static final Method LOAD_LIBRARY = new Method("loadLibrary", "(Ljava/lang/String;)V");
    private static final Method LOAD_PATH = new Method("loadPath", "(Ljava/lang/String;)V");

    private static Map<String, Boolean> sAssignCache = new HashMap<>();

    private NativeFix() {}

    private static boolean isAssignable(String c, String r) {
        if (c.equals(r) || r.equals("java/lang/Object")) {
            return true;
        }
        String key = c + "<:" + r;
        Boolean hit = sAssignCache.get(key);
        if (hit != null) {
            return hit;
        }
        boolean result;
        try {
            ClassLoader cl = NativeFix.class.getClassLoader();
            Class<?> cc = Class.forName(c.replace('/', '.'), false, cl);
            Class<?> rc = Class.forName(r.replace('/', '.'), false, cl);
            result = rc.isAssignableFrom(cc);
        } catch (Throwable t) {
            if (Boolean.getBoolean("andwind.dbgrt")) {
                System.err.println("[DBG-IA] FAIL " + c + " <: " + r + " : " + t);
            }
            result = false;
        }
        if (sAssignCache.size() > 500000) {
            sAssignCache.clear();
        }
        sAssignCache.put(key, result);
        return result;
    }

    private static int countArgSlots(String desc) {
        int i = desc.indexOf('(') + 1;
        int n = 0;
        while (desc.charAt(i) != ')') {
            char ch = desc.charAt(i);
            if (ch == 'J' || ch == 'D') {
                n += 2;
                i++;
            } else if (ch == '[') {
                n++;
                while (desc.charAt(i) == '[') {
                    i++;
                }
                if (desc.charAt(i) == 'L') {
                    while (desc.charAt(i) != ';') {
                        i++;
                    }
                }
                i++;
            } else if (ch == 'L') {
                n++;
                while (desc.charAt(i) != ';') {
                    i++;
                }
                i++;
            } else {
                n++;
                i++;
            }
        }
        return n;
    }

    /** 层次查询用的完整 jar（app_raw），由 main 注入。 */
    private static java.util.jar.JarFile sHier;

    /** 类信息：superName / 接口与否 / 声明的构造器（从层次 jar 原始字节解析，带缓存）。 */
    private static final class ClassInfo {
        final String superName;
        final boolean isInterface;
        final java.util.Set<String> ctors = new java.util.HashSet<>();

        ClassInfo(String superName, boolean isInterface) {
            this.superName = superName;
            this.isInterface = isInterface;
        }

        boolean declares(String name, String desc) {
            return name.equals("<init>") && ctors.contains(desc);
        }

        /** 无声明构造器的非接口类会被 visitEnd 合成 public <init>()V。 */
        boolean willSynthesizeDefaultCtor() {
            return !isInterface && ctors.isEmpty();
        }
    }

    private static final java.util.Map<String, ClassInfo> sClassInfoCache = new java.util.HashMap<>();

    static ClassInfo getClassInfo(String cls) {
        ClassInfo hit = sClassInfoCache.get(cls);
        if (hit != null) {
            return hit;
        }
        ClassInfo ci = null;
        try {
            java.util.jar.JarFile hf = sHier;
            java.util.jar.JarEntry e = hf == null ? null : hf.getJarEntry(cls + ".class");
            if (e != null) {
                byte[] data;
                try (InputStream in = hf.getInputStream(e)) {
                    data = in.readAllBytes();
                }
                ClassReader scr = new ClassReader(data);
                String[] sup = new String[1];
                boolean[] iface = new boolean[1];
                java.util.Set<String> ctorSet = new java.util.HashSet<>();
                scr.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override
                    public void visit(int version, int access, String name, String signature,
                                      String superName, String[] interfaces) {
                        sup[0] = superName;
                        iface[0] = (access & Opcodes.ACC_INTERFACE) != 0;
                    }

                    @Override
                    public MethodVisitor visitMethod(int a, String n, String d,
                                                     String sig, String[] ex) {
                        if ("<init>".equals(n)) {
                            ctorSet.add(d);
                        }
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);
                ci = new ClassInfo(sup[0], iface[0]);
                ci.ctors.addAll(ctorSet);
            }
        } catch (Throwable t) {
            ci = null;
        }
        if (sClassInfoCache.size() > 200000) {
            sClassInfoCache.clear();
        }
        sClassInfoCache.put(cls, ci);
        return ci;
    }

    /** anc 是否在 cls 的超类链上（基于层次 jar 走查，不加载类）。 */
    static boolean isAncestorInJar(String anc, String cls) {
        String cur = cls;
        for (int depth = 0; depth < 64 && cur != null; depth++) {
            if (cur.equals(anc)) {
                return true;
            }
            if (cur.equals("java/lang/Object")) {
                return false;
            }
            ClassInfo ci = getClassInfo(cur);
            if (ci == null) {
                return false;
            }
            cur = ci.superName;
        }
        return false;
    }

    /**
     * Dalvik 语义构造器解析：沿超类链找第一个声明了 &lt;init&gt;desc 的类。
     * 无声明构造器的非接口类视为声明了 ()V（visitEnd 将合成）。
     * 返回 "owner" 或 null。
     */
    static String resolveCtorChain(String cls, String desc) {
        String key = cls + "|" + desc;
        String hit = sResolveCache.get(key);
        if (hit != null) {
            return hit.isEmpty() ? null : hit;
        }
        String result = null;
        String cur = cls;
        for (int depth = 0; depth < 64 && cur != null; depth++) {
            ClassInfo ci = getClassInfo(cur);
            if (ci == null) {
                break;
            }
            if (ci.declares("<init>", desc)
                    || ("()V".equals(desc) && ci.willSynthesizeDefaultCtor())) {
                result = cur;
                break;
            }
            if (cur.equals("java/lang/Object")) {
                break;
            }
            cur = ci.superName;
        }
        if (sResolveCache.size() > 300000) {
            sResolveCache.clear();
        }
        sResolveCache.put(key, result == null ? "" : result);
        return result;
    }

    private static final java.util.Map<String, String> sResolveCache = new java.util.HashMap<>();

    /** 超类（层次 jar 原始字节）是否有 ()V 构造器——声明了，或将会被 visitEnd 合成。 */
    static boolean superHasDefaultCtor(String superName) {
        ClassInfo ci = getClassInfo(superName);
        return ci != null && (ci.declares("<init>", "()V") || ci.willSynthesizeDefaultCtor());
    }

    static void pushDefaultArg(org.objectweb.asm.commons.GeneratorAdapter g, Type t) {
        switch (t.getSort()) {
            case Type.LONG:
                g.push(0L);
                break;
            case Type.FLOAT:
                g.push(0.0f);
                break;
            case Type.DOUBLE:
                g.push(0.0d);
                break;
            case Type.OBJECT:
            case Type.ARRAY:
                g.visitInsn(Opcodes.ACONST_NULL);
                break;
            default:
                g.push(0);
                break;
        }
    }

    /** 简易栈/局部变量模拟器（自实现，确定性行为）。 */
    private static final class SelfTracker {
        final java.util.List<Object> stack = new java.util.ArrayList<>();
        final java.util.List<Object> locals;
        final String retInternal;
        final boolean isStatic;

        SelfTracker(String owner, int access, String name, String desc) {
            this.isStatic = (access & Opcodes.ACC_STATIC) != 0;
            this.locals = new java.util.ArrayList<>();
            if (!isStatic) {
                locals.add("this");
            }
            for (Type t : Type.getArgumentTypes(desc)) {
                locals.add(slotOf(t));
                if (t.getSort() == Type.LONG || t.getSort() == Type.DOUBLE) {
                    locals.add("int");
                }
            }
            String ret = Type.getReturnType(desc).getDescriptor();
            this.retInternal = ret.startsWith("L") ? ret.substring(1, ret.length() - 1) : null;
        }

        private static String slotOf(Type t) {
            if (t.getSort() == Type.OBJECT) {
                return "obj";
            }
            if (t.getSort() == Type.ARRAY) {
                return "arr";
            }
            return "int";
        }

        String ret() {
            return retInternal;
        }

        Object top() {
            return stack.isEmpty() ? null : stack.get(stack.size() - 1);
        }

        void push(Object v) {
            stack.add(v);
        }

        Object pop() {
            return stack.isEmpty() ? "obj" : stack.remove(stack.size() - 1);
        }

        void clear() {
            stack.clear();
        }
    }

    private static String classOf(Object v) {
        if (v instanceof String) {
            String s = (String) v;
            if (s.startsWith("uninit:")) {
                return s.substring("uninit:".length());
            }
            if (s.equals("obj") || s.equals("null") || s.equals("this") || s.equals("arr")
                    || s.equals("int")) {
                return null;
            }
            return s;
        }
        return null;
    }

    /** new/init 修复 + areturn 前补 checkcast。 */
    private static final class TypeRepairAdapter extends MethodVisitor {
        private final SelfTracker tr;
        private final boolean allCast;
        private final String ownerClass;
        /** 与 TypeRepairAdapter2 共享：当前 field 指令的 objectref 跟踪类型（String.valueOf 编码）。 */
        private final String[] ownerRefBox;
        /** 当前方法的针对性指令补丁（由 CV 在 visitMethod 时注入）。 */
        private String[] curPatch;
        /** 当前方法的针对性指令补丁（由 CV 在 visitMethod 时注入）。 */

        TypeRepairAdapter(MethodVisitor mv, SelfTracker tracker, boolean allCast,
                          String ownerClass, String[] ownerRefBox) {
            super(Opcodes.ASM9, mv);
            this.tr = tracker;
            this.allCast = allCast;
            this.ownerClass = ownerClass;
            this.ownerRefBox = ownerRefBox;
        }

        void setCurPatch(String[] patch) {
            this.curPatch = patch;
        }

        private java.util.ArrayDeque<String> objNewBuf = new java.util.ArrayDeque<>();
        private boolean dbgHere;

        private void flushObjNewBuf() {
            while (!objNewBuf.isEmpty()) {
                String item = objNewBuf.pollFirst();
                String[] parts = item.split("\\|", -1);
                switch (parts[0]) {
                    case "new":
                        super.visitTypeInsn(Opcodes.NEW, parts[1]);
                        break;
                    case "dup":
                        super.visitInsn(Opcodes.DUP);
                        break;
                    case "init":
                        // init|<owner>：按原所有者发出（含 Object）
                        super.visitMethodInsn(Opcodes.INVOKESPECIAL, parts[1], "<init>", "()V", false);
                        tr.pop();
                        tr.push(parts[1]);
                        break;
                    default:
                        break;
                }
            }
        }

        @Override
        public void visitTypeInsn(int opcode, String type) {
            if (Boolean.getBoolean("andwind.dbgrt")) {
                System.err.println("[DBG-TI] op=" + opcode + " type=" + type + " bufsize=" + objNewBuf.size());
            }
            if (opcode == Opcodes.NEW) {
                if (Boolean.getBoolean("andwind.dbgrt")) {
                    System.err.println("[DBG-ON] buffered NEW " + type);
                }
                objNewBuf.add("new|" + type);
                tr.push("uninit:" + type);
                return;
            }
            if (Boolean.getBoolean("andwind.dbgrt") && opcode == Opcodes.CHECKCAST) {
                System.err.println("[DBG-ON] cc=" + type + " bufsize=" + objNewBuf.size()
                        + " items=" + objNewBuf);
            }
            if (opcode == Opcodes.CHECKCAST && !type.equals("java/lang/Object")
                    && objNewBuf.size() >= 3) {
                String[] items = objNewBuf.toArray(new String[0]);
                if (items[0].startsWith("new|") && items[1].equals("dup")
                        && items[2].startsWith("init")) {
                    String x = items[0].substring(4);
                    // 仅当 checkcast 目标是 new 类的子类（type <: X，或 Object 原案）时才改写为 new type
                    boolean canRewrite = x.equals("java/lang/Object") || isAncestorInJar(x, type);
                    if (canRewrite) {
                        objNewBuf.clear();
                        tr.pop();
                        super.visitTypeInsn(Opcodes.NEW, type);
                        super.visitInsn(Opcodes.DUP);
                        super.visitMethodInsn(Opcodes.INVOKESPECIAL, type, "<init>", "()V", false);
                        super.visitTypeInsn(Opcodes.CHECKCAST, type);
                        tr.pop();
                        tr.push("uninit:" + type);
                        tr.pop();
                        tr.push(type);
                        return;
                    }
                }
            }
            flushObjNewBuf();
            if (opcode == Opcodes.NEW) {
                tr.push("uninit:" + type);
            } else if (opcode == Opcodes.ANEWARRAY || opcode == Opcodes.NEWARRAY) {
                tr.pop();
                tr.push("arr");
            } else if (opcode == Opcodes.CHECKCAST) {
                if (Boolean.getBoolean("andwind.dbgrt")) {
                    System.err.println("[DBG-CC] owner=" + ownerClass + " type=" + type
                            + " assignable=" + isAssignable(ownerClass, type));
                }
                boolean patched = false;
                if (curPatch != null) {
                    for (String p : curPatch) {
                        if (p.startsWith("CHECKCAST:")) {
                            String[] kv = p.substring(10).split("->", -1);
                            if (kv.length == 2 && kv[0].equals(type)) {
                                if (System.getenv("ANDWIND_DBG") != null) {
                                    System.err.println("[DBG-CCPATCH] " + ownerClass
                                            + " " + type + " -> " + kv[1]);
                                }
                                type = kv[1];
                                patched = true;
                                break;
                            }
                        }
                    }
                }
                if (!patched && allCast && !type.equals(ownerClass)
                        && !type.equals("java/lang/Object")
                        && isAssignable(ownerClass, type)) {
                    // 收窄前提：栈顶已可证明是当前类（否则会把接口引用错窄化成具体类，运行时 CCE）
                    Object top = tr.top();
                    String tc = classOf(top);
                    if (tc != null && (tc.equals(ownerClass) || isAssignable(tc, ownerClass))) {
                        type = ownerClass;
                    }
                }
                tr.pop();
                tr.push(type);
            } else if (opcode == Opcodes.INSTANCEOF) {
                tr.pop();
                tr.push("int");
            } else {
                tr.push("obj");
            }
            super.visitTypeInsn(opcode, type);
        }

        @Override
        public void visitLabel(Label label) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            super.visitLabel(label);
        }

        @Override
        public void visitFrame(int type, int numLocal, Object[] local,
                               int numStack, Object[] stack) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            super.visitFrame(type, numLocal, local, numStack, stack);
        }

        @Override
        public void visitLineNumber(int line, Label start) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            super.visitLineNumber(line, start);
        }

        @Override
        public void visitVarInsn(int opcode, int var) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            if (opcode == Opcodes.ALOAD) {
                tr.push(var < tr.locals.size() ? tr.locals.get(var) : "obj");
            } else if (opcode == Opcodes.ASTORE) {
                Object v = tr.pop();
                while (tr.locals.size() <= var) {
                    tr.locals.add("int");
                }
                tr.locals.set(var, v);
            } else if (opcode >= Opcodes.ISTORE && opcode <= Opcodes.SASTORE) {
                tr.pop();
            } else if (opcode >= Opcodes.ILOAD && opcode <= Opcodes.SALOAD) {
                tr.push("int");
            }
            super.visitVarInsn(opcode, var);
        }

        @Override
        public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
            ownerRefBox[0] = "";
            char c0 = descriptor.charAt(0);
            if (Boolean.getBoolean("andwind.dbgrt") && !objNewBuf.isEmpty()) {
                System.err.println("[DBG-FI] op=" + opcode + " field=" + name
                        + " desc=" + descriptor + " buf=" + objNewBuf);
            }
            if (!objNewBuf.isEmpty() && (opcode == Opcodes.PUTSTATIC || opcode == Opcodes.PUTFIELD)
                    && c0 == 'L') {
                String[] items = objNewBuf.toArray(new String[0]);
                boolean pat2 = items.length == 2 && items[0].startsWith("new|")
                        && items[1].equals("dup");
                boolean pat3 = items.length == 3 && items[0].startsWith("new|")
                        && items[1].equals("dup") && items[2].startsWith("init");
                if (pat2 || pat3) {
                    // 字段类型必须是 new 类的子类（或 Object 根），否则不接管
                    String x0 = items[0].substring(4);
                    String f0 = descriptor.substring(1, descriptor.length() - 1);
                    if (!isAncestorInJar(x0, f0)) {
                        pat2 = false;
                        pat3 = false;
                    }
                }
                if (pat2 || pat3) {
                    objNewBuf.clear();
                    String f = descriptor.substring(1, descriptor.length() - 1);
                    for (int k = 0; k < items.length; k++) {
                        tr.pop();
                    }
                    super.visitTypeInsn(Opcodes.NEW, f);
                    super.visitInsn(Opcodes.DUP);
                    super.visitMethodInsn(Opcodes.INVOKESPECIAL, f, "<init>", "()V", false);
                    synchronized (sSynthCtors) {
                        sSynthCtors.add(new String[]{f, "()V"});
                    }
                    tr.push(f);
                    if (opcode == Opcodes.PUTFIELD) {
                        maybeCastValue(descriptor);
                        tr.pop();
                        tr.pop();
                    } else {
                        maybeCastValue(descriptor);
                        tr.pop();
                    }
                    super.visitFieldInsn(opcode, owner, name, descriptor);
                    return;
                }
            }
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            char c = descriptor.charAt(0);
            boolean wide = c == 'J' || c == 'D';
            String refType = c == 'L' ? "obj" : (c == '[' ? "arr" : "int");
            // 在弹出前记录 objectref 的跟踪类型，供下游 owner-cast 判定
            if (opcode == Opcodes.GETFIELD) {
                ownerRefBox[0] = String.valueOf(tr.top());
            } else if (opcode == Opcodes.PUTFIELD) {
                int dd = 1 + (wide ? 2 : 1);
                int ii = tr.stack.size() - dd;
                ownerRefBox[0] = (ii >= 0 && ii < tr.stack.size())
                        ? String.valueOf(tr.stack.get(ii)) : "";
                if (System.getenv("ANDWIND_DBG") != null) {
                    System.err.println("[DBG-BOX] " + ownerClass + " op=" + opcode
                            + " owner=" + owner + " desc=" + descriptor
                            + " stack=" + tr.stack + " ii=" + ii + " box=" + ownerRefBox[0]
                            + " buf=" + objNewBuf + " self=" + System.identityHashCode(this));
                }
            } else {
                ownerRefBox[0] = "";
            }
            if (opcode == Opcodes.GETSTATIC) {
                tr.push(refType);
                if (wide) {
                    tr.push("int");
                }
            } else if (opcode == Opcodes.GETFIELD) {
                tr.pop();
                tr.push(refType);
                if (wide) {
                    tr.push("int");
                }
            } else if (opcode == Opcodes.PUTSTATIC) {
                maybeCastValue(descriptor);
                tr.pop();
                if (wide) {
                    tr.pop();
                }
            } else if (opcode == Opcodes.PUTFIELD) {
                maybeCastValue(descriptor);
                tr.pop();
                if (wide) {
                    tr.pop();
                }
                tr.pop();
            }
            super.visitFieldInsn(opcode, owner, name, descriptor);
        }

        private void maybeCastValue(String descriptor) {
            char c = descriptor.charAt(0);
            if (c != 'L') {
                return;
            }
            String f = descriptor.substring(1, descriptor.length() - 1);
            if (f.equals("java/lang/Object")) {
                return;
            }
            Object v = tr.top();
            if (v != null && v.equals("int")) {
                return;
            }
            String cv = classOf(v);
            if (cv == null || (!cv.equals(f) && !isAssignable(cv, f))) {
                super.visitTypeInsn(Opcodes.CHECKCAST, f);
            }
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name,
                                    String descriptor, boolean isInterface) {
            if (opcode == Opcodes.INVOKESPECIAL && name.equals("<init>")
                    && descriptor.equals("()V") && !objNewBuf.isEmpty()) {
                String[] items = objNewBuf.toArray(new String[0]);
                if (items.length == 2 && items[0].equals("new|" + owner)
                        && items[1].equals("dup")) {
                    // new X; dup; X.<init>()V 整体缓冲，等后续 checkcast（翻译器 new/类名损坏修复）
                    if (Boolean.getBoolean("andwind.dbgrt")) {
                        System.err.println("[DBG-ON] buffered init " + owner);
                    }
                    objNewBuf.add("init|" + owner);
                    return;
                }
            }
            flushObjNewBuf();
            int argc = countArgSlots(descriptor);
            if (name.equals("<init>")) {
                Object top = tr.pop();
                for (int i = 0; i < argc; i++) {
                    tr.pop();
                }
                if (top instanceof String && ((String) top).startsWith("uninit:")) {
                    tr.push(((String) top).substring("uninit:".length()));
                } else {
                    tr.push("obj");
                }
            } else {
                for (int i = 0; i < argc; i++) {
                    tr.pop();
                }
                if (opcode != Opcodes.INVOKESTATIC) {
                    tr.pop();
                }
                char c = descriptor.charAt(descriptor.lastIndexOf(')') + 1);
                if (c == 'J' || c == 'D') {
                    tr.push("int");
                    tr.push("int");
                } else if (c != 'V') {
                    tr.push(c == 'L' ? "obj" : (c == '[' ? "arr" : "int"));
                }
            }
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }

        @Override
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.DUP && !objNewBuf.isEmpty()) {
                objNewBuf.add("dup");
                Object t = tr.top();
                tr.push(t == null ? "obj" : t);
                return;
            }
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            if (opcode == Opcodes.ARETURN) {
                Object t = tr.top();
                String r = tr.ret();
                String c = classOf(t);
                if (r != null && !r.equals("java/lang/Object")
                        && (allCast || c == null || c.equals("java/lang/Object")
                            || !isAssignable(c, r))) {
                    super.visitTypeInsn(Opcodes.CHECKCAST, r);
                }
                tr.clear();
            } else if (opcode == Opcodes.DUP) {
                Object t = tr.top();
                tr.push(t == null ? "obj" : t);
            } else if (opcode == Opcodes.POP) {
                tr.pop();
            } else if (opcode == Opcodes.POP2) {
                tr.pop();
                tr.pop();
            } else if (opcode == Opcodes.ACONST_NULL) {
                tr.push("null");
            } else if (opcode >= Opcodes.ICONST_M1 && opcode <= Opcodes.ICONST_5) {
                tr.push("int");
            } else if (opcode == Opcodes.LCONST_0 || opcode == Opcodes.LCONST_1) {
                tr.push("int");
                tr.push("int");
            } else if (opcode >= Opcodes.FCONST_0 && opcode <= Opcodes.FCONST_2) {
                tr.push("int");
            } else if (opcode == Opcodes.DCONST_0 || opcode == Opcodes.DCONST_1) {
                tr.push("int");
                tr.push("int");
            } else if (opcode == Opcodes.AALOAD) {
                tr.pop();
                tr.pop();
                tr.push("obj");
            } else if (opcode == Opcodes.AASTORE) {
                tr.pop();
                tr.pop();
                tr.pop();
            }
            super.visitInsn(opcode);
        }

        @Override
        public void visitLdcInsn(Object value) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            if (value instanceof Long || value instanceof Double) {
                tr.push("int");
                tr.push("int");
                super.visitLdcInsn(value);
                return;
            }
            tr.push(value instanceof org.objectweb.asm.Type
                    && ((org.objectweb.asm.Type) value).getSort() == org.objectweb.asm.Type.OBJECT
                    ? ((org.objectweb.asm.Type) value).getInternalName() : "obj");
            super.visitLdcInsn(value);
        }

        @Override
        public void visitIntInsn(int opcode, int operand) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            if (opcode == Opcodes.BIPUSH || opcode == Opcodes.SIPUSH) {
                tr.push("int");
            } else {
                tr.pop();
                tr.push("arr");
            }
            super.visitIntInsn(opcode, operand);
        }

        @Override
        public void visitInvokeDynamicInsn(String name, String descriptor,
                                           org.objectweb.asm.Handle bootstrapMethodObject,
                                           Object... bootstrapMethodArguments) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            int argc = countArgSlots(descriptor);
            for (int i = 0; i < argc; i++) {
                tr.pop();
            }
            char c = descriptor.charAt(descriptor.lastIndexOf(')') + 1);
            if (c != 'V') {
                tr.push(c == 'L' ? "obj" : (c == '[' ? "arr" : "int"));
            }
            super.visitInvokeDynamicInsn(name, descriptor, bootstrapMethodObject,
                    bootstrapMethodArguments);
        }

        @Override
        public void visitMultiANewArrayInsn(String descriptor, int numDimensions) {
            if (!objNewBuf.isEmpty()) {
                flushObjNewBuf();
            }
            tr.pop();
            tr.push("arr");
            super.visitMultiANewArrayInsn(descriptor, numDimensions);
        }
    }

    /** 非法 invokespecial → invokevirtual 化；invokevirtual 对象类型不符 → 重排栈 + checkcast。 */
    private static final class TypeRepairAdapter2 extends GeneratorAdapter {
        private final SelfTracker tr;
        private final String ownerClass;
        private final String methodName;
        private final String[] ownerRefBox;

        TypeRepairAdapter2(MethodVisitor mv, SelfTracker tracker, int access,
                           String name, String descriptor, String ownerClass,
                           String[] ownerRefBox) {
            super(Opcodes.ASM9, mv, access, name, descriptor);
            this.tr = tracker;
            this.ownerClass = ownerClass;
            this.methodName = name;
            this.ownerRefBox = ownerRefBox;
        }

        @Override
        public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
            boolean allCast = Boolean.getBoolean("andwind.allcast");
            if (allCast && !owner.equals("java/lang/Object")
                    && (opcode == Opcodes.GETFIELD || opcode == Opcodes.PUTFIELD)) {
                // objectref 类型由上游 TypeRepairAdapter 在弹出前记录（此时本适配器看到的栈已被弹出）
                String raw = ownerRefBox != null ? ownerRefBox[0] : "";
                if (!"".equals(raw)) {
                Object ref = "null".equals(raw) ? null : raw;
                String c = classOf(ref);
                if (c == null && "this".equals(ref)) {
                    c = ownerClass; // 非构造器里的 this 已初始化，类型即当前类
                }
                boolean isUninit = ref instanceof String
                        && (((String) ref).startsWith("uninit:")
                            || ("this".equals(ref) && "<init>".equals(methodName)));
                if (!isUninit && !"int".equals(ref)
                        && (c == null || (!c.equals(owner) && !isAssignable(c, owner)))) {
                    if (System.getenv("ANDWIND_DBG") != null) {
                        System.err.println("[DBG-OWNERCAST] " + ownerClass + "." + methodName
                                + " op=" + opcode + " fieldOwner=" + owner
                                + " ref=" + ref + " c=" + c + " desc=" + descriptor);
                        new Exception("TRACEME").printStackTrace(System.err);
                    }
                    if (opcode == Opcodes.GETFIELD) {
                        super.visitTypeInsn(Opcodes.CHECKCAST, owner);
                        tr.pop();
                        tr.push(owner);
                    } else {
                        // 栈 [ownerref, value]：value 暂存局部 → cast ownerref → 取回
                        char fc = descriptor.charAt(0);
                        Type vt = Type.getType(descriptor);
                        int slot = newLocal(vt);
                        int storeOp = fc == 'J' ? Opcodes.LSTORE
                                : (fc == 'D' ? Opcodes.DSTORE
                                : (fc == 'L' || fc == '[' ? Opcodes.ASTORE : Opcodes.ISTORE));
                        int loadOp = fc == 'J' ? Opcodes.LLOAD
                                : (fc == 'D' ? Opcodes.DLOAD
                                : (fc == 'L' || fc == '[' ? Opcodes.ALOAD : Opcodes.ILOAD));
                        super.visitVarInsn(storeOp, slot);
                        super.visitTypeInsn(Opcodes.CHECKCAST, owner);
                        super.visitVarInsn(loadOp, slot);
                        int dd = 1 + (fc == 'J' || fc == 'D' ? 2 : 1);
                        int ii = tr.stack.size() - dd;
                        if (ii >= 0 && ii < tr.stack.size()) {
                            tr.stack.set(ii, owner);
                        }
                    }
                }
                }
            }
            super.visitFieldInsn(opcode, owner, name, descriptor);
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name,
                                    String descriptor, boolean isInterface) {
            boolean allCast = Boolean.getBoolean("andwind.allcast");
            boolean inScope = opcode == Opcodes.INVOKESPECIAL || opcode == Opcodes.INVOKEVIRTUAL
                    || opcode == Opcodes.INVOKEINTERFACE || opcode == Opcodes.INVOKESTATIC;
            boolean isCtor = name.equals("<init>");
            if (inScope) {
                Type[] argTypes = Type.getArgumentTypes(descriptor);
                int argc = countArgSlots(descriptor);
                int base = allCast ? 0
                        : tr.stack.size() - argc - (opcode == Opcodes.INVOKESTATIC ? 0 : 1);
                if (base < 0) {
                    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                    return;
                }
                boolean needObjCast = false;
                if (!isCtor && opcode != Opcodes.INVOKESTATIC) {
                    if (!allCast) {
                        Object ref = tr.stack.get(base);
                        if (ref != null && ref.equals("int")) {
                            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                            return;
                        }
                        String c = classOf(ref);
                        needObjCast = c == null || (!c.equals(owner) && !isAssignable(c, owner));
                        if (needObjCast && opcode == Opcodes.INVOKESPECIAL) {
                            super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, owner, name,
                                    descriptor, false);
                            return;
                        }
                    } else if (opcode == Opcodes.INVOKESPECIAL) {
                        if (owner.equals(ownerClass)) {
                            needObjCast = true;
                        } else if (allCast) {
                            if (isAssignable(ownerClass, owner)) {
                                super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                                return;
                            }
                            needObjCast = true;
                        } else {
                            Object ref0 = base < tr.stack.size() ? tr.stack.get(base) : null;
                            String c0 = classOf(ref0);
                            boolean looksSuper = c0 == null || c0.equals("this")
                                    || c0.equals(ownerClass) || isAssignable(c0, owner);
                            if (isAssignable(ownerClass, owner) && looksSuper) {
                                super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                                return;
                            }
                            needObjCast = true;
                        }
                    } else {
                        needObjCast = true;
                    }
                }
                boolean[] castArg = new boolean[argTypes.length];
                boolean anyArgCast = false;
                int pos = base + (opcode == Opcodes.INVOKESTATIC ? 0 : 1);
                for (int i = 0; i < argTypes.length; i++) {
                    Type at = argTypes[i];
                    if (at.getSort() == Type.OBJECT) {
                        if (allCast) {
                            castArg[i] = true;
                            anyArgCast = true;
                        } else {
                            Object v = pos < tr.stack.size() ? tr.stack.get(pos) : null;
                            String cv = classOf(v);
                            String want = at.getInternalName();
                            if (cv == null || (!cv.equals(want) && !isAssignable(cv, want))) {
                                castArg[i] = true;
                                anyArgCast = true;
                            }
                        }
                    }
                    pos += at.getSort() == Type.LONG || at.getSort() == Type.DOUBLE ? 2 : 1;
                }
                if (needObjCast || anyArgCast) {
                    boolean toVirtual = !isCtor && opcode == Opcodes.INVOKESPECIAL
                            && !isAssignable(ownerClass, owner);
                    int[] slots = new int[argTypes.length];
                    for (int i = argTypes.length - 1; i >= 0; i--) {
                        slots[i] = newLocal(argTypes[i]);
                        storeLocal(slots[i], argTypes[i]);
                    }
                    if (needObjCast) {
                        checkCast(Type.getObjectType(owner));
                    }
                    for (int i = 0; i < argTypes.length; i++) {
                        loadLocal(slots[i], argTypes[i]);
                        if (castArg[i]) {
                            checkCast(argTypes[i]);
                        }
                    }
                    if (toVirtual) {
                        super.visitMethodInsn(Opcodes.INVOKEVIRTUAL, owner, name,
                                descriptor, false);
                        return;
                    }
                }
            }
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }
    }

    /** new X 配错 init 所有者时改写为 X.<init>。 */
    private static final java.util.List<String[]> sSynthCtors = new java.util.ArrayList<>();

    private static final class RepairAdapter extends MethodVisitor {
        private final java.util.ArrayDeque<String> pendingNew = new java.util.ArrayDeque<>();
        private final String methodName;

        RepairAdapter(MethodVisitor mv, String methodName) {
            super(Opcodes.ASM9, mv);
            this.methodName = methodName;
        }

        @Override
        public void visitTypeInsn(int opcode, String type) {
            if (opcode == Opcodes.NEW) {
                pendingNew.push(type);
                if (pendingNew.size() > 4) {
                    pendingNew.removeLast();
                }
            }
            super.visitTypeInsn(opcode, type);
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name,
                                    String descriptor, boolean isInterface) {
            if (opcode == Opcodes.INVOKESPECIAL && name.equals("<init>")) {
                String c = pendingNew.peek();
                if (c != null && !c.equals("java/lang/Object") && !c.equals(owner)) {
                    pendingNew.pop();
                    synchronized (sSynthCtors) {
                        sSynthCtors.add(new String[]{c, descriptor});
                    }
                    super.visitMethodInsn(opcode, c, name, descriptor, isInterface);
                    return;
                }
                if (c != null && c.equals(owner)) {
                    pendingNew.pop();
                }
            }
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }
    }

    /** 全应用被引用的 <init> 签名（Dalvik 允许类不声明构造器，JVM 必须精确匹配，由 augment 生成）。 */
    private static final java.util.Map<String, java.util.Set<String>> sNeededCtors =
            new java.util.HashMap<>();

    static {
        try (java.io.BufferedReader br = new java.io.BufferedReader(
                new java.io.FileReader("work/needed_ctors.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab < 0) {
                    continue;
                }
                String cls = line.substring(0, tab);
                String desc = line.substring(tab + 1);
                sNeededCtors.computeIfAbsent(cls, k -> new java.util.HashSet<>()).add(desc);
            }
        } catch (Throwable ignored) {
            // 文件缺失时退化为只为无构造器类合成 ()V
        }
    }

    private static final class CV extends ClassVisitor {
        boolean changed;
        int nativeMethods;
        private final boolean rewriteAll;
        private final JarFile jf;
        private final JarFile hf;
        private String owner;
        private String superName;
        private int classAccess;
        private boolean hasInit;
        private boolean curIsInit;
        private String[] curPatch;
        /** dash 命名方法的桥接表：<原始名, desc, access>；underscore 调用方走桥接。 */
        private final java.util.List<String[]> dashMethods = new java.util.ArrayList<>();
        private final java.util.Set<String> declaredMethods = new java.util.HashSet<>();

        CV(ClassVisitor cv, boolean rewriteAll, JarFile jf, JarFile hf) {
            super(Opcodes.ASM9, cv);
            this.rewriteAll = rewriteAll;
            this.jf = jf;
            this.hf = hf;
        }

        @Override
        public void visit(int version, int access, String name, String signature,
                          String superName, String[] interfaces) {
            this.owner = name;
            this.superName = superName;
            this.classAccess = access;
            if (rewriteAll) {
                changed = true;
            }
            super.visit(rewriteAll ? 55 : version, access, name, signature, superName, interfaces);
        }

        private static int sanitizeMethodAccess(int access) {
            if ((access & Opcodes.ACC_PUBLIC) != 0 && (access & Opcodes.ACC_PRIVATE) != 0) {
                access &= ~Opcodes.ACC_PRIVATE;
            }
            if ((access & Opcodes.ACC_ABSTRACT) != 0) {
                if ((access & Opcodes.ACC_FINAL) != 0) {
                    access &= ~Opcodes.ACC_FINAL;
                }
                if ((access & Opcodes.ACC_STATIC) != 0) {
                    access &= ~Opcodes.ACC_ABSTRACT;
                }
                if ((access & Opcodes.ACC_NATIVE) != 0) {
                    access &= ~Opcodes.ACC_ABSTRACT;
                }
                if ((access & Opcodes.ACC_PRIVATE) != 0) {
                    access &= ~Opcodes.ACC_PRIVATE;
                }
            }
            return access;
        }

        @Override
        public void visitEnd() {
            if ((classAccess & Opcodes.ACC_INTERFACE) != 0 || owner.equals("java/lang/Object")) {
                super.visitEnd();
                return;
            }
            ClassInfo self = getClassInfo(owner);
            String baseSuper = superName == null ? "java/lang/Object" : superName;
            ClassInfo sci = baseSuper.equals("java/lang/Object") ? null : getClassInfo(baseSuper);

            // 需要合成的构造器签名：
            // 1) 全应用被引用的 <init> 签名（augment 从 CP 引用收集）
            // 2) Dalvik 语义：无构造器类可复制直接超类的全部构造器签名（ART 沿祖先链解析 <init>）
            java.util.Set<String> sigs = new java.util.LinkedHashSet<>();
            java.util.Set<String> needed = sNeededCtors.get(owner);
            if (needed != null) {
                sigs.addAll(needed);
            }
            if (!hasInit && (self == null || self.ctors.isEmpty())) {
                if (sci != null) {
                    sigs.addAll(sci.ctors);
                }
                sigs.add("()V");
            }
            for (String sig : sigs) {
                if (self != null && self.ctors.contains(sig)) {
                    continue; // 已声明
                }
                // 合成构造器的 super 调用必须是【直接超类】（JVM 校验规则）
                // sci==null：超类是框架类（不在应用 jar），假定有 ()V（Android 框架均满足）
                boolean ok;
                if (baseSuper.equals("java/lang/Object")) {
                    ok = "()V".equals(sig);
                } else if (sci == null) {
                    ok = "()V".equals(sig);
                } else if ("()V".equals(sig)) {
                    ok = sci.ctors.contains("()V") || sci.willSynthesizeDefaultCtor();
                } else {
                    ok = sci.ctors.contains(sig);
                }
                if (!ok) {
                    continue;
                }
                final String fCtorOwner = baseSuper;
                final String fCtorDesc = sig;
                org.objectweb.asm.commons.GeneratorAdapter g =
                        new org.objectweb.asm.commons.GeneratorAdapter(
                                super.visitMethod(Opcodes.ACC_PUBLIC, "<init>", sig, null, null),
                                Opcodes.ACC_PUBLIC, "<init>", sig);
                g.visitCode();
                g.loadThis();
                for (Type t : Type.getArgumentTypes(fCtorDesc)) {
                    pushDefaultArg(g, t);
                }
                g.invokeConstructor(Type.getObjectType(fCtorOwner), new Method("<init>", fCtorDesc));
                g.returnValue();
                g.visitMaxs(0, 0);
                g.visitEnd();
                changed = true;
            }
            // Kotlin dash 名方法（value class 实现）补 underscore 桥接：多维 dex 拷贝间命名不一致
            for (String[] dm : dashMethods) {
                String dashName = dm[0];
                String ddesc = dm[1];
                int daccess = Integer.parseInt(dm[2]);
                String usName = dashName.replace('-', '_');
                if (usName.equals(dashName) || declaredMethods.contains(usName + ddesc)) {
                    continue;
                }
                boolean dstatic = (daccess & Opcodes.ACC_STATIC) != 0;
                int bAccess = Opcodes.ACC_PUBLIC | (dstatic ? Opcodes.ACC_STATIC : 0);
                GeneratorAdapter g = new GeneratorAdapter(
                        super.visitMethod(bAccess, usName, ddesc, null, null),
                        bAccess, usName, ddesc);
                g.visitCode();
                if (!dstatic) {
                    g.loadThis();
                }
                g.loadArgs();
                if (dstatic) {
                    g.invokeStatic(Type.getObjectType(owner), new Method(dashName, ddesc));
                } else {
                    g.invokeVirtual(Type.getObjectType(owner), new Method(dashName, ddesc));
                }
                g.returnValue();
                g.visitMaxs(0, 0);
                g.visitEnd();
                changed = true;
            }
            super.visitEnd();
        }

        @Override
        public MethodVisitor visitMethod(int access, String name, String descriptor,
                                         String signature, String[] exceptions) {
            int rawAccess = access;
            access = sanitizeMethodAccess(access);
            if (access != rawAccess) {
                changed = true;
            }
            curIsInit = name.equals("<init>");
            curPatch = INSPATCH.get(owner + "." + name + descriptor);
            if (curPatch != null && System.getenv("ANDWIND_DBG") != null) {
                System.err.println("[DBG-PATCH] hit " + owner + "." + name + descriptor);
            }
            declaredMethods.add(name + descriptor);
            if (name.indexOf('-') >= 0) {
                dashMethods.add(new String[]{name, descriptor, String.valueOf(access)});
            }
            boolean isNative = (access & Opcodes.ACC_NATIVE) != 0;
            if (name.equals("<init>")) {
                hasInit = true;
            }
            if (isNative) {
                nativeMethods++;
                changed = true;
                access &= ~Opcodes.ACC_NATIVE;
                MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
                if (mv != null) {
                    emitNativeBody(mv, access, name, descriptor, owner);
                }
                return null;
            }
            MethodVisitor mv = super.visitMethod(access, name, descriptor, signature, exceptions);
            if (rewriteAll && isExcised(owner, name, descriptor)) {
                emitSuperBody(mv, name, descriptor);
                return null;
            }
            final MethodVisitor chain;
            if (rewriteAll) {
                MethodVisitor repair1 = new RepairAdapter(mv, name);
                SelfTracker tracker = new SelfTracker(owner, access, name, descriptor);
                boolean allCast = Boolean.getBoolean("andwind.allcast");
                String[] ownerRefBox = new String[1];
                MethodVisitor tr2 = new TypeRepairAdapter2(repair1, tracker, access, name,
                        descriptor, owner, ownerRefBox);
                TypeRepairAdapter tra = new TypeRepairAdapter(tr2, tracker, allCast, owner, ownerRefBox);
                tra.setCurPatch(curPatch);
                MethodVisitor tr = tra;
                chain = tr;
            } else {
                chain = new RepairAdapter(mv, name);
            }
            final MethodVisitor repairedChain = chain;
            return new MethodVisitor(Opcodes.ASM9, repairedChain) {
                @Override
                public void visitTypeInsn(int opcode, String type) {
                    if (curPatch != null && opcode == Opcodes.INSTANCEOF) {
                        for (String p : curPatch) {
                            if (p.startsWith("INSTANCEOF:")) {
                                String[] kv = p.substring(11).split("->", -1);
                                if (kv.length == 2 && kv[0].equals(type)) {
                                    CV.this.changed = true;
                                    super.visitTypeInsn(opcode, kv[1]);
                                    return;
                                }
                            }
                        }
                    }
                    if (Boolean.getBoolean("andwind.dbgrt")) {
                        System.err.println("[DBG-WRAP-TI] op=" + opcode + " " + type);
                    }
                    super.visitTypeInsn(opcode, type);
                }

                @Override
                public void visitInsn(int opcode) {
                    if (Boolean.getBoolean("andwind.dbgrt")) {
                        System.err.println("[DBG-WRAP-IN] op=" + opcode);
                    }
                    super.visitInsn(opcode);
                }

                @Override
                public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
                    if (Boolean.getBoolean("andwind.dbgrt")) {
                        System.err.println("[DBG-WRAP-FI] op=" + opcode + " " + name);
                    }
                    super.visitFieldInsn(opcode, owner, name, descriptor);
                }

                @Override
                public void visitMaxs(int maxStack, int maxLocals) {
                    if (Boolean.getBoolean("andwind.dbgrt")) {
                        System.err.println("[DBG-WRAP-MAXS]");
                    }
                    super.visitMaxs(maxStack, maxLocals);
                }

                @Override
                public void visitMethodInsn(int opcode, String owner, String name,
                                            String descriptor, boolean isInterface) {
                    // 构造器里调 Object.<init> 但真实超类不是 Object（dex 直挂 Object）：重定向到直接超类 ()V
                    if (opcode == Opcodes.INVOKESPECIAL && curIsInit
                            && "java/lang/Object".equals(owner) && "<init>".equals(name)
                            && superName != null && !superName.equals("java/lang/Object")
                            && superHasDefaultCtor(superName)) {
                        CV.this.changed = true;
                        super.visitMethodInsn(opcode, superName, name, descriptor, isInterface);
                        return;
                    }
                    // Dalvik 语义：owner 未声明该构造器时沿祖先链解析（JVM 必须精确匹配类）
                    if (opcode == Opcodes.INVOKESPECIAL && "<init>".equals(name)) {
                        ClassInfo oci = getClassInfo(owner);
                        boolean declared = oci != null
                                && (oci.declares("<init>", descriptor)
                                    || oci.willSynthesizeDefaultCtor() && "()V".equals(descriptor));
                        if (!declared) {
                            String resolved = resolveCtorChain(owner, descriptor);
                            if (resolved != null && !resolved.equals(owner)) {
                                CV.this.changed = true;
                                super.visitMethodInsn(opcode, resolved, name, descriptor, isInterface);
                                return;
                            }
                        }
                    }
                    if (opcode == Opcodes.INVOKESTATIC && "java/lang/System".equals(owner)) {
                        if ("loadLibrary".equals(name)) {
                            CV.this.changed = true;
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    BRIDGE.getInternalName(), LOAD_LIBRARY.getName(),
                                    LOAD_LIBRARY.getDescriptor(), false);
                            return;
                        }
                        if ("load".equals(name)) {
                            CV.this.changed = true;
                            super.visitMethodInsn(Opcodes.INVOKESTATIC,
                                    BRIDGE.getInternalName(), LOAD_PATH.getName(),
                                    LOAD_PATH.getDescriptor(), false);
                            return;
                        }
                    }
                    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                }
            };
        }


        private static final java.util.Map<String, String> EXCISE = new java.util.HashMap<>();

        static {
            EXCISE.put("com/bilibili/gripper/BiliApp.attachBaseContext(Landroid/content/Context;)V", "super");
        }

        /** 针对性指令补丁：owner.method+desc -> "KIND:from->to"（如 INSTANCEOF:cuz->idl1）。 */
        private static final java.util.Map<String, String[]> INSPATCH = new java.util.HashMap<>();

        static {
            // Dagger DoubleCheck 模式被翻译器改坏：守卫 instanceof 与 cast 目标应一致
            INSPATCH.put("idl1.a(Lsua1;)Lsua1;", new String[]{"INSTANCEOF:cuz->idl1"});
        }


        private static boolean isExcised(String owner, String name, String desc) {
            return "super".equals(EXCISE.get(owner + "." + name + desc));
        }


        private void emitSuperBody(MethodVisitor mv, String name, String descriptor) {
            if (mv == null) {
                return;
            }
            changed = true;
            GeneratorAdapter g = new GeneratorAdapter(mv, Opcodes.ACC_PUBLIC, name, descriptor);
            g.visitCode();
            g.loadThis();
            for (Type t : Type.getArgumentTypes(descriptor)) {
                // 依次加载参数（在 loadThis 之后按序 loadArg）
            }
            g.loadArgs();
            g.invokeConstructor(Type.getObjectType(superName == null ? "java/lang/Object" : superName),
                    new Method(name, descriptor));
            Type ret = Type.getReturnType(descriptor);
            if (ret.getSort() == Type.VOID) {
                g.returnValue();
            } else {
                switch (ret.getSort()) {
                    case Type.OBJECT:
                    case Type.ARRAY:
                        g.visitInsn(Opcodes.ACONST_NULL);
                        break;
                    case Type.LONG:
                        g.push(0L);
                        break;
                    case Type.FLOAT:
                        g.push(0.0f);
                        break;
                    case Type.DOUBLE:
                        g.push(0.0);
                        break;
                    default:
                        g.push(0);
                        break;
                }
                g.returnValue();
            }
            g.visitMaxs(0, 0);
            g.visitEnd();
        }

        private void emitNativeBody(MethodVisitor mv, int access, String name,
                                    String descriptor, String owner) {
            GeneratorAdapter g = new GeneratorAdapter(mv, access, name, descriptor);
            g.visitCode();
            g.push(owner + "." + name + descriptor);
            Type[] argTypes = Type.getArgumentTypes(descriptor);
            boolean isStatic = (access & Opcodes.ACC_STATIC) != 0;
            g.push(argTypes.length + (isStatic ? 0 : 1));
            g.newArray(Type.getObjectType("java/lang/Object"));
            int idx = 0;
            if (!isStatic) {
                g.dup();
                g.push(0);
                g.loadThis();
                g.arrayStore(Type.getObjectType("java/lang/Object"));
                idx = 1;
            }
            for (int i = 0; i < argTypes.length; i++) {
                g.dup();
                g.push(i + idx);
                g.loadArg(i);
                g.box(argTypes[i]);
                g.arrayStore(Type.getObjectType("java/lang/Object"));
            }
            g.push(isStatic);
            g.invokeStatic(BRIDGE, INVOKE_JAVA);
            Type ret = Type.getReturnType(descriptor);
            switch (ret.getSort()) {
                case Type.VOID:
                    g.pop();
                    g.returnValue();
                    break;
                case Type.OBJECT:
                case Type.ARRAY:
                    g.checkCast(ret);
                    g.returnValue();
                    break;
                case Type.LONG:
                    g.unbox(Type.LONG_TYPE);
                    g.returnValue();
                    break;
                case Type.DOUBLE:
                    g.unbox(Type.DOUBLE_TYPE);
                    g.returnValue();
                    break;
                case Type.FLOAT:
                    g.unbox(Type.FLOAT_TYPE);
                    g.returnValue();
                    break;
                default:
                    g.unbox(Type.INT_TYPE);
                    g.returnValue();
                    break;
            }
            g.visitMaxs(0, 0);
            g.visitEnd();
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("usage: NativeFix <in.jar> <out.jar> [--all]");
            System.exit(2);
        }
        boolean rewriteAll = args.length > 2 && args[2].equals("--all");
        int fixed = 0;
        String hierPath = System.getProperty("andwind.hier",
                "apps/com.bilibili.app.in/translated/app_raw.jar");
        try (JarFile jf = new JarFile(args[0]);
             JarFile hf = new JarFile(hierPath);
             JarOutputStream out = new JarOutputStream(new FileOutputStream(args[1]))) {
            sHier = hf;
            Enumeration<JarEntry> entries = jf.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                try (InputStream in = jf.getInputStream(entry)) {
                    byte[] data = in.readAllBytes();
                    if (entry.getName().endsWith(".class")) {
                        ClassReader cr = new ClassReader(data);
                        ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES) {
                            @Override
                            protected String getCommonSuperClass(String a, String b) {
                                if (a.equals(b)) {
                                    return a;
                                }
                                try {
                                    ClassLoader cl = NativeFix.class.getClassLoader();
                                    Class<?> ca = Class.forName(a.replace('/', '.'), false, cl);
                                    Class<?> cb = Class.forName(b.replace('/', '.'), false, cl);
                                    if (ca.isAssignableFrom(cb)) {
                                        return a;
                                    }
                                    if (cb.isAssignableFrom(ca)) {
                                        return b;
                                    }
                                    if (ca.isInterface() || cb.isInterface()) {
                                        return "java/lang/Object";
                                    }
                                    do {
                                        ca = ca.getSuperclass();
                                    } while (ca != null && !ca.isAssignableFrom(cb));
                                    return ca == null
                                            ? "java/lang/Object" : ca.getName().replace('.', '/');
                                } catch (Throwable t) {
                                    return "java/lang/Object";
                                }
                            }
                        };
                        CV cv = new CV(cw, rewriteAll, jf, hf);
                        try {
                            cr.accept(cv, rewriteAll ? ClassReader.EXPAND_FRAMES : 0);
                            if (cv.changed) {
                                fixed += cv.nativeMethods;
                                data = cw.toByteArray();
                            }
                        } catch (RuntimeException e) {
                            if (!rewriteAll) {
                                throw e;
                            }
                            System.err.println("[nativefix] FRAME-FAIL " + entry.getName() + ": " + e);
                            if (System.getenv("ANDWIND_DBG") != null) {
                                e.printStackTrace();
                            }
                        }
                    }
                    out.putNextEntry(new JarEntry(entry.getName()));
                    out.write(data);
                    out.closeEntry();
                }
            }
        }
        try {
            java.nio.file.Path dir = java.nio.file.Paths.get("work");
            java.nio.file.Files.createDirectories(dir);
            java.nio.file.Path out = dir.resolve("synth_ctors.txt");
            synchronized (sSynthCtors) {
                java.util.List<String> lines = new java.util.ArrayList<>();
                if (java.nio.file.Files.exists(out)) {
                    lines.addAll(java.nio.file.Files.readAllLines(out));
                }
                for (String[] e : sSynthCtors) {
                    lines.add(e[0] + "	" + e[1]);
                }
                java.nio.file.Files.write(out, lines);
            }
        } catch (Throwable ignored) {
        }
        System.out.println("[nativefix] 改写 native 方法 " + fixed + " 个 -> " + args[1]);
    }
}
