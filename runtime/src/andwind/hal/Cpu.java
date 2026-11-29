package andwind.hal;

public final class Cpu {
    public static final long RETURN_SENTINEL = 0x7FFFFFF0L;

    public final long[] x = new long[32];
    public long pc;
    public boolean n, z, c, v;

    private final Memory mem;
    private long instructions;

    public Cpu(Memory mem) {
        this.mem = mem;
        x[31] = mem.malloc(1 << 20) + (1 << 20) - 16;
        x[31] &= ~15L;
        x[30] = RETURN_SENTINEL;
        pc = 0;
    }

    public long run(long start) {
        pc = start;
        boolean trace = Boolean.getBoolean("andwind.trace");
        while (pc != RETURN_SENTINEL) {
            if (pc < 0) {
                NativeBridge.dispatchStub(this);
                continue;
            }
            int insn = mem.read32(pc);
            if (trace) {
                System.out.printf("pc=0x%x insn=0x%08x x30=0x%x sp=0x%x%n",
                        pc, insn, x[30], x[31]);
            }
            pc += 4;
            step(insn);
            instructions++;
            if (instructions > 500_000_000L) {
                throw new IllegalStateException("指令数超限，疑似死循环 @0x" + Long.toHexString(pc));
            }
        }
        return x[0];
    }

