#!/usr/bin/env python3
"""Build Android arm64-v8a / API 26 / CPython 3.14 wheels (batch A).

Packages: MarkupSafe, greenlet, regex, brotli, ujson, psutil, msgspec.
Sources are the official PyPI sdists, downloaded into
~/cache/native-batch-a/src. Extensions are compiled directly with the
NDK clang against the CPython 3.14 headers bundled with PockyVPS and
linked against libpython3.14.so, matching the proven cffi/PyNaCl batch.
Wheels are written to ../dist-a/.
"""
import json
import os
import pathlib
import shutil
import subprocess
import sys
import urllib.request
import zipfile

HOME = pathlib.Path.home()
NDK_BIN = HOME / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin"
CC = NDK_BIN / "aarch64-linux-android26-clang"
CXX = NDK_BIN / "aarch64-linux-android26-clang++"
STRIP = NDK_BIN / "llvm-strip"
NDK_LIB = (
    HOME / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64"
    / "sysroot/usr/lib/aarch64-linux-android"
)
PYINC = HOME / "workspace/pockyvps/runtime-dist/extracted/prefix/include/python3.14"
PYLIB_DIR = HOME / "workspace/pockyvps/app/src/main/jniLibs/arm64-v8a"
WORK = HOME / "cache/native-batch-a"
SRC = WORK / "src"
OUT = HOME / "workspace/pockyvps/native-packs/dist-a"
TAG = "cp314-cp314-android_26_arm64_v8a"
SUFFIX = "cpython-314-aarch64-linux-android.so"
os.environ.setdefault("TMPDIR", str(HOME / "cache/tmp"))
(HOME / "cache/tmp").mkdir(parents=True, exist_ok=True)
OUT.mkdir(parents=True, exist_ok=True)
(SRC).mkdir(parents=True, exist_ok=True)

VERSIONS = {
    "MarkupSafe": "3.0.4",
    "greenlet": "3.5.6",
    "regex": "2026.12.23",
    "brotli": "1.2.1",
    "ujson": "6.1.0",
    "psutil": "7.2.2",
    "msgspec": "0.23.0",
}
SDIST_NAMES = {
    "MarkupSafe": "markupsafe-3.0.4",
    "greenlet": "greenlet-3.5.6",
    "regex": "regex-2026.12.23",
    "brotli": "brotli-1.2.1",
    "ujson": "ujson-6.1.0",
    "psutil": "psutil-7.2.2",
    "msgspec": "msgspec-0.23.0",
}

results = {}


def download_sdists():
    for name, version in VERSIONS.items():
        dirname = SDIST_NAMES[name]
        if (SRC / dirname).is_dir():
            continue
        with urllib.request.urlopen(
            f"https://pypi.org/pypi/{name}/{version}/json", timeout=30
        ) as resp:
            data = json.load(resp)
        sdist = [f for f in data["urls"] if f["packagetype"] == "sdist"][0]
        archive = SRC / sdist["filename"]
        if not archive.exists():
            print("Downloading", sdist["filename"])
            urllib.request.urlretrieve(sdist["url"], archive)
        subprocess.run(
            ["tar", "--no-same-owner", "-xzf", str(archive), "-C", str(SRC)],
            check=True,
        )


def compile_ext(out_path, sources, include_dirs=(), defines=(), cxx=False,
                extra_args=(), link_args=()):
    out_path.parent.mkdir(parents=True, exist_ok=True)
    compiler = CXX if cxx else CC
    cmd = [str(compiler), "-O2", "-fPIC", "-shared", "-I", str(PYINC)]
    for inc in include_dirs:
        cmd += ["-I", str(inc)]
    for define in defines:
        cmd.append("-D" + define)
    cmd += list(extra_args)
    cmd += [str(s) for s in sources]
    cmd += ["-L", str(PYLIB_DIR), "-lpython3.14", "-ldl", "-lm"]
    cmd += list(link_args)
    cmd += ["-o", str(out_path)]
    print("CC", out_path.name)
    proc = subprocess.run(cmd, capture_output=True, text=True)
    if proc.returncode != 0:
        raise RuntimeError(
            f"compile failed for {out_path.name}:\n{proc.stderr[-4000:]}"
        )
    subprocess.run([str(STRIP), str(out_path)], check=True)
    return out_path


def package_files(root, package, exclude_tests=True):
    files = []
    for path in sorted((root / package).rglob("*")):
        if not path.is_file():
            continue
        if "__pycache__" in path.parts:
            continue
        if exclude_tests and "tests" in path.relative_to(root).parts:
            continue
        if path.suffix in (".c", ".h", ".cpp", ".hpp", ".cc",
                           ".cmd", ".asm", ".obj"):
            continue
        files.append((str(path.relative_to(root)), path))
    return files


