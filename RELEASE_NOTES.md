# PockyVPS 1.3.6

Run Python scripts in the background on your Android phone, with
per-script packages, native packs, modern logs, and env/config
management. No server needed.

## New in this release

- Spotlight feature tour for new users, with Skip, Back, and a
  replay option in Settings. The tour walks through adding a
  script, the Library, appearance, and storage and backup.
- Code history: every save keeps the previous version (last 20),
  shown as a timeline with a short version ID for each entry.
  Restoring a version keeps the current code in history too, so
  you can always go back and forth. Long scripts open in a
  full-screen read-only preview before restoring.
- Floating save button in the Code tab: it appears when the code
  changes and saves with one tap.
- Restart button: saving code while a script runs replaces the
  toggle with Restart, so it is clear the script needs a restart
  to use the new code.
- Unsaved changes protection: leaving the Code tab with unsaved
  code asks whether to save, discard, or stay.
- Log filter and search: All, Errors, and Output chips plus a
  search box.
- Error line jump: log lines that name a code line are
  highlighted; tapping one opens the Code tab at that line.
- View on GitHub button in Settings.
- Clear update messages: the app now says exactly whether you
  are up to date, an update is available, or the check failed.
- Fixed the update check itself: in 1.2.5 and 1.3.5 the result
  never reached the screen, so no update was ever shown. If you
  are on one of those versions, install 1.3.6 manually from
  GitHub once; updates after that will show in the app.

## Requirements

- Android 8.0 or newer, arm64 (most phones) or x86_64.
- Native packs are arm64 only.

## Notes

- Scripts and their data are stored inside the app. Export a
  backup from Settings before uninstalling.
- If you installed an older debug-signed build, uninstall it
  once (after exporting a backup) so future updates install
  in place.
