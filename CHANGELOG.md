# Changelog

## v2.2 - 2026-12-18

### New profiles
- **SM-F971U (Galaxy Z Fold) / F971USQS5AZL7** (`6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k`, Android 16) — **98260 + 99491** (unverified).
- **SM-S936U (Galaxy S25+) / S936USQSEDZK6** (`6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k`, Android 15 / One UI 7) — **98260 + 99491** (unverified).
- **SM-S928B (Galaxy S24 Ultra) / S928BXXU6EZIF** (`6.1.162-android14-11-34343818-abS928BXXU6EZIF`, Android 14) — **98260 + 99491** (unverified).

### Fixes
- Corrected S928BXXU6EZIF 99491 profile values.

### Notes
- Version bumped to **2.2** (versionCode 38). APK: `1Root-v2.2.apk`.
- Profile support is per exact `uname -r` / build; root is not persistent across reboot.

## v2.1 - 2026-12-18

### New profiles
- **SM-S947B (Galaxy S26+) / S947BXXU7ZZLF** (`6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k`, Android 17 / One UI 9.5 Beta 3 Hotfix, PWND/PWND badge) — **98260 + 99491** (unverified).
- **SM-S926B (Galaxy S24+ Exynos) / S926BXXSJEZK1** (`6.1.162-android14-11`, Android 17 / One UI 9.0) — **98260 + 99491** (unverified).

### Verified profiles
- **98260**: `S942USQU7ZZLF`, `S947USQU7ZZLF`, `S948BXXU7ZZLF`, `S948NKSU7ZZLF` (all ZZLF), `S942BXXS7BZL3` (BZL3).
- **99491**: `S948BXXS7BZL3`, `S926BXXSJEZK1`.
- These builds now show the verified badge in the picker and auto-detect.

### Notes
- Version bumped to **2.1** (versionCode 37). APK: `1Root-v2.1.apk`.
- Log copy/export stays plain text (encryption removed in v2.0).
- OneSU is required for root management: https://github.com/jonrazta89/OneSU/releases
- Profile support is per exact `uname -r` / build; root is not persistent across reboot.

## v2.0 (1Root) - 2026-12-18

### Highlights
- **1Root rebrand**: new app identity (`com.one.root`), new name/icon/theme, version bumped to **2.0** (versionCode 36).
- **Dual-CVE support in one app**:
  - **CVE-2026-98260** (SELinux/KernelSU chain path)
  - **CVE-2026-99491** (Wacom/input path)
- **Profile picker overhaul**:
  - Auto-detect + manual profile selection
  - Profiles grouped by device
  - **Tablets moved to a separate Tablets subfolder**
  - Badges for NEW / build tag / Android / One UI / TAB / verified status
- **Safer UX flow**:
  - Disclaimer/acceptance gate with scroll-to-bottom requirement
  - Clear root result dialogs (including PARKED guidance)
  - Profile verify indicator (Matched / Warning wrong profile)
  - Copy/export log from Root screen
- **Log export/copy**: use **Copy Log** on the Root screen to share diagnostics.
- **Newly added profiles (unverified unless otherwise noted):**
  - **SM-A245F (Galaxy A24)** — `A245FXXSEGZK2` (`6.12.69-android16-6`), 98260 + 99491
  - **SM-X920 (Galaxy Tab S10 Ultra, Wi-Fi)** — `X920XXSBEZK3` (`6.1.162-android14-11`), 98260 + 99491, **TAB** badge

### Notes
- Profile support is per exact `uname -r` / build. Use Auto-detect or an exact matching profile.
- Root is not persistent; rebooting removes the runtime root state.
- Some profiles are unverified/experimental. Device behavior can vary by firmware/build.

### Safety
- Use at your own risk. Root/exploit operations can cause instability, bootloops, data loss, or device damage.
- Back up important data before testing.