def make_wheel(dist_name, version, summary, requires, files):
    filename = f"{dist_name}-{version}-{TAG}.whl"
    metadata = (
        "Metadata-Version: 2.1\n"
        f"Name: {dist_name}\n"
        f"Version: {version}\n"
        f"Summary: {summary}\n"
        + "".join(f"Requires-Dist: {r}\n" for r in requires)
    )
    wheel_meta = (
        "Wheel-Version: 1.0\n"
        "Generator: pockyvps-native-packs\n"
        "Root-Is-Purelib: false\n"
        f"Tag: {TAG}\n"
    )
    dist_info = f"{dist_name.replace('-', '_')}-{version}.dist-info"
    with zipfile.ZipFile(OUT / filename, "w", zipfile.ZIP_DEFLATED) as zf:
        for arcname, source in files:
            if isinstance(source, bytes):
                zf.writestr(arcname, source)
            else:
                zf.write(source, arcname)
        zf.writestr(f"{dist_info}/METADATA", metadata)
        zf.writestr(f"{dist_info}/WHEEL", wheel_meta)
        zf.writestr(f"{dist_info}/RECORD", "")
    size = (OUT / filename).stat().st_size
    print("built", filename, size)
    return filename, size


def stage(name):
    path = WORK / "stage" / name
    if path.exists():
        shutil.rmtree(path)
    path.mkdir(parents=True)
    return path


def build_markupsafe():
    root = SRC / SDIST_NAMES["MarkupSafe"] / "src"
    st = stage("markupsafe")
    so = compile_ext(
        st / f"markupsafe/_speedups.{SUFFIX}",
        [root / "markupsafe/_speedups.c"],
    )
    files = package_files(root, "markupsafe") + [
        (f"markupsafe/_speedups.{SUFFIX}", so)
    ]
    return make_wheel(
        "MarkupSafe", VERSIONS["MarkupSafe"],
        "Safely add untrusted strings to HTML/XML markup "
        "(PockyVPS Android build)", [], files,
    )


def build_greenlet():
    root = SRC / SDIST_NAMES["greenlet"] / "src"
    st = stage("greenlet")
    so = compile_ext(
        st / f"greenlet/_greenlet.{SUFFIX}",
        [root / "greenlet/greenlet.cpp"],
        include_dirs=[root],
        cxx=True,
        extra_args=["-std=c++17"],
        link_args=["-static-libstdc++"],
    )
    files = package_files(root, "greenlet")
    # Ship the public header like upstream wheels do.
    header = root / "greenlet/greenlet.h"
    files = [(a, p) for a, p in files if not a.endswith("greenlet.h")]
    files.append(("greenlet/greenlet.h", header))
    files.append((f"greenlet/_greenlet.{SUFFIX}", so))
    return make_wheel(
        "greenlet", VERSIONS["greenlet"],
        "Lightweight in-process concurrent programming "
        "(PockyVPS Android build)", [], files,
    )


def build_regex():
    root = SRC / SDIST_NAMES["regex"]
    st = stage("regex")
    so = compile_ext(
        st / f"regex/_regex.{SUFFIX}",
        [root / "src/_regex.c", root / "src/_regex_unicode.c"],
    )
    files = package_files(root, "regex") + [(f"regex/_regex.{SUFFIX}", so)]
    return make_wheel(
        "regex", VERSIONS["regex"],
        "Alternative regular expression module (PockyVPS Android build)",
        [], files,
    )


def build_brotli():
    root = SRC / SDIST_NAMES["brotli"]
    st = stage("brotli")
    c_sources = sorted((root / "c").rglob("*.c"))
    c_sources = [p for p in c_sources if "tools" not in p.parts
                 and "tests" not in p.parts]
    so = compile_ext(
        st / f"_brotli.{SUFFIX}",
        [root / "python/_brotli.c"] + c_sources,
        include_dirs=[root / "c/include"],
    )
    files = [
        ("brotli.py", root / "python/brotli.py"),
        (f"_brotli.{SUFFIX}", so),
    ]
    return make_wheel(
        "brotli", VERSIONS["brotli"],
        "Python bindings for the Brotli compression library "
        "(PockyVPS Android build)", [], files,
    )


