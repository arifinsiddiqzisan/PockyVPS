# PockyVPS native packs, batch A

Android wheels (arm64-v8a, API 26, CPython 3.14) cross-compiled from the
official PyPI sdists with the NDK clang, linked against the bundled
`libpython3.14.so`. Wheels are written to `../dist-a/`.

## Built packs

| Package | Version | Wheel size | Extension |
| --- | --- | --- | --- |
| MarkupSafe | 3.0.4 | 8,114 | `markupsafe/_speedups` |
| greenlet | 3.5.6 | 177,042 | `greenlet/_greenlet` (C++, static libc++) |
| regex | 2026.12.23 | 236,254 | `regex/_regex` |
| brotli | 1.2.1 | 386,303 | `_brotli` (bundled brotli C sources) |
| ujson | 6.1.0 | 62,426 | `ujson` (double-conversion, static libc++) |
| psutil | 7.2.2 | 105,970 | `psutil/_psutil_linux` |
| msgspec | 0.23.0 | 207,637 | `msgspec/_core` |

None of these has runtime dependencies beyond the standard library
(msgspec's toml/yaml extras are not included).

Notes:

- psutil: Android reports `sys.platform == "android"`, which upstream
  psutil does not treat as Linux. The wheel copy of `psutil/_common.py`
  is patched so `LINUX` is also true on Android, and the Linux C
  extension is built with `PSUTIL_LINUX`/`PSUTIL_POSIX`. Some psutil
  functions may still fail at runtime where Android restricts `/proc`
  access for other processes; that needs a device test.
- greenlet and ujson link libc++ statically, so no `libc++_shared.so`
  runtime dependency is introduced.

## Verification

Every `.so` was checked with `llvm-readelf`/`llvm-nm`: ELF64, Machine
AArch64, NEEDED exactly `libpython3.14.so`, `libdl.so`, `libm.so`,
`libc.so`, and the expected `PyInit_*` symbol exported
(`_speedups`, `_greenlet`, `_regex`, `_brotli`, `ujson`,
`_psutil_linux`, `_core`).

Not yet verified on a real phone: import and use inside PockyVPS still
needs a device test, same as the cffi/PyNaCl batch.

SHA-256:

```
eaa371066f7c5050477a58187446453c51e51f0a9decfe4c69d0987ac16bb929  MarkupSafe-3.0.4-cp314-cp314-android_26_arm64_v8a.whl
1ccc07daa7a05a5c4b2b0621e871c0704b9771365fe98ab60375484cddecbea8  brotli-1.2.1-cp314-cp314-android_26_arm64_v8a.whl
90a4cee5a773b4cc7e55c4188d69fdc1a7c0e1d8eeb6a83d6df554d975f2fd3d  greenlet-3.5.6-cp314-cp314-android_26_arm64_v8a.whl
69f9e4d758d4a0ac08307bfd66ba5ca0d395eec400c96ccd2ff3b4a7f9004fe8  msgspec-0.23.0-cp314-cp314-android_26_arm64_v8a.whl
b962387e55f3519b14d9f51f06388dd974fa1a6284c43d39297f922e14abb788  psutil-7.2.2-cp314-cp314-android_26_arm64_v8a.whl
17f2eb8b215c5dffb00a7f90369d7ae7d95a4f4205cc7dc3c1a79302a7aee5e4  regex-2026.12.23-cp314-cp314-android_26_arm64_v8a.whl
45cb044035761d38b9a3021adfb100a2e85d0ce0a77363c9c88d46ef984659f5  ujson-6.1.0-cp314-cp314-android_26_arm64_v8a.whl
```

## Rebuild

```sh
python3 build_batch_a.py            # all packages
python3 build_batch_a.py psutil     # one package
```

Downloads sdists from PyPI into `~/cache/native-batch-a/src` (skipped
when already present) and writes wheels to `../dist-a/`. The full
script was run end to end on 2026-12-24 and rebuilt all seven wheels.

## Not in this batch

pycryptodome was not built in this run: its source tree was flagged by
an execution-risk check during inspection, so it was left untouched
pending explicit confirmation to process it.
