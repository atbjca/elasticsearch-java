## MODIFIED Requirements

### Requirement: 项目必须提供快速入门
项目 SHALL 维护 `doc/QUICK_START.md`，提供当前真实可用 NES GAV（`bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`）的 Maven/Gradle 示例、Java 版本、mapper 选择、客户端初始化与关闭、依赖检查和最小安全配置，并 SHALL 将官方 `co.elastic.clients:elasticsearch-java:7.17.29` 仅保留为迁移对照。文档 MUST NOT 把计划非 SNAPSHOT RELEASE 描述为已发布。

#### Scenario: 当前用户引入 NES 客户端
- **WHEN** NES SNAPSHOT 已通过本仓库 GAV change 生成和验证
- **THEN** Quick Start MUST 使用 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，并清楚标明 SNAPSHOT 边界

#### Scenario: 用户对照官方坐标迁移
- **WHEN** 用户从官方 `elasticsearch-java` 迁移
- **THEN** Quick Start MUST 给出官方对照与排除混用提示，且 MUST NOT 要求修改 `co.elastic.clients.*` import
