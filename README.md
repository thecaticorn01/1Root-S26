# 1Root

**1Root** is a Samsung-focused Android rooting app that bundles two exploit paths in one UI:

- **CVE-2026-98260** (SELinux / KernelSU chain path)
- **CVE-2026-99491** (Wacom / input path)

> [!CAUTION]
> **Use at your own risk.** Rooting/exploit tools can crash, bootloop, soft-brick, wipe data, or damage your device. You are responsible for what you do with this software.

> [!WARNING]
> **No warranty / no guarantee.** Profiles are build-specific. A profile that works on one firmware may fail on another. Some profiles are **unverified** or **experimental**.

## Highlights (v2.2)

- 1Root rebrand (`com.one.root`, v2.2)
- Dual-CVE support (98260 + 99491)
- Auto-detect + manual profile picker
- Profile list grouped by family, with a separate **Tablets** folder
- Badges for NEW / build / Android / One UI / TAB / verification status
- Copy/export log from Root screen for diagnostics
- PARKED-state guidance in-app

## Requirements

- A supported Samsung device/build (exact kernel/profile match matters)
- **Shizuku** installed and running (for shell permission flow)
- **A KernelSU-family manager app** (any manager works — e.g. KernelSU, KernelSU-Next, ReSukiSU, FinaSU, BakaSU, OneSU): the selected manager's KO is extracted dynamically at run time

## Usage

1. Install the `1Root` APK.
2. Start **Shizuku** and grant permission.
3. Open **1Root** and read/accept the disclaimer.
4. Choose **Auto** profile (recommended) or pick the exact matching profile.
5. Select the exploit method (if needed) and start.
6. If root succeeds, follow the on-screen result.
7. Open **Settings → Run logs** to view/export past run logs.

### If a method fails / PARKED

- If one method fails, try the alternative method (98260 or 99491).
- If the result is **PARKED**, check your root manager app for root access before rebooting/cleaning.
- Reboot clears runtime root state (root is not persistent).

## Supported profiles (bundled)

The app includes bundled profiles for Samsung devices/builds (phones and tablets).  
**Use Auto-detect when possible.** Only use a manual profile when the kernel/build matches exactly.

### Tablets
- SM-X920 (Galaxy Tab S10 Ultra, Wi-Fi) — `6.1.162-android14-11-abX920XXSBEZK3` (98260 + 99491, unverified)
- SM-X230 (Galaxy Tab A11+, Wi-Fi) — `6.1.162-android14-11-abX230XXS8CZL2` (98260 + 99491, unverified)

### Phones (examples / bundled families)
- Galaxy S26 / S26+ / S26 Ultra (SM-S942/S947/S948 series, multiple builds)
- Galaxy S25 Ultra (SM-S938B)
- Galaxy S24 Ultra / S24 FE (SM-S928B / SM-S741U)
- Galaxy S23 (SM-S9110, **99491-only / experimental**)
- Galaxy A56 / A55 / A36 / A24 / A16 (selected builds)
- Galaxy Z Fold (SM-F971B / SM-F976B)

### Important profile notes
- **SM-S9110 (5.15.197, S23)**: 99491 profile only (experimental/unverified).
- **SM-F976B (F976BXXS5AZL5)**: 99491 reported working; 98260 reported to panic on this build (do not assume 98260 is safe there).
- Many profiles are marked **unverified** in-app. Verified means confirmed by real device evidence.

For the exact per-build list, see the in-app profile picker.

## Build (APK)

```sh
sh app/build_apk.sh
```

(Requires Android SDK/NDK and Java/Gradle environment configured for the project.)

## Safety / Legal

- Educational/research/testing use only. Do not use on devices you do not own or have explicit permission to test.
- Do not use this project for unauthorized access.
- You are responsible for compliance with local laws and for any damage caused.

## Credits

- [woshigenm](https://github.com/woshigenm) — CVE-2026-98260 / CVE-2026-99491 original PoC
- [gsmchen](https://github.com/gsmchen) — CVE-2026-99491 Samsung S25 (SM-S936U) PoC
- [jonrazta89](https://github.com/jonrazta89) — S26U port and app integration

Thank you @fahadalijaved @wr3cckl3ss @Vikramaditya015

## License

- Project license: [MIT](LICENSE) (see LICENSE)
- Third-party notices: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)

If you redistribute binaries/releases, keep license notices and satisfy upstream license obligations (including source availability requirements where applicable).
