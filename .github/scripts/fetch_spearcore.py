#!/usr/bin/env python3
"""从 Modrinth 下载构建所需的 SpearCore jar 到 libs/。

gradle.properties 里的 spearcore_1201_version / spearcore_1211_version 决定版本；
脚本按版本号、加载器和游戏版本在 Modrinth 上查找对应文件，并在下载后校验 SHA1。
CI 构建与本地新环境都可以用它补齐 libs/ 里的依赖，避免把第三方 jar 提交到仓库。
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import time
import urllib.error
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PROPERTIES = ROOT / "gradle.properties"
LIBS = ROOT / "libs"

MODRINTH_PROJECT = "spear-core"
API_URL = f"https://api.modrinth.com/v2/project/{MODRINTH_PROJECT}/version"
USER_AGENT = "SpearcoreIntegration/0.1 (build dependency fetcher)"

TARGETS = (
    {
        "label": "Forge 1.20.1",
        "property": "spearcore_1201_version",
        "loader": "forge",
        "game_version": "1.20.1",
        "filename": "spearcore-1.20.1-forge-{version}.jar",
    },
    {
        "label": "NeoForge 1.21.1",
        "property": "spearcore_1211_version",
        "loader": "neoforge",
        "game_version": "1.21.1",
        "filename": "spearcore-1.21.1-neo-{version}.jar",
    },
)


def read_properties(path: Path) -> dict[str, str]:
    props: dict[str, str] = {}
    for raw_line in path.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#") or "=" not in line:
            continue
        key, value = line.split("=", 1)
        props[key.strip()] = value.strip()
    return props


def http_get(url: str, attempts: int = 3) -> bytes:
    last_error: Exception | None = None
    for attempt in range(1, attempts + 1):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except (urllib.error.URLError, TimeoutError) as error:
            last_error = error
            if attempt < attempts:
                time.sleep(attempt * 2)
    raise RuntimeError(f"failed to download {url}: {last_error}")


def find_version(
    versions: list[dict], version_number: str, loader: str, game_version: str
) -> dict | None:
    for version in versions:
        if (
            str(version.get("version_number")) == version_number
            and loader in version.get("loaders", [])
            and game_version in version.get("game_versions", [])
        ):
            return version
    return None


def sha1_of(path: Path) -> str:
    digest = hashlib.sha1()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def main() -> int:
    parser = argparse.ArgumentParser(description="Fetch SpearCore jars from Modrinth into libs/")
    parser.add_argument(
        "--force",
        action="store_true",
        help="重新下载并覆盖 libs/ 中已有的 jar（会校验 SHA1）",
    )
    args = parser.parse_args()

    if not PROPERTIES.is_file():
        print(f"[error] {PROPERTIES} not found", file=sys.stderr)
        return 1

    props = read_properties(PROPERTIES)
    LIBS.mkdir(parents=True, exist_ok=True)
    versions: list[dict] | None = None

    for target in TARGETS:
        version_number = props.get(target["property"], "")
        if not version_number:
            print(f"[error] {target['property']} is missing in gradle.properties", file=sys.stderr)
            return 1

        destination = LIBS / target["filename"].format(version=version_number)
        if destination.exists() and not args.force:
            print(f"[skip] {target['label']}: {destination.name} already exists")
            continue

        if versions is None:
            print(f"[info] querying Modrinth project '{MODRINTH_PROJECT}'...")
            try:
                versions = json.loads(http_get(API_URL).decode("utf-8"))
            except (RuntimeError, ValueError) as error:
                print(f"[error] {error}", file=sys.stderr)
                return 1

        version = find_version(versions, version_number, target["loader"], target["game_version"])
        if version is None:
            available = sorted(
                {
                    f"{v.get('version_number')} ({','.join(v.get('loaders', []))} / "
                    f"{','.join(v.get('game_versions', []))})"
                    for v in versions
                }
            )
            print(
                f"[error] no SpearCore {version_number} build for {target['loader']} "
                f"{target['game_version']} on Modrinth",
                file=sys.stderr,
            )
            print(f"        available: {', '.join(available[:12])}", file=sys.stderr)
            return 1

        files = version.get("files") or []
        if not files:
            print(f"[error] SpearCore {version_number} has no files on Modrinth", file=sys.stderr)
            return 1
        file = next((f for f in files if f.get("primary")), files[0])
        expected_sha1 = (file.get("hashes") or {}).get("sha1")
        url = file.get("url")
        if not url:
            print(f"[error] SpearCore {version_number} file has no download URL", file=sys.stderr)
            return 1

        print(f"[fetch] {target['label']}: {file.get('filename')} -> {destination.relative_to(ROOT)}")
        temporary = destination.with_name(destination.name + ".part")
        try:
            temporary.write_bytes(http_get(url))
        except (RuntimeError, OSError) as error:
            temporary.unlink(missing_ok=True)
            print(f"[error] {error}", file=sys.stderr)
            return 1

        actual_sha1 = sha1_of(temporary)
        if expected_sha1 and actual_sha1.lower() != expected_sha1.lower():
            temporary.unlink(missing_ok=True)
            print(
                f"[error] SHA1 mismatch for {destination.name}: "
                f"expected {expected_sha1}, got {actual_sha1}",
                file=sys.stderr,
            )
            return 1

        temporary.replace(destination)
        print(f"[ok] {destination.relative_to(ROOT)} ({destination.stat().st_size} bytes)")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
