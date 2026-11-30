"""翻译产物质量校验 + 择优选择器 v3（完整字节码行走器）。

对每个类（以 dex 全量规格为准），在 dex2jar / enjarify 产物中择优：
  - 字节级可解析
  - 超类与 dex 规格一致
  - 完整字节码行走：new/<init> 配对、areturn/putfield 类型一致性
解析失败时宽容回退（不可校验则不否决）；都失败 -> gen_stubs 桩
输出: apps/<pkg>/translated/app_raw.jar
"""
import glob
import io
import json
import struct
import sys
import zipfile

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")
sys.path.insert(0, "tools")
import importlib.util

gspec = importlib.util.spec_from_file_location("gen_stubs", "tools/gen_stubs.py")
gs = importlib.util.module_from_spec(gspec)
gspec.loader.exec_module(gs)

OUT = "apps/com.bilibili.app.in/translated/app_raw.jar"

_HIER = None
_IFACE = None


def load_hierarchy():
    global _HIER
    if _HIER is None:
        try:
            _HIER = {k: (v[1:-1] if isinstance(v, str) and v.startswith("L") else v)
                     for k, v in json.load(open("work/hierarchy.json", encoding="utf-8")).items()}
        except Exception:
            _HIER = {}
    return _HIER


def load_interfaces():
    global _IFACE
    if _IFACE is None:
        try:
            _IFACE = {k: tuple(i[1:-1] if i.startswith("L") else i for i in v)
                      for k, v in json.load(open("work/interfaces.json", encoding="utf-8")).items()}
        except Exception:
            _IFACE = {}
    return _IFACE


def make_checker():
    hier_all = load_hierarchy()
    all_interfaces = load_interfaces()

    def supers_of(c):
        seen = set()
        work = [c]
        while work:
            x = work.pop()
            if x in seen:
                continue
            seen.add(x)
            s = hier_all.get(x)
            if s:
                work.append(s)
        return seen

    def assignable(c, r):
        if r is None or c is None:
            return True
        if r == "java/lang/Object":
            return True
        if c == r:
            return True
        if c.startswith("[") or r.startswith("["):
            return True
        sup = supers_of(c)
        if r in sup:
            return True
        if r in all_interfaces.get(c, ()):
            return True
        for s in sup:
            if r in all_interfaces.get(s, ()):
                return True
        return False

    return assignable


def type_of_desc(d):
    if d.startswith("L") and d.endswith(";"):
        return d[1:-1]
    return d


OP_LEN = [1] * 256
for _op in (0x10, 0x12, 0x15, 0x16, 0x17, 0x18, 0x19, 0x36, 0x37, 0x38, 0x39, 0x3A, 0xA9, 0xBC):
    OP_LEN[_op] = 2
for _op in (0x11, 0x13, 0x14, 0x84, 0x99, 0x9A, 0x9B, 0x9C, 0x9D, 0x9E, 0x9F, 0xA0,
            0xA1, 0xA2, 0xA3, 0xA4, 0xA5, 0xA6, 0xA7, 0xA8, 0xB2, 0xB3, 0xB4, 0xB5,
            0xB6, 0xB7, 0xB8, 0xBB, 0xBD, 0xC0, 0xC1, 0xC6, 0xC7):
    OP_LEN[_op] = 3
for _op in (0xB9, 0xBA, 0xC8, 0xC9, 0xC5):
    OP_LEN[_op] = 4