    private void step(int insn) {
        long pcOfInsn = pc - 4;

        if ((insn & 0x7F000000) == 0x52000000) {
            movWide(insn, false);
            return;
        }
        if ((insn & 0x7F000000) == 0x12000000) {
            movWide(insn, true);
            return;
        }
        if ((insn & 0x7F000000) == 0x72000000) {
            movk(insn);
            return;
        }
        if ((insn & 0x1F000000) == 0x11000000) {
            addSubImm(insn);
            return;
        }
        if ((insn & 0x1F200000) == 0x0B000000) {
            addSubShifted(insn);
            return;
        }
        if (((insn & 0x1F000000) == 0x0A000000) || ((insn & 0x1F000000) == 0x2A000000)
                || ((insn & 0x1F000000) == 0x4A000000) || ((insn & 0x1F000000) == 0x6A000000)) {
            logicalShifted(insn);
            return;
        }
        if ((insn & 0x1F800000) == 0x12000000 || (insn & 0x1F800000) == 0x32000000
                || (insn & 0x1F800000) == 0x52000000 || (insn & 0x1F800000) == 0x72000000) {
            logicalImm(insn);
            return;
        }
        if ((insn & 0x7F800000) == 0x13000000 || (insn & 0x7F800000) == 0x53000000
                || (insn & 0x7F800000) == 0x33000000) {
            bitfield(insn);
            return;
        }
        if ((insn & 0x3B000000) == 0x39000000) {
            loadStoreImm(insn, false);
            return;
        }
        if ((insn & 0x3B200000) == 0x38000000) {
            loadStoreImm(insn, true);
            return;
        }
        if ((insn & 0x3A000000) == 0x28000000) {
            loadStorePair(insn);
            return;
        }
        if ((insn & 0x3B000000) == 0x18000000) {
            loadLiteral(insn, pcOfInsn);
            return;
        }
        if ((insn & 0x9F000000) == 0x10000000) {
            int rd = insn & 31;
            long imm = ((insn >> 29) & 3) | ((insn >> 3) & 0x1FFFFC);
            x[rd] = pcOfInsn + signExtend(imm, 21);
            return;
        }
        if ((insn & 0x9F000000) == 0x90000000) {
            int rd = insn & 31;
            long imm = ((insn >> 29) & 3) | ((insn >> 3) & 0x1FFFFC);
            x[rd] = ((pcOfInsn + (signExtend(imm, 21) << 12)) & ~0xFFFL);
            return;
        }
        if ((insn & 0x7C000000) == 0x14000000) {
            long imm = signExtend(insn & 0x3FFFFFF, 26) << 2;
            if ((insn & 0x80000000) != 0) {
                x[30] = pc;
            }
            pc = pcOfInsn + imm;
            return;
        }
        if ((insn & 0xFF000010) == 0x54000000) {
            int cond = insn & 0xF;
            long imm = signExtend((insn >> 5) & 0x7FFFF, 19) << 2;
            if (testCond(cond)) {
                pc = pcOfInsn + imm;
            }
            return;
        }
        if ((insn & 0x7E000000) == 0x34000000) {
            boolean is64 = (insn & 0x80000000) != 0;
            boolean nz = (insn & 0x01000000) != 0;
            int rt = insn & 31;
            long imm = signExtend((insn >> 5) & 0x7FFFF, 19) << 2;
            long val = is64 ? x[rt] : x[rt] & 0xFFFFFFFFL;
            if ((val != 0) == nz) {
                pc = pcOfInsn + imm;
            }
            return;
        }
        if ((insn & 0x7E000000) == 0x36000000) {
            boolean nz = (insn & 0x01000000) != 0;
            long imm = signExtend((insn >> 5) & 0x3FFF, 14) << 2;
            int bit = (int) (((insn >> 19) & 0x1F) | ((insn >> 26) & 0x20));
            int rt = insn & 31;
            boolean set = (x[rt] & (1L << bit)) != 0;
            if (set == nz) {
                pc = pcOfInsn + imm;
            }
            return;
        }
        if ((insn & 0xFFFFFC00) == 0xD61F0000) {
            pc = x[(insn >> 5) & 31];
            return;
        }
        if ((insn & 0xFFFFFC00) == 0xD63F0000) {
            x[30] = pc;
            pc = x[(insn >> 5) & 31];
            return;
        }
        if ((insn & 0xFFFFFC00) == 0xD65F0000) {
            pc = x[30];
            return;
        }
        if (insn == 0xD503201F) {
            return;
        }
        if ((insn & 0xFFE0001F) == 0xD4000001) {
            NativeBridge.syscall(this);
            return;
        }
        if ((insn & 0x1F000000) == 0x1B000000 && (insn & 0x00E00000) == 0x00000000) {
            madd(insn);
            return;
        }
        if ((insn & 0x7FE0FC00) == 0x1BC07C00 || (insn & 0x7FE0FC00) == 0x1B407C00) {
            int rd = insn & 31;
            int rn = (insn >> 5) & 31;
            int rm = (insn >> 16) & 31;
            long a = rn == 31 ? 0 : x[rn];
            long b = rm == 31 ? 0 : x[rm];
            boolean unsigned = (insn & 0x00400000) != 0;
            if (unsigned) {
                long r = unsignedHighMul(a, b);
                x[rd] = r;
            } else {
                long r = signedHighMul(a, b);
                x[rd] = r;
            }
            return;
        }
        if ((insn & 0x7FA00000) == 0x13800000) {
            int rd = insn & 31;
            int rn = (insn >> 5) & 31;
            int rm = (insn >> 16) & 31;
            int lsb = (insn >> 10) & 0x3F;
            long hi = rn == 31 ? 0 : x[rn];
            long lo = rm == 31 ? 0 : x[rm];
            long r = lsb == 0 ? lo : ((lo >>> lsb) | (hi << (64 - lsb)));
            x[rd] = r;
            return;
        }
        if ((insn & 0x7FE0FC00) == 0x1AC00800 || (insn & 0x7FE0FC00) == 0x1AC00C00) {
            int rd = insn & 31;
            int rn = (insn >> 5) & 31;
            int rm = (insn >> 16) & 31;
            long a = rn == 31 ? 0 : x[rn];
            long b = rm == 31 ? 1 : x[rm];
            long r;
            if ((insn & 0x7FE0FC00) == 0x1AC00800) {
                r = b == 0 ? 0 : (a / b);
            } else {
                r = b == 0 ? 0 : (a % b);
            }
            x[rd] = r;
            return;
        }
        if ((insn & 0x7FE00C00) == 0x1A800000 || (insn & 0x7FE00C00) == 0x1A800400
                || (insn & 0x7FE00C00) == 0x1A800800 || (insn & 0x7FE00C00) == 0x1A800C00) {
            int subop = (insn >> 10) & 3;
            int cond = (insn >> 12) & 0xF;
            int rn = (insn >> 5) & 31;
            int rm = (insn >> 16) & 31;
            int rd = insn & 31;
            boolean t = testCond(cond);
            long a = t ? (rn == 31 ? 0 : x[rn]) : (rm == 31 ? 0 : x[rm]);
            switch (subop) {
                case 0: x[rd] = a; break;
                case 1: x[rd] = a + 1; break;
                case 2: x[rd] = ~a; break;
                default: x[rd] = -a; break;
            }
            return;
        }
        if ((insn & 0x7FE0FC00) == 0x1AC02000 || (insn & 0x7FE0FC00) == 0x1AC02400
                || (insn & 0x7FE0FC00) == 0x1AC02800 || (insn & 0x7FE0FC00) == 0x1AC02C00) {
            boolean is64 = (insn & 0x80000000) != 0;
            int op = (insn >> 10) & 3;
            int rm = (insn >> 16) & 31;
            int rn = (insn >> 5) & 31;
            int rd = insn & 31;
            long val = rn == 31 ? 0 : x[rn];
            long amtRaw = rm == 31 ? 0 : x[rm];
            int width = is64 ? 64 : 32;
            int amt = (int) (amtRaw & (is64 ? 63 : 31));
            long r;
            switch (op) {
                case 0: r = is64 ? val << amt : (val << amt) & 0xFFFFFFFFL; break;
                case 1: r = (val & widthOnes(width)) >>> amt; break;
                case 2: r = is64 ? val >> amt : ((int) val) >> amt; break;
                default: r = rotateRight(val, amt, width); break;
            }
            writeReg(rd, r, is64);
            return;
        }
        throw new IllegalStateException("未实现指令 0x" + Integer.toHexString(insn)
                + " @0x" + Long.toHexString(pcOfInsn));
    }

