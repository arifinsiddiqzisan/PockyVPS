# Native packs batch B: Pillow and lxml

Android wheels cross-compiled for the CPython 3.14 runtime bundled with
PockyVPS (arm64-v8a, API 26), following the cffi/PyNaCl approach in
`../build_native_packs.sh`. Build with `./build_batch_b.sh`; downloads
and build files live under `~/cache/native-batch-b`, wheels are written
to `../dist-b/`.

## Built packs

| Package | Version | Wheel | Size |
| --- | --- | --- | --- |
| Pillow | 13.0.0 | `dist-b/pillow-13.0.0-cp314-cp314-android_26_arm64_v8a.whl` | 1.6 MB |
| lxml | 6.2.1 | `dist-b/lxml-6.2.1-cp314-cp314-android_26_arm64_v8a.whl` | 2.7 MB |

SHA-256:

```
e208e23f7e6c30c349734c7caf6d3788a3e8d1eee9e712fbdca4da957bf6384e  pillow-13.0.0-cp314-cp314-android_26_arm64_v8a.whl
b850440c28ad7339b68cc3c9aaceb75021e1c04de46665ee522ba1517852c2f0  lxml-6.2.1-cp314-cp314-android_26_arm64_v8a.whl
```

## Pillow 13.0.0

Extensions built: `_imaging`, `_imagingft`, `_imagingcms`, `_webp`,
`_imagingmath`, `_imagingmorph`.

Features included:

- JPEG via libjpeg-turbo 3.1.2 (static)
- PNG and ZIP via zlib: Android system `libz.so` (Pillow decodes PNG in
  Python plus zlib, so libpng is not required)
- TrueType fonts via FreeType 2.14.1 (static; zlib support on, PNG
  bitmap font support off)
- Color management via LittleCMS 2.17 (static)
- WebP encode/decode/mux/demux via libwebp 1.6.0 (static, including
  libsharpyuv and the NDK cpufeatures helper)

Features excluded (documented, not silently broken):

- TIFF (libtiff), JPEG2000 (OpenJPEG), AVIF (libavif): not built
- libimagequant (quantize quality option): not built
- Raqm text shaping (HarfBuzz/FriBiDi): not built, so complex-script
  shaping in `ImageFont` is unavailable; basic TrueType rendering works
- XCB screen capture and Tkinter (`_imagingtk`): not applicable on
  Android, not built

`PIL.features` will report the included features correctly because the
extensions are present/absent exactly as upstream Pillow expects.

## lxml 6.2.1

Extensions built: `etree`, `objectify`, `builder`, `sax`,
`_elementpath`, compiled from the pre-generated Cython C sources in the
sdist (no host Cython needed).

- libxml2 2.14.6 static: zlib on; Python bindings, iconv, LZMA, HTTP,
  FTP, legacy APIs, programs and tests off. Note: without iconv, XML
  documents in non-UTF-8 encodings rely on libxml2's built-in UTF-8 /
  UTF-16 / ISO-8859-1 handling.
- libxslt 1.1.43 static including libexslt; crypto (libgcrypt) off, so
  EXSLT crypto functions are unavailable.

## Verification

Verified 2026-12-24 for every `.so` in both wheels:

- ELF64, `Machine: AArch64`, shared object, stripped
- `llvm-readelf -d` NEEDED is only `libpython3.14.so`, `libz.so`
  (where used), `libdl.so`, `libm.so`, `libc.so` — all native
  dependencies are statically linked, no undefined jpeg/FT/WebP/cms or
  xml/xslt symbols
- `PyInit_*` exported for all 11 extensions

Not yet verified on a real phone: `from PIL import Image` and
`from lxml import etree` inside PockyVPS still need a device test.

## Build notes

- libwebp's CMake needs `-DANDROID_NDK=<ndk>` for its cpufeatures
  helper.
- libxslt's CMake `find_package(LibXml2)` needs
  `CMAKE_FIND_ROOT_PATH_MODE_PACKAGE=BOTH` (plus library/include) or
  the Android toolchain hides the static prefix.
- Only arm64-v8a built; x86_64 would be a second pass with
  `x86_64-linux-android26-clang`.
