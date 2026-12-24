#!/bin/sh
# Build Rust-based native packs (batch C) for PockyVPS:
# cryptography, bcrypt, orjson, pydantic-core.
# Target: arm64-v8a, Android API 26, CPython 3.14.
#
# Prerequisites:
# - Android NDK r27d at ~/android-ndk
# - Official CPython Android tarball at
#   ~/workspace/pockyvps/runtime-dist/python-3.14.11-aarch64-linux-android.tar.gz
#   (provides headers, libpython, and OpenSSL 3.5 headers/libs whose
#   SONAMEs are libcrypto_python.so / libssl_python.so, exactly what
#   the app ships in jniLibs, so cryptography needs no separate
#   OpenSSL build)
# - Host cffi for cryptography's build script, from the first native
#   pack batch: ~/cache/native-packs-build/host-pylibs
# - curl and Python 3 with pip (network access; Java is not used)
#
# Work happens in ~/cache/native-batch-c; wheels land in
# ~/workspace/pockyvps/native-packs/dist-c.
set -eu

WORK=$HOME/cache/native-batch-c
DIST=$HOME/workspace/pockyvps/native-packs/dist-c
NDK_BIN=$HOME/android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin
mkdir -p "$WORK/wheels" "$WORK/shim" "$DIST" "$HOME/cache/tmp"

# --- Rust toolchain (minimal profile, Android target) ---
export RUSTUP_HOME=$HOME/cache/rust/rustup
export CARGO_HOME=$HOME/cache/rust/cargo
export PATH=$CARGO_HOME/bin:$PATH
export TMPDIR=$HOME/cache/tmp
if [ ! -x "$CARGO_HOME/bin/cargo" ]; then
    curl -sSf https://sh.rustup.rs -o "$WORK/rustup-init.sh"
    sh "$WORK/rustup-init.sh" -y --profile minimal \
        --default-toolchain stable --target aarch64-linux-android
fi

# --- maturin and patchelf binaries from their PyPI wheels ---
mkdir -p "$WORK/tools"
cd "$WORK/tools"
ls maturin-*.whl >/dev/null 2>&1 || python3 -m pip download --no-deps -d . maturin >/dev/null
ls patchelf-*.whl >/dev/null 2>&1 || python3 -m pip download --no-deps -d . patchelf >/dev/null
python3 - <<'PY'
import glob, zipfile
for pattern, out in [("maturin-*.whl", "maturin-wheel"),
                     ("patchelf-*.whl", "patchelf-wheel")]:
    wheel = glob.glob(pattern)[0]
    zipfile.ZipFile(wheel).extractall(out)
