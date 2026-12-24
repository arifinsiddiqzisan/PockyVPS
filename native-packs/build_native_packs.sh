#!/usr/bin/env bash
# Build Android (arm64-v8a, API 26) CPython 3.14 wheels for cffi and
# PyNaCl, which have no Android wheels on PyPI.
#
# How it works:
#   1. Download sources: cffi and PyNaCl sdists from PyPI, libffi and
#      libsodium from their official releases.
#   2. Cross-compile libffi and libsodium as static libraries with the
#      Android NDK clang (aarch64-linux-android26).
#   3. Compile cffi's _cffi_backend.c against the bundled CPython 3.14
#      headers, statically linking libffi.
#   4. Generate PyNaCl's _sodium.c with a host cffi, then compile it
#      statically linking libsodium.
#   5. Assemble wheels that the PockyVPS package installer can unpack
#      into a script's packages/ directory.
#
# Requirements: Android NDK (~/android-ndk), the CPython 3.14 Android
# headers and libpython3.14.so from the PockyVPS tree, curl, python3.
# Java is not used. Downloads and build files live under ~/cache.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
NDK_BIN="${NDK_BIN:-$HOME/android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin}"
PYINC="${PYINC:-$HOME/workspace/pockyvps/runtime-dist/extracted/prefix/include/python3.14}"
PYLIB_DIR="${PYLIB_DIR:-$HOME/workspace/pockyvps/app/src/main/jniLibs/arm64-v8a}"
WORK="${WORK:-$HOME/cache/native-packs-build}"
OUT="${OUT:-$SCRIPT_DIR/dist}"
export TMPDIR="${TMPDIR:-$HOME/cache/tmp}"
mkdir -p "$WORK/src" "$WORK/out" "$OUT" "$TMPDIR"

CC="$NDK_BIN/aarch64-linux-android26-clang"
export CC
export AR="$NDK_BIN/llvm-ar"
export RANLIB="$NDK_BIN/llvm-ranlib"
export STRIP="$NDK_BIN/llvm-strip"
PREFIX="$WORK/prefix"

CFFI_VERSION="2.1.1"
PYNACL_VERSION="1.6.2"
PYCPARSER_VERSION="3.12"
LIBFFI_VERSION="3.4.8"
LIBSODIUM_VERSION="1.0.20"
TAG="cp314-cp314-android_26_arm64_v8a"
SO_SUFFIX="cpython-314-aarch64-linux-android.so"

cd "$WORK/src"
download() {
    # download <url> <file>
    if [ ! -s "$2" ]; then
        echo "Downloading $2"
        curl -sL -o "$2" "$1"
    fi
}
download "https://files.pythonhosted.org/packages/9e/ef/008a1939e372c06329a3fce4279c02f328488f3526744906eeec3da7ad5f/cffi-$CFFI_VERSION.tar.gz" "cffi-$CFFI_VERSION.tar.gz"
download "https://files.pythonhosted.org/packages/d9/9a/4019b524b03a13438637b11538c82781a5eda427394380381af8f04f467a/pynacl-$PYNACL_VERSION.tar.gz" "pynacl-$PYNACL_VERSION.tar.gz"
download "https://files.pythonhosted.org/packages/cb/27/eeb9f307bf07060f3d9f9aa0fb8c15b01bdfded0a941e4b2719c7f94cacd/pycparser-$PYCPARSER_VERSION.tar.gz" "pycparser-$PYCPARSER_VERSION.tar.gz"
download "https://github.com/libffi/libffi/releases/download/v$LIBFFI_VERSION/libffi-$LIBFFI_VERSION.tar.gz" "libffi-$LIBFFI_VERSION.tar.gz"
download "https://download.libsodium.org/libsodium/releases/libsodium-$LIBSODIUM_VERSION.tar.gz" "libsodium-$LIBSODIUM_VERSION.tar.gz"
# Host cffi wheel, only used to generate PyNaCl's _sodium.c on this machine.
download "https://files.pythonhosted.org/packages/b1/db/dceb9dd5b231e1da801793f8acc9f3c52a7e1afe40bb1aae37e02b0faad5/cffi-$CFFI_VERSION-cp312-cp312-manylinux2014_x86_64.manylinux_2_17_x86_64.whl" "cffi-host.whl"

for archive in cffi-$CFFI_VERSION pynacl-$PYNACL_VERSION pycparser-$PYCPARSER_VERSION \
               libffi-$LIBFFI_VERSION libsodium-$LIBSODIUM_VERSION; do
    if [ ! -d "$archive" ]; then
        tar --no-same-owner -xzf "$archive.tar.gz"
    fi
done

echo "Building libffi (static, arm64)"
if [ ! -f "$PREFIX/lib/libffi.a" ]; then
    (cd "libffi-$LIBFFI_VERSION" &&
        ./configure --host=aarch64-linux-android --prefix="$PREFIX" \
            --disable-shared --enable-static --disable-docs > "$WORK/libffi-configure.log" 2>&1 &&
        make -j2 > "$WORK/libffi-make.log" 2>&1 &&
        make install > "$WORK/libffi-install.log" 2>&1)
fi