    private void movWide(int insn, boolean negate) {
        boolean is64 = (insn & 0x80000000) != 0;
        int hw = (insn >> 21) & 3;
        long imm = (insn >> 5) & 0xFFFF;
        long v = imm << (hw * 16);
        if (negate) {
            v = ~v;
        }
        if (!is64) {
            v &= 0xFFFFFFFFL;
        }
        x[insn & 31] = v;
    }

    private void movk(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        int hw = (insn >> 21) & 3;
        long imm = (insn >> 5) & 0xFFFF;
        int rd = insn & 31;
        long mask = 0xFFFFL << (hw * 16);
        long v = (x[rd] & ~mask) | (imm << (hw * 16));
        if (!is64) {
            v &= 0xFFFFFFFFL;
        }
        x[rd] = v;
    }

    private void addSubImm(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        boolean setFlags = (insn & 0x20000000) != 0;
        boolean sub = (insn & 0x40000000) != 0;
        long imm = (insn >> 10) & 0xFFF;
        if ((insn & 0x00400000) != 0) {
            imm <<= 12;
        }
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        long a = readReg(rn, is64);
        long b = imm;
        long r = sub ? a - b : a + b;
        if (setFlags) {
            long[] fr = addSubFlags(a, sub ? ~b : b, sub, is64);
            setNzc(fr, is64);
        }
        writeReg(rd, sub ? r : r, is64);
    }

    private void addSubShifted(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        boolean setFlags = (insn & 0x20000000) != 0;
        boolean sub = (insn & 0x40000000) != 0;
        int shiftType = (insn >> 22) & 3;
        long imm = (insn >> 10) & 0x3F;
        int rm = (insn >> 16) & 31;
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        long b = rm == 31 ? 0 : shift(x[rm], shiftType, (int) imm, is64);
        long a = readReg(rn, is64);
        long r = sub ? a - b : a + b;
        if (setFlags) {
            long[] fr = addSubFlags(a, sub ? ~b : b, sub, is64);
            setNzc(fr, is64);
        }
        writeReg(rd, r, is64);
    }

