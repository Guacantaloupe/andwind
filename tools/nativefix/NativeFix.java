package andwind.tools;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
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

        TypeRepairAdapter(MethodVisitor mv, SelfTracker tracker, boolean allCast,
                          String ownerClass) {
            super(Opcodes.ASM9, mv);
            this.tr = tracker;
            this.allCast = allCast;
            this.ownerClass = ownerClass;
        }

        @Override
        public void visitTypeInsn(int opcode, String type) {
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
                if (allCast && !type.equals(ownerClass)
                        && !type.equals("java/lang/Object")
                        && isAssignable(ownerClass, type)) {
                    type = ownerClass;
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
        public void visitVarInsn(int opcode, int var) {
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
            char c = descriptor.charAt(0);
            boolean wide = c == 'J' || c == 'D';
            String refType = c == 'L' ? "obj" : (c == '[' ? "arr" : "int");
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
            tr.pop();
            tr.push("arr");
            super.visitMultiANewArrayInsn(descriptor, numDimensions);
        }
    }

    /** 非法 invokespecial → invokevirtual 化；invokevirtual 对象类型不符 → 重排栈 + checkcast。 */
    private static final class TypeRepairAdapter2 extends GeneratorAdapter {
        private final SelfTracker tr;
        private final String ownerClass;

        TypeRepairAdapter2(MethodVisitor mv, SelfTracker tracker, int access,
                           String name, String descriptor, String ownerClass) {
            super(Opcodes.ASM9, mv, access, name, descriptor);
            this.tr = tracker;
            this.ownerClass = ownerClass;
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name,
                                    String descriptor, boolean isInterface) {
            boolean allCast = Boolean.getBoolean("andwind.allcast");
            boolean inScope = opcode == Opcodes.INVOKESPECIAL || opcode == Opcodes.INVOKEVIRTUAL
                    || opcode == Opcodes.INVOKEINTERFACE || opcode == Opcodes.INVOKESTATIC;
            if (inScope && !name.equals("<init>")) {
                Type[] argTypes = Type.getArgumentTypes(descriptor);
                int argc = countArgSlots(descriptor);
                int base = tr.stack.size() - argc - (opcode == Opcodes.INVOKESTATIC ? 0 : 1);
                if (allCast && base < 0) {
                    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                    return;
                }
                if (base < 0) {
                    super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
                    return;
                }
                boolean needObjCast = false;
                if (opcode != Opcodes.INVOKESTATIC) {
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
                        } else {
                            Object ref0 = tr.stack.get(base);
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
                        Object v = pos < tr.stack.size() ? tr.stack.get(pos) : null;
                        String cv = classOf(v);
                        String want = at.getInternalName();
                        if (allCast || cv == null
                                || (!cv.equals(want) && !isAssignable(cv, want))) {
                            castArg[i] = true;
                            anyArgCast = true;
                        }
                    }
                    pos += at.getSort() == Type.LONG || at.getSort() == Type.DOUBLE ? 2 : 1;
                }
                if (needObjCast || anyArgCast) {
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
                }
            }
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }
    }

    /** new X 配错 init 所有者时改写为 X.<init>。 */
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

    private static final class CV extends ClassVisitor {
        boolean changed;
        int nativeMethods;
        private final boolean rewriteAll;
        private String owner;
        private String superName;
        private int classAccess;
        private boolean hasInit;

        CV(ClassVisitor cv, boolean rewriteAll) {
            super(Opcodes.ASM9, cv);
            this.rewriteAll = rewriteAll;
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
            if ((classAccess & Opcodes.ACC_INTERFACE) == 0 && !hasInit
                    && !owner.equals("java/lang/Object")) {
                org.objectweb.asm.commons.GeneratorAdapter g =
                        new org.objectweb.asm.commons.GeneratorAdapter(
                                super.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null),
                                Opcodes.ACC_PUBLIC, "<init>", "()V");
                g.visitCode();
                g.loadThis();
                g.invokeConstructor(Type.getObjectType(superName == null
                                ? "java/lang/Object" : superName), new Method("<init>", "()V"));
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
            access = sanitizeMethodAccess(access);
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
            final MethodVisitor chain;
            if (rewriteAll) {
                MethodVisitor repair1 = new RepairAdapter(mv, name);
                SelfTracker tracker = new SelfTracker(owner, access, name, descriptor);
                boolean allCast = Boolean.getBoolean("andwind.allcast");
                MethodVisitor tr = new TypeRepairAdapter(repair1, tracker, allCast, owner);
                MethodVisitor tr2 = new TypeRepairAdapter2(tr, tracker, access, name, descriptor, owner);
                chain = tr2;
            } else {
                chain = new RepairAdapter(mv, name);
            }
            final MethodVisitor repairedChain = chain;
            return new MethodVisitor(Opcodes.ASM9, repairedChain) {
                @Override
                public void visitMethodInsn(int opcode, String owner, String name,
                                            String descriptor, boolean isInterface) {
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
        try (JarFile jf = new JarFile(args[0]);
             JarOutputStream out = new JarOutputStream(new FileOutputStream(args[1]))) {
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
                        CV cv = new CV(cw, rewriteAll);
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
                        }
                    }
                    out.putNextEntry(new JarEntry(entry.getName()));
                    out.write(data);
                    out.closeEntry();
                }
            }
        }
        System.out.println("[nativefix] 改写 native 方法 " + fixed + " 个 -> " + args[1]);
    }
}
