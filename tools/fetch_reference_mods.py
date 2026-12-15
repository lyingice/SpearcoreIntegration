#!/usr/bin/env python3
"""下载 SpearCore Integration 联动的参考模组（1.20.1 / 1.21.1）。

数据源：
- Modrinth API（首选，自带 sha1）
- CurseForge 通过 CFWidget 公开接口，再用 ForgeCDN 直链下载

用法:
  python -I tools/fetch_reference_mods.py --dry-run   # 只打印选择结果
  python -I tools/fetch_reference_mods.py             # 实际下载
  python -I tools/fetch_reference_mods.py --only ato  # 只处理某个 key
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
import re
import sys
import time
import urllib.parse
import urllib.request
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT_DIR = os.path.join(ROOT, "reference", "mods")
MANIFEST_PATH = os.path.join(ROOT, "reference", "manifest.json")
README_PATH = os.path.join(ROOT, "reference", "README.md")
UA = "SpearcoreIntegration/0.1 (local reference texture download)"
MODRINTH_API = "https://api.modrinth.com/v2"
CFWIDGET_API = "https://api.cfwidget.com/minecraft/mc-mods"
GAME_VERSIONS = ("1.20.1", "1.21.1")

# 运行前置：只用于让 reference/mods 里的内容模组能在 runClient 中加载。
DEPS = [
    {
        "key": "bclib",
        "title": "BCLib (Before Dawn / New Dawn)",
        "source": "modrinth",
        "slug": "bclib",
        "versions": {
            "1.20.1": {"loader": "forge", "slug": "bclib-forge"},
            "1.21.1": {"loader": "neoforge", "slug": "bclib-neoforge"},
        },
    },
    {
        "key": "wunderlib",
        "title": "WunderLib (Before Dawn / New Dawn)",
        "source": "modrinth",
        "slug": "wunderlib",
        "versions": {
            "1.20.1": {"loader": "forge", "slug": "wunderlib-forge"},
            "1.21.1": {"loader": "neoforge", "slug": "wunderlib-neoforge"},
        },
    },
    {
        "key": "worldweaver",
        "title": "WorldWeaver: New Dawn",
        "source": "modrinth",
        "slug": "worldweaver-neoforge",
        "versions": {"1.21.1": {"loader": "neoforge"}},
    },
    {
        "key": "owo-lib",
        "title": "oωo (owo-lib)",
        "source": "modrinth",
        "slug": "owo-lib",
        "versions": {"1.21.1": {"loader": "neoforge"}},
    },
    {
        "key": "accessories",
        "title": "Accessories",
        "source": "modrinth",
        "slug": "accessories",
        "versions": {"1.21.1": {"loader": "neoforge"}},
    },
    {
        "key": "architectury",
        "title": "Architectury API",
        "source": "modrinth",
        "slug": "architectury-api",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "geckolib",
        "title": "GeckoLib",
        "source": "modrinth",
        "slug": "geckolib",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "jupiter",
        "title": "Jupiter",
        "source": "modrinth",
        "slug": "jupiter",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "uranus",
        "title": "Uranus",
        "source": "modrinth",
        "slug": "uranus",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
]
# 内容模组：纹理参考，1.20.1 / 1.21.1 各一份。
MODS = [
    {
        "key": "twilight-forest",
        "cn": "暮色森林",
        "title": "The Twilight Forest",
        "source": "curseforge",
        "slug": "the-twilight-forest",
        "versions": {
            "1.20.1": {"loader": "Forge"},
            "1.21.1": {"loader": "NeoForge"},
        },
    },
    {
        "key": "aether",
        "cn": "天境",
        "title": "The Aether",
        "source": "modrinth",
        "slug": "aether",
        "versions": {
            "1.20.1": {"loader": "neoforge"},
            "1.21.1": {"loader": "neoforge"},
        },
        "note": "1.20.1 官方只发布 Fabric/NeoForge 构建，没有 Forge 版；纹理与加载器无关。",
    },
    {
        "key": "advanced-netherite",
        "cn": "高级下界合金",
        "title": "Advanced Netherite",
        "source": "modrinth",
        "slug": "advanced-netherite",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "deeperdarker",
        "cn": "幽邃黑暗",
        "title": "Deeper and Darker",
        "source": "modrinth",
        "slug": "deeperdarker",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "betterend",
        "cn": "更好的末地",
        "title": "BetterEnd",
        "source": "modrinth",
        "slug": "betterend",
        "versions": {
            "1.20.1": {"loader": "forge", "slug": "betterend-forge"},
            "1.21.1": {"loader": "neoforge", "slug": "betterend-neoforge"},
        },
        "note": "1.20.1 使用 Before Dawn Forge 移植；1.21.1 使用 New Dawn NeoForge 移植。",
    },
    {
        "key": "betternether",
        "cn": "更好的下界",
        "title": "BetterNether",
        "source": "modrinth",
        "slug": "betternether",
        "versions": {
            "1.20.1": {"loader": "forge", "slug": "betternether-forge"},
            "1.21.1": {"loader": "neoforge", "slug": "betternether-neoforge"},
        },
        "note": "1.20.1 使用 Before Dawn Forge 移植；1.21.1 使用 New Dawn NeoForge 移植。",
    },
    {
        "key": "born-in-chaos",
        "cn": "生于混沌",
        "title": "Born in Chaos",
        "source": "modrinth",
        "slug": "borninchaos",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "dragonloot",
        "cn": "龙战利品",
        "title": "DragonLoot (Enderdragon Loot)",
        "source": "curseforge",
        "slug": "enderdragon-loot",
        "versions": {
            "1.20.1": {"loader": "Forge"},
            "1.21.1": {"loader": "NeoForge"},
        },
        "note": "CurseForge 上的 Forge/NeoForge 发行版（1.1.16），不是 Modrinth 的 Fabric 版。",
    },
    {
        "key": "iceandfire-ce",
        "cn": "冰火传说社区版",
        "title": "Ice and Fire: Community Edition",
        "source": "modrinth",
        "slug": "iceandfire-ce",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
        "note": "1.21.1 选择稳定版 2.0，跳过 2.1-beta.1。",
    },
    {
        "key": "enderite-mod",
        "cn": "末影合金",
        "title": "Enderite Mod",
        "source": "modrinth",
        "slug": "enderite-mod",
        "versions": {
            "1.20.1": {"loader": "forge"},
            "1.21.1": {"loader": "neoforge"},
        },
    },
    {
        "key": "ato",
        "cn": "All the Ores",
        "title": "ATO - All the Ores",
        "source": "curseforge",
        "slug": "ato",
        "versions": {
            "1.20.1": {"loader": "Forge"},
            "1.21.1": {"loader": "NeoForge"},
        },
    },
]


def http_json(url: str):
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as resp:
        return json.loads(resp.read().decode("utf-8"))


def is_prerelease(text: str) -> bool:
    return any(tag in text.lower() for tag in ("alpha", "beta", "rc", "snapshot"))


def pick_modrinth(slug: str, game_version: str, loader: str):
    query = urllib.parse.urlencode({
        "game_versions": json.dumps([game_version]),
        "loaders": json.dumps([loader]),
    })
    versions = http_json(f"{MODRINTH_API}/project/{slug}/version?{query}")
    if not versions:
        raise RuntimeError(f"Modrinth {slug} 没有 {game_version}/{loader} 版本")

    releases = [v for v in versions if v.get("version_type") == "release"]
    candidate = releases[0] if releases else versions[0]
    # 若最新 release 仍是预发布命名，尽量退到第一个命名稳定的版本
    if is_prerelease(candidate["version_number"]) and releases:
        stable = [v for v in releases if not is_prerelease(v["version_number"])]
        if stable:
            candidate = stable[0]

    files = [f for f in candidate["files"] if f.get("primary")] or candidate["files"]
    file = files[0]
    return {
        "source": "modrinth",
        "project_url": f"https://modrinth.com/mod/{slug}",
        "version": candidate["version_number"],
        "loader": loader,
        "file": file["filename"],
        "size": file["size"],
        "sha1": file.get("hashes", {}).get("sha1"),
        "downloads": [file["url"]],
    }


def pick_curseforge(slug: str, game_version: str, loader: str):
    data = http_json(f"{CFWIDGET_API}/{slug}")
    loader_l = loader.lower()
    hits = [
        f for f in data.get("files", [])
        if game_version in f.get("versions", [])
        and any(v.lower() == loader_l for v in f.get("versions", []))
        and f.get("type") == "release"
    ]
    if not hits:
        hits = [
            f for f in data.get("files", [])
            if game_version in f.get("versions", [])
            and any(v.lower() == loader_l for v in f.get("versions", []))
        ]
    if not hits:
        raise RuntimeError(f"CurseForge {slug} 没有 {game_version}/{loader} 文件")
    hits.sort(key=lambda f: f.get("uploaded_at", ""), reverse=True)
    chosen = hits[0]
    fid = chosen["id"]
    name = chosen["name"]
    path = f"{fid // 1000}/{fid % 1000:03d}/{urllib.parse.quote(name, safe='')}"
    urls = [
        f"https://mediafilez.forgecdn.net/files/{path}",
        f"https://edge.forgecdn.net/files/{path}",
        f"https://media.forgecdn.net/files/{path}",
    ]
    return {
        "source": "curseforge",
        "project_url": f"https://www.curseforge.com/minecraft/mc-mods/{slug}",
        "version": chosen.get("version", ""),
        "loader": loader,
        "file": name,
        "size": chosen.get("filesize"),
        "sha1": None,
        "downloads": urls,
    }


def download(urls, dest: str, expected_size=None):
    headers = {
        "User-Agent": UA,
        "Referer": "https://www.curseforge.com/",
        "Accept": "*/*",
    }
    last_error = None
    for url in urls:
        try:
            req = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(req, timeout=180) as resp:
                total = int(resp.headers.get("Content-Length", "0") or 0)
                if expected_size and total and total != expected_size:
                    raise RuntimeError(f"大小不一致: 服务器 {total} != 预期 {expected_size}")
                written = 0
                tmp = dest + ".part"
                with open(tmp, "wb") as fh:
                    while True:
                        chunk = resp.read(1024 * 1024)
                        if not chunk:
                            break
                        fh.write(chunk)
                        written += len(chunk)
                        if total:
                            pct = written * 100 // total
                            if pct % 10 == 0:
                                print(f"    {written // (1024 * 1024)}/{total // (1024 * 1024)} MiB", end="\r")
                if expected_size and written != expected_size:
                    raise RuntimeError(f"下载大小不一致: {written} != {expected_size}")
                os.replace(tmp, dest)
                print(f"    saved {written // 1024} KiB")
                return
        except Exception as exc:  # noqa: BLE001
            last_error = exc
            print(f"    retry: {exc}")
            time.sleep(1)
    raise RuntimeError(f"所有下载地址失败: {last_error}")


def sha1_of(path: str) -> str:
    h = hashlib.sha1()
    with open(path, "rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def strip_toml_comment(line: str) -> str:
    """去掉 TOML 行内注释（引号内的 # 保留）。"""
    in_double = False
    in_single = False
    for index, char in enumerate(line):
        if char == '"' and not in_single:
            in_double = not in_double
        elif char == "'" and not in_double:
            in_single = not in_single
        elif char == "#" and not in_double and not in_single:
            return line[:index]
    return line