    private void logicalShifted(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        int opc = (insn >> 29) & 3;
        int shiftType = (insn >> 22) & 3;
        boolean negate = (insn & 0x00200000) != 0;
        long imm = (insn >> 10) & 0x3F;
        int rm = (insn >> 16) & 31;
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        long b = rm == 31 ? 0 : shift(x[rm], shiftType, (int) imm, is64);
        long a = rn == 31 ? 0 : x[rn];
        long r;
        switch (opc) {
            case 0: r = a & b; break;
            case 1: r = a | b; break;
            case 2: r = a ^ b; break;
            default: r = a & b; break;
        }
        if (negate) {
            r = ~r;
        }
        writeReg(rd, r, is64);
        if (opc == 3) {
            updateLogicFlags(r, is64);
        }
    }

    private void logicalImm(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        int opc = (insn >> 29) & 3;
        long bitmask = decodeBitmask(insn, is64);
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        long a = rn == 31 ? 0 : x[rn];
        long r;
        switch (opc) {
            case 0: r = a & bitmask; break;
            case 1: r = a | bitmask; break;
            case 2: r = a ^ bitmask; break;
            default: r = a & bitmask; break;
        }
        writeReg(rd, r, is64);
        if (opc == 3) {
            updateLogicFlags(r, is64);
        }
    }

    private void bitfield(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        int opc = (insn >> 29) & 3;
        boolean nBit = (insn & 0x00400000) != 0;
        long immr = (insn >> 16) & 0x3F;
        long imms = (insn >> 10) & 0x3F;
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        int width = is64 ? 64 : 32;
        long src = is64 ? x[rn] : x[rn] & 0xFFFFFFFFL;
        long r;
        if (opc == 2) {
            r = bitfieldMove(src, imms, immr, width);
        } else if (opc == 0) {
            long mask = widthMask(width, imms);
            r = rotateRight(src, (int) immr, width) & mask;
            if (!nBit && (imms & 0x20) != 0 && imms >= 32) {
                r = signExtend(r, (int) (imms + 1));
            }
            r = signExtend(r, (int) (imms + 1));
        } else {
            long mask = widthMask(width, imms);
            long rotated = rotateRight(src, (int) immr, width);
            long clear = ~mask;
            r = (rotated & mask) | (x[rd] & clear);
        }
        writeReg(rd, r, is64);
    }

    private long bitfieldMove(long src, long imms, long immr, int width) {
        int w = width;
        long mask;
        if (imms >= immr) {
            mask = widthMask(w, imms - immr);
            return rotateRight(src, (int) immr, w) & mask;
        } else {
            mask = widthMask(w, imms);
            return rotateRight(src & mask, (int) immr, w) | (src & ~rotateMask(mask, (int) immr, w));
        }
    }

    private long rotateMask(long mask, int r, int width) {
        long m = mask & widthOnes(width);
        return ((m >>> r) | (m << (width - r))) & widthOnes(width);
    }

    private long widthMask(int width, long imms) {
        if (imms >= width - 1) {
            return widthOnes(width);
        }
        return (1L << (imms + 1)) - 1;
    }

    private long widthOnes(int width) {
        return width == 64 ? -1L : (1L << width) - 1;
    }

    private long decodeBitmask(int insn, boolean is64) {
        boolean n = (insn & 0x00400000) != 0;
        long immr = (insn >> 16) & 0x3F;
        long imms = (insn >> 10) & 0x3F;
        int width = is64 ? 64 : 32;
        long lenField = (n ? 1 : 0) << 6 | (~imms & 0x3F);
        int len = 63 - Long.numberOfLeadingZeros(lenField);
        if (len < 1) {
            throw new IllegalStateException("logical imm: len<1");
        }
        int size = 1 << len;
        long levels = size - 1;
        long s = imms & levels;
        long r = immr & levels;
        if (s == levels) {
            throw new IllegalStateException("logical imm: s==levels");
        }
        long pattern = (1L << (s + 1)) - 1;
        pattern = rotateRight(pattern, (int) r, size);
        long out = 0;
        for (int i = 0; i < width; i += size) {
            out |= pattern << i;
        }
        return out;
    }

