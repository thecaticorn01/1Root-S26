# Third-Party Notices

The project's own code is licensed under the MIT License; see [LICENSE](LICENSE).

The Android app (`app/`) is built with Gradle and resolves its dependencies from
Maven Central and Google's Maven repository. The table lists the components that
are compiled or packaged into the APK.

| Component | Version | Source | License | Redistributed in APK | Modified | Notes |
|---|---|---|---|---|---|---|
| Shizuku client (`dev.rikka.shizuku:api`, `aidl`, `shared`, `provider`) | 13.1.5 | <https://github.com/RikkaApps/Shizuku> | Apache-2.0 | yes, compiled into `classes.dex` | no | Shizuku client API, AIDL interfaces, shared constants and provider |
| JetBrains Compose Multiplatform | 1.12.0 | <https://github.com/JetBrains/compose-multiplatform> | Apache-2.0 | yes, compiled into `classes.dex` | no | Runtime, foundation, UI, graphics and animation |
| AndroidX Core / Activity Compose | 1.19.0 / 1.13.0 | <https://developer.android.com/jetpack/androidx> | Apache-2.0 | yes, compiled into `classes.dex` | no | Activity entry point and window helpers |
| Kotlin standard library / kotlinx.coroutines | 2.4.10 / 1.10.2 | <https://github.com/JetBrains/kotlin>, <https://github.com/Kotlin/kotlinx.coroutines> | Apache-2.0 | yes, compiled into `classes.dex` | no | Language runtime and coroutines |

The Apache License, Version 2.0 that covers the components above is included in
[licenses/Apache-2.0.txt](licenses/Apache-2.0.txt).

The Android platform `android.jar` is used at build time only; its classes are
provided by the device at runtime and are not packaged. The Android SDK build
tools and NDK are used at build time only and are not redistributed.

## Upstream projects / credits

| Component / Project | Source | License / Notice | Notes |
|---|---|---|---|
| CVE-2026-98260 upstream PoC/research base | <https://github.com/woshigenm/CVE-2026-98260> | MIT (see upstream/LICENSE) | This repo is a fork/derivative with substantial modifications. |
| KernelSU (upstream) | <https://github.com/tiann/KernelSU> | GPL-3.0 (see upstream LICENSE) | KernelSU userspace/kernel components are upstream GPL-licensed; comply with upstream license terms when redistributing. |
| KernelSU (Samsung fork referenced by project docs) | <https://github.com/diabl0w/KernelSU> | See upstream LICENSE | Referenced for manager compatibility/support. |
| OneSU (UI/theme inspiration / project ecosystem reference) | <https://github.com/jonrazta89/OneSU> | See upstream LICENSE | App UI/theme adapted/inspired by OneUI-style manager visuals. |
| KernelSU-Next (module compatibility reference in project history) | <https://github.com/KernelSU-Next/KernelSU-Next> | See upstream LICENSE | Referenced in historical module compatibility work. |

## Bundled/runtime binaries (if distributed)

Some builds may include prebuilt binaries/modules/assets (for example KernelSU `.ko` modules, exploit payloads, or device-specific support binaries). These files may be subject to third-party licenses (including copyleft licenses). Before publishing a release that includes such binaries:

- Keep this notice and all upstream license files.
- Verify the exact source/version for each binary.
- Provide corresponding source and build instructions as required by the applicable license.
- Do not redistribute proprietary firmware/images or private signing keys.

If a binary's provenance/license is unknown, do not redistribute it publicly until it is verified.
