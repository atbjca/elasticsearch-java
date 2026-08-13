# java-api-client-rest-client-alignment Specification

## Purpose
TBD - created by archiving change align-nes-rest-client. Update Purpose after archive.
## Requirements
### Requirement: 默认 Low Level REST Client 必须为 NES 制品
Java API Client SHALL 以正式依赖引入 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client` 精确版本（当前开发为 `7.17.29-nes.patch.1-SNAPSHOT`，RELEASE 须经确认），并 MUST NOT 在默认生产闭包中保留官方 `org.elasticsearch.client:elasticsearch-rest-client`。

#### Scenario: 解析仓库运行时依赖
- **WHEN** 解析 `java-client` 的 `runtimeClasspath`
- **THEN** 依赖树 MUST 包含精确 NES Rest Client，并 MUST NOT 包含官方 `elasticsearch-rest-client`

#### Scenario: 生成发布元数据
- **WHEN** 生成本地 Maven POM 与 Gradle metadata
- **THEN** 元数据 MUST 声明 NES Rest Client，且 MUST NOT 将官方 Rest Client 作为默认依赖

### Requirement: 官方与 NES Rest Client 不得同时存在
默认闭包与支持的消费者 classpath MUST 只有一个提供 `org.elasticsearch.client.RestClient` 的 JAR，且 MUST 来自 NES 坐标。

#### Scenario: 枚举 RestClient 实现类资源
- **WHEN** 枚举 `org/elasticsearch/client/RestClient.class`
- **THEN** 必须恰好一个资源，且其 JAR 路径 MUST 标识 NES `bjca-footstone-blasticsearch-rest-client`

### Requirement: 对齐后仍须排除标准 Commons Logging 并由 NES JCL 提供
本仓库在 NES Rest Client 依赖上 MUST 继续排除 `commons-logging:commons-logging`，并 MUST 保留 `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl` 作为 JCL 提供者。默认闭包 MUST NOT 因对齐而重新引入标准 Commons Logging JAR。

#### Scenario: 检查日志闭包
- **WHEN** 解析对齐后的 `runtimeClasspath`
- **THEN** MUST 存在精确 NES JCL，MUST NOT 存在 `commons-logging:commons-logging`，且 `org/apache/commons/logging/Log.class` MUST 唯一来自 NES JCL

#### Scenario: HttpClient 与 transport 初始化
- **WHEN** 加载 `RestClient` / `RestClientTransport` 相关入口
- **THEN** 初始化 MUST NOT 因缺少 JCL 而失败

### Requirement: 版本、SNAPSHOT 边界与供应链必须可审计
文档与验证 MUST 记录 NES Rest Client 精确 GAV、checksum、许可证、Java 8 兼容，以及 SNAPSHOT/RELEASE 状态。坐标或版本变化 MUST NOT 单独作为漏洞修复证据。

#### Scenario: 使用 SNAPSHOT 开发制品
- **WHEN** 当前仅能解析 `7.17.29-nes.patch.1-SNAPSHOT`
- **THEN** 交付文档 MUST 标明 SNAPSHOT 边界，并 MUST NOT 宣称对应 RELEASE 已发布