PY
MATURIN=$(echo "$WORK"/tools/maturin-wheel/*.data/scripts/maturin)
PATCHELF=$(echo "$WORK"/tools/patchelf-wheel/*.data/scripts/patchelf)
chmod +x "$MATURIN" "$PATCHELF"

# --- CPython Android prefix ---
if [ ! -d "$WORK/python-prefix/prefix" ]; then
    mkdir -p "$WORK/python-prefix"
    tar xzf "$HOME/workspace/pockyvps/runtime-dist/python-3.14.11-aarch64-linux-android.tar.gz" \
        -C "$WORK/python-prefix" --strip-components=1
fi
PREFIX=$WORK/python-prefix/prefix
# cryptography's cffi build script derives the include dir from
# PYO3_CROSS_LIB_DIR expecting .../lib/python3.14 layout; link
# libpython into that directory so both pyo3 and the script work.
ln -sf ../libpython3.14.so "$PREFIX/lib/python3.14/libpython3.14.so"
ln -sf ../libpython3.so "$PREFIX/lib/python3.14/libpython3.so"

# --- Cross-compile environment ---
export CC_aarch64_linux_android=$NDK_BIN/aarch64-linux-android26-clang
export CXX_aarch64_linux_android=$NDK_BIN/aarch64-linux-android26-clang++
export AR_aarch64_linux_android=$NDK_BIN/llvm-ar
export CARGO_TARGET_AARCH64_LINUX_ANDROID_LINKER=$NDK_BIN/aarch64-linux-android26-clang
export PYO3_CROSS=1
export PYO3_CROSS_LIB_DIR=$PREFIX/lib
export CARGO_BUILD_JOBS=2
export CARGO_PROFILE_RELEASE_LTO=false
export CARGO_PROFILE_RELEASE_CODEGEN_UNITS=4
export CARGO_PROFILE_RELEASE_DEBUG=0
# maturin wants a python3.14 executable; the target build-details.json
# in PYO3_CROSS_LIB_DIR supplies the real target metadata, so a shim
# to the host interpreter is enough.
ln -sf "$(command -v python3)" "$WORK/shim/python3.14"
export PATH=$WORK/shim:$PATH

# --- Download sdists from PyPI ---
cd "$WORK"
python3 - <<'PY'
import json, pathlib, urllib.request
for name in ["cryptography", "bcrypt", "orjson", "pydantic-core"]:
    data = json.load(urllib.request.urlopen(
        f"https://pypi.org/pypi/{name}/json", timeout=30))
    sdist = [f for f in data["urls"] if f["filename"].endswith(".tar.gz")][0]
    path = pathlib.Path(sdist["filename"])
    if not path.exists():
        urllib.request.urlretrieve(sdist["url"], path)
    print(path)
PY
for f in cryptography-*.tar.gz bcrypt-*.tar.gz orjson-*.tar.gz pydantic_core-*.tar.gz; do
    tar xzf "$f" 2>/dev/null || true
done

# --- orjson: fix host-arch detection in build.rs ---
# cfg!(target_arch) inside a build script describes the host, so the
# avx512 feature was wrongly enabled for aarch64. Check the target env.
python3 - <<'PY'
import glob, pathlib
path = pathlib.Path(glob.glob("orjson-*/build.rs")[0])
text = path.read_text()
old = '''    #[cfg(all(target_arch = "x86_64", not(target_os = "macos")))]
    if is_64_bit_python {
        println!("cargo:rustc-cfg=feature=\\"avx512\\"");
    }'''
new = '''    if is_64_bit_python
        && std::env::var("CARGO_CFG_TARGET_ARCH").as_deref() == Ok("x86_64")
        && std::env::var("CARGO_CFG_TARGET_OS").as_deref() != Ok("macos")
    {
        println!("cargo:rustc-cfg=feature=\\"avx512\\"");
    }'''
if old in text:
    path.write_text(text.replace(old, new))
    print("orjson build.rs patched")
PY
(cd orjson-* && "$MATURIN" build --release --target aarch64-linux-android \
    --interpreter python3.14 --out "$WORK/wheels")

# --- pydantic-core: plain maturin cross build ---
(cd pydantic_core-* && "$MATURIN" build --release --target aarch64-linux-android \
    --interpreter python3.14 --out "$WORK/wheels")

# --- bcrypt: setuptools-rust project, cargo build + manual wheel ---
(cd bcrypt-*/src/_bcrypt && PYO3_PYTHON=$WORK/shim/python3.14 \
    cargo build --release --target aarch64-linux-android)
python3 - <<'PY'
import base64, glob, hashlib, pathlib, shutil, subprocess, zipfile
work = pathlib.Path.home() / "cache/native-batch-c"
bcrypt = pathlib.Path(glob.glob(str(work / "bcrypt-*"))[0])
stage = work / "bcrypt-wheel"
if stage.exists():
    shutil.rmtree(stage)
(stage / "bcrypt").mkdir(parents=True)
for name in ["__init__.py", "__init__.pyi", "py.typed"]:
    shutil.copy(bcrypt / "src/bcrypt" / name, stage / "bcrypt" / name)
so = bcrypt / "src/_bcrypt/target/aarch64-linux-android/release/libbcrypt_rust.so"
dest = stage / "bcrypt/_bcrypt.abi3.so"
shutil.copy(so, dest)
strip = pathlib.Path.home() / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip"
subprocess.run([str(strip), str(dest)], check=True)
version = bcrypt.name.split("-", 1)[1]
distinfo = stage / f"bcrypt-{version}.dist-info"
distinfo.mkdir()
(distinfo / "METADATA").write_text(
    "Metadata-Version: 2.1\nName: bcrypt\n"
    f"Version: {version}\n"
    "Summary: Modern password hashing for your software and your servers\n"
    "License: Apache-2.0\nRequires-Python: >=3.9\n")
(distinfo / "WHEEL").write_text(
    "Wheel-Version: 1.0\nGenerator: PockyVPS native packs\n"
    "Root-Is-Purelib: false\nTag: cp39-abi3-android_26_arm64_v8a\n")
(distinfo / "top_level.txt").write_text("bcrypt\n")
out = work / f"wheels/bcrypt-{version}-cp39-abi3-android_26_arm64_v8a.whl"
records = []
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as archive:
    for path in sorted(stage.rglob("*")):
        if path.is_file():
            arc = str(path.relative_to(stage))
            data = path.read_bytes()
            archive.writestr(arc, data)
            digest = base64.urlsafe_b64encode(
                hashlib.sha256(data).digest()).rstrip(b"=").decode()
            records.append(f"{arc},sha256={digest},{len(data)}")
    records.append(f"{distinfo.name}/RECORD,,")
    archive.writestr(f"{distinfo.name}/RECORD", "\n".join(records) + "\n")
print(out)
PY

# --- cryptography: link the OpenSSL shipped with CPython ---
# PYO3_CROSS_LIB_DIR uses the .../lib/python3.14 layout here (see above).
export PYO3_CROSS_LIB_DIR=$PREFIX/lib/python3.14
export PYTHONPATH=$HOME/cache/native-packs-build/host-pylibs
export OPENSSL_DIR=$PREFIX
export OPENSSL_LIB_DIR=$PREFIX/lib
export OPENSSL_INCLUDE_DIR=$PREFIX/include
export OPENSSL_NO_VENDOR=1
(cd cryptography-* && "$MATURIN" build --release --target aarch64-linux-android \
    --interpreter python3.14 --out "$WORK/wheels")

# The abi3 build links libpython3.so; the app ships libpython3.14.so.
# Rewrite the NEEDED entry and strip, then rebuild RECORD hashes.
python3 - <<PY
import base64, glob, hashlib, pathlib, shutil, subprocess, zipfile
work = pathlib.Path.home() / "cache/native-batch-c"
wheel = pathlib.Path(glob.glob(str(work / "wheels/cryptography-*.whl"))[0])
stage = work / "cryptography-wheel"
if stage.exists():
    shutil.rmtree(stage)
stage.mkdir()
with zipfile.ZipFile(wheel) as archive:
    archive.extractall(stage)
so = stage / "cryptography/hazmat/bindings/_rust.abi3.so"
subprocess.run(["$PATCHELF", "--replace-needed", "libpython3.so",
                "libpython3.14.so", str(so)], check=True)
strip = pathlib.Path.home() / "android-ndk/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip"
subprocess.run([str(strip), str(so)], check=True)
distinfo = next(stage.glob("*.dist-info"))
records = []
for path in sorted(stage.rglob("*")):
    if path.is_file() and path.name != "RECORD":
        arc = str(path.relative_to(stage))
        data = path.read_bytes()
        digest = base64.urlsafe_b64encode(
            hashlib.sha256(data).digest()).rstrip(b"=").decode()
        records.append(f"{arc},sha256={digest},{len(data)}")
records.append(f"{distinfo.name}/RECORD,,")
(distinfo / "RECORD").write_text("\n".join(records) + "\n")
with zipfile.ZipFile(wheel, "w", zipfile.ZIP_DEFLATED) as archive:
    for path in sorted(stage.rglob("*")):
        if path.is_file():
            archive.write(path, str(path.relative_to(stage)))
print(wheel)
PY

cp "$WORK"/wheels/*.whl "$DIST"/
ls -lh "$DIST"
sha256sum "$DIST"/*.whl
