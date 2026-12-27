<p align="center">
  <img src="assets/icon-master.png" width="120" alt="PockyVPS icon">
</p>

<h1 align="center">PockyVPS</h1>

<p align="center">
  Run Python scripts in the background on your Android phone.<br>
  A pocket VPS — no server needed.
</p>

<p align="center">
  <a href="https://github.com/arifinsiddiqzisan/PockyVPS/releases/latest">
    <img src="https://img.shields.io/github/v/release/arifinsiddiqzisan/PockyVPS?style=for-the-badge" alt="Latest release">
  </a>
  <a href="https://github.com/arifinsiddiqzisan/PockyVPS/releases">
    <img src="https://img.shields.io/github/downloads/arifinsiddiqzisan/PockyVPS/total?style=for-the-badge" alt="Downloads">
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Python-3.14-3776AB?style=for-the-badge&logo=python&logoColor=white" alt="Python 3.14">
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/arifinsiddiqzisan/PockyVPS?style=for-the-badge" alt="License">
  </a>
</p>

## Screenshots

<p align="center">
  <img src="docs/screenshots/home.png" width="220" alt="Home">
  <img src="docs/screenshots/logs.png" width="220" alt="Logs">
  <img src="docs/screenshots/packages.png" width="220" alt="Packages">
  <img src="docs/screenshots/library.png" width="220" alt="Library">
</p>

<p align="center">
  <img src="docs/screenshots/code.png" width="220" alt="Code editor">
  <img src="docs/screenshots/stats.png" width="220" alt="Stats">
  <img src="docs/screenshots/settings.png" width="220" alt="Settings">
  <img src="docs/screenshots/theme.png" width="220" alt="Theme">
</p>

<p align="center">
  <img src="docs/screenshots/history.png" width="220" alt="History">
  <img src="docs/screenshots/history_preview.png" width="220" alt="History Preview">

</p>


# PockyVPS

A pocket VPS: run and manage Python scripts in the background on your
Android phone, without renting a server.

PockyVPS keeps your scripts running and manages everything from one app:
start and stop with a toggle, per-script package environments, modern
logs, environment variables and config editing, and a package library.

## Status

Version 1.0.0. PockyVPS ships its own CPython 3.14 distribution
(official python.org Android builds) and runs every script as its own
OS process, so one script crashing or hanging cannot take the others
down, and toggling a script off really stops it. A Telegram bot running
in the background on a Redmi Note 10 Pro is the reference workload.

## Features

- Material 3 UI with a changeable color scheme (dynamic color, preset
  accents, Light / Dark / System / AMOLED) and smooth theme transitions.
- Welcome flow with permission setup: notifications, battery
  optimization exemption, and auto-start guidance.
- Bottom `+` button opens the language picker with the official Python
  logo. Python first; Rust, C, and Go are planned on the same runtime
  interface.
- Add scripts by pasting code, importing a `.py` file, a `.zip`
  project, or a GitHub repository. Entry file, `requirements.txt`, and
  `.env.example` keys are detected automatically.
- One managed folder with a subfolder per script (`src`, `packages`,
  `data`, `logs`, `cache`), so everything stays exportable and tidy.
- Script page with Overview, Logs, Packages, and Code tabs. Logs are a
  live, modern view with follow mode and automatic secret redaction,
  not a terminal wall.
- Config and environment values are managed inside the app. Variables
  your code reads (`os.getenv`, `os.environ[...]`, and hardcoded
  constants like `TOKEN = "..."`) are detected automatically and
  presented as form fields; entered secrets are moved out of the code.
- Package library with Store and Installed tabs: search and install
  from PyPI, install from a GitHub repository, upload a
  `requirements.txt`, view package descriptions, and uninstall.
  Dependencies resolve recursively, per script.
- Missing-module rescue: when a script crashes with
  `ModuleNotFoundError`, one tap installs the right package and runs
  the script again.
- Native packs: popular C-extension packages that PyPI does not ship
  Android wheels for are cross-compiled by the project and bundled in
  the APK, so they install offline. See
  [native-packs/README.md](native-packs/README.md).
- The foreground-service notification can be Detailed, Minimal, or as
  hidden as Android allows, from Settings.

See [SPEC.md](SPEC.md) for the full specification and
[RUNTIME_DECISION.md](RUNTIME_DECISION.md) for why PockyVPS ships its
own CPython instead of using Chaquopy.

## Building

Requirements: JDK 17 and Android SDK 35 (build tools 35.0.0).

```sh
./gradlew assembleDebug
```

The CPython runtime files under `app/src/main/jniLibs/` and
`app/src/main/assets/python/` are produced by
`tools/package_runtime.py` from the official python.org Android
packages (SHA-256 sums in `runtime-dist/SHA256SUMS`). Native pack
wheels live in `app/src/main/assets/native-packs/` and are built by
the scripts in `native-packs/`.

Distribution is via GitHub releases and Telegram for now.