def read_metadata(path: str):
    """返回 (主 modId 列表, 元数据版本列表)。

    只解析 [[mods]] 段，避免把 [[dependencies.*]] 里的 modId 当成内容模组。
    """
    toml_ids = set()
    toml_versions = set()
    fabric_id = None
    fabric_version = None
    try:
        with zipfile.ZipFile(path) as zf:
            names = set(zf.namelist())
            for meta in ("META-INF/neoforge.mods.toml", "META-INF/mods.toml"):
                if meta not in names:
                    continue
                text = zf.read(meta).decode("utf-8", "replace")
                section = None
                for raw_line in text.splitlines():
                    line = strip_toml_comment(raw_line).strip()
                    if line.startswith("[[") and line.endswith("]]"):
                        section = line[2:-2].strip()
                        continue
                    if section != "mods":
                        continue
                    match = re.match(r'modId\s*=\s*"([^"]+)"', line)
                    if match:
                        toml_ids.add(match.group(1))
                    match = re.match(r'version\s*=\s*"([^"]+)"', line)
                    if match and not match.group(1).startswith("${"):
                        toml_versions.add(match.group(1))
            if "fabric.mod.json" in names:
                data = json.loads(zf.read("fabric.mod.json"))
                if data.get("id"):
                    fabric_id = data["id"]
                version = str(data.get("version", ""))
                if version and not version.startswith("${"):
                    fabric_version = version
    except Exception as exc:  # noqa: BLE001
        print(f"    warning: 读取元数据失败: {exc}")

    ids = sorted(toml_ids) if toml_ids else ([fabric_id] if fabric_id else [])
    versions = sorted(toml_versions) if toml_versions else ([fabric_version] if fabric_version else [])
    return ids, [v for v in versions if v]


