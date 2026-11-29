"""合并翻译产物：enjarify 为主（干净），dex2jar 补缺，桩类兜底。

用法: python tools/merge_translated.py
"""
import glob
import io
import sys
import zipfile
from pathlib import Path

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

OUT = "apps/com.bilibili.app.in/translated/app_raw.jar"


def main():
    seen = {}
    total = 0

    def take(name, read):
        nonlocal total
        if name in seen or name.startswith("META-INF") or not name.endswith(".class"):
            return False
        seen[name] = read()
        total += 1
        return True

    # 1) enjarify 为主（对混淆 dex 翻译正确，dex2jar 会损坏引用）
    for jar in sorted(glob.glob("work/enj/*.jar")):
        with zipfile.ZipFile(jar) as zin:
            for n in zin.namelist():
                take(n, lambda z=zin, n=n: z.read(n))

    enj_count = total

    # 2) dex2jar 补缺
    for jar in sorted(glob.glob("work/bili_jars/*.jar")):
        with zipfile.ZipFile(jar) as zin:
            for n in zin.namelist():
                take(n, lambda z=zin, n=n: z.read(n))

    d2j_count = total - enj_count

    Path(OUT).parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as zout:
        for n, data in seen.items():
            zout.writestr(n, data)
    print(f"enjarify {enj_count} + dex2jar 补 {d2j_count} = {total} -> {OUT}")


if __name__ == "__main__":
    main()
