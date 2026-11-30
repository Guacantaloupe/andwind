"""为 dex2jar 缺失的类生成最小可加载桩 class 文件并并入 app.jar。

用法: python tools/gen_stubs.py <missing_classes.json> <app.jar>
JSON: {"com/foo/Bar": {"super": "L...", "interfaces": [...], "methods": [{"name","desc","access"}]}}
"""
import json
import struct
import sys
import zipfile
from pathlib import Path


def u1(v):
    return struct.pack(">B", v & 0xFF)


def u2(v):
    return struct.pack(">H", v & 0xFFFF)


def u4(v):
    return struct.pack(">I", v & 0xFFFFFFFF)


ACC_NATIVE = 0x0100
ACC_ABSTRACT = 0x0400
ACC_STATIC = 0x0008


class Cp:
    def __init__(self):
        self.entries = []
        self.cache = {}

    def add(self, tag, *parts):
        key = (tag, parts)
        if key in self.cache:
            return self.cache[key]
        idx = len(self.entries) + 1
        self.entries.append((tag, parts))
        self.cache[key] = idx
        return idx

    def utf8(self, s):
        return self.add(1, s)

    def cls(self, name):
        return self.add(7, self.utf8(name))

    def string(self, s):
        return self.add(8, self.utf8(s))

    def name_type(self, name, desc):
        return self.add(12, self.utf8(name), self.utf8(desc))

    def method_ref(self, owner, name, desc):
        return self.add(10, self.cls(owner), self.name_type(name, desc))

    def bytes(self):
        out = bytearray()
        out += u2(len(self.entries) + 1)
        for tag, parts in self.entries:
            out += u1(tag)
            if tag == 1:
                s = parts[0].encode("utf-8", errors="replace")
                out += u2(len(s)) + s
            elif tag in (7, 8):
                out += u2(parts[0])
            elif tag == 12:
                out += u2(parts[0]) + u2(parts[1])
            elif tag in (9, 10, 11):
                out += u2(parts[0]) + u2(parts[1])
            else:
                raise ValueError(f"cp tag {tag}")
        return bytes(out)


def params_count(desc):
    """方法描述符参数槽数（long/double 占 2）"""
    i = desc.index("(") + 1
    n = 0
    while desc[i] != ")":
        c = desc[i]
        if c == "J" or c == "D":
            n += 2
        elif c == "[":
            n += 1
            while desc[i] == "[":
                i += 1
            if desc[i] == "L":
                while desc[i] != ";":
                    i += 1
        else:
            n += 1
        i += 1
    return n


SPEC_DB = {}
"""全类规格库（name -> spec），由调用方设置；用于解析桩超类的真实构造器签名。"""

FIELDS_DB = {}
"""类字段库（name -> [{"name","desc","access","static"}]），由调用方设置；桩据此发射字段声明。"""

THROW_CLASSES = set()
"""例外：这些类保持抛异常桩（默认全部返回类型默认值，让 clinit 链走完）。"""

FRAMEWORK_METHODS = {}
"""框架方法表 {class: [name+desc]}（work/framework_methods.json），桩跳过这些方法以继承真实行为。"""


def _framework_skip_set(cls, spec_db):
    """沿规格超类链收集框架祖先的方法签名（这些由运行时真实实现继承提供）。"""
    skip = set()
    cur = (spec_db.get(cls) or {}).get("super")
    for _ in range(64):
        if not cur:
            break
        cur = cur[1:-1] if cur.startswith("L") else cur
        ms = FRAMEWORK_METHODS.get(cur)
        if ms:
            skip.update(ms)
        nxt = (spec_db.get(cur) or {}).get("super")
        if not nxt or nxt == cur:
            break
        cur = nxt
    return skip


