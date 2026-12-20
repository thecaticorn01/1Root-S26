# 1Root v2.1 Release Notes

**1Root v2.1** is a profile/verification update to the Samsung-focused root app (`com.one.root`), version **2.1** (versionCode **37**).

APK: [`1Root-v2.1.apk`](https://github.com/jonrazta89/1Root-S26/releases/download/v2.1/1Root-v2.1.apk)
SHA256: `570eadf6ad8aa38125522256935793a333aa03e6011e23bdbee78784cf7991f0`

## What's new in v2.1

### New profiles
- **SM-S947B / Galaxy S26+ — S947BXXU7ZZLF** (`6.12.69-android16-6-pef2bbf9-abogkiS947BXXU7ZZLF-4k`, Android 17 / One UI 9.5 Beta 3 Hotfix, PWND): **98260 + 99491** (unverified).
- **SM-S926B / Galaxy S24+ Exynos — S926BXXSJEZK1** (`6.1.162-android14-11`, Android 17 / One UI 9.0): **98260 + 99491** (unverified).

### Verified profiles
- **98260**: `S942USQU7ZZLF`, `S947USQU7ZZLF`, `S948BXXU7ZZLF`, `S948NKSU7ZZLF` (ZZLF), `S942BXXS7BZL3` (BZL3).
- **99491**: `S948BXXS7BZL3`, `S926BXXSJEZK1`.
- These builds now show the verified badge in the picker and auto-detect.

### Other notes
- Log copy/export remains **plain text** (encryption removed in v2.0).
- App version bumped to **2.1** (versionCode 37).

> Status note: "Unverified" means no confirmed on-device success evidence was captured for that exact build. Verified status is only shown where real-device evidence exists.

## Important warnings
- Use **at your own risk**. Exploits can panic/crash/bootloop or damage data/devices.
- Root is **not persistent** after reboot.
- Profiles are matched per exact `uname -r` / build. Use **Auto-detect** or an exact match; a wrong-profile run can fail.
- If a method fails, try the alternative method and check OneSU/KernelSU state (including PARKED cases) as shown in-app.
- Always back up data before testing.

## Compatibility / usage (summary)
1. Install the APK and Shizuku; grant Shizuku permission to 1Root.
2. Open 1Root and accept the disclaimer (scroll to bottom, wait for the countdown).
3. Use **Auto** profile (recommended) or pick the exact matching build/profile.
4. Run exploit and check the result/log; use **Copy Log** on the Root screen for diagnostics.
5. OneSU is required for root management: https://github.com/jonrazta89/OneSU/releases

## Licensing / compliance (important)
- This project's source code is MIT-licensed (see `LICENSE`), with third-party components listed in `THIRD_PARTY_NOTICES.md`.
- Upstream credits include the original CVE-2026-98260 work and KernelSU-related projects used by the app/runtime flow: woshigenm, gsmchen, jonrazta89, @fahadalijaved, @wr3cckl3ss, @Vikramaditya015.
- Bundled third-party binaries/modules (where present) remain under their upstream licenses. **Do not remove license/notice files** and ensure license compliance (including source-availability obligations where applicable, e.g. GPL-licensed KernelSU components) before redistribution.
- No warranty. No affiliation with Samsung/Google/KernelSU/One UI brands.
