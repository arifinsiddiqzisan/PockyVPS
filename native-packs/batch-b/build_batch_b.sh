#!/usr/bin/env bash
# Build Android (arm64-v8a, API 26) CPython 3.14 wheels for Pillow and
# lxml, which have no Android wheels on PyPI.
#
# Pillow features included: JPEG (libjpeg-turbo), zlib/PNG (Android
# system libz; Pillow decodes PNG in Python + zlib, no libpng needed),
# FreeType (TrueType fonts, no Raqm text shaping), LittleCMS (color
# management), WebP (libwebp + mux/demux).
# Pillow features excluded: TIFF, JPEG2000/OpenJPEG, AVIF, libimagequant,
# XCB, Tkinter (_imagingtk), Raqm/HarfBuzz/FriBiDi.
#
# lxml: libxml2 + libxslt (+ libexslt) statically linked, using the
# pre-generated Cython C sources shipped in the lxml sdist.
#
# Requirements: Android NDK (~/android-ndk), CPython 3.14 Android
# headers and libpython3.14.so from the PockyVPS tree, cmake, curl,
# python3. Downloads and build files live under ~/cache/native-batch-b.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
NDK_BIN="${NDK_BIN:-$HOME/android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin}"
PYINC="${PYINC:-$HOME/workspace/pockyvps/runtime-dist/extracted/prefix/include/python3.14}"
PYLIB_DIR="${PYLIB_DIR:-$HOME/workspace/pockyvps/app/src/main/jniLibs/arm64-v8a}"
WORK="${WORK:-$HOME/cache/native-batch-b}"
OUT="${OUT:-$SCRIPT_DIR/../dist-b}"
export TMPDIR="${TMPDIR:-$HOME/cache/tmp}"
mkdir -p "$WORK/src" "$WORK/out" "$OUT" "$TMPDIR"

CC="$NDK_BIN/aarch64-linux-android26-clang"
CXX="$NDK_BIN/aarch64-linux-android26-clang++"
export CC CXX
export AR="$NDK_BIN/llvm-ar"
export RANLIB="$NDK_BIN/llvm-ranlib"
export STRIP="$NDK_BIN/llvm-strip"
PREFIX="$WORK/prefix"
export CFLAGS="-O2 -fPIC"
export CPPFLAGS="-I$PREFIX/include"
export LDFLAGS="-L$PREFIX/lib"

PILLOW_VERSION="13.0.0"
LXML_VERSION="6.2.1"
JPEG_VERSION="3.1.2"
FREETYPE_VERSION="2.14.1"
WEBP_VERSION="1.6.0"
LCMS_VERSION="2.17"
LIBXML2_VERSION="2.14.6"
LIBXSLT_VERSION="1.1.43"
TAG="cp314-cp314-android_26_arm64_v8a"
SO_SUFFIX="cpython-314-aarch64-linux-android.so"

cd "$WORK/src"
download() {
    if [ ! -s "$2" ]; then
        echo "Downloading $2"
        curl -sL -o "$2" "$1"
    fi
}
download "https://files.pythonhosted.org/packages/ce/a4/9cc30690a394a8305e8be4c9036aa16d0dfddadd09079860b582f562496d/pillow-$PILLOW_VERSION.tar.gz" "pillow-$PILLOW_VERSION.tar.gz"
download "https://files.pythonhosted.org/packages/7c/b6/bf9f4746ced527642368ca56a9afe7f8c640fbf672c0f3d64d90f3d4a11f/lxml-$LXML_VERSION.tar.gz" "lxml-$LXML_VERSION.tar.gz"
download "https://github.com/libjpeg-turbo/libjpeg-turbo/releases/download/$JPEG_VERSION/libjpeg-turbo-$JPEG_VERSION.tar.gz" "libjpeg-turbo-$JPEG_VERSION.tar.gz"
download "https://download.savannah.gnu.org/releases/freetype/freetype-$FREETYPE_VERSION.tar.gz" "freetype-$FREETYPE_VERSION.tar.gz"
download "https://storage.googleapis.com/downloads.webmproject.org/releases/webp/libwebp-$WEBP_VERSION.tar.gz" "libwebp-$WEBP_VERSION.tar.gz"
download "https://github.com/mm2/Little-CMS/releases/download/lcms$LCMS_VERSION/lcms2-$LCMS_VERSION.tar.gz" "lcms2-$LCMS_VERSION.tar.gz"
download "https://download.gnome.org/sources/libxml2/2.14/libxml2-$LIBXML2_VERSION.tar.xz" "libxml2-$LIBXML2_VERSION.tar.xz"
download "https://download.gnome.org/sources/libxslt/1.1/libxslt-$LIBXSLT_VERSION.tar.xz" "libxslt-$LIBXSLT_VERSION.tar.xz"

