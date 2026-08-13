## Why

当前 `elasticsearch-java` 7.17.29 仓库仍是官方基线，尚未建立面向 NES 长期维护的范围定义、漏洞证据链、跨仓库依赖边界、人工审批门禁和完整交付文档。需要先建立可审计的维护基线，确保后续 GAV 改造、Low Level REST Client 对齐、CVE 评估、依赖升级、补丁 backport 和发布工作都通过完整 OpenSpec 流程实施。

## What Changes

- 明确首期维护对象为 `co.elastic.clients:elasticsearch-java:7.17.29`、其正式生产运行时依赖闭包，以及 Jackson、JSON-B 等受支持但由消费者选择的可选集成。
- 明确本仓库与 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 的责任边界：本仓库维护 Java API Client，兄弟仓库维护 Low Level REST Client、HLRC 和 Elasticsearch 第一方客户端依赖，Elasticsearch 服务端漏洞不自动视为本客户端漏洞。
- 记录当前正式 POM 仍依赖 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18`，并记录已确认的目标 NES GAV `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1`；本变更不实施坐标或依赖版本修改。
- 建立 `doc/VULNERABILITY_REPORT.md` 和 `doc/CVE/CVE-*.md` 双层漏洞证据体系，将正式状态归一化为：`✅已修复`、`⬜免疫`、`❌不适用`、`🔧修复中`、`⚠️已缓解`、`⏸️暂缓`。
- 建立 CVE 候选生成、生产闭包与可选集成分层、客户端/服务端触发角色分析、权威来源核验、状态统计和文档一致性要求。
- 建立 Impact Analysis、安全设计、人工批准、TDD、核心逻辑不低于 60% 测试覆盖率、中文注释、现有代码风格和文档同步要求。
- 建立组件清单、用户手册、快速入门、构建测试说明和跨仓库兼容说明。
- 建立 Gradle Wrapper 精确版本、本地分发包校验、JDK 选择、Docker/Testcontainers 测试边界和验证证据要求；当前 Wrapper 精确要求 `gradle-7.5.1-bin.zip`，用户已在 `~/dev` 准备该文件。
- 本变更只建立 OpenSpec 和文档基线，不修改 Java/Kotlin DSL 源码、生成代码、依赖版本、Gradle Wrapper、发布 GAV、Makefile 或发布配置。

## Capabilities

### New Capabilities

- `java-api-client-maintenance-governance`: 定义维护范围、完整 OpenSpec 流程、人工审批门禁、Impact Analysis、TDD、覆盖率、中文注释和安全设计要求。
- `java-api-client-vulnerability-management`: 定义生产闭包与可选集成的 CVE 范围、六态模型、总览报告、独立 CVE 文档、证据来源和一致性规则。
- `java-api-client-build-validation`: 定义 Gradle/JDK 环境、生成代码边界、分层测试、Docker 依赖、覆盖率和可审计验证证据。
- `java-api-client-user-documentation`: 定义组件清单、Quick Start、User Manual、Testing、跨仓库依赖关系和后续 GAV 迁移文档要求。
- `java-api-client-cross-repository-compatibility`: 定义本仓库与 `elasticsearch-7.17` 的制品责任、版本对齐、客户端/服务端安全边界和 NES 第一方依赖闭环要求。

### Modified Capabilities

无。当前仓库尚无已归档的项目能力规范。

## Impact

- **文档**：新增 `doc/REQUIREMENTS.md`、`doc/COMPONENTS.md`、`doc/IMPACT_ANALYSIS.md`、`doc/VULNERABILITY_REPORT.md`、`doc/CVE/`、`doc/QUICK_START.md`、`doc/USER_MANUAL.md`、`doc/TESTING.md` 和跨仓库兼容说明。
- **OpenSpec**：新增本 change 的 proposal、design、specs 和 tasks；归档后形成后续维护工作的长期规范。
- **当前运行时**：无变化；仍为 `co.elastic.clients:elasticsearch-java:7.17.29`，正式 POM 仍依赖 Low Level REST Client 7.17.18。
- **后续变更**：NES GAV、Low Level REST Client 7.17.29 对齐、Makefile、本地 Gradle 预热脚本、CVE 修复和发布配置必须分别创建独立 OpenSpec change 并再次取得用户批准。
- **下游用户**：本变更只提供事实、治理和使用文档，不要求立即修改依赖坐标、Java import 或运行配置。
