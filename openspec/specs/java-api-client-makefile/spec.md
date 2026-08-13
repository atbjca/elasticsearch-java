# java-api-client-makefile Specification

## Purpose
TBD - created by archiving change add-makefile-build-entrypoints. Update Purpose after archive.
## Requirements
### Requirement: 仓库必须提供 Makefile 稳定本地入口
项目 SHALL 在仓库根目录提供 `Makefile`，至少包含 `help`、`setup-gradle`、`clean`、`check`、`test-unit`、`test`、`build`、`install`、`publish-local`、`deploy`、`tree`、`stop`。`help` MUST 说明各目标前置条件与副作用。Makefile MUST 通过 Gradle Wrapper 调用构建，MUST NOT 写入个人机器绝对路径或私服凭据。

#### Scenario: 查看可用目标
- **WHEN** 执行 `make help`
- **THEN** 输出 MUST 列出上述主要目标及其用途/前置条件摘要

#### Scenario: 无 Docker 快速门禁
- **WHEN** 执行 `make test-unit` 或默认 `make build` 中的单元层
- **THEN** 命令 MUST 运行不依赖 Testcontainers 的定向测试集合，并 MUST NOT 把该结果描述为全量测试通过

### Requirement: Gradle 预热必须使用 Wrapper 精确分发包
`setup-gradle` SHALL 仅接受与 `gradle-wrapper.properties` 一致的 `gradle-7.5.1-bin.zip`，并 MUST 校验批准的 SHA-256。缺失或不匹配时 MUST 失败并提示精确文件名，MUST NOT 静默改用其他版本。

#### Scenario: 本地存在精确 ZIP
- **WHEN** 约定目录或 `LOCAL_GRADLE_DIR` 中存在校验通过的 `gradle-7.5.1-bin.zip`
- **THEN** `make setup-gradle` MUST 能预热 Wrapper 缓存且不修改仓库跟踪文件中的个人路径

#### Scenario: 仅有错误版本
- **WHEN** 目录只有其他 Gradle 版本或损坏 ZIP
- **THEN** 预热 MUST 失败并报告精确缺失/不匹配原因

### Requirement: make deploy 必须是唯一远端写入入口且使用 Gradle 属性
`make deploy` SHALL 调用根任务 `nesJavaClientDeploy`（即 `publishMavenPublicationToNesRepository`），MUST NOT 被 `build`、`test-unit`、`install` 或 `publish-local` 隐式依赖。仓库 URL/凭据 MUST 仅从 Gradle 属性解析：优先 `nesNexusUrl` / `nesNexusUsername` / `nesNexusPassword`，否则 SNAPSHOT 使用 `nexusSnapshotUrl`、非 SNAPSHOT 使用 `nexusReleaseUrl`，凭据回退 `nexusUsername` / `nexusPassword`。仓库跟踪文件与构建日志 MUST NOT 包含真实 URL/凭据值。

#### Scenario: 本机已配置私服属性
- **WHEN** 用户执行 `make deploy` 且 `~/.gradle/gradle.properties` 已提供上述 URL 与凭据
- **THEN** 构建 MUST 将 NES Java API Client publication 上传到对应 Nexus 仓库

#### Scenario: 缺少 Nexus URL
- **WHEN** 未配置 `nesNexusUrl` 与对应的 snapshot/release URL
- **THEN** deploy MUST 在上传前失败并提示所需属性名
