#!/usr/bin/env python3
"""Andwind 安装器：把 APK / XAPK 安装为规范化的"已安装应用"布局。

用法:
    python tools/install_xapk.py <apk|xapk> [--out apps]

输出布局 (<out>/<package>/):
    splits/<name>.apk     原始 split 包
    dex/classes*.dex      合并后的全部 DEX
    lib/<abi>/*.so        合并后的原生库
    assets/...            base 包 assets
    res/...               base 包 res（split 资源暂不合并）
    AndroidManifest.xml   base 包二进制清单（原样）
    install.json          规范化安装记录
    install-report.json   分析报告（供运行时设计参考）
"""
import argparse
import json
import sys
import zipfile
from pathlib import Path


def is_apk(name: str) -> bool:
    return name.lower().endswith(".apk")


def copy_member(zf: zipfile.ZipFile, member: str, dest: Path) -> int:
    dest.parent.mkdir(parents=True, exist_ok=True)
    with zf.open(member) as src, open(dest, "wb") as dst:
        while True:
            chunk = src.read(1 << 20)
            if not chunk:
                break
            dst.write(chunk)
    return dest.stat().st_size


def collect_members(zf: zipfile.ZipFile):
    names = zf.namelist()
    dex = sorted(n for n in names if n.startswith("classes") and n.endswith(".dex"))
    libs = [n for n in names if n.startswith("lib/") and n.endswith(".so")]
    assets = [n for n in names if n.startswith("assets/") and not n.endswith("/")]
    res = [n for n in names if n.startswith("res/") and not n.endswith("/")]
    return dex, libs, assets, res


def merge_into(app_dir: Path, apk_path: Path, role: str, report: dict) -> None:
    with zipfile.ZipFile(apk_path) as zf:
        dex, libs, assets, res = collect_members(zf)
        split_dir = app_dir / "splits"
        split_dir.mkdir(parents=True, exist_ok=True)
        split_copy = split_dir / apk_path.name
        split_copy.write_bytes(apk_path.read_bytes())

        entry = {"file": apk_path.name, "role": role, "dex": [], "libs": {}, "assets": 0, "res": 0}
        for d in dex:
            size = copy_member(zf, d, app_dir / "dex" / Path(d).name)
            entry["dex"].append({"name": d, "size": size})
            report["total_dex_bytes"] += size
        for lib in libs:
            abi = Path(lib).parts[1] if len(Path(lib).parts) > 2 else "unknown"
            size = copy_member(zf, lib, app_dir / lib)
            entry["libs"].setdefault(abi, []).append({"name": Path(lib).name, "size": size})
            report["total_lib_bytes"] += size
            report["abis"].add(abi)
        for a in assets:
            if role == "base":
                copy_member(zf, a, app_dir / a)
                entry["assets"] += 1
        for r in res:
            if role == "base":
                copy_member(zf, r, app_dir / r)
                entry["res"] += 1
        if role == "base" and "AndroidManifest.xml" in names_or_empty(zf):
            copy_member(zf, "AndroidManifest.xml", app_dir / "AndroidManifest.xml")
        if role == "base" and "resources.arsc" in names_or_empty(zf):
            copy_member(zf, "resources.arsc", app_dir / "resources.arsc")
        report["splits"].append(entry)


def names_or_empty(zf: zipfile.ZipFile):
    return set(zf.namelist())


def install(source: Path, out_root: Path) -> Path:
    report = {"splits": [], "abis": set(), "total_dex_bytes": 0, "total_lib_bytes": 0}
    staging = out_root / ("_staging_" + source.stem)
    staging.mkdir(parents=True, exist_ok=True)

    if source.suffix.lower() == ".xapk":
        with zipfile.ZipFile(source) as zf:
            zf.extractall(staging)
        manifest_path = staging / "manifest.json"
        if not manifest_path.exists():
            raise SystemExit("xapk 缺少 manifest.json，格式不支持")
        meta = json.loads(manifest_path.read_text(encoding="utf-8"))
        pkg = meta["package_name"]
        app_dir = out_root / pkg
        app_dir.mkdir(parents=True, exist_ok=True)
        for split in meta.get("split_apks", []):
            role = split.get("id", "base")
            f = staging / split["file"]
            if not f.exists():
                raise SystemExit(f"xapk 缺少 split 文件: {split['file']}")
            merge_into(app_dir, f, "base" if role == "base" else role, report)
        record = {
            "package": pkg,
            "name": meta.get("name"),
            "version_name": meta.get("version_name"),
            "version_code": meta.get("version_code"),
            "min_sdk": meta.get("min_sdk_version"),
            "target_sdk": meta.get("target_sdk_version"),
            "permissions": meta.get("permissions", []),
            "source": source.name,
            "format": "xapk",
        }
    elif is_apk(source.name):
        pkg = source.stem
        app_dir = out_root / pkg
        app_dir.mkdir(parents=True, exist_ok=True)
        merge_into(app_dir, source, "base", report)
        record = {"package": pkg, "source": source.name, "format": "apk"}
    else:
        raise SystemExit("仅支持 .apk / .xapk")

    report["abis"] = sorted(report["abis"])
    (app_dir / "install-report.json").write_text(
        json.dumps(report, indent=2, ensure_ascii=False), encoding="utf-8"
    )
    (app_dir / "install.json").write_text(
        json.dumps(record, indent=2, ensure_ascii=False), encoding="utf-8"
    )
    import shutil
    import subprocess
    import sys

    shutil.rmtree(staging, ignore_errors=True)

    venv_python = Path(__file__).resolve().parent.parent / ".venv" / "Scripts" / "python.exe"
    analyzer = Path(__file__).resolve().parent / "analyze_apk.py"
    py = str(venv_python) if venv_python.exists() else sys.executable
    try:
        subprocess.run([py, str(analyzer), str(app_dir)], check=False,
                       capture_output=True, timeout=600)
    except Exception:
        pass
    return app_dir


def main() -> None:
    ap = argparse.ArgumentParser(description="Andwind XAPK/APK 安装器")
    ap.add_argument("source", type=Path)
    ap.add_argument("--out", type=Path, default=Path("apps"))
    args = ap.parse_args()
    if not args.source.exists():
        raise SystemExit(f"文件不存在: {args.source}")
    app_dir = install(args.source, args.out)
    report = json.loads((app_dir / "install-report.json").read_text(encoding="utf-8"))
    record = json.loads((app_dir / "install.json").read_text(encoding="utf-8"))
    print(f"[andwind] 已安装 {record['package']} -> {app_dir}")
    print(f"[andwind] ABI: {report['abis']}  DEX 总量: {report['total_dex_bytes']>>20} MiB  "
          f"原生库总量: {report['total_lib_bytes']>>20} MiB  splits: {len(report['splits'])}")


if __name__ == "__main__":
    main()
