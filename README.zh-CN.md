# 1Root

[English](README.md) | 简体中文

**1Root** 是一个面向 Samsung 设备的 Android 提权/Root 应用（v2.2），在同一个应用中集成两种利用路径：

- **CVE-2026-98260**（SELinux / KernelSU 链路）
- **CVE-2026-99491**（Wacom / input 链路）

> [!CAUTION]
> **风险自负。** Root/漏洞利用可能导致崩溃、卡开机、软砖、数据丢失或设备损坏。请自行承担风险。

## v2.2 重点

- 1Root 重构（`com.one.root`，v2.2）
- 双 CVE 支持（98260 + 99491）
- 自动识别 + 手动选择 Profile
- Profile 按机型家族分组，**平板单独放在 Tablets 文件夹**
- NEW / 构建标签 / Android / One UI / TAB / 验证状态徽章
- Root 界面可复制/导出日志，用于反馈问题
- 新增端口（未验证，除非另有说明）：SM-A245F (A24)、SM-X920 (Tab S10 Ultra Wi-Fi)

## 使用方法（简要）

1. 安装 1Root APK。
2. 启动并授权 **Shizuku**。
3. 安装并使用 **任意 KernelSU 家族管理器应用**（如 KernelSU、KernelSU-Next、ReSukiSU、FinaSU、BakaSU、OneSU）：所选管理器的 KO 将在运行时动态提取
4. 打开 1Root，阅读并接受免责声明。
5. 推荐使用 **Auto** 自动匹配 profile（或手动选择与 `uname -r`/构建完全一致的 profile）。
6. 执行后按界面提示处理结果。
7. 如需反馈问题，请导出/复制日志。

## 说明

- Root **非持久化**，重启后失效。
- 如果一种方法失败，可尝试另一种方法。
- 若显示 **PARKED**，先检查你的 root 管理器应用是否已有 root，再重启/清理。
- 部分 profile 为未验证/实验性（例如 SM-S9110 仅 99491；SM-F976B 的 98260 曾报告 panic）。

## 许可证 / 致谢

- 项目许可证：[MIT](LICENSE)
- 第三方声明：[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
- 上游致谢：CVE-2026-98260 原始研究/PoC（woshigenm）及 KernelSU 相关项目（详见第三方声明）

发布包含二进制文件时，请保留许可证/声明并遵守上游许可证要求（包括必要的源码提供义务）。
