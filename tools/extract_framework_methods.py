"""导出 andwind.jar 中 android.* 类的 public/protected 方法表。

输出: work/framework_methods.json  { "android/app/Activity": ["getResources()L...;", ...] }
供 gen_stubs 跳过桩中这些方法的实现，让继承链提供真实行为。
"""
import io
import json
import subprocess
import sys
import zipfile

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

JAR = "runtime/build/andwind.jar"


def main():
    with zipfile.ZipFile(JAR) as z:
        classes = [n[:-6] for n in z.namelist()
                   if n.endswith(".class") and n.startswith("android/")]
    out = {}
    for cls in classes:
        dotted = cls.replace("/", ".")
        try:
            r = subprocess.run(["javap", "-p", "-s", "-cp", JAR, dotted],
                               capture_output=True, text=True, encoding="utf-8",
                               errors="replace", timeout=60)
        except Exception as ex:
            print(f"[fw] javap 失败 {dotted}: {ex}", file=sys.stderr)
            continue
        methods = []
        lines = r.stdout.splitlines()
        for i, line in enumerate(lines):
            line = line.strip()
            if not line or "(" not in line or line.startswith(("class ", "interface ")):
                continue
            if line.startswith("private ") or " static {}" in line:
                continue
            # 下一行是 descriptor: (L...;)R
            if i + 1 < len(lines) and "descriptor:" in lines[i + 1]:
                desc = lines[i + 1].split("descriptor:", 1)[1].strip()
                name = line[:line.index("(")].split()[-1]
                if name == dotted:
                    continue  # 构造器不参与跳过判定
                methods.append(name + desc)
        if methods:
            out[cls] = methods
    with open("work/framework_methods.json", "w", encoding="utf-8") as f:
        json.dump(out, f)
    print(f"[fw] {len(out)} 个框架类 -> work/framework_methods.json")


if __name__ == "__main__":
    main()
