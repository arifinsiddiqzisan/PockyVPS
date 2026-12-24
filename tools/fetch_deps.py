#!/usr/bin/env python3
"""Pre-fetch Gradle dependencies into a local Maven repository.

Java processes in the build VM cannot open TCP connections, so Gradle
cannot download the Android Gradle Plugin, Kotlin, or Compose artifacts
itself. curl and Python networking work, so this script resolves the
dependency graph (POM and Gradle module metadata) with Python and lays
the artifacts out as a local Maven repository in ./local-repo, which
Gradle then uses offline.

Usage: python3 tools/fetch_deps.py
"""

import json
import pathlib
import re
import sys
import urllib.error
import urllib.request
import threading
import time
import xml.etree.ElementTree as ET
from concurrent.futures import ThreadPoolExecutor

ROOT = pathlib.Path(__file__).resolve().parent.parent
LOCAL_REPO = ROOT / "local-repo"
REPOS = [
    "https://dl.google.com/dl/android/maven2",
    "https://repo.maven.apache.org/maven2",
    "https://plugins.gradle.org/m2",
]
NS = {"m": "http://maven.apache.org/POM/4.0.0"}

SEEDS = [
    # Gradle plugins (marker artifacts)
    ("com.android.application", "com.android.application.gradle.plugin", "8.7.3"),
    ("org.jetbrains.kotlin.android", "org.jetbrains.kotlin.android.gradle.plugin", "2.0.21"),
    ("org.jetbrains.kotlin.plugin.compose", "org.jetbrains.kotlin.plugin.compose.gradle.plugin", "2.0.21"),
    # App dependencies
    ("androidx.core", "core-ktx", "1.15.0"),
    ("androidx.activity", "activity-compose", "1.9.3"),
    ("androidx.compose", "compose-bom", "2024.12.01"),
    ("androidx.compose.material3", "material3", None),  # version from BOM
    ("androidx.compose.material", "material-icons-extended", None),
    ("androidx.compose.ui", "ui", None),
    ("androidx.compose.ui", "ui-tooling-preview", None),
    ("androidx.compose.ui", "ui-tooling", None),
]

downloaded = set()
queue = []
lock = threading.Lock()
bom_versions = {}


def artifact_path(group, artifact, version):
    return LOCAL_REPO / group.replace(".", "/") / artifact / version


def fetch(group, artifact, version, filename):
    """Download one file from the first repository that has it."""
    dest = artifact_path(group, artifact, version) / filename
    if dest.exists() and dest.stat().st_size > 0:
        return dest
    rel = f"{group.replace('.', '/')}/{artifact}/{version}/{filename}"
    for repo in REPOS:
        data = None
        for _attempt in range(10):
            try:
                with urllib.request.urlopen(f"{repo}/{rel}", timeout=30) as resp:
                    data = resp.read()
                break
            except urllib.error.HTTPError:
                break  # not in this repository
            except Exception:
                time.sleep(1)  # transient network error, retry
        if data is None:
            continue
        dest.parent.mkdir(parents=True, exist_ok=True)
        dest.write_bytes(data)
        return dest
    return None


def enqueue(group, artifact, version):
    if not group or not artifact or not version:
        return
    version = version.strip()
    if version.startswith("[") or version.startswith("("):
        version = re.split(r"[,\)\]]", version.strip("[(,)"))[0]
    key = (group, artifact, version)
    with lock:
        if key not in downloaded:
            downloaded.add(key)
            queue.append(key)


def pom_text(root, tag):
    el = root.find(f"m:{tag}", NS)
    return el.text.strip() if el is not None and el.text else None


def resolve_props(value, props):
    if value is None:
        return None
    for _ in range(5):
        match = re.search(r"\$\{([^}]+)\}", value)
        if not match:
            break
        replacement = props.get(match.group(1))
        if replacement is None:
            return None
        value = value.replace(match.group(0), replacement)
    return value


