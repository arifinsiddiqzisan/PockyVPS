#!/usr/bin/env python3
"""Package the official CPython Android builds into the app.

Inputs (downloaded from python.org, see runtime-dist/SHA256SUMS):
    runtime-dist/python-3.14.11-aarch64-linux-android.tar.gz
    runtime-dist/python-3.14.11-x86_64-linux-android.tar.gz

Outputs:
    app/src/main/jniLibs/<abi>/libpython3.14.so and friends
    app/src/main/assets/python/stdlib.zip        (pure-Python stdlib)
    app/src/main/assets/python/<abi>/lib-dynload.zip

The standard library and extension modules are extracted into the
PockyVPS workspace on first launch; only the interpreter libraries ship
in the native library directory, where Android allows execution.
"""

import pathlib
import shutil
import tarfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
DIST = ROOT / "runtime-dist"
JNI = ROOT / "app/src/main/jniLibs"
ASSETS = ROOT / "app/src/main/assets/python"
VERSION = "3.14.11"
ABIS = {"aarch64": "arm64-v8a", "x86_64": "x86_64"}
NATIVE_LIBS = [
    "libpython3.14.so",
    "libcrypto_python.so",
    "libssl_python.so",
    "libsqlite3_python.so",
]


def main() -> None:
    ASSETS.mkdir(parents=True, exist_ok=True)
    stdlib_zip = ASSETS / "stdlib.zip"
    stdlib_written = False

    for arch, abi in ABIS.items():
        tarball = DIST / f"python-{VERSION}-{arch}-linux-android.tar.gz"
        if not tarball.exists():
            raise SystemExit(f"missing {tarball}")
        jni_dir = JNI / abi
        jni_dir.mkdir(parents=True, exist_ok=True)
        dynload_dir = ASSETS / abi
        dynload_dir.mkdir(parents=True, exist_ok=True)

        with tarfile.open(tarball) as tar, zipfile.ZipFile(
            dynload_dir / "lib-dynload.zip", "w", zipfile.ZIP_DEFLATED
        ) as dynload_zip:
            stdlib = None
            if not stdlib_written:
                stdlib = zipfile.ZipFile(stdlib_zip, "w", zipfile.ZIP_DEFLATED)
            for member in tar.getmembers():
                name = member.name.removeprefix("./")
                if not member.isfile():
                    continue
                base = pathlib.PurePosixPath(name).name
                if name.startswith("prefix/lib/") and base in NATIVE_LIBS:
                    source = tar.extractfile(member)
                    with open(jni_dir / base, "wb") as out:
                        shutil.copyfileobj(source, out)
                elif "/lib-dynload/" in name and name.endswith(".so"):
                    source = tar.extractfile(member)
                    dynload_zip.writestr(base, source.read())
                elif stdlib is not None and name.startswith(
                    "prefix/lib/python3.14/"
                ):
                    rel = name.removeprefix("prefix/lib/python3.14/")
                    if rel.startswith("test/") or "/test/" in rel:
                        continue
                    if rel.endswith((".py", ".pyi")) or rel in (
                        "LICENSE.txt",
                    ):
                        source = tar.extractfile(member)
                        stdlib.writestr(rel, source.read())
            if stdlib is not None:
                stdlib.close()
                stdlib_written = True
        print(f"packaged {abi}")

    for path in sorted(ASSETS.rglob("*.zip")):
        print(path.relative_to(ROOT), f"{path.stat().st_size // 1024} KiB")


if __name__ == "__main__":
    main()