    private void loadStoreImm(int insn, boolean unscaled) {
        int size = (insn >> 30) & 3;
        boolean load = (insn & 0x00400000) != 0;
        boolean is64Reg = size == 3;
        long imm;
        int mode = (insn >> 10) & 3;
        if (!unscaled) {
            imm = ((insn >> 10) & 0xFFF) << size;
        } else {
            imm = signExtend((insn >> 12) & 0x1FF, 9);
        }
        int rn = (insn >> 5) & 31;
        int rt = insn & 31;
        long base = x[rn];
        long addr;
        if (!unscaled) {
            addr = base + imm;
        } else if (mode == 1) {
            addr = base;
            x[rn] = base + imm;
        } else if (mode == 3) {
            x[rn] = base + imm;
            addr = x[rn];
        } else {
            addr = base + imm;
        }
        accessMem(rt, addr, size, load, is64Reg);
    }

    private void loadStorePair(int insn) {
        int opc = (insn >> 30) & 3;
        boolean is64 = opc == 2 || opc == 3;
        boolean load = (insn & 0x00400000) != 0;
        int mode = (insn >> 23) & 3;
        long imm = signExtend((insn >> 15) & 0x7F, 7) << (is64 ? 3 : 2);
        int rt2 = (insn >> 10) & 31;
        int rn = (insn >> 5) & 31;
        int rt = insn & 31;
        long base = x[rn];
        long addr;
        if (mode == 0 || mode == 2) {
            addr = base + imm;
        } else if (mode == 1) {
            addr = base;
            x[rn] = base + imm;
        } else {
            x[rn] = base + imm;
            addr = x[rn];
        }
        int size = is64 ? 3 : 2;
        accessMem(rt, addr, size, load, is64);
        accessMem(rt2, addr + (is64 ? 8 : 4), size, load, is64);
    }

    private void loadLiteral(int insn, long pcOfInsn) {
        int opc = (insn >> 30) & 3;
        long imm = signExtend((insn >> 5) & 0x7FFFF, 19) << 2;
        long addr = pcOfInsn + imm;
        int rt = insn & 31;
        if (opc == 0) {
            x[rt] = mem.read32(addr) & 0xFFFFFFFFL;
        } else if (opc == 1) {
            x[rt] = mem.read64(addr);
        } else if (opc == 2) {
            x[rt] = signExtend(mem.read32(addr), 32);
        }
    }

    private void madd(int insn) {
        boolean is64 = (insn & 0x80000000) != 0;
        boolean sub = (insn & 0x00008000) != 0;
        int rm = (insn >> 16) & 31;
        int ra = (insn >> 10) & 31;
        int rn = (insn >> 5) & 31;
        int rd = insn & 31;
        long a = readReg(rn, is64);
        long b = rm == 31 ? 0 : readReg(rm, is64);
        if (!is64) {
            a &= 0xFFFFFFFFL;
            b &= 0xFFFFFFFFL;
        }
        long acc = ra == 31 ? 0 : x[ra];
        if (!is64) {
            acc &= 0xFFFFFFFFL;
        }
        long r = a * b + (sub ? -acc : acc);
        writeReg(rd, r, is64);
    }

    private void accessMem(int rt, long addr, int size, boolean load, boolean is64Reg) {
        if (load) {
            long v;
            switch (size) {
                case 0: v = mem.read8(addr) & 0xFFL; break;
                case 1: v = mem.read16(addr) & 0xFFFFL; break;
                case 2: v = mem.read32(addr) & 0xFFFFFFFFL; break;
                default: v = mem.read64(addr); break;
            }
            x[rt] = v;
        } else {
            long v = rt == 31 ? 0 : x[rt];
            switch (size) {
                case 0: mem.write8(addr, (int) v); break;
                case 1: mem.write16(addr, (int) v); break;
                case 2: mem.write32(addr, (int) v); break;
                default: mem.write64(addr, v); break;
            }
        }
    }

    private long readReg(int r, boolean is64) {
        if (r == 31) {
            return is64 ? x[31] : x[31];
        }
        return x[r];
    }

    private void writeReg(int r, long v, boolean is64) {
        if (r == 31) {
            return;
        }
        x[r] = is64 ? v : v & 0xFFFFFFFFL;
    }