def guess_version_from_filename(filename: str) -> str:
    """从文件名推断面向用户的版本号，排除 1.20.1 / 1.21.1 这类 MC 版本。"""
    mc_versions = {"1.20", "1.20.1", "1.21", "1.21.1"}
    tokens = re.findall(r"\d+(?:\.\d+)+", filename)
    candidates = [t for t in tokens if t not in mc_versions]
    if candidates:
        return candidates[-1]
    return tokens[-1] if tokens else ""


def fmt_size(size):
    if not size:
        return "?"
    return f"{size / 1024 / 1024:.1f} MiB"


LOADER_DISPLAY = {
    "forge": "Forge",
    "neoforge": "NeoForge",
    "fabric": "Fabric",
    "quilt": "Quilt",
}


def display_loader(loader: str) -> str:
    return LOADER_DISPLAY.get(loader.lower(), loader)


def write_readme(entries, path, deps=False):
    if deps:
        lines = [
            "# runClient 运行前置",
            "",
            "由 `tools/fetch_reference_mods.py --deps` 下载，仅用于让 `reference/mods` 里的内容模组在开发客户端加载。",
            "jar 不提交到版本库（见 `.gitignore`）。",
            "",
        ]
        for gv in GAME_VERSIONS:
            lines += [f"## Minecraft {gv}", "", "| 前置 | 版本 | 加载器 | 文件 | 大小 | modId |", "| --- | --- | --- | --- | --- | --- |"]
            for e in entries.get(gv, []):
                lines.append(
                    f"| {e['title']} | {e['version']} | {display_loader(e['loader'])} | "
                    f"`{e['file']}` | {fmt_size(e['size'])} | {', '.join(e['mod_ids']) or '-'} |"
                )
            lines.append("")
        lines += ["完整文件名、SHA-1 与来源链接见 `manifest.json`。", ""]
        with open(path, "w", encoding="utf-8") as fh:
            fh.write("\n".join(lines))
        return

    lines = [
        "# 参考模组（纹理制作）",
        "",
        "由 `tools/fetch_reference_mods.py` 下载。jar 不提交到版本库（见 `.gitignore`）。",
        "",
        "用途：提取各模组的材料/矿石/锭/装备纹理，作为 SpearCore Integration 长矛纹理的配色与像素风格参考。",
        "",
    ]
    for gv in GAME_VERSIONS:
        lines += [f"## Minecraft {gv}", "", "| 中文名 | 模组 | 版本 | 加载器 | 文件 | 大小 |", "| --- | --- | --- | --- | --- | --- |"]
        for e in entries.get(gv, []):
            mods = ", ".join(e["mod_ids"]) or "-"
            lines.append(
                f"| {e['cn']} | {e['title']}（{mods}） | {e['version']} | {display_loader(e['loader'])} | "
                f"`{e['file']}` | {fmt_size(e['size'])} |"
            )
        lines.append("")

    notes = []
    for mod in MODS:
        if mod.get("note"):
            versions = " / ".join(f"{gv}: {spec['loader']}" for gv, spec in mod["versions"].items())
            notes.append(f"- **{mod['cn']}**（{mod['title']}，{versions}）：{mod['note']}")
    if notes:
        lines += ["## 说明", ""] + notes + [""]

    lines += [
        "## 使用建议",
        "",
        "- 直接改后缀为 `.zip` 或用解压工具打开 jar，纹理在 `assets/<modid>/textures/`。",
        "- 金属/矿石类材料通常在 `textures/item/`（锭、粒、粉）与 `textures/block/`（矿石、块）。",
        "- 龙鳞/龙钢等特殊材料可在对应模组的 `textures/item/` 下按关键字搜索。",
        "- 运行前置已放在 `reference/deps/`（BCLib、WunderLib、WorldWeaver、Architectury、Jupiter、"
        "Uranus、GeckoLib、owo-lib、Accessories），由 runClient 自动加载。",
        "",
        "完整文件名、SHA-1 与来源链接见 `manifest.json`。",
        "",
    ]
    with open(path, "w", encoding="utf-8") as fh:
        fh.write("\n".join(lines))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument("--only", help="只处理指定 key")
    parser.add_argument("--deps", action="store_true", help="下载 runClient 所需的运行前置")
    args = parser.parse_args()

    if args.deps:
        out_dir = os.path.join(ROOT, "reference", "deps")
        manifest_path = os.path.join(out_dir, "manifest.json")
        readme_path = os.path.join(out_dir, "README.md")
        selected = DEPS
        manifest_note = "Runtime dependencies for reference mods; not committed to git."
    else:
        out_dir = OUT_DIR
        manifest_path = MANIFEST_PATH
        readme_path = README_PATH
        selected = MODS
        manifest_note = "Third-party mod jars for texture reference only. Not committed to git."

    os.makedirs(out_dir, exist_ok=True)
    entries = {gv: [] for gv in GAME_VERSIONS}
    failures = []

    selected = [m for m in selected if not args.only or m["key"] == args.only]
    for mod in selected:
        print(f"\n== {mod.get('cn', mod['title'])} ==")
        for gv in GAME_VERSIONS:
            if gv not in mod["versions"]:
                continue
            spec = mod["versions"][gv]
            loader = spec["loader"]
            slug = spec.get("slug", mod["slug"])
            try:
                if mod["source"] == "modrinth":
                    picked = pick_modrinth(slug, gv, loader)
                else:
                    picked = pick_curseforge(slug, gv, loader)
            except Exception as exc:  # noqa: BLE001
                print(f"  {gv}: 选择失败: {exc}")
                failures.append((mod["key"], gv, str(exc)))
                continue

            print(f"  {gv}: {picked['version']} | {picked['file']} | {fmt_size(picked['size'])}")
            target_dir = os.path.join(out_dir, gv)
            os.makedirs(target_dir, exist_ok=True)
            dest = os.path.join(target_dir, picked["file"])
            if not args.dry_run:
                if os.path.exists(dest) and (not picked["size"] or os.path.getsize(dest) == picked["size"]):
                    print("    already present")
                else:
                    try:
                        download(picked["downloads"], dest, picked["size"])
                    except Exception as exc:  # noqa: BLE001
                        print(f"    FAILED: {exc}")
                        failures.append((mod["key"], gv, str(exc)))
                        continue
                actual_size = os.path.getsize(dest)
                actual_sha1 = sha1_of(dest)
                if picked["sha1"] and picked["sha1"] != actual_sha1:
                    print(f"    WARNING sha1 mismatch: {actual_sha1} != {picked['sha1']}")
                picked["size"] = actual_size
                picked["sha1"] = actual_sha1
                mod_ids, mod_versions = read_metadata(dest)
                picked["mod_ids"] = mod_ids or [mod["key"]]
                picked["release_version"] = picked["version"]
                picked["metadata_version"] = mod_versions[0] if mod_versions else ""
                picked["version"] = (
                    guess_version_from_filename(picked["file"])
                    or picked["metadata_version"]
                    or picked["release_version"]
                )
            else:
                picked["mod_ids"] = [mod["key"]]
                picked["release_version"] = picked["version"]
                picked["metadata_version"] = ""
                picked["version"] = guess_version_from_filename(picked["file"]) or picked["version"]

            picked.update({"cn": mod.get("cn", mod["title"]), "title": mod["title"], "key": mod["key"], "note": mod.get("note", "")})
            entries[gv].append(picked)

    if args.dry_run:
        print("\n(dry-run，不写文件)")
        return 0 if not failures else 1

    manifest = {
        "generated_at": time.strftime("%Y-%m-%dT%H:%M:%S%z"),
        "note": manifest_note,
        "mods": entries,
    }
    with open(manifest_path, "w", encoding="utf-8") as fh:
        json.dump(manifest, fh, ensure_ascii=False, indent=2)
    write_readme(entries, readme_path, deps=args.deps)

    print(f"\nmanifest: {manifest_path}")
    print(f"readme:   {readme_path}")
    if failures:
        print("\n失败项:")
        for key, gv, err in failures:
            print(f"- {key} {gv}: {err}")
        return 1
    print("\n全部完成")
    return 0


if __name__ == "__main__":
    sys.exit(main())
