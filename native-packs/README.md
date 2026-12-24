# PockyVPS native packs

Android wheels for popular native Python packages that have no Android
wheel on PyPI, cross-compiled for the CPython 3.14 runtime bundled with
PockyVPS (arm64-v8a, API 26). The wheels ship inside the APK under
`app/src/main/assets/native-packs/`, so they install offline; the
package installer checks them before PyPI.

## Built packs

| Package | Version | Batch |
| --- | --- | --- |
| cffi | 2.1.1 | first batch |
| PyNaCl | 1.6.2 | first batch |
| pycparser | 3.12 | first batch (pure Python, cffi dependency) |
| MarkupSafe | 3.0.4 | A |
| greenlet | 3.5.6 | A |
| regex | 2026.12.23 | A |
| brotli | 1.2.1 | A |
| ujson | 6.1.0 | A |
| psutil | 7.2.2 | A |
| msgspec | 0.23.0 | A |
| pycryptodome | 4.8.0 | A |
| Pillow | 13.0.0 | B |
| lxml | 6.2.1 | B |
| cryptography | 51.0.1 | C |
| bcrypt | 5.1.0 | C |
| orjson | 3.13.0 | C |
| pydantic-core | 2.50.5 | C |

Native dependencies are statically linked (libffi, libsodium,
libjpeg-turbo, FreeType, LittleCMS, libwebp, libxml2, libxslt), so
the wheels need nothing beyond the app's own `libpython3.14.so` and
system libraries. cryptography links the OpenSSL libraries the app
already ships (`libssl_python.so`, `libcrypto_python.so`).

## Rebuild

- First batch: `build_native_packs.sh`
- Batch A: `batch-a/build_batch_a.py`, `batch-a/build_pycryptodome.py`
- Batch B: `batch-b/build_batch_b.sh`
- Batch C: `batch-c/build_batch_c.sh` (Rust)

Each batch folder has its own README with versions, feature notes,
hashes, and verification details. All wheels are verified as ELF
aarch64 with sane `NEEDED` entries and exported `PyInit_*` symbols;
on-device import testing happens on real hardware before release.

## Not needed as native packs

Some native packages ship pure-Python fallback wheels on PyPI and
install as-is (slower, but working): aiohttp, frozenlist, multidict,
yarl, propcache, simplejson.

## Future candidates

numpy and pandas (large, hard cross-compile), zstandard, uvloop,
argon2-cffi-bindings, PyYAML C extension, SQLAlchemy C extensions.