    private long shift(long val, int type, int amount, boolean is64) {
        if (!is64) {
            val &= 0xFFFFFFFFL;
        }
        int width = is64 ? 64 : 32;
        switch (type) {
            case 0:
                return is64 ? val << amount : (val << amount) & 0xFFFFFFFFL;
            case 1:
                return (val & widthOnes(width)) >>> amount;
            case 2:
                if (is64) {
                    return val >> amount;
                }
                return ((int) val) >> amount;
            default:
                return rotateRight(val, amount, width);
        }
    }

    private long signedHighMul(long a, long b) {
        long r = unsignedHighMul(a, b);
        if (a < 0) {
            r -= b;
        }
        if (b < 0) {
            r -= a;
        }
        return r;
    }

    private long unsignedHighMul(long a, long b) {
        long aLo = a & 0xFFFFFFFFL;
        long aHi = a >>> 32;
        long bLo = b & 0xFFFFFFFFL;
        long bHi = b >>> 32;
        long ll = aLo * bLo;
        long lh = aLo * bHi;
        long hl = aHi * bLo;
        long hh = aHi * bHi;
        long mid = lh + hl;
        if (Long.compareUnsigned(mid, lh) < 0) {
            hh += 0x100000000L;
        }
        long high = hh + ((mid >>> 32) & 0xFFFFFFFFL) + (((ll >>> 32) + (mid & 0xFFFFFFFFL)) >>> 32);
        return high;
    }

    private long rotateRight(long v, int r, int width) {
        if (width == 64) {
            return Long.rotateRight(v, r);
        }
        int rr = r & 31;
        long m = v & 0xFFFFFFFFL;
        return ((m >>> rr) | (m << (32 - rr))) & 0xFFFFFFFFL;
    }

    private long[] addSubFlags(long a, long b, boolean carryIn, boolean is64) {
        long mask = is64 ? -1L : 0xFFFFFFFFL;
        long ua = a & mask;
        long ub = b & mask;
        long sum = ua + ub + (carryIn ? 1 : 0);
        long r = sum & mask;
        boolean carryOut;
        boolean overflow;
        if (is64) {
            carryOut = (ua + ub + (carryIn ? 1 : 0)) >>> 63 != 0 || Long.compareUnsigned(sum, ua) < 0 && ub != -1;
            carryOut = Long.compareUnsigned(sum & 0xFFFFFFFFFFFFFFFFL, ua) < 0
                    || (carryIn && sum == ua);
            long sa = a;
            long sb = b;
            overflow = ((sa ^ r) & (sb ^ r)) < 0;
        } else {
            carryOut = (ua + ub + (carryIn ? 1 : 0)) > 0xFFFFFFFFL;
            int sa = (int) a;
            int sb = (int) b;
            int sr = (int) r;
            overflow = ((sa ^ sr) & (sb ^ sr)) < 0;
        }
        return new long[]{r, carryOut ? 1 : 0, overflow ? 1 : 0};
    }

    private void setNzc(long[] fr, boolean is64) {
        long r = fr[0];
        n = is64 ? r < 0 : (r & 0x80000000L) != 0;
        z = is64 ? r == 0 : (r & 0xFFFFFFFFL) == 0;
        c = fr[1] == 1;
        v = fr[2] == 1;
    }

    private void updateLogicFlags(long r, boolean is64) {
        n = is64 ? r < 0 : (r & 0x80000000L) != 0;
        z = is64 ? r == 0 : (r & 0xFFFFFFFFL) == 0;
        c = false;
        v = false;
    }

    private boolean testCond(int cond) {
        switch (cond) {
            case 0x0: return z;
            case 0x1: return !z;
            case 0x2: return c;
            case 0x3: return !c;
            case 0x4: return n;
            case 0x5: return !n;
            case 0x6: return v;
            case 0x7: return !v;
            case 0x8: return c && !z;
            case 0x9: return !c || z;
            case 0xA: return n == v;
            case 0xB: return n != v;
            case 0xC: return !z && n == v;
            case 0xD: return z || n != v;
            default: return true;
        }
    }

    private long signExtend(long v, int bits) {
        long shift = 64 - bits;
        return (v << shift) >> shift;
    }
}
