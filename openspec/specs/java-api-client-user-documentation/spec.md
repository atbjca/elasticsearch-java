# java-api-client-user-documentation Specification

## Purpose
TBD - created by archiving change establish-java-api-client-maintenance-baseline. Update Purpose after archive.
## Requirements
### Requirement: 项目必须维护 Java API Client 组件清单
项目 SHALL 维护 `doc/COMPONENTS.md`，列出核心制品、强制运行时依赖、可选 JSON mapper、测试/构建依赖和排除产品，并记录官方 GAV、计划 NES GAV、源码区域、用途、许可证、Java 兼容性、维护状态和依赖关系。

#### Scenario: 查阅正式客户端组成
- **WHEN** 维护者或下游用户查看组件清单
- **THEN** 文档 MUST 展示 `elasticsearch-java` 对 Low Level REST Client、JSON-P、Parsson 和 jsr305 的正式依赖

#### Scenario: 查阅 Jackson 或 JSON-B
- **WHEN** 用户选择 JSON mapper
- **THEN** 文档 MUST 说明 mapper 是否进入默认 POM、需要显式依赖的组件和对应安全责任

#### Scenario: 查阅非目标产品
- **WHEN** 用户查找 HLRC、Sniffer 或 Elasticsearch 服务端
- **THEN** 文档 MUST 指向兄弟仓库或服务端责任范围，不得暗示这些制品由本仓库发布

### Requirement: 项目必须提供快速入门
项目 SHALL 维护 `doc/QUICK_START.md`，提供当前真实可用 NES GAV（`bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`）的 Maven/Gradle 示例、Java 版本、mapper 选择、客户端初始化与关闭、依赖检查和最小安全配置，并 SHALL 将官方 `co.elastic.clients:elasticsearch-java:7.17.29` 仅保留为迁移对照。文档 MUST NOT 把计划非 SNAPSHOT RELEASE 描述为已发布。

#### Scenario: 当前用户引入 NES 客户端
- **WHEN** NES SNAPSHOT 已通过本仓库 GAV change 生成和验证
- **THEN** Quick Start MUST 使用 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，并清楚标明 SNAPSHOT 边界

#### Scenario: 用户对照官方坐标迁移
- **WHEN** 用户从官方 `elasticsearch-java` 迁移
- **THEN** Quick Start MUST 给出官方对照与排除混用提示，且 MUST NOT 要求修改 `co.elastic.clients.*` import

### Requirement: 项目必须提供用户手册
项目 SHALL 维护 `doc/USER_MANUAL.md`，说明维护范围、Java API Client 与 HLRC 的选择、兼容性、mapper、生命周期、认证、TLS、超时、连接池、异步调用、批量操作、安全注意事项、升级策略和问题排查入口。

#### Scenario: 用户比较 Java API Client 与 HLRC
- **WHEN** 用户选择客户端类型
- **THEN** 手册 MUST 解释两个客户端的 API、维护仓库、底层 Low Level REST Client 和迁移边界

#### Scenario: 用户配置连接安全
- **WHEN** 用户连接生产 Elasticsearch 集群
- **THEN** 手册 MUST 说明 HTTPS、hostname verification、凭据保管、敏感日志、资源限制和受信任 endpoint 要求

### Requirement: 项目必须记录构建和测试方法
项目 SHALL 维护 `doc/TESTING.md`，记录精确 Gradle/JDK 前置条件、无 Docker 与 Testcontainers 测试边界、静态检查、依赖树、POM/JAR 验证、覆盖率、生成代码检查、消费者验证、耗时任务和环境故障处理。

#### Scenario: 开发者准备运行构建
- **WHEN** 开发者查看测试指南
- **THEN** 文档 MUST 说明 Wrapper 当前要求 `gradle-7.5.1-bin.zip`、JDK 11 基线和本地精确包规则

#### Scenario: 开发者运行全量测试
- **WHEN** 测试会调用 `ElasticsearchTestServer`
- **THEN** 文档 MUST 说明 Docker、Elasticsearch 7.17.10 镜像、网络和资源前置条件

### Requirement: 项目必须维护需求和影响分析文档
项目 SHALL 维护 `doc/REQUIREMENTS.md` 和 `doc/IMPACT_ANALYSIS.md`，固化 OpenSpec、人工审批、TDD、覆盖率、中文注释、安全设计、跨仓库边界和变更影响分析要求。

#### Scenario: 新成员了解维护规则
- **WHEN** 维护者查看 Requirements
- **THEN** 文档 MUST 给出从探索、proposal、design、specs、tasks、审批、apply、验证到 archive 的完整流程

#### Scenario: 准备实施高风险变更
- **WHEN** change 涉及 GAV、依赖、生成代码或发布
- **THEN** Impact Analysis MUST 列出本仓库模块、兄弟仓库制品、下游 Maven/Gradle 消费者、兼容风险和回滚路径

### Requirement: 用户文档必须随行为和坐标变化同步更新
任何改变 API、依赖、版本、兼容性、默认行为、安全状态、构建方式或发布坐标的 change MUST 在同一变更中更新所有受影响用户文档和 CVE 结论。

#### Scenario: 后续实施已确认的 NES GAV
- **WHEN** 发布坐标切换为 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java`
- **THEN** COMPONENTS、QUICK_START、USER_MANUAL、TESTING、GAV mapping、Release Notes 和漏洞报告 MUST 同步更新

#### Scenario: Low Level REST Client 版本对齐
- **WHEN** 依赖从 7.17.18 变为 NES 7.17.29
- **THEN** 文档 MUST 同步实际依赖树、跨仓库版本矩阵、安全结论和消费者迁移说明

### Requirement: 构建文档必须记录 Makefile 入口与分层
`doc/TESTING.md`（及受影响的 Quick Start / User Manual）SHALL 记录 `make help` 与主要目标（含 `deploy`），并 MUST 区分 `test-unit`（无 Docker）与可能需要 Docker 的全量 `test`。文档 MUST 说明 deploy 所需 Gradle 属性名，MUST NOT 写入真实私服 URL/凭据，MUST NOT 把非 SNAPSHOT 坐标描述为已发布。

#### Scenario: 开发者查找常用命令
- **WHEN** 打开 TESTING 指南
- **THEN** 文档 MUST 给出 Makefile 入口示例（含 `make deploy`），并说明与直接 `./gradlew` 的关系