for archive in pillow-$PILLOW_VERSION lxml-$LXML_VERSION \
               libjpeg-turbo-$JPEG_VERSION freetype-$FREETYPE_VERSION \
               libwebp-$WEBP_VERSION lcms2-$LCMS_VERSION; do
    if [ ! -d "$archive" ]; then
        tar --no-same-owner -xzf "$archive.tar.gz"
    fi
done
for archive in libxml2-$LIBXML2_VERSION libxslt-$LIBXSLT_VERSION; do
    if [ ! -d "$archive" ]; then
        tar --no-same-owner -xJf "$archive.tar.xz"
    fi
done

cmake_android() {
    # cmake_android <srcdir> <builddir> [extra cmake args...]
    local src="$1" build="$2"
    shift 2
    cmake -S "$src" -B "$build" \
        -DCMAKE_SYSTEM_NAME=Android \
        -DCMAKE_SYSTEM_VERSION=26 \
        -DCMAKE_ANDROID_ARCH_ABI=arm64-v8a \
        -DCMAKE_ANDROID_NDK="$HOME/android-ndk" \
        -DCMAKE_INSTALL_PREFIX="$PREFIX" \
        -DCMAKE_PREFIX_PATH="$PREFIX" \
        -DCMAKE_FIND_ROOT_PATH="$PREFIX" \
        -DCMAKE_FIND_ROOT_PATH_MODE_PACKAGE=BOTH \
        -DCMAKE_FIND_ROOT_PATH_MODE_LIBRARY=BOTH \
        -DCMAKE_FIND_ROOT_PATH_MODE_INCLUDE=BOTH \
        -DCMAKE_BUILD_TYPE=Release \
        -DBUILD_SHARED_LIBS=OFF \
        -DCMAKE_POSITION_INDEPENDENT_CODE=ON \
        "$@" > "$WORK/cmake-$(basename "$build").log" 2>&1
    cmake --build "$build" -j2 >> "$WORK/cmake-$(basename "$build").log" 2>&1
    cmake --install "$build" >> "$WORK/cmake-$(basename "$build").log" 2>&1
}

echo "Building libjpeg-turbo (static)"
if [ ! -f "$PREFIX/lib/libjpeg.a" ]; then
    cmake_android "libjpeg-turbo-$JPEG_VERSION" "$WORK/build-jpeg" \
        -DENABLE_SHARED=OFF -DENABLE_STATIC=ON -DWITH_TURBOJPEG=OFF
fi

echo "Building freetype (static, no harfbuzz/brotli/bzip2)"
if [ ! -f "$PREFIX/lib/libfreetype.a" ]; then
    cmake_android "freetype-$FREETYPE_VERSION" "$WORK/build-freetype" \
        -DFT_DISABLE_HARFBUZZ=ON -DFT_DISABLE_BROTLI=ON \
        -DFT_DISABLE_BZIP2=ON -DFT_REQUIRE_ZLIB=ON -DFT_REQUIRE_PNG=OFF
fi

echo "Building libwebp (static)"
if [ ! -f "$PREFIX/lib/libwebp.a" ]; then
    cmake_android "libwebp-$WEBP_VERSION" "$WORK/build-webp" \
        -DANDROID_NDK="$HOME/android-ndk" \
        -DWEBP_BUILD_ANIM_UTILS=OFF -DWEBP_BUILD_CWEBP=OFF \
        -DWEBP_BUILD_DWEBP=OFF -DWEBP_BUILD_GIF2WEBP=OFF \
        -DWEBP_BUILD_IMG2WEBP=OFF -DWEBP_BUILD_VWEBP=OFF \
        -DWEBP_BUILD_WEBPINFO=OFF -DWEBP_BUILD_WEBPMUX=OFF \
        -DWEBP_BUILD_EXTRAS=OFF
fi

echo "Building lcms2 (static)"
if [ ! -f "$PREFIX/lib/liblcms2.a" ]; then
    (cd "lcms2-$LCMS_VERSION" &&
        ./configure --host=aarch64-linux-android --prefix="$PREFIX" \
            --disable-shared --enable-static > "$WORK/lcms-configure.log" 2>&1 &&
        make -j2 > "$WORK/lcms-make.log" 2>&1 &&
        make install > "$WORK/lcms-install.log" 2>&1)
