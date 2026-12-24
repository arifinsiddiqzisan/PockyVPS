# PockyVPS — Product & Technical Specification (v0.1)

> A pocket VPS: run and manage Python scripts in the background on an Android
> phone, without renting a server. Distributed via GitHub and Telegram
> (no Google Play Store for now).

## 0. Project rules (non-negotiable)

1. **No emoji anywhere the user can see** — not in the app UI, notifications,
   empty states, logs UI, README, or release posts. Use Material icons and
   plain text instead.
2. **English only in the project** — code, comments, commit messages, docs,
   and UI strings are English. No Banglish in code or project files.
3. **Config and environment values are managed inside the app** — the user
   must never need a terminal, a file manager, or manual file editing to
   configure a script (see section 4.1).

## 1. Core idea

- The user adds scripts; PockyVPS keeps them running in the background and
  manages everything: start/stop, packages, logs, environment, restarts.
- Python first. Rust, C, and Go are planned later, so the runtime layer is
  designed as a pluggable engine from day one.
- Material 3 UI. Color scheme is changeable from Settings (dynamic color,
  preset accents, Light / Dark / System / AMOLED).

## 2. Home screen

- Summary card: running count, total RAM, longest uptime.
- One card per script: name, status dot (running / stopped / crashed),
  uptime, CPU/RAM, and a toggle switch on the right to activate/deactivate.
- Tap a card for the detail page; long-press for Restart / Clone / Export /
  Delete; swipe for quick actions.
- Filter chips: All / Running / Stopped / Crashed, plus search.
- Bottom `+` button opens a speed-dial of programming-language icons
  (Python only for now; Rust / C / Go appear here later).
- Empty state suggests templates (e.g. "Start a Telegram bot?").

## 3. Adding a script

After choosing Python: **Paste code**, **Import file/zip**, **GitHub repo**,
or **Template**. Then a setup sheet:

- Name (auto-filled), entry file auto-detected (`main.py`, `bot.py`, `app.py`)
- `requirements.txt` / `pyproject.toml` auto-detected
- Environment variables, command-line arguments
- Script type: **Service/Bot** (always running), **Scheduled** (runs on a
  schedule; the toggle means "enabled" and the card shows the next run),
  **One-time** (runs once and finishes)
- "Create & Run" performs a 10-second health check; an immediate crash shows
  the error right away instead of making the user hunt through logs.

## 4. Script detail page

Tabs: **Overview · Logs · Packages · Files · Settings**

- Overview: live CPU/RAM graph, uptime, restart count, last error in plain
  language, Start/Stop/Restart.
- Files: the script's own folder; download/share output files.
- Settings: environment variables (secrets masked), arguments, restart
  policy, auto-start on boot.

### 4.1 Config and environment variables (managed in-app)

The user can provide every config and env value from inside the app:

- **Env editor per script:** key/value rows with Add, Edit, Delete.
  Keys are validated (letters, digits, underscore; no duplicates), and each
  value can be marked **Secret**, which masks it in the UI with a
  show/hide eye toggle.
- **Auto-detection:** on import, the app scans the code for
  `os.environ[...]`, `os.getenv(...)`, and reads `.env.example` if present,
  then presents a ready-made form: "This script needs BOT_TOKEN and
  ADMIN_ID" with required fields marked. The user only fills in values.
- **Bulk paste:** paste a whole `.env` block; the app parses it and shows a
  preview before saving. Import/export `.env` files is also supported.
- **Missing-config guard:** starting a script with empty required values
  shows a clear card naming what is missing, with a button straight to the
  env editor, instead of a raw crash in the logs.
- **Config files:** `config.json` / `config.yaml` / `config.toml` / `.ini`
  files in the script folder can be opened and edited in-app with syntax
  highlighting; the app validates the format before saving and keeps the
  previous version as a backup.
- **Apply flow:** saving config while the script runs prompts
  "Restart to apply changes?" — values are never silently half-applied.
- **Global defaults:** app-level env values that every script inherits,
  with per-script overrides; the UI shows where each effective value
  comes from.
- **Safety:** secret values are stored encrypted (Android Keystore), never
  written to logs, never shown in notifications, and excluded from exports
  unless the user explicitly includes them.

## 5. Packages

- Each script gets an **isolated environment**; one script's packages can
  never break another script.
- On import, detected requirements trigger a bottom sheet:
  "5 packages found — install them?" One tap installs all.
- **Missing-module rescue:** if a script crashes with
  `ModuleNotFoundError: requests`, the log shows a card —
  "The `requests` package is missing. Install it?" — one tap installs and
  restarts the script.
- PyPI search with version, size, description, Install button, installed
  badge, update and uninstall.
- GitHub install: paste a repo URL, pick branch/tag, and the resolved commit
  is pinned so a later upstream change cannot silently break the script.
  Before installing, warn that this code will run on the phone.
- Install progress is a step checklist (Downloading → Resolving →
  Installing → Verifying), not terminal spam; raw output is under "Details".
- Compatibility badges before install: "Pure Python (supported)" /
  "No Android support", so failures are explained before they happen.
- Curated bundles later: Telegram Bot Pack, Web/API Pack, Scraping Pack.

## 6. Logs (modern, not Termux-like)