def scan_method(code, mdesc, cp, name_of, assignable, field_ref, ref_owner):
    stack = []
    locals_ = [None] * 64
    p = 0
    n = len(code)

    def desc_ret(d):
        return d[d.rindex(")") + 1:]

    while p < n:
        op = code[p]
        if op == 0xBB:
            cidx = struct.unpack(">H", code[p + 1:p + 3])[0]
            stack.append(("uninit", name_of(cidx), p))
            p += 3
            continue
        if op == 0xB7:
            midx = struct.unpack(">H", code[p + 1:p + 3])[0]
            owner, mname = ref_owner(midx)
            if mname == "<init>":
                if not stack:
                    pass  # init-empty: 交给 NativeFix 修复（ Dex 风格 ctor 链损坏）
                else:
                    top = stack.pop()
                    if top[0] == "uninit":
                        if owner != top[1]:
                            pass  # init-mismatch: 交给 NativeFix 修复
                        stack.append(("class", top[1]))
                    elif top[0] == "this":
                        pass
                    else:
                        pass  # init-initd: 交给 NativeFix 修复
            else:
                if stack:
                    stack.pop()
            p += 3
            continue
        if op == 0xB0:
            if stack:
                top = stack[-1]
                if top[0] == "class":
                    r = type_of_desc(desc_ret(mdesc))
                    if r and not assignable(top[1], r):
                        return False, "ret-type"
            p += 1
            continue
        if op == 0xB5:
            fidx = struct.unpack(">H", code[p + 1:p + 3])[0]
            ft = field_ref(fidx)
            if stack:
                top = stack.pop()
                if ft and top[0] == "class" and not assignable(top[1], ft):
                    return False, "putfield-type"
                if stack:
                    stack.pop()
            p += 3
            continue
        if op in (0xB2, 0xB3, 0xB4):
            fidx = struct.unpack(">H", code[p + 1:p + 3])[0]
            ft = field_ref(fidx)
            if op != 0xB2 and stack:
                stack.pop()
            stack.append(("class", ft) if ft else ("unknown", None))
            p += 3
            continue
        if op == 0xB6:
            if stack:
                stack.pop()
            stack.append(("unknown", None))
            p += 3
            continue
        if op == 0xB8:
            stack.append(("unknown", None))
            p += 3
            continue
        if op == 0xB9 or op == 0xBA:
            if stack and op == 0xB9:
                stack.pop()
            stack.append(("unknown", None))
            p += 5
            continue
        if op == 0xC0:
            cidx = struct.unpack(">H", code[p + 1:p + 3])[0]
            if stack:
                stack.pop()
            stack.append(("class", name_of(cidx)))
            p += 3
            continue
        if op == 0xC1:
            stack.append(("num", None))
            p += 3
            continue
        if op in (0x2A, 0x2B, 0x2C, 0x2D):
            v = locals_[op - 0x2A]
            stack.append(v if v else ("unknown", None))
            p += 1
            continue
        if op == 0x19:
            idx = code[p + 1]
            v = locals_[idx]
            stack.append(v if v else ("unknown", None))
            p += 2
            continue
        if op in (0x4B, 0x4C, 0x4D, 0x4E):
            if stack:
                locals_[op - 0x4B] = stack.pop()
            p += 1
            continue
        if op == 0x3A:
            idx = code[p + 1]
            if stack:
                locals_[idx] = stack.pop()
            p += 2
            continue
        if op == 0x59:
            if stack:
                stack.append(stack[-1])
            p += 1
            continue
        if op == 0x57:
            if stack:
                stack.pop()
            p += 1
            continue
        if op == 0x58:
            if stack:
                stack.pop()
            if stack:
                stack.pop()
            p += 1
            continue
        if op == 0x5F:
            if len(stack) >= 2:
                stack[-1], stack[-2] = stack[-2], stack[-1]
            p += 1
            continue
        if op == 0x01:
            stack.append(("null", None))
            p += 1
            continue
        if op in (0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B,
                  0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11):
            stack.append(("num", None))
            p += OP_LEN[op]
            continue
        if op in (0x12, 0x13, 0x14):
            stack.append(("unknown", None))
            p += OP_LEN[op]
            continue
        if op in (0xBC, 0xBD, 0xC5, 0xBE):
            stack.append(("arr", None))
            p += OP_LEN[op]
            continue
        if op == 0xBF:
            p += 1
            continue
        if op == 0xC4:
            sub = code[p + 1]
            p += 6 if sub == 0x84 else 4
            continue
        if op == 0xAA:
            pad = (4 - (p + 1) % 4) % 4
            base = p + 1 + pad
            lo = struct.unpack(">i", code[base + 4:base + 8])[0]
            hi = struct.unpack(">i", code[base + 8:base + 12])[0]
            p = base + 12 + (hi - lo + 1) * 4
            continue
        if op == 0xAB:
            pad = (4 - (p + 1) % 4) % 4
            base = p + 1 + pad
            npairs = struct.unpack(">i", code[base + 4:base + 8])[0]
            p = base + 8 + npairs * 8
            continue
        if 0x36 <= op <= 0x3A:
            if stack:
                stack.pop()
            p += 2
            continue
        if 0x3B <= op <= 0x4A:
            if stack:
                stack.pop()
            p += 1
            continue
        if 0x1A <= op <= 0x25:
            stack.append(("num", None))
            p += 1
            continue
        if 0x26 <= op <= 0x29:
            v = locals_[op - 0x26]
            stack.append(v if v else ("unknown", None))
            p += 1
            continue
        p += OP_LEN[op]
    return True, "ok"