fi

echo "Building libxml2 (static, no python/iconv/lzma)"
if [ ! -f "$PREFIX/lib/libxml2.a" ]; then
    cmake_android "libxml2-$LIBXML2_VERSION" "$WORK/build-libxml2" \
        -DLIBXML2_WITH_PYTHON=OFF -DLIBXML2_WITH_ICONV=OFF \
        -DLIBXML2_WITH_LZMA=OFF -DLIBXML2_WITH_ZLIB=ON \
        -DLIBXML2_WITH_PROGRAMS=OFF -DLIBXML2_WITH_TESTS=OFF \
        -DLIBXML2_WITH_HTTP=OFF -DLIBXML2_WITH_FTP=OFF \
        -DLIBXML2_WITH_LEGACY=OFF
fi

echo "Building libxslt (static)"
if [ ! -f "$PREFIX/lib/libxslt.a" ]; then
    cmake_android "libxslt-$LIBXSLT_VERSION" "$WORK/build-libxslt" \
        -DLIBXSLT_WITH_PYTHON=OFF -DLIBXSLT_WITH_PROGRAMS=OFF \
        -DLIBXSLT_WITH_TESTS=OFF -DLIBXSLT_WITH_CRYPTO=OFF
fi

ls "$PREFIX/lib"

PILLOW_SRC="$WORK/src/pillow-$PILLOW_VERSION"
echo "Compiling Pillow extensions"
# _imaging: core + libImaging, JPEG + zlib enabled
IMAGING_SOURCES=$(cd "$PILLOW_SRC" && python3 - <<'PYEOF'
import ast, pathlib
tree = ast.parse(pathlib.Path("setup.py").read_text())
names = {}
for node in tree.body:
    if isinstance(node, ast.Assign) and len(node.targets) == 1:
        target = node.targets[0]
        if isinstance(target, ast.Name) and target.id in ("_IMAGING", "_LIB_IMAGING"):
            names[target.id] = ast.literal_eval(node.value)
files = ["src/_imaging.c"]
files += [f"src/{n}.c" for n in names["_IMAGING"]]
files += [f"src/libImaging/{n}.c" for n in names["_LIB_IMAGING"]]
files += ["src/libImaging/Mode.c"]
print(" ".join(files))
PYEOF
)
# shellcheck disable=SC2086
"$CC" -O2 -fPIC -shared \
    -DHAVE_LIBJPEG -DHAVE_LIBZ -DPILLOW_VERSION="\"$PILLOW_VERSION\"" \
    -I"$PYINC" -I"$PREFIX/include" -I"$PILLOW_SRC/src" \
    -I"$PILLOW_SRC/src/libImaging" \
    $(for f in $IMAGING_SOURCES; do echo "$PILLOW_SRC/$f"; done) \
    "$PREFIX/lib/libjpeg.a" \
    -L"$PYLIB_DIR" -lpython3.14 -lz -ldl -lm \
    -o "$WORK/out/_imaging.$SO_SUFFIX" 2> "$WORK/pillow-imaging.log"

"$CC" -O2 -fPIC -shared \
    -I"$PYINC" -I"$PREFIX/include" -I"$PREFIX/include/freetype2" \
    -I"$PILLOW_SRC/src" -I"$PILLOW_SRC/src/libImaging" \
    "$PILLOW_SRC/src/_imagingft.c" \
    "$PREFIX/lib/libfreetype.a" \
    -L"$PYLIB_DIR" -lpython3.14 -lz -ldl -lm \
    -o "$WORK/out/_imagingft.$SO_SUFFIX" 2> "$WORK/pillow-ft.log"

"$CC" -O2 -fPIC -shared \
    -I"$PYINC" -I"$PREFIX/include" \
    -I"$PILLOW_SRC/src" -I"$PILLOW_SRC/src/libImaging" \
    "$PILLOW_SRC/src/_imagingcms.c" \
    "$PREFIX/lib/liblcms2.a" \
    -L"$PYLIB_DIR" -lpython3.14 -ldl -lm \
    -o "$WORK/out/_imagingcms.$SO_SUFFIX" 2> "$WORK/pillow-cms.log"

"$CC" -O2 -fPIC -shared \
    -I"$PYINC" -I"$PREFIX/include" \
    -I"$PILLOW_SRC/src" -I"$PILLOW_SRC/src/libImaging" \
    "$PILLOW_SRC/src/_webp.c" \
    "$PREFIX/lib/libwebpmux.a" "$PREFIX/lib/libwebpdemux.a" \
    "$PREFIX/lib/libwebp.a" "$PREFIX/lib/libsharpyuv.a" \
    -L"$PYLIB_DIR" -lpython3.14 -ldl -lm \
    -o "$WORK/out/_webp.$SO_SUFFIX" 2> "$WORK/pillow-webp.log"

