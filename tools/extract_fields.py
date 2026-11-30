"""从应用 dex 提取全类字段规格（name/desc/access），供桩生成器发射字段声明。

输出: work/field_spec.json  { "ch01": [{"name":"b","desc":"Lch01;","access":9, "static":true}, ...] }
只提取字段，不做方法分析，比 full_spec 构建快得多。
"""
import io
import json
import sys
import glob

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

import logging
logging.getLogger("androguard").setLevel(logging.WARNING)

from androguard.core.dex import DEX


def main():
    out = {}
    for path in sorted(glob.glob("apps/com.bilibili.app.in/dex/*.dex")):
        with open(path, "rb") as f:
            data = f.read()
        try:
            dex = DEX(data)
        except Exception as ex:
            print(f"[fields] {path} 解析失败: {ex}", file=sys.stderr)
            continue
        # 直接走类定义表，读 class_data_item 的字段段
        for cls in dex.get_classes():
            name = cls.get_name()  # 'Lch01;' 形式
            key = name[1:-1] if name.startswith("L") else name
            fields = []
            try:
                cdata = cls.get_class_data()
            except Exception:
                cdata = None
            if cdata is None:
                out[key] = []
                continue
            try:
                for ef in cdata.get_fields():
                    fobj = ef
                    fields.append({
                        "name": fobj.get_name(),
                        "desc": fobj.get_descriptor(),
                        "access": fobj.get_access_flags(),
                        "static": bool(fobj.get_access_flags() & 0x0008),
                    })
            except Exception as ex:
                print(f"[fields] {key} 字段解析失败: {ex}", file=sys.stderr)
            out[key] = fields
        print(f"[fields] {path} 完成，累计 {len(out)} 类", flush=True)
    with open("work/field_spec.json", "w", encoding="utf-8") as f:
        json.dump(out, f)
    print(f"[fields] 总计 {len(out)} 类 -> work/field_spec.json")


if __name__ == "__main__":
    main()
