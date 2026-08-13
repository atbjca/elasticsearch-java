## Why

本仓库 Java API Client 7.17.29 仍依赖官方 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18`，与兄弟仓库 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 已改造并 deploy 的 NES Rest Client（`7.17.29-nes.patch.1-SNAPSHOT`）版本与坐标不一致。现在应将底层 HTTP 客户端对齐到 NES 制品，形成可维护的跨仓库闭环，并为后续本仓库 NES GAV 铺路。

## What Changes

- 将 `java-client` 对 Low Level REST Client 的依赖从官方 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18` 替换为精确 NES 坐标 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（若 apply 时已有不可变 RELEASE，经确认后改钉）。
- 根构建 `exclusiveContent` 增加 `cn.bjca.footstone.blasticsearch.client` group（凭据仍仅来自外部 Gradle properties）。
- **日志策略（推荐 A）**：继续在 Rest Client 依赖上排除 `commons-logging:commons-logging`，保留已有 NES Spring JCL；以契约测试证明 HttpClient/JCL 在 NES Rest Client + NES JCL 下可初始化。不改为跟随兄弟仓库“保留 commons-logging”策略，除非实测失败并经用户改批。
- 增加 Rest Client 身份/唯一性与 transport 冒烟契约测试（TDD）；运行受影响的 transport/Rest Client 定向测试；容器不可用则记录未执行范围。
- 同步组件、跨仓库、漏洞、Impact、Quick Start、User Manual、Testing 文档。
- **BREAKING（依赖坐标/版本）**：下游硬编码官方 Rest Client 7.17.18 或同时引入官方与 NES Rest Client 将面临坐标切换与重复类风险；版本从 7.17.18 升到 7.17.29 线。
- 不修改业务/生成源码的 Java package（仍 `org.elasticsearch.client.*` / `co.elastic.clients.*`）；不修改兄弟仓库；不引入 HLRC/Sniffer（除非验证证明必需）；不实施本仓库 NES GAV 或 Makefile。

## Capabilities

### New Capabilities
- `java-api-client-rest-client-alignment`: 规定默认 Low Level REST Client 必须为 NES 制品，官方 Rest Client 不得进入强制闭包，并约束日志闭包、版本矩阵与验证门禁。

### Modified Capabilities
- `java-api-client-cross-repository-compatibility`: 将当前 `7.17.29 -> 7.17.18` 官方 Rest Client 事实更新为 NES Rest Client 对齐后的关系与 SNAPSHOT/RELEASE 边界。
- `java-api-client-logging-integration`: 明确对齐后仍排除标准 Commons Logging 并由 NES JCL 提供 JCL API，避免与兄弟仓库 POM 声明冲突时失去本仓库既有门禁。
- `java-api-client-vulnerability-management`: 强制闭包改为 NES Rest Client 7.17.29 线并重扫/映射，GAV 改名不得当作修复证据。

## Impact

- 构建：`java-client/build.gradle.kts`、根 `build.gradle.kts`。
- 运行时：底层 Rest Client 版本与坐标变化；可能新增传递 `slf4j-api`（兄弟仓库自有日志）；HttpComponents 仍在闭包中。
- 测试：transport/Rest Client 契约与回归；Java 8。
- 文档与 OpenSpec：跨仓库矩阵、组件与漏洞报告。
- 外部：只读消费已 deploy 的 NES Rest Client；不修改 `elasticsearch-7.17`。
- 后续独立 change：本仓库 NES GAV、Makefile、Barsson/Rest Client RELEASE 改钉。