def build_ujson():
    root = SRC / SDIST_NAMES["ujson"]
    st = stage("ujson")
    dconv = sorted(
        (root / "src/ujson/deps/double-conversion/double-conversion").glob("*.cc")
    )
    # Compile C++ parts separately, then link with the C module.
    objects = []
    for cc in dconv + [root / "src/ujson/dconv_wrapper.cc"]:
        obj = st / (cc.stem + ".o")
        cmd = [
            str(CXX), "-O2", "-fPIC", "-std=c++17",
            "-I", str(PYINC),
            "-I", str(root / "src/ujson"),
            "-I", str(root / "src/ujson/deps/double-conversion"),
            "-I", str(root / "src/ujson/deps/double-conversion/double-conversion"),
            "-c", str(cc), "-o", str(obj),
        ]
        print("CXX", cc.name)
        proc = subprocess.run(cmd, capture_output=True, text=True)
        if proc.returncode != 0:
            raise RuntimeError(f"compile failed for {cc.name}:\n{proc.stderr[-4000:]}")
        objects.append(obj)
    so = compile_ext(
        st / f"ujson.{SUFFIX}",
        [root / "src/ujson/ujson.c",
         root / "src/ujson/encode.c",
         root / "src/ujson/decode.c"] + objects,
        include_dirs=[root / "src/ujson"],
        defines=[f'UJSON_VERSION="{VERSIONS["ujson"]}"', "_GNU_SOURCE"],
        # The C driver ignores -static-libstdc++, so link the NDK
        # libc++ archives explicitly for the C++ objects above.
        link_args=[
            str(NDK_LIB / "libc++_static.a"),
            str(NDK_LIB / "libc++abi.a"),
        ],
    )
    stubs = root / "ujson-stubs"
    files = [(f"ujson.{SUFFIX}", so)]
    if stubs.is_dir():
        files += package_files(root, "ujson-stubs")
    return make_wheel(
        "ujson", VERSIONS["ujson"],
        "Ultra fast JSON encoder and decoder (PockyVPS Android build)",
        [], files,
    )


def build_psutil():
    root = SRC / SDIST_NAMES["psutil"]
    st = stage("psutil")
    sources = (
        sorted((root / "psutil/arch/all").glob("*.c"))
        + [root / "psutil/_psutil_linux.c"]
        + sorted((root / "psutil/arch/linux").glob("*.c"))
        + sorted((root / "psutil/arch/posix").glob("*.c"))
    )
    so = compile_ext(
        st / f"psutil/_psutil_linux.{SUFFIX}",
        sources,
        defines=["PSUTIL_LINUX=1", "PSUTIL_POSIX=1", "PSUTIL_VERSION=722"],
    )
    files = package_files(root, "psutil", exclude_tests=False)
    files = [(a, p) for a, p in files if "/tests/" not in a
             and not a.startswith("psutil/tests")]
    # Android reports sys.platform == "android"; psutil only treats
    # "linux*" as Linux, so patch the platform check in the wheel copy.
    patched = []
    for arcname, path in files:
        if arcname == "psutil/_common.py":
            text = path.read_text()
            text = text.replace(
                'LINUX = sys.platform.startswith("linux")',
                'LINUX = sys.platform.startswith("linux") '
                'or sys.platform == "android"',
            )
            patched.append((arcname, text.encode()))
        else:
            patched.append((arcname, path))
    patched.append((f"psutil/_psutil_linux.{SUFFIX}", so))
    return make_wheel(
        "psutil", VERSIONS["psutil"],
        "Cross-platform lib for process and system monitoring "
        "(PockyVPS Android build)", [], patched,
    )


def build_msgspec():
    root = SRC / SDIST_NAMES["msgspec"] / "src"
    st = stage("msgspec")
    so = compile_ext(
        st / f"msgspec/_core.{SUFFIX}",
        [root / "msgspec/_core.c"],
    )
    files = package_files(root, "msgspec") + [(f"msgspec/_core.{SUFFIX}", so)]
    return make_wheel(
        "msgspec", VERSIONS["msgspec"],
        "A fast serialization and validation library "
        "(PockyVPS Android build)", [], files,
    )


BUILDERS = {
    "MarkupSafe": build_markupsafe,
    "greenlet": build_greenlet,
    "regex": build_regex,
    "brotli": build_brotli,
    "ujson": build_ujson,
    "psutil": build_psutil,
    "msgspec": build_msgspec,
}


def main():
    download_sdists()
    only = sys.argv[1:] or list(BUILDERS)
    for name in only:
        try:
            filename, size = BUILDERS[name]()
            results[name] = {"status": "built", "wheel": filename, "size": size,
                             "version": VERSIONS[name]}
        except Exception as error:  # keep going with the rest
            print(f"BLOCKED {name}: {error}", file=sys.stderr)
            results[name] = {"status": "blocked", "error": str(error),
                             "version": VERSIONS[name]}
    (WORK / "results.json").write_text(json.dumps(results, indent=2))
    print(json.dumps(results, indent=2))


if __name__ == "__main__":
    main()