- Timeline style: each line has a small time chip; color by level
  (Info normal, Warning amber, Error as a red card).
- Filter chips (All / Info / Warning / Error), search, pause live stream,
  auto-scroll toggle, line-wrap and font-size options.
- Error cards expand to the traceback, with "Copy error" and, for missing
  packages, "Install and restart".
- Per-script log rotation (e.g. keep the last 10 MB) so one noisy script
  cannot fill the phone's storage. Export/share logs as a file.

## 7. Background reliability

- A foreground service keeps scripts alive; each script runs in its own
  process so one crash or infinite loop cannot kill the others, and toggling
  off really kills the process.
- First-run setup checklist: notification permission, battery-optimization
  exemption, and brand-specific auto-start guidance (e.g. Xiaomi/HyperOS).
- Restart policy per script: Never / On crash / Always, with exponential
  backoff and crash-loop protection (5 crashes in a minute → pause and
  notify instead of draining the battery).
- Optional auto-start on boot, per script.

### 7.1 Notification visibility (Settings → Notifications)

Many users dislike a permanent notification, so Settings offers three modes:

1. **Detailed** — "PockyVPS • 3 scripts running" with Stop All / Open actions.
2. **Minimal** (default) — silent, low-importance, collapsed by Android;
   no sound, no heads-up, minimal presence.
3. **Hidden** — as hidden as Android allows. A foreground service must
   always supply a notification to the system; the app cannot simply delete
   it while keeping foreground priority. On Android 13+, if the user denies
   or revokes the notification permission, the notice disappears from the
   notification drawer (it may still appear in Android's Task Manager /
   Active apps). The Hidden option explains this and deep-links to the
   system settings instead of pretending the notification is gone.
   On Android 12 and below, Hidden falls back to Minimal.
   Trade-off shown to the user: crash alerts also will not be visible while
   notifications are fully off.

## 8. Storage layout (one managed folder)

On first launch the app creates its own `PockyVPS` folder and stores
everything inside it — one subfolder per script, so the whole setup stays
manageable, exportable, and easy to reason about:

```
PockyVPS/
├── scripts/
│   ├── telegram-bot/
│   │   ├── script.json        # metadata: name, type, entry, policies
│   │   ├── src/               # the user's code (main.py, ...)
│   │   ├── packages/          # this script's isolated environment
│   │   ├── data/              # files the script creates at runtime
│   │   ├── logs/              # rotated log files
│   │   └── cache/
│   └── price-tracker/
│       └── ...
├── runtimes/                  # Python today; Rust/C/Go engines later
├── templates/
├── backups/
└── trash/                     # deleted scripts, restorable for a while
```

Decisions behind this layout:

- The canonical copy lives in **app-private storage**. Shared storage
  (`/sdcard/...`) is not used as the live workspace because Android's scoped
  storage, missing execute/symlink support, and other apps' access would
  break package environments and expose secrets.
- The in-app Files tab shows this exact tree, so it still feels like one
  visible, manageable folder. Any script folder can be exported as a zip.
- Optional **mirror/export** to a user-visible `Documents/PockyVPS` folder
  (via the system folder picker) for backup and manual access; the app
  remains the source of truth.
- Secrets (tokens, API keys) are **not** stored as plain text inside the
  script folder; they live in encrypted storage and are excluded from
  exports unless the user explicitly includes them.
- Deleting a script moves it to `trash/` first, so an accidental delete is
  recoverable. Uninstalling the app removes the private folder, which is
  why backup/export is a first-class feature.

## 9. Settings

- Appearance: dynamic color, accent presets, Light / Dark / System / AMOLED,
  card density, log font size.
- Notifications: Detailed / Minimal / Hidden (see 7.1), crash alerts.
- Background: battery-optimization status, auto-start guidance, wake-lock
  option per script.
- Storage: usage per script, log limits, backup/restore, export all.
- Runtimes: installed language engines and versions.

## 10. Later (v2+)

Home-screen widget and Quick Settings tile, templates library, scheduler UI,
in-app code editor with syntax highlighting, port viewer for web scripts
("localhost:8000 is live" with Open/Copy), crash push alerts, shareable
`.pocky` bundles, and the Rust / C / Go runtimes (likely starting with
prebuilt-binary import, since compiling on-device is heavy).

## 11. Tech direction

- **Kotlin + Jetpack Compose (Material 3)** — foreground service,
  notifications, and boot handling are most reliable natively, and future
  language runtimes benefit from native access.
- **Runtime engine interface** so Python is the first engine, not a
  hard-coded assumption.
- Distribution: GitHub releases + Telegram announcements. No Play Store
  constraints for now, which keeps background execution and GitHub package
  installs straightforward.

## 12. Build order

1. **Runtime prototype (go/no-go):** prove three things on a real phone —
   a script survives 24h in the background (including on Xiaomi/HyperOS),
   common packages install (`requests`, a bot library), and one script
   crashing does not affect the others.
2. **MVP:** Python only; paste/file/GitHub import; toggle start/stop;
   foreground service with the three notification modes; modern logs;
   package search + requirements auto-install + missing-module rescue;
   env variables; restart policy; boot auto-start; theming; the folder
   layout above.
3. **v2:** templates, scheduler, widget, editor, port viewer, backups polish.
