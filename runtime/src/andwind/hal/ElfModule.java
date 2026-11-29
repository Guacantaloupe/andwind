package andwind.hal;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class ElfModule {
    public final Memory mem;
    public final long base;
    public final long entry;
    public final Map<String, Long> exports = new HashMap<>();
    public final Map<String, Long> imports = new HashMap<>();

    private static final int PT_LOAD = 1;
    private static final int PT_DYNAMIC = 2;

    private ElfModule(Memory mem, long base, long entry) {
        this.mem = mem;
        this.base = base;
        this.entry = entry;
    }

    public static ElfModule load(Memory mem, Path path) throws Exception {
        byte[] data = Files.readAllBytes(path);
        ByteBuffer b = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        if (b.getInt(0) != 0x464C457F) {
            throw new IllegalStateException("不是 ELF 文件");
        }
        int type = b.getShort(16) & 0xffff;
        int machine = b.getShort(18) & 0xffff;
        if (machine != 0xB7) {
            throw new IllegalStateException("不是 AArch64 ELF (machine=0x" + Integer.toHexString(machine) + ")");
        }
        long entry = b.getInt(24) & 0xffffffffL;
        long phoff = b.getInt(32) & 0xffffffffL;
        long shoff = b.getInt(40) & 0xffffffffL;
        int phentsize = b.getShort(54) & 0xffff;
        int phnum = b.getShort(56) & 0xffff;
        int shentsize = b.getShort(58) & 0xffff;
        int shnum = b.getShort(60) & 0xffff;

        long loadBase;
        if (type == 2) {
            loadBase = 0;
        } else {
            long m = mem.malloc(0x400000);
            loadBase = (m + 0xFFFF) & ~0xFFFFL;
        }
        final long slide = loadBase;

        long minV = Long.MAX_VALUE;
        for (int i = 0; i < phnum; i++) {
            long p = phoff + (long) i * phentsize;
            if (b.getInt((int) p) != PT_LOAD) {
                continue;
            }
            long vaddr = b.getInt((int) (p + 16)) & 0xffffffffL;
            minV = Math.min(minV, vaddr);
        }
        long base = (type == 2) ? 0 : loadBase - (minV & ~0xFFFL);

        long dynOff = -1;
        if (Boolean.getBoolean("andwind.debugrel")) {
            NativeBridge.log("phnum=" + phnum + " phoff=0x" + Long.toHexString(phoff));
        }
        for (int i = 0; i < phnum; i++) {
            long p = phoff + (long) i * phentsize;
            int ptype = b.getInt((int) p);
            if (Boolean.getBoolean("andwind.debugrel")) {
                NativeBridge.log("ph[" + i + "] type=" + ptype);
            }
            if (ptype == PT_DYNAMIC) {
                dynOff = b.getInt((int) (p + 8)) & 0xffffffffL;
                continue;
            }
            if (ptype != PT_LOAD) {
                continue;
            }
            long vaddr = b.getInt((int) (p + 16)) & 0xffffffffL;
            long offset = b.getInt((int) (p + 8)) & 0xffffffffL;
            long filesz = b.getInt((int) (p + 32)) & 0xffffffffL;
            long memsz = b.getInt((int) (p + 40)) & 0xffffffffL;
            long va = vaddr + slide;
            for (int j = 0; j < filesz; j++) {
                mem.write8(va + j, data[(int) (offset + j)]);
            }
            for (long j = filesz; j < memsz; j++) {
                mem.write8(va + j, 0);
            }
        }

        ElfModule m = new ElfModule(mem, base, type == 2 ? entry : entry + slide);

        if (dynOff != -1) {
            m.processDynamic(b, (int) dynOff, slide);
        }
        m.loadSymbols(b, shoff, shentsize, shnum, data, slide);
        return m;
    }

    private void processDynamic(ByteBuffer b, int dynOff, long slide) {
        long dtSymtab = 0, dtStrtab = 0, dtSyment = 24;
        long dtRela = 0, dtRelasz = 0, dtRelaent = 24;
        long dtInit = 0, dtInitArray = 0, dtInitArraySz = 0;
        long dtJmprel = 0, dtPltrelsz = 0;
        for (int p = dynOff; ; p += 16) {
            long tag = b.getLong(p);
            long val = b.getLong(p + 8);
            if (tag == 0) {
                break;
            }
            if (tag == 6) dtSymtab = val;
            else if (tag == 5) dtStrtab = val;
            else if (tag == 11) dtSyment = val;
            else if (tag == 7) dtRela = val;
            else if (tag == 8) dtRelasz = val;
            else if (tag == 9) dtRelaent = val;
            else if (tag == 12) dtInit = val;
            else if (tag == 25) dtInitArray = val;
            else if (tag == 27) dtInitArraySz = val;
            else if (tag == 23) dtJmprel = val;
            else if (tag == 2) dtPltrelsz = val;
        }
        long symtabAddr = dtSymtab + slide;
        long strtabAddr = dtStrtab + slide;

        if (dtRela != 0) {
            applyRelocs(dtRela + slide, dtRelasz, dtRelaent, symtabAddr, strtabAddr, dtSyment, slide);
        }
        if (dtJmprel != 0) {
            applyRelocs(dtJmprel + slide, dtPltrelsz, dtRelaent, symtabAddr, strtabAddr, dtSyment, slide);
        }

        if (dtInit != 0) {
            NativeBridge.callVoid(this, dtInit + slide);
        }
        long initArrayAddr = dtInitArray + slide;
        for (long a = initArrayAddr; a < initArrayAddr + dtInitArraySz; a += 8) {
            long fn = mem.read64(a);
            if (fn != 0) {
                NativeBridge.callVoid(this, fn);
            }
        }
    }

    private void applyRelocs(long relaAddr, long relasz, long ent,
                             long symtabAddr, long strtabAddr, long syment, long slide) {
        for (long r = relaAddr; r < relaAddr + relasz; r += ent) {
            long rOff = mem.read64(r);
            long rInfo = mem.read64(r + 8);
            long rAdd = mem.read64(r + 16);
            int type = (int) (rInfo & 0xffffffffL);
            int symIdx = (int) (rInfo >>> 32);
            long sVal = 0;
            if (symIdx > 0) {
                long symAddr = symtabAddr + (long) symIdx * syment;
                long stVal = mem.read64(symAddr + 8) & 0xffffffffL;
                long stNameOff = mem.read32(symAddr) & 0xffffffffL;
                String name = mem.readCString(strtabAddr + stNameOff);
                if (stVal == 0) {
                    Long imp = imports.get(name);
                    if (imp != null) {
                        sVal = imp;
                    } else {
                        sVal = NativeBridge.stubSymbol(name);
                        imports.put(name, sVal);
                    }
                } else {
                    sVal = stVal + slide;
                }
            }
            long pAddr = rOff + slide;
            switch (type) {
                case 257: mem.write64(pAddr, sVal + rAdd); break;
                case 1025:
                case 1026: mem.write64(pAddr, sVal); break;
                case 1027: mem.write64(pAddr, slide + rAdd); break;
                case 275: {
                    long s = (symIdx > 0 ? sVal + rAdd : slide + rAdd);
                    int insn = mem.read32(pAddr);
                    long imm = ((s - pAddr) >> 12) & 0x1FFFFFL;
                    insn = (insn & 0x9F00001F) | (int) (((imm & 3) << 29) | ((imm >> 2) << 5));
                    mem.write32(pAddr, insn);
                    break;
                }
                case 277: {
                    long s = (symIdx > 0 ? sVal + rAdd : slide + rAdd);
                    int insn = mem.read32(pAddr);
                    insn = (insn & 0xFFC003FF) | (int) ((s & 0xFFF) << 10);
                    mem.write32(pAddr, insn);
                    break;
                }
                default:
                    NativeBridge.log("未处理重定位类型 " + type + " @0x" + Long.toHexString(pAddr));
                    break;
            }
        }
    }

    private void loadSymbols(ByteBuffer b, long shoff, int shentsize, int shnum,
                             byte[] data, long slide) {
        long symtabOff = -1, strtabOff = -1;
        long symSize = 24, symCount = 0;
        for (int i = 0; i < shnum; i++) {
            long s = shoff + (long) i * shentsize;
            int sType = b.getShort((int) (s + 4)) & 0xffff;
            if (sType == 2) {
                symtabOff = b.getInt((int) (s + 24)) & 0xffffffffL;
                symSize = b.getInt((int) (s + 56)) & 0xffffffffL;
                long link = b.getInt((int) (s + 40)) & 0xffffffffL;
                long strS = shoff + link * shentsize;
                strtabOff = b.getInt((int) (strS + 24)) & 0xffffffffL;
                long totalSize = b.getInt((int) (s + 32)) & 0xffffffffL;
                symCount = totalSize / symSize;
            }
        }
        if (symtabOff < 0) {
            return;
        }
        for (int i = 0; i < symCount; i++) {
            long sym = symtabOff + (long) i * symSize;
            int stName = b.getInt((int) sym) & 0xffffffff;
            short shndx = b.getShort((int) (sym + 6));
            long value = b.getInt((int) (sym + 8)) & 0xffffffffL;
            if (shndx == 0 || value == 0) {
                continue;
            }
            int strp = (int) (strtabOff + stName);
            StringBuilder sb = new StringBuilder();
            for (int j = strp; j < data.length && data[j] != 0; j++) {
                sb.append((char) data[j]);
            }
            String name = sb.toString();
            if (!name.isEmpty()) {
                exports.put(name, value + slide);
            }
        }
    }

    public Long find(String name) {
        return exports.get(name);
    }
}
