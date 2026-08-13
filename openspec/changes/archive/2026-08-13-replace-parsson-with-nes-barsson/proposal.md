## Why

本仓库默认 JSON-P provider 仍是官方 `org.eclipse.parsson:parsson:1.0.5`。NES 已在 `parsson-1.0.5` 仓库完成改造，并以 `cn.bjca.footstone.barsson:bjca-footstone-barsson` 发布到私服（当前可用为 `1.0.5-nes.patch.1-SNAPSHOT`，含 CVE-2026-9563 等维护修复）。现在应把强制闭包切到 NES Barsson，避免继续消费未纳入 NES 维护的官方坐标。

## What Changes

- 将 `java-client` 正式依赖从 `org.eclipse.parsson:parsson:1.0.5` 替换为精确 NES 坐标 `cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT`（若 apply 时私服已有不可变 RELEASE `1.0.5-nes.patch.1`，经确认后改用 RELEASE）。
- 保留 `jakarta.json:jakarta.json-api:2.0.1`；不引入 `bjca-footstone-barsson-media`、聚合 `jakarta-json` 或 dist，除非验证证明默认 SPI 不足。
- 根构建扩展受限依赖仓库过滤，允许解析 `cn.bjca.footstone.barsson`（仍从外部 Gradle properties 读取私服参数，不提交凭据）。
- 增加 JSON-P provider / SPI 契约测试（TDD），验证运行时加载的是 Barsson provider，且默认闭包不再包含官方 `org.eclipse.parsson:parsson`。
- 同步 `doc/COMPONENTS.md`、`VULNERABILITY_REPORT.md`、`TESTING.md`、Quick Start / User Manual 和 Impact Analysis。
- **BREAKING（依赖坐标）**：下游若硬编码官方 `org.eclipse.parsson:parsson` 或同时引入官方与 NES Barsson，可能出现重复 `org.eclipse.parsson.*` classes；正式 POM 将改为 NES GAV。
- 不修改 Java 业务/生成源码 import（继续使用 `jakarta.json.*` / SPI）；不实施 Rest Client 对齐、本仓库 NES GAV、Makefile、Security/Retry。

## Capabilities

### New Capabilities
- `java-api-client-jsonp-provider`: 规定默认 JSON-P provider 必须为 NES Barsson，官方 Parsson 不得进入强制闭包，并要求 SPI、Java 8、文档与供应链门禁。

### Modified Capabilities
- `java-api-client-vulnerability-management`: 强制闭包与漏洞报告必须反映 Barsson 替换，官方 Parsson 不再作为当前交付 provider；GAV 重命名不得当作唯一修复证据。
- `java-api-client-cross-repository-compatibility`: 记录与 `parsson-1.0.5` / Barsson 仓库的坐标关系及 SNAPSHOT/RELEASE 边界。

## Impact

- 构建：`java-client/build.gradle.kts`、根 `build.gradle.kts`（`exclusiveContent` group 过滤）。
- 运行时：默认 `JsonProvider` SPI 实现 JAR 变为 NES Barsson；package 仍为 `org.eclipse.parsson.*`。
- 测试：新增 provider 身份/唯一性测试；既有 JSON mapper 定向测试。
- 文档与 OpenSpec：组件清单、漏洞报告、跨仓库说明、用户文档。
- 外部系统：只读消费已 deploy 的 Barsson 制品；不修改 `parsson-1.0.5` 仓库。
- 后续：Rest Client 对齐仍按独立 change（推荐策略 A：继续 exclude commons-logging + NES JCL）。
