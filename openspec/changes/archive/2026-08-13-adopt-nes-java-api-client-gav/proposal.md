## Why

底层 NES Rest Client / Barsson / JCL 已对齐，但本仓库发布入口仍是官方 `co.elastic.clients:elasticsearch-java:7.17.29`，与兄弟仓库产品族坐标不一致，下游无法按统一 NES GAV 消费。现在应切换到已确认的开发坐标 `bjca-footstone-blasticsearch-java`，形成可安装的 SNAPSHOT 闭环。

短期**不发布 RELEASE**；本 change 只交付 `-SNAPSHOT` 开发线，不把任何非 SNAPSHOT 坐标描述为已发布或可解析。

## What Changes

- 将项目 `group` / 发布 `artifactId` / 版本策略改为：
  - `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`
- **BREAKING（分发坐标）**：默认 publication 与本地 `build/repository` 产物改用 NES GAV；下游需改 POM/Gradle 坐标，并排除同类官方 `elasticsearch-java`。
- 保持 Java package `co.elastic.clients.*` 与公共 API 不变；继续依赖已对齐的 NES Rest Client / Barsson / NES JCL（均为 SNAPSHOT 或已批准 RELEASE，按当前事实）。
- 新增 GAV 契约测试与文档（COMPONENTS / CROSS_REPOSITORY / QUICK_START / USER_MANUAL / TESTING / VULNERABILITY_REPORT / IMPACT_ANALYSIS / REQUIREMENTS，以及 GAV mapping）。
- **不**实施 Makefile；**不**发布或宣称 `7.17.29-nes.patch.1` RELEASE；**不**修改兄弟仓库；**不**改业务/生成源码语义。

## Capabilities

### New Capabilities
- `java-api-client-nes-gav`: 定义本仓库 NES 发布坐标、SNAPSHOT 版本边界、publication/metadata 与官方坐标互斥规则。

### Modified Capabilities
- `java-api-client-cross-repository-compatibility`: 将「计划 NES GAV」更新为当前开发交付事实（SNAPSHOT），并明确与 Rest Client 闭环关系。
- `java-api-client-vulnerability-management`: 入口 GAV 改为 NES 坐标后，强制闭包评估以新入口为准；坐标变化不得单独作为漏洞修复证据。
- `java-api-client-user-documentation`: 文档必须展示可解析的 NES SNAPSHOT 入口，并禁止把计划 RELEASE 写成已发布。

## Impact

- **构建/发布**：`build.gradle.kts`、`java-client/build.gradle.kts`、`config/version.txt`（或等价版本源）、Maven publication POM/metadata。
- **测试**：新增 GAV/publication 契约测试；复跑既有 Logging / Jsonp / RestClient 对齐门禁。
- **文档**：全部入口坐标与消费者示例改为 NES SNAPSHOT；保留官方 GAV 仅作迁移对照。
- **下游**：Maven/Gradle 消费者改依赖坐标；Java import 不变。
- **后续（非本 change）**：独立 Makefile；未来有需要时再开独立 RELEASE change。
