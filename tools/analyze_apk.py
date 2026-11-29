#!/usr/bin/env python3
"""Andwind 应用结构分析：清单解析 + DEX 原生库引用扫描。

用法:
    python tools/analyze_apk.py apps/<package>

产出:
    <app>/analysis.json
"""
import argparse
import json
import logging
import re
import sys
import zipfile
from pathlib import Path

logging.getLogger().setLevel(logging.WARNING)
ag_log = logging.getLogger("androguard")
ag_log.setLevel(logging.WARNING)
ag_log.handlers.clear()

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / ".venv" / "Lib" / "site-packages"))


def parse_manifest(app_dir: Path) -> dict:
    from androguard.core.axml import AXMLPrinter
    from loguru import logger as loguru_logger

    loguru_logger.remove()

    base = app_dir / "splits" / "com.bilibili.app.in.apk"
    if not base.exists():
        cands = sorted((app_dir / "splits").glob("*.apk"))
        base = cands[0]
    with zipfile.ZipFile(base) as zf:
        raw = zf.read("AndroidManifest.xml")
    axml = AXMLPrinter(raw)
    try:
        xml = axml.get_xml_obj()
    except AttributeError:
        from lxml import etree

        xml = etree.fromstring(axml.get_xml())
    root = xml.getroottree().getroot()
    ns = "{http://schemas.android.com/apk/res/android}"

    def attr(el, name, default=None):
        return el.get(ns + name, default)

    info = {
        "package": root.get("package"),
        "versionName": attr(root, "versionName"),
        "versionCode": attr(root, "versionCode"),
        "minSdkVersion": None,
        "targetSdkVersion": None,
        "application": None,
        "launcher_activities": [],
        "activities": 0,
        "services": 0,
        "receivers": 0,
        "providers": 0,
        "uses_library": [],
    }
    for el in root.iter():
        tag = el.tag.split("}")[-1]
        if tag == "uses-sdk":
            info["minSdkVersion"] = attr(el, "minSdkVersion")
            info["targetSdkVersion"] = attr(el, "targetSdkVersion")
        elif tag == "application":
            info["application"] = attr(el, "name")
            info["usesLibrary"] = [
                attr(c, "name") for c in el if c.tag.split("}")[-1] == "uses-library"
            ]
        elif tag == "activity":
            info["activities"] += 1
            for c in el:
                if c.tag.split("}")[-1] == "intent-filter":
                    for a in c.iter():
                        if a.get(ns + "name") == "android.intent.action.MAIN":
                            info["launcher_activities"].append(attr(el, "name"))
        elif tag == "service":
            info["services"] += 1
        elif tag == "receiver":
            info["receivers"] += 1
        elif tag == "provider":
            info["providers"] += 1
    return info


def scan_lib_references(app_dir: Path) -> dict:
    libs = sorted(p.name for p in (app_dir / "lib" / "arm64-v8a").glob("*.so"))
    dex_files = sorted((app_dir / "dex").glob("*.dex"))
    blobs = []
    for d in dex_files:
        blobs.append((d.name, d.read_bytes()))
    refs = {}
    for lib in libs:
        key = lib[3:-3]  # libxxx.so -> xxx
        if not key:
            continue
        pattern = key.encode()
        hits = [name for name, data in blobs if pattern in data]
        if hits:
            refs[lib] = hits[:8]
    return refs


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("app_dir", type=Path)
    args = ap.parse_args()
    info = parse_manifest(args.app_dir)
    refs = scan_lib_references(args.app_dir)
    lib_dir = args.app_dir / "lib" / "arm64-v8a"
    all_libs = sorted(p.name for p in lib_dir.glob("*.so")) if lib_dir.exists() else []
    unreferenced = [l for l in all_libs if l not in refs]

    out = {
        "manifest": info,
        "lib_count": len(all_libs),
        "libs_referenced_from_dex": refs,
        "libs_not_in_dex_strings": unreferenced,
    }
    (args.app_dir / "analysis.json").write_text(
        json.dumps(out, indent=2, ensure_ascii=False), encoding="utf-8"
    )
    print(json.dumps(info, indent=2, ensure_ascii=False))
    print(f"libs: {len(all_libs)}  dex引用: {len(refs)}  未被dex字符串引用: {len(unreferenced)}")
    print("启动期关键库候选（按名字/体积人工分层）:")
    for l in all_libs:
        mark = "REF" if l in refs else "   "
        print(f"  [{mark}] {l}")


if __name__ == "__main__":
    main()
