#!/usr/bin/env python3
"""Cross-compile pycryptodome for Android arm64 / CPython 3.14.

Parses the sdist setup.py with ast (never executes it) to enumerate
Extension definitions, skips x86-only variants, compiles the rest with
the NDK clang against the bundled CPython headers, and assembles a
wheel in ../dist-a/.
"""
import ast
import os
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

HOME = Path.home()
SRC = HOME / "cache/native-pycryptodome/pycryptodome-4.8.0"
CLANG = HOME / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang"
STRIP = HOME / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip"
PYINC = HOME / "workspace/pockyvps/runtime-dist/extracted/prefix/include/python3.14"
PYLIB = HOME / "workspace/pockyvps/app/src/main/jniLibs/arm64-v8a"
OUT = HOME / "workspace/pockyvps/native-packs/dist-a"
STAGE = HOME / "cache/native-pycryptodome/stage"
VERSION = "4.8.0"
X86_MARKERS = ("_shani", "_aesni", "_avx2", "_clmul", "_bmi2", "_sse", "_ssse3")


def extensions():
    tree = ast.parse((SRC / "setup.py").read_text())
    found = []
    for node in ast.walk(tree):
        if not isinstance(node, ast.Call):
            continue
        func = node.func
        name = getattr(func, "id", None) or getattr(func, "attr", None)
        if name != "Extension" or not node.args:
            continue
        keywords = {kw.arg: kw.value for kw in node.keywords}
        try:
            ext_name = ast.literal_eval(node.args[0])
            sources_node = (
                node.args[1] if len(node.args) > 1 else keywords.get("sources")
            )
            sources = ast.literal_eval(sources_node)
        except (ValueError, SyntaxError):
            continue
        if isinstance(ext_name, str) and isinstance(sources, list):
            found.append((ext_name, sources))
    return found


def main():
    if STAGE.exists():
        shutil.rmtree(STAGE)
    shutil.copytree(SRC / "lib" / "Crypto", STAGE / "Crypto")
    built, skipped, failed = [], [], []
    for ext_name, sources in extensions():
        leaf = ext_name.rsplit(".", 1)[-1]
        if any(marker in leaf for marker in X86_MARKERS):
            skipped.append(ext_name)
            continue
        rel = Path(*ext_name.split(".")[:-1]) / (
            leaf + ".cpython-314-aarch64-linux-android.so"
        )
        target = STAGE / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        cmd = [
            str(CLANG), "-shared", "-fPIC", "-O2",
            "-DHAVE_STDINT_H", "-DHAVE_POSIX_MEMALIGN", "-DHAVE_MEMALIGN",
            "-DSYS_BITS=64",
            "-I", str(SRC / "src"), "-I", str(PYINC),
        ]
        if "_SHA384" in leaf or "_SHA512" in leaf:
            cmd.append("-march=armv8.2-a+sha3+crypto")
        elif "_armv8" in leaf or "_pmull" in leaf:
            cmd.append("-march=armv8-a+crypto")
        cmd += [str(SRC / s) for s in sources]
        cmd += ["-o", str(target), "-L", str(PYLIB), "-lpython3.14", "-lm"]
        result = subprocess.run(cmd, capture_output=True, text=True)
        if result.returncode != 0:
            failed.append((ext_name, result.stderr.strip().splitlines()[-3:]))
            target.unlink(missing_ok=True)
        else:
            subprocess.run([str(STRIP), str(target)], check=False)
            built.append(ext_name)
    print(f"built={len(built)} skipped_x86={len(skipped)} failed={len(failed)}")
    for name, err in failed:
        print("FAILED", name, err)
    if failed:
        return 1
    dist_info = STAGE / f"pycryptodome-{VERSION}.dist-info"
    dist_info.mkdir()
    (dist_info / "METADATA").write_text(
        "Metadata-Version: 2.1\n"
        "Name: pycryptodome\n"
        f"Version: {VERSION}\n"
        "Summary: Cryptographic library for Python "
        "(PockyVPS native pack, Android arm64)\n"
    )
    (dist_info / "WHEEL").write_text(
        "Wheel-Version: 1.0\n"
        "Generator: pockyvps-native-packs\n"
        "Root-Is-Purelib: false\n"
        "Tag: cp314-cp314-android_26_arm64_v8a\n"
    )
    (dist_info / "RECORD").write_text("")
    OUT.mkdir(parents=True, exist_ok=True)
    wheel = OUT / f"pycryptodome-{VERSION}-cp314-cp314-android_26_arm64_v8a.whl"
    with zipfile.ZipFile(wheel, "w", zipfile.ZIP_DEFLATED) as zf:
        for path in sorted(STAGE.rglob("*")):
            if path.is_file() and "__pycache__" not in path.parts:
                zf.write(path, path.relative_to(STAGE))
    print(wheel, wheel.stat().st_size)
    return 0


if __name__ == "__main__":
    sys.exit(main())