def _arg_types(desc):
    """从方法描述符提取参数类型列表（元素首字符即类型码，引用类型整体保留）。"""
    args, i = [], desc.index("(") + 1
    while desc[i] != ")":
        j = i
        while desc[j] == "[":
            j += 1
        if desc[j] == "L":
            j = desc.index(";", j)
        args.append(desc[i:j + 1])
        i = j + 1
    return args


def _push_default(t):
    """压入类型 t 的默认常量。"""
    c = t[0]
    if c == "J":
        return bytes([0x09])            # lconst_0
    if c == "F":
        return bytes([0x0B])            # fconst_0
    if c == "D":
        return bytes([0x0E])            # dconst_0
    if c == "L" or c == "[":
        return bytes([0x01])            # aconst_null
    return bytes([0x03])                # iconst_0


def _resolve_super_init(super_name):
    """解析桩类构造器应调用的超类构造器：优先 ()V，否则取参数最少的真实构造器。

    返回 (desc, defaults_code, extra_stack)。
    """
    s = SPEC_DB.get(super_name)
    if s:
        ctors = [m["desc"].replace(" ", "")
                 for m in s.get("methods", []) if m["name"] == "<init>"]
        if ctors:
            ctors.sort(key=lambda d: (0 if d == "()V" else 1, len(d)))
            desc = ctors[0]
            code = b"".join(_push_default(t) for t in _arg_types(desc))
            extra = sum(2 if t[0] in "JD" else 1 for t in _arg_types(desc))
            return desc, code, extra
    return "()V", b"", 0


