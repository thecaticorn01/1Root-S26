# Release notes

## v1.4.7-app — 2026-11-22

- **Tag**: `v1.4.7-app` -> `main`
- **Release**: <https://github.com/woshigenm/CVE-2026-98260/releases/tag/v1.4.7-app>
- **APK**: `CVE98260Root.apk`, 111,752 B, SHA-256
  `d246ed1f55b8c1bf9b2d88f7864cb0abd85b8d746b2d396425d56b3f44dffb79`
- **Package**: `com.rootcve.cve98260`, 1.1.4 (versionCode 7), debug key
- **Changes since v1.4.6-app**:
  - 11.0.0.117(SP4) 端到端验证：App 链路 `KSU_CHAIN_OK`，`su -c id` →
    `u:r:ksu:s0`；uid0 `ROOT_SHELL_OK`。
  - `ko-syms` 只保留精确 release 表；`ko_patch` 校验 `kernel_release` /
    `symbol_count` 表头，旧格式或错配即失败，无 major.minor.patch 回退。
  - 运行时目录统一为 `/data/local/tmp/cve98260`；`ksud`/`kernelsu.ko`
    按管理器版本与 release 缓存；日志导出 `/sdcard/cve98260.log`，
    logcat tag `CVE98260`。
  - App 构建 0 warning；部署时校验精确表；日志秒级时间戳、批量刷新、
    减少探测/部署噪声。
- **Safety**: 临时 root；成功链路可能 PARKED，重启后再运行；不写分区、
  不安装持久化。

## v1.4.6-app — 2026-11-12

- **Tag**: `v1.4.6-app` -> `main`
- **Release**: <https://github.com/woshigenm/CVE-2026-98260/releases/tag/v1.4.6-app>
- **APK**: `CVE98260Root.apk`, 107,508 B, SHA-256
  `acc9011463f50aaaa385bf5304d19851f45a41cc8cd545f9999c5c2148492351`
- **Package**: `com.rootcve.cve98260`, 1.1.4 (versionCode 7)
- **Changes since v1.4.5-app**:
  - 新增 11.0.0.117(SP4) 的 6.12.58 静态 profile。

## v1.4.5-app — 2026-11-06

- **Tag**: `v1.4.5-app` -> `main`
- **Release**: <https://github.com/woshigenm/CVE-2026-98260/releases/tag/v1.4.5-app>
- **APK**: `CVE98260Root.apk`, 107,508 B, SHA-256
  `5eef25346d30e4941fd15accbfae2ab2810eca33d7c681d06f647dccd8d3a0ab`
- **Package**: `com.rootcve.cve98260`, 1.1.4 (versionCode 7), debug key
- **Dependency lock**: [`deps.lock`](../deps.lock)；用
  [`scripts/fetch-deps.sh`](../scripts/fetch-deps.sh) 校验（只校验，不下载）
- **Validation**:
  - 6.12.58 干净启动、Shizuku 路径的 App 流程（部署 + 开始提权）：
    `KSU_CHAIN_OK`，`su -c id` 为 `u:r:ksu:s0`；两次均因某个 plant
    持僵尸而 PARKED（OK/PARKED）；
  - `build/uid0` 在 6.12.58 上通过：`uid=0(root)`、`u:r:shell:s0`、
    `ROOT_SHELL_OK`；
  - adb harness 20 轮冷启动：20/20 完成，0 次异常重启。
- **Known gaps**: `GRANT_ROOT` 回退分支未在 6.12.58 触发。
