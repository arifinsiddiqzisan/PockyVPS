# Native packs batch C: Rust packages

Android wheels cross-compiled for the CPython 3.14 runtime bundled
with PockyVPS (arm64-v8a, API 26), built 2026-12-24 with Rust 1.101
stable, maturin 1.17, and NDK r27d.

## Built packs (in `../dist-c/`)

| Package | Version | Wheel | Size |
| --- | --- | --- | --- |
| cryptography | 51.0.1 | `cryptography-51.0.1-cp314-abi3-android_26_arm64_v8a.whl` | 1.7 MB |
| bcrypt | 5.1.0 | `bcrypt-5.1.0-cp39-abi3-android_26_arm64_v8a.whl` | 228 KB |
| orjson | 3.13.0 | `orjson-3.13.0-cp314-cp314-android_26_arm64_v8a.whl` | 330 KB |
| pydantic-core | 2.50.5 | `pydantic_core-2.50.5-cp314-cp314-android_26_arm64_v8a.whl` | 2.2 MB |

SHA-256:

```
1778936ded208805c49f6a3b731ac4d72ea04a50aa2f7e7f7546130e757c2fa6  bcrypt-5.1.0-cp39-abi3-android_26_arm64_v8a.whl
69478d4eee12f73a3208ad4a235cc5707cc99bfc179f2cc97d1a64b927e5f3ac  cryptography-51.0.1-cp314-abi3-android_26_arm64_v8a.whl
1abaecc594fadf2ac6c117606f96a68611e8c663344114c7f5ec15247785ec81  orjson-3.13.0-cp314-cp314-android_26_arm64_v8a.whl
ac287f95aa7950f74f1d90cd9e28d0ec67d41f0bc77b4a0c903251fc7b3ab4ff  pydantic_core-2.50.5-cp314-cp314-android_26_arm64_v8a.whl
```

## How each was built

- **orjson**: maturin cross build. One patch: `build.rs` used
  `cfg!(target_arch = "x86_64")` to enable the avx512 feature, but
  inside a build script that describes the host, so it wrongly
  enabled avx512 for aarch64. The script now checks
  `CARGO_CFG_TARGET_ARCH`.
- **pydantic-core**: plain maturin cross build, no patches.
- **bcrypt**: setuptools-rust project, so `cargo build` directly
  (abi3, `PyInit__bcrypt`), then the wheel was assembled manually
  with `bcrypt/_bcrypt.abi3.so`.
- **cryptography**: maturin cross build linking the OpenSSL 3.5.10
  that ships inside the official CPython Android package. Its
  libraries carry the SONAMEs `libcrypto_python.so` and
  `libssl_python.so`, exactly what the app already ships in jniLibs,
  so no separate static OpenSSL build was needed. Two quirks:
  `PYO3_CROSS_LIB_DIR` must use the `.../lib/python3.14` layout for
  cryptography's cffi build script to derive the include dir, and
  the abi3 link produces `NEEDED libpython3.so`, rewritten to
  `libpython3.14.so` with patchelf because that is the file the app
  ships. Host cffi (from the first native pack batch) is required
  for its build script.

Cross-compiling with maturin worked by pointing `PYO3_CROSS_LIB_DIR`
at the CPython Android prefix (which contains
`python3.14/build-details.json`) and providing a `python3.14` shim
to the host interpreter.

## Verification

For every wheel, the `.so` was extracted and checked:

- ELF 64-bit LSB shared object, ARM aarch64.
- NEEDED libraries only from what the app/system provides:
  - bcrypt, orjson: `libpython3.14.so`, `libdl.so`, `libc.so`
  - pydantic-core: `libpython3.14.so`, `libm.so`, `libdl.so`, `libc.so`
  - cryptography: `libpython3.14.so`, `libssl_python.so`,
    `libcrypto_python.so`, `libdl.so`, `libc.so`
- `PyInit__bcrypt`, `PyInit_orjson`, `PyInit__pydantic_core`, and
  `PyInit__rust` (plus submodule inits) exported.
- Every undefined `Py*`/`_Py*` symbol resolves against the bundled
  `libpython3.14.so` exports (63-174 symbols per module, none missing).

Not yet verified on a real phone: import and use inside PockyVPS
still needs a device test, for example `import orjson`,
`bcrypt.hashpw`, `from cryptography.fernet import Fernet`, and a
small pydantic model.

## Rebuild

```sh
./build_batch_c.sh
```

Installs Rust into `~/cache/rust` if missing, downloads maturin,
patchelf, and the four sdists into `~/cache/native-batch-c`, builds,
and copies wheels to `../dist-c/`. The script was assembled from the
exact commands used for this batch; a full clean-room rerun was not
done because of the shared-memory/time budget, so treat the first
rerun as a verification step.

## Integration notes

- cryptography depends on cffi (already a native pack in `../dist/`).
- pydantic-core depends on typing-extensions (pure Python, PyPI).
- Only arm64-v8a was built; x86_64 would be a second pass.