for ext in _imagingmath _imagingmorph; do
    "$CC" -O2 -fPIC -shared \
        -I"$PYINC" -I"$PILLOW_SRC/src" -I"$PILLOW_SRC/src/libImaging" \
        "$PILLOW_SRC/src/$ext.c" \
        -L"$PYLIB_DIR" -lpython3.14 -ldl -lm \
        -o "$WORK/out/$ext.$SO_SUFFIX" 2> "$WORK/pillow-$ext.log"
done

echo "Compiling lxml extensions"
LXML_SRC="$WORK/src/lxml-$LXML_VERSION"
for ext in etree objectify builder sax _elementpath; do
    "$CC" -O2 -fPIC -shared \
        -DLIBXML_STATIC -DLIBXSLT_STATIC -DLIBEXSLT_STATIC \
        -I"$PYINC" -I"$PREFIX/include" -I"$PREFIX/include/libxml2" \
        -I"$LXML_SRC/src" -I"$LXML_SRC/src/lxml" \
        -I"$LXML_SRC/src/lxml/includes" \
        "$LXML_SRC/src/lxml/$ext.c" \
        "$PREFIX/lib/libexslt.a" "$PREFIX/lib/libxslt.a" \
        "$PREFIX/lib/libxml2.a" \
        -L"$PYLIB_DIR" -lpython3.14 -lz -ldl -lm \
        -o "$WORK/out/lxml-$ext.$SO_SUFFIX" 2> "$WORK/lxml-$ext.log"
done

"$STRIP" "$WORK/out/"*."$SO_SUFFIX"

echo "Assembling wheels into $OUT"
WORK="$WORK" OUT="$OUT" TAG="$TAG" SO_SUFFIX="$SO_SUFFIX" \
PILLOW_VERSION="$PILLOW_VERSION" LXML_VERSION="$LXML_VERSION" python3 - <<'PYEOF'
import os
import pathlib
import zipfile

work = pathlib.Path(os.environ["WORK"])
out = pathlib.Path(os.environ["OUT"])
tag = os.environ["TAG"]
suffix = os.environ["SO_SUFFIX"]


def make_wheel(filename, dist_name, version, summary, requires, files):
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


def package_files(root, package, skip_suffixes=(".pyx", ".pxd", ".c", ".h")):
    return [
        (str(path.relative_to(root)), path)
        for path in sorted((root / package).rglob("*"))
        if path.is_file()
        and "__pycache__" not in path.parts
        and path.suffix not in skip_suffixes
    ]


pillow_src = work / "src" / f"pillow-{os.environ['PILLOW_VERSION']}" / "src"
pillow_files = package_files(pillow_src, "PIL")
for ext in ("_imaging", "_imagingft", "_imagingcms", "_webp",
            "_imagingmath", "_imagingmorph"):
    pillow_files.append(
        (f"PIL/{ext}.{suffix}", work / "out" / f"{ext}.{suffix}")
    )
make_wheel(
    f"pillow-{os.environ['PILLOW_VERSION']}-{tag}.whl",
    "pillow",
    os.environ["PILLOW_VERSION"],
    "Python Imaging Library (PockyVPS Android build: JPEG, PNG/zlib, "
    "FreeType, LittleCMS, WebP; no TIFF/JPEG2000/AVIF/Raqm)",
    [],
    pillow_files,
)

lxml_src = work / "src" / f"lxml-{os.environ['LXML_VERSION']}" / "src"
lxml_files = package_files(lxml_src, "lxml")
# includes/ holds Cython headers only; drop it from the wheel.
lxml_files = [f for f in lxml_files if not f[0].startswith("lxml/includes/")]
for ext in ("etree", "objectify", "builder", "sax", "_elementpath"):
    lxml_files.append(
        (f"lxml/{ext}.{suffix}", work / "out" / f"lxml-{ext}.{suffix}")
    )
make_wheel(
    f"lxml-{os.environ['LXML_VERSION']}-{tag}.whl",
    "lxml",
    os.environ["LXML_VERSION"],
    "Powerful and Pythonic XML processing library (PockyVPS Android "
    "build, libxml2/libxslt statically linked)",
    [],
    lxml_files,
)
PYEOF

echo "Done:"
ls -lh "$OUT"