def build_stub_class(cls, info):
    cp = Cp()
    fw_skip = _framework_skip_set(cls, SPEC_DB)
    super_name = (info.get("super") or "Ljava/lang/Object;")
    if super_name.startswith("L"):
        super_name = super_name[1:-1]
    interfaces = []
    for i in info.get("interfaces", []):
        i = i[1:-1] if i.startswith("L") else i
        if i:
            interfaces.append(i)
    if not super_name:
        super_name = "java/lang/Object"

    is_interface = (info.get("access", 0) & 0x200) != 0

    this_idx = cp.cls(cls)
    super_idx = cp.cls(super_name)
    iface_idx = [cp.cls(i) for i in interfaces]

    code_attr = cp.utf8("Code")
    sup_init_desc, sup_init_args, sup_init_extra = _resolve_super_init(super_name)
    init_ref = cp.method_ref(super_name, "<init>", sup_init_desc)
    ex_cls = cp.cls("java/lang/UnsupportedOperationException")
    ex_init = cp.method_ref("java/lang/UnsupportedOperationException", "<init>",
                            "(Ljava/lang/String;)V")
    ex_msg = cp.string("Andwind stub: " + cls)

    methods = bytearray()
    nmethods = 0

    def emit(name, desc, access, code, max_stack, max_locals):
        nonlocal nmethods
        methods.extend(u2(access))
        methods.extend(u2(cp.utf8(name)))
        methods.extend(u2(cp.utf8(desc)))
        if code is None:
            methods.extend(u2(0))
        else:
            methods.extend(u2(1))
            methods.extend(u2(code_attr))
            methods.extend(u4(12 + len(code)))
            methods.extend(u2(max_stack))
            methods.extend(u2(max_locals))
            methods.extend(u4(len(code)))
            methods.extend(code)
            methods.extend(u2(0))
            methods.extend(u2(0))
        nmethods += 1

    cls_abstract = any((m.get("access", 0) & ACC_ABSTRACT) for m in info.get("methods", [])) \
        and (info.get("access", 0) & ACC_ABSTRACT)

    # <init>（规格里已有 ()V 构造器时跳过默认构造器，避免重复）
    spec_init_descs = {m["desc"].replace(" ", "") for m in info.get("methods", []) if m["name"] == "<init>"}
    if not is_interface and "()V" not in spec_init_descs:
        init_code = bytes([0x2A]) + sup_init_args + bytes([0xB7]) + u2(init_ref) + bytes([0xB1])
        emit("<init>", "()V", 0x0001, init_code, 1 + sup_init_extra, 1)

    FRAMEWORK_SKIP = {
        "attachBaseContext", "onCreate", "onStart", "onResume", "onPause", "onStop",
        "onDestroy", "onRestart", "onSaveInstanceState", "onRestoreInstanceState",
        "onLowMemory", "onTrimMemory", "onConfigurationChanged",
        "registerActivityLifecycleCallbacks", "unregisterActivityLifecycleCallbacks",
        "onBind", "onStartCommand", "onUnbind", "onRebind", "onTaskRemoved",
        "onActivityCreated", "onActivityStarted", "onActivityResumed", "onActivityPaused",
        "onActivityStopped", "onActivitySaveInstanceState", "onActivityDestroyed",
        "onAttach", "onDetach", "onCreateView", "onViewCreated", "onStart", "onResume",
        "performCreate", "performStart", "performResume", "performPause", "performStop",
        "performDestroy", "dispatchCreate", "dispatchStart", "dispatchResume",
        "onNewIntent", "onActivityResult", "onRequestPermissionsResult", "onBackPressed",
        "onWindowFocusChanged", "onAttachedToWindow", "onDetachedFromWindow",
        "onCreateOptionsMenu", "onOptionsItemSelected", "onPrepareOptionsMenu",
        "onContextItemSelected", "onMenuItemSelected",
    }
    for m in info.get("methods", []):
        name = m["name"]
        if name in FRAMEWORK_SKIP:
            continue
        desc = m["desc"].replace(" ", "")
        access = m.get("access", 0x0001) & 0x0FFF
        # 非法组合消毒：public/private/protected 至多保留一个（d2j 会产出 0x3）
        if access & 0x0001:
            access &= ~0x0006
        elif access & 0x0004:
            access &= ~0x0002
        if is_interface:
            if name in ("<init>", "<clinit>"):
                continue
            emit(name, desc, (access | 0x0401) & ~0x000E, None, 0, 0)
            continue
        access &= ~(ACC_NATIVE | ACC_ABSTRACT)
        if name == "<clinit>":
            emit("<clinit>", "()V", ACC_STATIC, bytes([0xB1]), 0, 0)
            continue
        if name == "<init>":
            code = bytearray()
            code += bytes([0x2A])
            code += sup_init_args
            code += bytes([0xB7]) + u2(init_ref)
            code += bytes([0xB1])
            ml = params_count(desc) + 1
            cvis = access & 0x0007
            emit("<init>", desc, access if cvis else access | 0x0001, bytes(code),
                 max(1, 1 + sup_init_extra), max(1, ml))
            continue
        if name + desc in fw_skip:
            continue  # 框架祖先已有真实实现，继承即可
        if cls not in THROW_CLASSES:
            # 自类型静态工厂（of/copyOf 等）：返回桩自身的新实例而非 null（集合空值语义）
            ret = desc[desc.rindex(")") + 1:]
            if (ret == "L" + cls + ";" and (access & ACC_STATIC)
                    and name in ("of", "copyOf", "empty", "builder", "create")
                    and "()V" in spec_init_descs):
                init_ref_self = cp.method_ref(cls, "<init>", "()V")
                code = bytearray()
                code += bytes([0xBB]) + u2(this_idx)   # new cls
                code += bytes([0x59])                   # dup
                code += bytes([0xB7]) + u2(init_ref_self)  # invokespecial cls.<init>()V
                code += bytes([0xB0])                   # areturn
                ml = params_count(desc)
                emit(name, desc, access, bytes(code), 2, max(1, ml))
                continue
            # 集合/迭代器返回值：给空实例而非 null（空集合语义，for-each 能走通）
            coll_default = {
                "Ljava/util/Iterator;": ("java/util/Collections", "emptyIterator", "()Ljava/util/Iterator;"),
                "Ljava/util/List;": ("java/util/Collections", "emptyList", "()Ljava/util/List;"),
                "Ljava/util/Set;": ("java/util/Collections", "emptySet", "()Ljava/util/Set;"),
                "Ljava/util/Map;": ("java/util/Collections", "emptyMap", "()Ljava/util/Map;"),
                "Ljava/util/Collection;": ("java/util/Collections", "emptyList", "()Ljava/util/List;"),
            }
            if ret in coll_default:
                o, n, d = coll_default[ret]
                mref = cp.method_ref(o, n, d)
                code = bytearray()
                code += bytes([0xB8]) + u2(mref)  # invokestatic
                code += bytes([0xB0])              # areturn
                ml = params_count(desc) + (0 if (access & ACC_STATIC) else 1)
                emit(name, desc, access, bytes(code), 1, max(1, ml))
                continue
            # 其余方法：返回类型默认值（clinit 链能走完；null 语义让应用走到真实使用点）
            ret0 = ret[0]
            code = bytearray() if ret0 == "V" else bytearray(_push_default(ret0))
            ret_op = {"V": 0xB1, "J": 0xAD, "F": 0xAE, "D": 0xAF}.get(
                ret0, 0xB0 if ret0 in "L[" else 0xAC)
            code += bytes([ret_op])
            ml = params_count(desc) + (0 if (access & ACC_STATIC) else 1)
            vis = access & 0x0007
            emit(name, desc, access if vis else access | 0x0001, bytes(code),
                 2 if ret0 in "JD" else 1, max(1, ml))
            continue
        code = bytearray()
        code += bytes([0xBB]) + u2(ex_cls)
        code += bytes([0x59])
        if ex_msg < 256:
            code += bytes([0x12, ex_msg])
        else:
            code += bytes([0x13]) + u2(ex_msg)
        code += bytes([0xB7]) + u2(ex_init)
        code += bytes([0xBF])
        ml = params_count(desc) + (0 if (access & ACC_STATIC) else 1)
        # 可见性缺省才补 public；private/protected 保持（避免 0x3 非法组合）
        vis = access & 0x0007
        emit(name, desc, access if vis else access | 0x0001, bytes(code), 3, max(1, ml))

    # 字段声明（来自 dex 字段库；无初始值，JVM 默认零值）——先注册 CP 项再序列化
    field_entries = []
    for f in FIELDS_DB.get(cls, []):
        fdesc = f["desc"].replace(" ", "")
        field_entries.append((f.get("access", 0x0001) & 0x0FFF,
                              cp.utf8(f["name"]), cp.utf8(fdesc)))

    out = bytearray()
    out += u4(0xCAFEBABE) + u2(0) + u2(50)
    out += cp.bytes()
    access_flags = 0x0601 if is_interface else 0x0021
    out += u2(access_flags) + u2(this_idx) + u2(super_idx)
    out += u2(len(iface_idx))
    for i in iface_idx:
        out += u2(i)
    out += u2(len(field_entries))
    for facc, nidx, didx in field_entries:
        out += u2(facc) + u2(nidx) + u2(didx) + u2(0)
    out += u2(nmethods) + methods
    out += u2(0)
    return bytes(out)


def main():
    spec_file, app_jar = sys.argv[1], sys.argv[2]
    spec = json.loads(Path(spec_file).read_text(encoding="utf-8"))
    SPEC_DB.update(spec)
    with zipfile.ZipFile(app_jar, "a", zipfile.ZIP_DEFLATED) as z:
        existing = set(z.namelist())
        added = 0
        for cls, info in spec.items():
            name = cls + ".class"
            if name in existing:
                continue
            try:
                z.writestr(name, build_stub_class(cls, info))
                existing.add(name)
                added += 1
            except Exception as e:
                print(f"[genstubs] 跳过 {cls}: {e}", file=sys.stderr)
    print(f"[genstubs] 补充桩类 {added} 个")


if __name__ == "__main__":
    main()
