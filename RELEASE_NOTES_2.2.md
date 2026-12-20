# 1Root v2.2 Release Notes

**1Root v2.2** is a profile update to the Samsung-focused root app (`com.one.root`), version **2.2** (versionCode **38**).

APK: [`1Root-v2.2.apk`](https://github.com/jonrazta89/1Root-S26/releases/download/v2.2/1Root-v2.2.apk)
SHA256: `29536b7aeaa3a8926dbe71a11c52a212f11dedecfeac5479718ee51eda217658`

## What's new in v2.2

### New profiles
- **SM-F971U / Galaxy Z Fold — F971USQS5AZL7** (`6.12.58-android16-6-p3cde1d4-abogkiF971USQS5AZL7-4k`, Android 16): **98260 + 99491** (unverified).
- **SM-S936U / Galaxy S25+ — S936USQSEDZK6** (`6.6.127-android15-8-pe50fe77-abogkiS936USQSEDZK6-4k`, Android 15 / One UI 7): **98260 + 99491** (unverified).
- **SM-S928B / Galaxy S24 Ultra — S928BXXU6EZIF** (`6.1.162-android14-11-34343818-abS928BXXU6EZIF`, Android 14): **98260 + 99491** (unverified).

### Fixes
- Corrected S928BXXU6EZIF 99491 profile values.

## Important warnings
- Use **at your own risk**. Exploits can panic/crash/bootloop or damage data/devices.
- Root is **not persistent** after reboot.
- Profiles are matched per exact `uname -r` / build. Use **Auto-detect** or an exact match.
- If a method fails, try the alternative method and check OneSU/KernelSU state as shown in-app.
- Always back up data before testing.

## Compatibility / usage (summary)
1. Install the APK and Shizuku; grant Shizuku permission to 1Root.
2. Open 1Root and accept the disclaimer.
3. Use **Auto** profile (recommended) or pick the exact matching build/profile.
4. Run exploit and check the result/log; use **Copy Log** on the Root screen for diagnostics.
5. OneSU is required for root management: https://github.com/jonrazta89/OneSU/releases

## Licensing / compliance
- This project's source code is MIT-licensed (see `LICENSE`), with third-party components listed in `THIRD_PARTY_NOTICES.md`.
- Upstream credits: woshigenm, gsmchen, jonrazta89, @fahadalijaved, @wr3cckl3ss, @Vikramaditya015.
- Bundled third-party binaries/modules remain under their upstream licenses. Do not remove license/notice files.
- No warranty. No affiliation with Samsung/Google/KernelSU/One UI brands.
