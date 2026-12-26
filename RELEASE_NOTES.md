# PockyVPS 1.2.5

Run Python scripts in the background on your Android phone. No server needed.

## What is new

- **Material 3 expressive redesign.** Bottom navigation with directional page transitions, large rounded cards, a floating pill tab bar on the script page, and a new script page with a proper code editor (line numbers, sideways scrolling for long lines, real entry file name such as `bot.py`).
- **Accent color schemes.** Ocean, Meadow, Violet, Ember and Glacier, each generated as a full Material 3 tonal scheme from its seed color, so the whole UI harmonizes like dynamic color. Theme previews in Settings.
- **Stats tab.** While a script runs, PockyVPS samples its CPU and memory and shows memory now, peak memory, average CPU, busiest time, uptime, and smooth line charts over time. Sampling can be turned off or set to 5, 15 or 30 seconds in Settings.
- **Log storage limit.** A slider in Settings (1 to 100 MB) caps log size; the oldest lines are removed automatically.
- **Backup export and import.** Export every script (code, data and environment values) into one zip and restore it later. Installed packages reinstall from the Library. Keep the backup private, it contains your tokens.
- **Package install feedback.** Install and uninstall finish with a themed snackbar, and the button itself shows progress instead of a wall of process text.
- **Hold to delete.** Deleting a script now asks for confirmation with a hold-to-delete button, so a stray tap can never remove a script.
- **Save code button** at the top of the Code tab, disabled until the code actually changes.
- **Update check.** The app checks GitHub Releases once a day when opened and shows an update card when a new version is available. Settings also has a manual check.

## Notes

- This release is signed with the project's release key. If you installed an older debug-signed build, uninstall it once before installing this version; export a backup first to keep your scripts. Future updates will install in place.
- Android 8.0 or newer, arm64-v8a and x86_64. Bundled CPython 3.14.11 with 17 offline native packs.
