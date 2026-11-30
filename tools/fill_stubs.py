"""计算合并后仍缺失的类，从完整缺失清单中筛出并生成桩并入 app_raw.jar。

用法: python tools/fill_stubs.py
"""
import io
import json
import sys
import zipfile
import importlib.util

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

spec = importlib.util.spec_from_file_location("gen_stubs", "tools/gen_stubs.py")
gs = importlib.util.module_from_spec(spec)
spec.loader.exec_module(gs)

JAR = "apps/com.bilibili.app.in/translated/app_raw.jar"


def main():
    missing = json.load(open("work/missing_classes.json", encoding="utf-8"))
    gs.SPEC_DB = missing
    try:
        gs.FIELDS_DB = json.load(open("work/field_spec.json", encoding="utf-8"))
    except OSError:
        pass
    z = zipfile.ZipFile(JAR)
    have = set(n[:-6] for n in z.namelist() if n.endswith(".class"))
    z.close()
    todo = {k: v for k, v in missing.items() if k not in have}
    print(f"合并后仍缺失: {len(todo)}，生成桩...")
    added = 0
    with zipfile.ZipFile(JAR, "a", zipfile.ZIP_DEFLATED) as z:
        existing = set(z.namelist())
        for cls, info in todo.items():
            name = cls + ".class"
            if name in existing:
                continue
            try:
                z.writestr(name, gs.build_stub_class(cls, info))
                existing.add(name)
                added += 1
            except Exception as e:
                print(f"  跳过 {cls}: {e}")
    print(f"[fill_stubs] 补充 {added} 个桩")


if __name__ == "__main__":
    main()