def process_pom(group, artifact, version, pom_file):
    try:
        root = ET.parse(pom_file).getroot()
    except ET.ParseError:
        return
    props = {}
    props_el = root.find("m:properties", NS)
    if props_el is not None:
        for child in props_el:
            tag = child.tag.split("}")[-1]
            if child.text:
                props[tag] = child.text.strip()
    props["project.groupId"] = group
    props["project.version"] = version
    props["pom.groupId"] = group
    props["pom.version"] = version

    parent = root.find("m:parent", NS)
    if parent is not None:
        pg = pom_text(parent, "groupId")
        pa = pom_text(parent, "artifactId")
        pv = pom_text(parent, "version")
        if pg and pa and pv:
            enqueue(pg, pa, pv)

    # dependencyManagement: BOM imports and managed versions
    managed = {}
    dm = root.find("m:dependencyManagement/m:dependencies", NS)
    if dm is not None:
        for dep in dm.findall("m:dependency", NS):
            dg = resolve_props(pom_text(dep, "groupId"), props)
            da = resolve_props(pom_text(dep, "artifactId"), props)
            dv = resolve_props(pom_text(dep, "version"), props)
            scope = pom_text(dep, "scope")
            dtype = pom_text(dep, "type")
            if scope == "import" and dtype == "pom" and dg and da and dv:
                enqueue(dg, da, dv)
            elif dg and da and dv:
                managed[(dg, da)] = dv
                if artifact == "compose-bom":
                    bom_versions[(dg, da)] = dv

    deps = root.find("m:dependencies", NS)
    if deps is not None:
        for dep in deps.findall("m:dependency", NS):
            scope = pom_text(dep, "scope") or "compile"
            if scope in ("test", "provided", "system"):
                continue
            if pom_text(dep, "optional") == "true":
                continue
            dg = resolve_props(pom_text(dep, "groupId"), props)
            da = resolve_props(pom_text(dep, "artifactId"), props)
            dv = resolve_props(pom_text(dep, "version"), props)
            if not dv and dg and da:
                dv = managed.get((dg, da))
            if dg and da and dv:
                enqueue(dg, da, dv)

    packaging = pom_text(root, "packaging") or "jar"
    if packaging in ("jar", "aar", "bundle"):
        ext = "jar" if packaging == "bundle" else packaging
        fetch(group, artifact, version, f"{artifact}-{version}.{ext}")


def process_module(group, artifact, version, module_file):
    try:
        data = json.loads(module_file.read_text())
    except (json.JSONDecodeError, UnicodeDecodeError):
        return
    for variant in data.get("variants", []):
        for dep in variant.get("dependencies", []):
            dg = dep.get("group")
            da = dep.get("module")
            dv = (dep.get("version") or {}).get("requires") or (
                dep.get("version") or {}
            ).get("prefers")
            if dg and da and dv:
                enqueue(dg, da, dv)
        for dep in variant.get("dependencyConstraints", []):
            dg = dep.get("group")
            da = dep.get("module")
            dv = (dep.get("version") or {}).get("requires")
            if dg and da and dv:
                enqueue(dg, da, dv)
        for file_entry in variant.get("files", []):
            name = file_entry.get("name")
            if name:
                fetch(group, artifact, version, name)


def process_one(item):
    group, artifact, version = item
    pom = fetch(group, artifact, version, f"{artifact}-{version}.pom")
    module = fetch(group, artifact, version, f"{artifact}-{version}.module")
    if pom is None and module is None:
        print(f"MISSING {group}:{artifact}:{version}", file=sys.stderr, flush=True)
        return
    if module is not None:
        process_module(group, artifact, version, module)
    if pom is not None:
        process_pom(group, artifact, version, pom)
    print(f"ok {group}:{artifact}:{version}", flush=True)


def drain():
    with ThreadPoolExecutor(max_workers=10) as pool:
        while True:
            with lock:
                batch = queue[:]
                queue.clear()
            if not batch:
                return
            list(pool.map(process_one, batch))


def main():
    # BOM first so Compose versions are known.
    enqueue("androidx.compose", "compose-bom", "2024.12.01")
    drain()

    extra = ROOT / "tools" / "extra-seeds.txt"
    if extra.exists():
        for line in extra.read_text().splitlines():
            parts = line.strip().split(":")
            if len(parts) == 3:
                enqueue(*parts)
    for group, artifact, version in SEEDS:
        if version is None:
            version = bom_versions.get((group, artifact))
            if version is None:
                print(f"no BOM version for {group}:{artifact}", file=sys.stderr)
                continue
        enqueue(group, artifact, version)
    drain()

    print(f"done: {len(downloaded)} artifacts in {LOCAL_REPO}")


if __name__ == "__main__":
    main()
