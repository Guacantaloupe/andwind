"""桩类签名增强：扫描全应用对桩类的引用，给桩补上被引用但缺失的方法签名。

用法: python tools/augment_stubs.py
"""
import io
import json
import struct
import sys
import zipfile
import importlib.util

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")
sys.path.insert(0, "tools")
gspec = importlib.util.spec_from_file_location("gen_stubs", "tools/gen_stubs.py")
gs = importlib.util.module_from_spec(gspec)
gspec.loader.exec_module(gs)

JAR = "apps/com.bilibili.app.in/translated/app_raw.jar"
STUB_MAX_SIZE = 600


def parse_cp_refs(data):
    """返回 (methods:set[(name,desc)], refs:set[(owner,name,desc)])，解析失败返回 None"""
    try:
        cp_count = struct.unpack(">H", data[8:10])[0]
        i = 10
        cp = [None] * cp_count
        idx = 1
        while idx < cp_count:
            tag = data[i]
            if tag == 1:
                ln = struct.unpack(">H", data[i + 1:i + 3])[0]
                cp[idx] = data[i + 3:i + 3 + ln].decode("utf-8", errors="replace")
                i += 3 + ln
            elif tag == 7:
                cp[idx] = ("class", struct.unpack(">H", data[i + 1:i + 3])[0])
                i += 3
            elif tag in (8, 19, 20):
                i += 3
            elif tag in (9, 10, 11, 12, 17, 18):
                cp[idx] = (tag, struct.unpack(">H", data[i + 1:i + 3])[0],
                           struct.unpack(">H", data[i + 3:i + 5])[0])
                i += 5
            elif tag in (3, 4):
                i += 5
            elif tag in (5, 6):
                i += 9
                idx += 1
            elif tag in (15, 16):
                i += 3
            else:
                return None
            idx += 1

        def name_of(ci):
            e = cp[ci]
            if isinstance(e, tuple):
                return cp[e[1]]
            return str(e)

        refs = set()
        for e in cp:
            if isinstance(e, tuple) and e[0] in (10, 11):  # Methodref / InterfaceMethodref
                nt = cp[e[2]]
                if isinstance(nt, tuple):
                    refs.add((name_of(e[1]), cp[nt[1]], cp[nt[2]]))
        return refs
    except Exception:
        return None


def main():
    full = json.load(open("work/full_spec.json", encoding="utf-8"))
    gs.SPEC_DB = full
    try:
        gs.FIELDS_DB = json.load(open("work/field_spec.json", encoding="utf-8"))
    except OSError:
        pass
    try:
        gs.FRAMEWORK_METHODS = json.load(open("work/framework_methods.json", encoding="utf-8"))
    except OSError:
        pass
    zin = zipfile.ZipFile(JAR)
    entries = {n: zin.read(n) for n in zin.namelist()}
    zin.close()

    # 1) 收集全部方法引用（owner, name, desc）
    needed = {}
    for n, data in entries.items():
        if not n.endswith(".class"):
            continue
        refs = parse_cp_refs(data)
        if refs is None:
            continue
        for owner, mname, desc in refs:
            needed.setdefault(owner, set()).add((mname, desc.replace(" ", "")))

    # 1.5) 修复期合成构造器（NativeFix 修复 new/init 配对后产生的新签名需求）
    import os
    synth_path = "work/synth_ctors.txt"
    if os.path.exists(synth_path):
        with open(synth_path, encoding="utf-8") as f:
            for line in f:
                line = line.strip()
                if not line or "	" not in line:
                    continue
                cls, desc = line.split("	", 1)
                needed.setdefault(cls, set()).add(("<init>", desc.replace(" ", "")))
        os.remove(synth_path)

    # 2) 找桩类并增强
    patched = 0
    for cls, sigs in needed.items():
        n = cls + ".class"
        data = entries.get(n)
        if data is None or len(data) > STUB_MAX_SIZE:
            continue
        # 只允许再生成真正的桩（含桩标记）；真实翻译类再小也不能降级成无字段桩
        if b"Andwind stub:" not in data:
            continue
        refs_own = parse_cp_refs(data)
        if refs_own is None:
            continue
        spec = full.get(cls)
        if spec is None:
            continue
        have = set()
        for m in spec["methods"]:
            have.add((m["name"], m["desc"].replace(" ", "")))
        missing = {s for s in sigs if s[0] != "<init>" or True} - have
        missing = {s for s in missing if s not in have}
        if not missing:
            continue
        new_methods = list(spec["methods"])
        seen = have
        for mname, desc in sorted(missing):
            if (mname, desc) in seen:
                continue
            seen.add((mname, desc))
            new_methods.append({"name": mname, "desc": desc, "access": 0x0001})
        new_spec = dict(spec)
        new_spec["methods"] = new_methods
        try:
            entries[n] = gs.build_stub_class(cls, new_spec)
            patched += 1
        except Exception as ex:
            print("增强失败", cls, ex)
    print(f"[augment] 增强桩类 {patched} 个")

    # 3) 导出全应用被引用的 <init> 签名，供 NativeFix 给无构造器类合成精确签名
    n = 0
    with open("work/needed_ctors.txt", "w", encoding="utf-8") as f:
        for cls, sigs in needed.items():
            for (mname, desc) in sigs:
                if mname == "<init>":
                    f.write(f"{cls}\t{desc}\n")
                    n += 1
    print(f"[augment] 导出被引用构造器签名 {n} 条 -> work/needed_ctors.txt")

    with zipfile.ZipFile(JAR, "w", zipfile.ZIP_DEFLATED) as zout:
        for n, data in entries.items():
            zout.writestr(n, data)


if __name__ == "__main__":
    main()