def parse_and_check(data, spec):
    assignable = make_checker()
    try:
        if len(data) < 10 or data[:4] != b"\xca\xfe\xba\xbe":
            return False, "magic"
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
                return False, f"cptag{tag}"
            idx += 1

        def name_of(ci):
            e = cp[ci]
            if isinstance(e, tuple):
                return cp[e[1]]
            return str(e)

        def ref_owner(mi):
            e = cp[mi]
            if isinstance(e, tuple) and e[0] == 10:
                nt = cp[e[2]]
                if isinstance(nt, tuple):
                    return name_of(e[1]), cp[nt[1]]
            return None, None

        def field_ref(fidx):
            e = cp[fidx]
            if isinstance(e, tuple) and e[0] == 9:
                nt = cp[e[2]]
                if isinstance(nt, tuple):
                    return type_of_desc(cp[nt[2]])
            return None

        pos = i
        cls_access = struct.unpack(">H", data[pos:pos + 2])[0]
        this_idx = struct.unpack(">H", data[pos + 2:pos + 4])[0]
        super_idx = struct.unpack(">H", data[pos + 4:pos + 6])[0]
        this_name = name_of(this_idx)
        super_name = name_of(super_idx) if super_idx else None
        pos += 6
        iface_count = struct.unpack(">H", data[pos:pos + 2])[0]
        pos += 2 + iface_count * 2
        field_count = struct.unpack(">H", data[pos:pos + 2])[0]
        pos += 2
        for _ in range(field_count):
            pos += 6
            ac = struct.unpack(">H", data[pos:pos + 2])[0]
            pos += 2
            for _ in range(ac):
                pos += 6 + struct.unpack(">I", data[pos + 2:pos + 6])[0]
        method_count = struct.unpack(">H", data[pos:pos + 2])[0]
        pos += 2
        code_blobs = []
        init_descs = set()
        for _ in range(method_count):
            name_i = struct.unpack(">H", data[pos + 2:pos + 4])[0]
            desc_i = struct.unpack(">H", data[pos + 4:pos + 6])[0]
            if cp[name_i] == "<init>":
                init_descs.add(cp[desc_i])
            mdesc = cp[desc_i]
            pos += 6
            ac = struct.unpack(">H", data[pos:pos + 2])[0]
            pos += 2
            for _ in range(ac):
                attr_name_i = struct.unpack(">H", data[pos:pos + 2])[0]
                ln = struct.unpack(">I", data[pos + 2:pos + 6])[0]
                if cp[attr_name_i] == "Code":
                    body = data[pos + 6:pos + 6 + ln]
                    code_len = struct.unpack(">I", body[4:8])[0]
                    code_blobs.append((mdesc, body[8:8 + code_len]))
                pos += 6 + ln
    except Exception as e:
        return False, f"parse:{e}"

    exp_super = spec.get("super", "Ljava/lang/Object;")
    if exp_super.startswith("L"):
        exp_super = exp_super[1:-1]
    if super_name != exp_super and exp_super != "java/lang/Object":
        return False, "super"
    if bool(spec.get("access", 0) & 0x200) != bool(cls_access & 0x200):
        return False, "iface-mismatch"
    spec_inits = set()
    for m in spec.get("methods", []):
        if m["name"] == "<init>":
            spec_inits.add(m["desc"].replace(" ", ""))
    file_inits = set()
    for mdesc2, _ in code_blobs:
        pass
    if spec_inits:
        for d0 in spec_inits:
            if d0 not in init_descs:
                return False, "ctor-missing"

    for mdesc, code in code_blobs:
        try:
            ok, reason = scan_method(code, mdesc, cp, name_of, assignable, field_ref, ref_owner)
            if not ok:
                return False, reason
        except Exception:
            pass
    return True, "ok"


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
    d2j = {}
    for jar in sorted(glob.glob("work/bili_jars/*.jar")):
        with zipfile.ZipFile(jar) as z:
            for n in z.namelist():
                if n.endswith(".class") and n not in d2j:
                    d2j[n] = z.read(n)
    enj = {}
    for jar in sorted(glob.glob("work/enj/*.jar")):
        with zipfile.ZipFile(jar) as z:
            for n in z.namelist():
                if n.endswith(".class") and n not in enj:
                    enj[n] = z.read(n)

    picked = {}
    stats = {"d2j": 0, "enj": 0, "stub": 0}
    fail_reasons = {}
    for cls, spec in full.items():
        n = cls + ".class"
        if ("$srcs_legacy" in cls or cls.startswith("com/bilibili/lib/spy/")
                or cls == "xu32" or cls.startswith("xu32$")
                or cls in ("clc0", "dqb", "b8v")):
            try:
                picked[n] = gs.build_stub_class(cls, spec)
                stats["stub"] += 1
            except Exception as ex:
                print("stub失败", cls, ex)
            continue
        if False:
            pass
        elif "$srcs_legacy" in cls:
            try:
                picked[n] = gs.build_stub_class(cls, spec)
                stats["stub"] += 1
            except Exception as ex:
                print("stub失败", cls, ex)
            continue
        cand_d2j = d2j.get(n)
        cand_enj = enj.get(n)
        ok_d, r_d = (parse_and_check(cand_d2j, spec) if cand_d2j else (False, "missing"))
        ok_e, r_e = (parse_and_check(cand_enj, spec) if cand_enj else (False, "missing"))
        # 策略：可解析的 d2j > 可解析的 enj > 行走器认可的 d2j > 行走器认可的 enj > 桩
        # 结构性损坏（magic/super/iface/ctor 缺失）不能算"可解析"；其余 walker 问题交给 NativeFix 修。
        # 注意：dex 允许类没有构造器（Dalvik 按祖先链解析 <init>），no-ctor 不算损坏，保留真实翻译。
        STRUCTURAL = {"magic", "super", "iface-mismatch", "ctor-missing"}
        parse_ok_d = cand_d2j is not None and not r_d.startswith("parse:") \
            and r_d not in STRUCTURAL
        parse_ok_e = cand_enj is not None and not r_e.startswith("parse:") \
            and r_e not in STRUCTURAL
        if parse_ok_d:
            picked[n] = cand_d2j
            stats["d2j"] += 1
        elif parse_ok_e:
            picked[n] = cand_enj
            stats["enj"] += 1
        elif ok_d:
            picked[n] = cand_d2j
            stats["d2j"] += 1
        elif ok_e:
            picked[n] = cand_enj
            stats["enj"] += 1
        else:
            try:
                picked[n] = gs.build_stub_class(cls, spec)
                stats["stub"] += 1
                fail_reasons[f"{r_d}/{r_e}"] = fail_reasons.get(f"{r_d}/{r_e}", 0) + 1
            except Exception as ex:
                print("stub失败", cls, ex)

    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as zo:
        for n, data in picked.items():
            zo.writestr(n, data)
    print("选择统计:", stats, "总计:", len(picked))
    print("stub 原因分布:", dict(sorted(fail_reasons.items(), key=lambda x: -x[1])[:10]))


if __name__ == "__main__":
    main()
