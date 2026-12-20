# 1Root v2.0 Release Notes

**1Root v2.0** is a major update of the Samsung-focused root app (previously distributed as the S26U 98260 test app).

## What’s new
- **1Root rebrand** (new package/app name/icon/UI): `com.one.root`, version **2.0** (36).
- **Two exploit methods in one app**
  - **CVE-2026-98260** (primary chain / KernelSU path)
  - **CVE-2026-99491** (Wacom/input path)
- **Profile picker improvements**
  - Auto-detect recommendation + manual selection
  - Family-grouped list (same family together)
  - Separate **Tablets** subfolder
  - Badges: **NEW**, build tag, Android, One UI, **TAB**, verified/unverified
- **Log handling**
  - Copy/Export log from the Root screen for diagnostics
- **UX/safety updates**
  - Disclaimer must be read (scroll) + accept countdown
  - Clear success/failure/PARKED result messaging
  - Profile match indicator (Matched / Warning wrong profile)

## New/updated ports included
- **SM-A245F / Galaxy A24** (`A245FXXSEGZK2`, `6.12.69-android16-6-abA245FXXSEGZK2-4k`, Android 16) — 98260 + 99491 (**unverified**)
- **SM-X920 / Galaxy Tab S10 Ultra (Wi-Fi)** (`X920XXSBEZK3`, `6.1.162-android14-11-abX920XXSBEZK3`, Android 14 KMI) — 98260 + 99491 (**unverified**, tablet)

> Status note: “Unverified” means no confirmed on-device root success evidence was captured for that exact profile in this repo. Verified status only applies where explicitly marked.

## Important warnings
- Use **at your own risk**. Exploits can panic/crash/bootloop or damage data/devices.
- Root is **not persistent** after reboot.
- If a method fails, try the alternative method (and check OneSU/KernelSU state for PARKED cases as shown in-app).
- Always back up data before testing.

## Compatibility / usage (summary)
1. Install the APK.
2. Start Shizuku and grant permission.
3. Open 1Root, accept disclaimer.
4. Use **Auto** profile (recommended) or pick the exact matching build/profile.
5. Run exploit and check result/log.

## Licensing / compliance (important)
- This project’s source code is MIT-licensed (see `LICENSE`), with third-party components listed in `THIRD_PARTY_NOTICES.md`.
- Upstream credits include the original CVE-2026-98260 work and KernelSU-related projects used by the app/runtime flow.
- Bundled third-party binaries/modules (where present) remain under their upstream licenses. **Do not remove license/notice files** and ensure license compliance (including source availability obligations where applicable, e.g. GPL-licensed KernelSU components) before redistribution.
- No warranty. No affiliation with Samsung/Google/KernelSU/One UI brands.
