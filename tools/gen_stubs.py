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


def build_stub_class(cls, info):
    cp = Cp()
    super_name = (info.get("super") or "Ljava/lang/Object;")
    if super_name.startswith("L"):
        super_name = super_name[1:-1]
    interfaces = []
    for i in info.get("interfaces", []):
        i = i[1:-1] if i.startswith("L") else i
        if i and "/" in i:
            interfaces.append(i)
    if "/" not in super_name:
        super_name = "java/lang/Object"

    this_idx = cp.cls(cls)
    super_idx = cp.cls(super_name)
    iface_idx = [cp.cls(i) for i in interfaces]

    code_attr = cp.utf8("Code")
    init_ref = cp.method_ref("java/lang/Object", "<init>", "()V")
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
    if "()V" not in spec_init_descs:
        init_code = bytes([0x2A, 0xB7]) + u2(init_ref) + bytes([0xB1])
        emit("<init>", "()V", 0x0001, init_code, 1, 1)

    ex_init_super = cp.method_ref(super_name, "<init>", "()V")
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
        access &= ~(ACC_NATIVE | ACC_ABSTRACT)
        if name == "<clinit>":
            emit("<clinit>", "()V", ACC_STATIC, bytes([0xB1]), 0, 0)
            continue
        if name == "<init>":
            code = bytearray()
            code += bytes([0x2A])
            code += bytes([0xB7]) + u2(ex_init_super)
            code += bytes([0xBB]) + u2(ex_cls)
            code += bytes([0x59])
            if ex_msg < 256:
                code += bytes([0x12, ex_msg])
            else:
                code += bytes([0x13]) + u2(ex_msg)
            code += bytes([0xB7]) + u2(ex_init)
            code += bytes([0xBF])
            ml = params_count(desc) + 1
            emit("<init>", desc, access | 0x0001, bytes(code), 3, max(1, ml))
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
        emit(name, desc, access | 0x0001, bytes(code), 3, max(1, ml))

    out = bytearray()
    out += u4(0xCAFEBABE) + u2(0) + u2(50)
    out += cp.bytes()
    access_flags = 0x0021
    out += u2(access_flags) + u2(this_idx) + u2(super_idx)
    out += u2(len(iface_idx))
    for i in iface_idx:
        out += u2(i)
    out += u2(0)
    out += u2(nmethods) + methods
    out += u2(0)
    return bytes(out)


def main():
    spec_file, app_jar = sys.argv[1], sys.argv[2]
    spec = json.loads(Path(spec_file).read_text(encoding="utf-8"))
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
