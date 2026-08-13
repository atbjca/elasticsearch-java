# java-api-client-nes-gav Specification

## Purpose
TBD - created by archiving change adopt-nes-java-api-client-gav. Update Purpose after archive.
## Requirements
### Requirement: 默认发布坐标必须为 NES Java API Client SNAPSHOT
本仓库默认构建与本地 publication SHALL 使用精确坐标 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`。Java package MUST 保持 `co.elastic.clients.*`。文档与验证 MUST NOT 将 `7.17.29-nes.patch.1`（非 SNAPSHOT）描述为当前已发布或默认可解析制品。

#### Scenario: 解析项目版本与 group
- **WHEN** 在未设置发布用 `VERSION` 覆盖的默认构建中读取 `group` 与 `version`
- **THEN** MUST 分别为 `cn.bjca.footstone.blasticsearch.client` 与 `7.17.29-nes.patch.1-SNAPSHOT`

#### Scenario: 生成本地 Maven publication
- **WHEN** 执行发布到 `build/repository`（或等价本地仓库任务）
- **THEN** 产物路径与 POM MUST 使用 NES `groupId`/`artifactId`/`version`，且 MUST NOT 以官方 `co.elastic.clients:elasticsearch-java` 作为本模块默认 publication 坐标

### Requirement: NES 入口不得与官方 elasticsearch-java 混用
支持的消费者 classpath MUST 只保留一套 Java API Client 入口制品。引入 NES `bjca-footstone-blasticsearch-java` 时 MUST NOT 同时依赖官方 `co.elastic.clients:elasticsearch-java` 提供相同 `co.elastic.clients.*` 实现类。

#### Scenario: 默认 runtime 入口唯一
- **WHEN** 隔离消费者只声明 NES Java API Client SNAPSHOT
- **THEN** 依赖树 MUST 包含该 NES 入口，并 MUST NOT 同时解析官方 `elasticsearch-java` 作为第二入口

### Requirement: NES 入口必须继续闭环到已对齐的底层依赖
NES Java API Client 的默认 POM/Gradle metadata SHALL 继续依赖 NES Rest Client（精确 SNAPSHOT/已批准版本）、排除标准 Commons Logging，并保留 NES JCL 与 NES Barsson，不得回退到官方 Rest Client 或官方 Parsson。

#### Scenario: 检查发布 POM 依赖
- **WHEN** 检查 NES 入口 SNAPSHOT 的生成 POM
- **THEN** MUST 声明 NES Rest Client、NES JCL、NES Barsson（及既有公共 API 依赖），MUST NOT 声明官方 `elasticsearch-rest-client` 或官方 `parsson` 为默认依赖
