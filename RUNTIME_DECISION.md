# PockyVPS Python runtime decision

Status: decided by the user on 2026-12-24 — PockyVPS will use its own
CPython distribution, not Chaquopy.

Important clarification: Chaquopy is not an alternative to CPython. Chaquopy
embeds CPython and packages it for Android. The real choice is between
Chaquopy's ready-made packaging model and shipping/managing our own CPython
distribution.

## Chaquopy limitations (for PockyVPS specifically)

1. **Build-time package model.** External packages are declared in the
   Gradle `pip` block and built into the app. There is no officially
   supported flow for the end user to install arbitrary packages at runtime,
   which is a core PockyVPS feature. Pure-Python wheels could be downloaded
   and unpacked by our own code, but per-script version isolation inside one
   shared interpreter (global `sys.path`, module cache) is fragile.
2. **One Python version per app build**, fixed at build time. Users cannot
   pick 3.11 for one script and 3.13 for another, and a Python upgrade means
   shipping a new APK. Python 3.12+ is 64-bit ABIs only; minSdk is 24.
3. **Native packages only where an Android wheel exists** (Chaquopy's own
   repository or PyPI Android wheels). Source distributions cannot be
   compiled on the phone, and native package versions can lag behind PyPI.
4. **In-process execution.** Python runs inside the app process by default,
   so a native crash can kill the whole app and every script, and stopping
   an infinite loop cleanly is hard. Running each script in a separate
   Android process is possible but adds IPC complexity and fights the
   library's design.
5. **No real `python` executable** for scripts to spawn: `subprocess` calls
   to `python`, `multiprocessing` spawn, `venv`, and in-script `pip` do not
   behave like they do on a VPS.
6. **APK size** grows by several MB per ABI, and APK splits/app bundles do
   not help much because of how the native components are packaged.
7. Modules load from APK assets by default, so code that relies on
   `__file__` to find resource files needs workarounds or extraction.

Not a limitation anymore: Chaquopy has been open source (MIT) since
v12.0.1, so there is no license fee.

## Own CPython distribution: benefits

1. **Process per script.** Ship the interpreter as a real executable (in the
   APK native library directory, the one place Android allows `exec()` for
   modern targetSdk) and spawn one process per script: clean start/stop/
   kill, real stdout/stderr pipes for logs, real environment variables and
   working directory, real exit codes, and crash isolation between scripts.
2. **Real per-script environments.** A genuine `site-packages` folder per
   script, runtime package installs (pure-Python and Android wheels),
   version pinning, and no cross-script module conflicts.
3. **VPS-like behavior.** `sys.executable`, `__file__`, signals, entry
   points, and console-script shims behave the way script authors expect.
4. **Official platform support.** Android has been a Tier 3 CPython
   platform since Python 3.13 (PEP 738), and the Android wheel ecosystem
   (`android_<api>_<abi>` tags, cibuildwheel) is growing, which improves
   native package availability over time.
5. **Full control** over Python version, bundled standard-library modules,
   OpenSSL/SQLite versions, APK size trimming, and security updates,
   without waiting for a third party's release cadence. Multiple Python
   versions can be bundled side by side later if size allows.

## Own CPython: costs and constraints

- We own the cross-compile (NDK), patches, and test matrix, plus building
  Android wheels for popular native packages that lack them.
- Android W^X: with targetSdk 29+, files in writable app storage cannot be
  `exec()`d, only `dlopen()`d. So downloadable interpreter binaries cannot
  simply be executed from the PockyVPS folder; interpreters must ship in
  the APK (or the app targets an old SDK like Termux does, with its own
  trade-offs). Downloaded package `.so` files can still be loaded.
- More upfront work before the first script runs.

## Recommendation

PockyVPS's core promise — user scripts, runtime package installs, a toggle
that truly stops a script, and isolation between scripts — fights
Chaquopy's build-time, in-process model. The long-term right answer is our
own CPython distribution with one process per script, starting from a
prebuilt Android CPython (official/BeeWare) for the prototype instead of
compiling from source on day one. Chaquopy remains the fallback for a fast
MVP with bundled popular packages if the prototype proves too costly.