echo "Building libsodium (static, arm64)"
if [ ! -f "$PREFIX/lib/libsodium.a" ]; then
    (cd "libsodium-$LIBSODIUM_VERSION" &&
        ./configure --host=aarch64-linux-android --prefix="$PREFIX" \
            --disable-shared --enable-static > "$WORK/libsodium-configure.log" 2>&1 &&
        make -j2 > "$WORK/libsodium-make.log" 2>&1 &&
        make install > "$WORK/libsodium-install.log" 2>&1)
fi

echo "Compiling _cffi_backend"
"$CC" -O2 -fPIC -shared \
    -I"$PYINC" -I"$PREFIX/include" -I"$WORK/src/cffi-$CFFI_VERSION/src/c" \
    "$WORK/src/cffi-$CFFI_VERSION/src/c/_cffi_backend.c" \
    "$PREFIX/lib/libffi.a" \
    -L"$PYLIB_DIR" -lpython3.14 -ldl -lm \
    -o "$WORK/out/_cffi_backend.$SO_SUFFIX"

echo "Generating _sodium.c with host cffi"
if [ ! -d "$WORK/host-pylibs/cffi" ]; then
    mkdir -p "$WORK/host-pylibs"
    python3 -c "import zipfile; zipfile.ZipFile('$WORK/src/cffi-host.whl').extractall('$WORK/host-pylibs')"
    cp -r "$WORK/src/pycparser-$PYCPARSER_VERSION/pycparser" "$WORK/host-pylibs/"
fi
PYNACL_SODIUM_STATIC=1 PYTHONPATH="$WORK/host-pylibs" python3 - <<PYEOF
import sys
sys.path.insert(0, "$WORK/src/pynacl-$PYNACL_VERSION/src/bindings")
from build import ffi
ffi.emit_c_code("$WORK/out/_sodium.c")
PYEOF

echo "Compiling _sodium"
"$CC" -O2 -fPIC -shared -DSODIUM_STATIC \
    -I"$PYINC" -I"$PREFIX/include" \
    "$WORK/out/_sodium.c" \
    "$PREFIX/lib/libsodium.a" \
    -L"$PYLIB_DIR" -lpython3.14 -ldl -lm \
    -o "$WORK/out/_sodium.$SO_SUFFIX"

"$STRIP" "$WORK/out/_cffi_backend.$SO_SUFFIX" "$WORK/out/_sodium.$SO_SUFFIX"

echo "Assembling wheels into $OUT"
WORK="$WORK" OUT="$OUT" TAG="$TAG" SO_SUFFIX="$SO_SUFFIX" \
CFFI_VERSION="$CFFI_VERSION" PYNACL_VERSION="$PYNACL_VERSION" \
PYCPARSER_VERSION="$PYCPARSER_VERSION" python3 - <<'PYEOF'
import os
import pathlib
import zipfile

work = pathlib.Path(os.environ["WORK"])
out = pathlib.Path(os.environ["OUT"])
tag = os.environ["TAG"]
suffix = os.environ["SO_SUFFIX"]


def make_wheel(filename, dist_name, version, summary, requires, files):
    """files: list of (arcname, source_path)."""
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
        f"Tag: {tag}\n"
    )
    dist_info = f"{dist_name.replace('-', '_')}-{version}.dist-info"
    with zipfile.ZipFile(out / filename, "w", zipfile.ZIP_DEFLATED) as zf:
        for arcname, source in files:
            zf.write(source, arcname)
        zf.writestr(f"{dist_info}/METADATA", metadata)
        zf.writestr(f"{dist_info}/WHEEL", wheel_meta)
        zf.writestr(f"{dist_info}/RECORD", "")
    print("built", filename)


def package_files(root, package):
    return [
        (str(path.relative_to(root)), path)
        for path in sorted((root / package).rglob("*"))
        if path.is_file() and "__pycache__" not in path.parts
    ]


cffi_src = work / "src" / f"cffi-{os.environ['CFFI_VERSION']}" / "src"
make_wheel(
    f"cffi-{os.environ['CFFI_VERSION']}-{tag}.whl",
    "cffi",
    os.environ["CFFI_VERSION"],
    "Foreign Function Interface for Python calling C code (PockyVPS Android build)",
    ["pycparser"],
    package_files(cffi_src, "cffi")
    + [(f"_cffi_backend.{suffix}", work / "out" / f"_cffi_backend.{suffix}")],
)

nacl_src = work / "src" / f"pynacl-{os.environ['PYNACL_VERSION']}" / "src"
make_wheel(
    f"PyNaCl-{os.environ['PYNACL_VERSION']}-{tag}.whl",
    "PyNaCl",
    os.environ["PYNACL_VERSION"],
    "Python binding to the Networking and Cryptography library (PockyVPS Android build)",
    ["cffi>=1.4.1"],
    package_files(nacl_src, "nacl")
    + [(f"nacl/_sodium.{suffix}", work / "out" / f"_sodium.{suffix}")],
)

pycparser_root = work / "src" / f"pycparser-{os.environ['PYCPARSER_VERSION']}"
make_wheel(
    f"pycparser-{os.environ['PYCPARSER_VERSION']}-py3-none-any.whl",
    "pycparser",
    os.environ["PYCPARSER_VERSION"],
    "C parser in Python",
    [],
    package_files(pycparser_root, "pycparser"),
)
PYEOF

echo "Done:"
ls -lh "$OUT"
