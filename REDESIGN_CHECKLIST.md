# PockyVPS UI redesign checklist

Agreed with MD on 2026-12-26, in phases so features stay adjustable.

## Phase 1: UI redesign (this build, 1.1.0)

- [x] Material 3 expressive style after the Geckorium reference:
  large rounded cards, pill buttons, bottom navigation
- [x] Home: large title, professional status chip ("Runtime ready"),
  hero summary card, script cards with icon badge and toggle
- [x] Bottom navigation: Home, Library, Settings; the + button stays
- [x] Settings: theme preview cards (System, Light, Dark, AMOLED),
  named accent color blobs including "From wallpaper"
- [x] Settings sections grouped with room for new settings:
  Appearance, Notifications, Scripts and runtime, Storage and backup,
  Experimental, Permissions, About. New settings land in these
  sections without restructuring the screen.
- [x] No dead controls: planned settings are not shown as fake toggles
- [x] Existing features unchanged: add/import, detail tabs, logs,
  packages, env editor, notification modes, permissions

## Phase 2: new settings (next, not in 1.1.0)

- [ ] Log retention (size or days, auto clear)
- [ ] Storage usage and cache clear
- [ ] Backup/export and restore
- [ ] Restart policy default
- [ ] Wake lock with battery warning
- [ ] Crash notification toggle
- [ ] Runtime reinstall, update check

## Phase 3: experimental section

- [ ] Auto-start on boot, labeled experimental because some phone
  makers block it; lives in the Experimental section

## Update 2026-12-26 evening (1.1.0-1.2.0)
- [x] Phase 1 redesign, directional nav, fixed bottom nav outside slide
- [x] Full tonal-spot accent schemes generated from seed colors
- [x] Add-script page redesign, shared CodeEditorCard (gutter, sideways scroll, real entry file name)
- [x] Install/uninstall themed snackbar, in-button Installing spinner, no process text
- [x] Hold-to-delete confirmation
- [x] Stats tab (CPU/memory sampling every 5s, peak/average/busiest/uptime, bar charts; no response count)
- [x] Log storage limit slider (1-100 MB, default 20, auto-trim oldest half)
- [x] Backup export/import zip (code+data+env, no packages/logs)
