## Context

当前仓库位于官方 `elasticsearch-java` `v7.17.29` 基线，维护分支为 `7.17.x-bjca-patch`。仓库只包含 Java API Client，一个正式发布子项目 `java-client`，主制品为 `co.elastic.clients:elasticsearch-java:7.17.29`。大量 `co.elastic.clients.elasticsearch` 请求、响应和 endpoint 类型是生成代码，但生成器不在本仓库；`json`、`transport`、`util` 和部分 helper 代码则是可直接维护的手写代码。

正式 7.17.29 POM 当前直接依赖：

```text
co.elastic.clients:elasticsearch-java:7.17.29
├── org.elasticsearch.client:elasticsearch-rest-client:7.17.18
│   ├── Apache HttpClient 4.5.14
│   ├── HttpCore / HttpCore NIO 4.4.12
│   └── HttpAsyncClient 4.1.4
├── jakarta.json:jakarta.json-api:2.0.1
├── org.eclipse.parsson:parsson:1.0.5
└── com.google.code.findbugs:jsr305:3.0.2

消费者可选集成
├── Jackson Core / Databind 2.17.0
└── JSON-B API / Yasson
```

兄弟仓库 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 正在单独维护 HLRC、Low Level REST Client、Sniffer 及 Elasticsearch 第一方客户端闭包，并已提出 `cn.bjca.footstone.blasticsearch*` 坐标规则。本项目已确认未来目标坐标：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-java:
7.17.29-nes.patch.1
```

该决策不等于已经实施或发布。将 Low Level REST Client 从官方 7.17.18 切换到兄弟仓库 NES 7.17.29 会改变发布元数据和实际依赖版本，必须使用独立 change 完成 TDD、兼容和消费者验证。

项目要求所有需求和变更走完整 OpenSpec；任何源码、构建、依赖、坐标或 Makefile 修改前必须解释原因、方案、影响并获得明确批准；后端逻辑测试先行；新增核心逻辑覆盖率不低于 60%；新增注释优先中文；交付必须包含用户手册、快速入门、测试说明、Impact Analysis 和同步安全文档。

Wrapper 固定为 `gradle-7.5.1-bin.zip`，当前 properties 未声明 SHA-256。用户已在 `~/dev` 准备精确文件，其本地 SHA-256 为 `f6b8596b10cce501591e92f229816aa4046424f3b24d771751b06779d58c8ec4`，ZIP 完整性检查通过。项目至少需要 JDK 11 构建，当前 CI 使用 JDK 11，本机也具备 JDK 8、11、17 和 21。部分测试通过 Testcontainers 启动 Elasticsearch 7.17.10，不能把所有 `test` 任务视为无外部条件的单元测试。

## Goals / Non-Goals

**Goals:**

- 建立稳定、可审计的 Java API Client 维护范围和跨仓库责任边界。
- 建立 CVE 总览、单 CVE 证据文档和互斥六态模型。
- 区分正式生产闭包、消费者可选集成、测试依赖、构建依赖和服务端攻击面。
- 将审批、Impact Analysis、安全设计、TDD、覆盖率、中文注释和文档同步固化为规范。
- 建立 Gradle/JDK、生成代码、Docker 测试和分层验证基线。
- 提供组件清单、用户手册、快速入门、测试说明和跨仓库兼容说明。
- 记录已确认的未来 NES GAV，避免后续文档或实现产生不同命名。

**Non-Goals:**

- 不在本变更中修改 Java 源码、生成代码、Kotlin DSL、依赖版本、Wrapper 或发布配置。
- 不在本变更中实施 NES GAV，也不把计划 RELEASE 描述为当前已发布制品。
- 不在本变更中把 Low Level REST Client 从 7.17.18 切换到 7.17.29。
- 不在本变更中新增 Makefile 或本地 Gradle 缓存预热脚本。
- 不维护 HLRC、Sniffer、Elasticsearch 服务端发行包、Docker、RPM/DEB、集群部署或服务端运维。
- 不修改 `co.elastic.clients.*` Java package、公共 API 或 Elasticsearch 7.17 HTTP 协议行为。
- 不承诺在本基线变更中修复全部历史 CVE。

## Decisions

### D1：以正式发布制品和消费者运行时闭包定义维护范围

核心入口是 `co.elastic.clients:elasticsearch-java:7.17.29` 的正式 POM 和 Gradle metadata。正式 compile/runtime 依赖全部进入生产漏洞候选范围；compileOnly 适配和消费者可选 JSON mapper 另行分层记录；测试、构建插件和 Testcontainers 依赖不与生产漏洞合并统计。

选择该方案是因为下游实际消费发布制品，而不是仓库目录。替代方案“扫描全部源码和测试依赖后统一统计”会混淆生产风险、构建安全和测试工具风险。

### D2：客户端风险按代码执行角色判定，不按 API 名称或服务端产品名判定

Java API Client 可以构造 security、snapshot、watcher 等服务端 API 请求，但请求模型存在不代表服务端漏洞代码在客户端 JVM 执行。每个 CVE 必须记录攻击者可控输入、受影响类、实际执行 JVM、依赖路径和客户端可达性。

如果漏洞仅在 Elasticsearch 节点执行，本客户端文档应明确“客户端可构造请求”和“服务端承担漏洞”两层事实，禁止把客户端不适用结论用于服务端豁免。

### D3：总览和单 CVE 文档组成双层证据链

`doc/VULNERABILITY_REPORT.md` 提供范围、六态、统计和行动入口；`doc/CVE/CVE-*.md` 保存 CVE/CWE/CVSS、依赖路径、触发条件、执行角色、修复版本、措施、验证证据和权威来源。

每个纳入正式报告的 CVE 必须有独立文件并恰好被总览索引一次。无 CVE 编号的 GHSA 可以独立记录，但必须与 CVE 数量分开统计。

### D4：采用六种互斥正式状态

| 状态 | 判定标准 |
|---|---|
| `✅已修复` | 当前交付制品已包含完整修复，并有版本、代码或测试证据 |
| `⬜免疫` | 组件存在或可能被消费者启用，但当前版本、代码路径、运行角色或强制配置使漏洞不可触发 |
| `❌不适用` | 受影响组件不在维护闭包，或漏洞属于明确排除的产品、模块或执行角色 |
| `🔧修复中` | 已确认适用、修复方案已批准且实施已经开始 |
| `⚠️已缓解` | 已降低可利用性或影响，但根因和剩余风险仍存在 |
| `⏸️暂缓` | 已确认风险，因兼容性、补丁来源、审批或业务决策暂不完整修复 |

“待评估”只允许出现在任务清单，不得成为正式报告最终状态。

### D5：生成代码与手写代码采用不同变更证据要求

修改 `co.elastic.clients.elasticsearch` 生成代码时，design 和 Impact Analysis 必须记录上游 specification/generator 来源、为何无法直接改生成器、补丁如何重放、下一次重新生成的覆盖风险和代表性序列化测试。手写 `json`、`transport`、`util` 或 helper 代码仍遵循项目现有结构和普通 TDD 流程。

替代方案“把生成文件当普通源码长期手改”会导致未来再生成时静默丢失安全补丁。

### D6：跨仓库依赖使用明确的单向责任边界

```text
elasticsearch-java-7.17
  Java API Client / JSON mapper / transport adapter / generated API model
                         │
                         ▼
elasticsearch-7.17
  Low Level REST Client / HLRC / Sniffer / Elasticsearch 第一方客户端 JAR
                         │
                         ▼
Elasticsearch 服务端
  节点执行、服务端插件、集群部署与运行安全
```

兄弟仓库的 GAV、版本或 API 尚未完成验证前，本仓库不得把计划 SNAPSHOT/RELEASE 写成可用依赖。跨仓库升级必须验证 POM、Gradle metadata、Java 8 字节码兼容、HTTP 行为、重复类和 Maven/Gradle 隔离消费者。

### D7：已确认 GAV 作为固定设计输入，但单独实施

未来 Java API Client 使用：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-java:
7.17.29-nes.patch.N
```

开发版本追加 `-SNAPSHOT`，正式版本不包含 `-SNAPSHOT`。Java package 继续使用 `co.elastic.clients.*`，消费者原则上只修改依赖坐标。GAV 重命名不代表 CVE 已修复，也不得用来替代漏洞证据。

选择与兄弟仓库相同的 `.blasticsearch.client` 命名空间，可以表达产品族关系并形成 NES Low Level REST Client 依赖闭环。保持官方 `co.elastic.clients` 会覆盖官方身份并增加误解析风险；另设完全无关 groupId 会削弱跨仓库一致性。

### D8：后续风险主题拆分为独立 OpenSpec change

基线完成后至少拆分：

1. NES GAV 与 Low Level REST Client 7.17.29 对齐；
2. Makefile 和精确 Gradle 本地预热；
3. 首批 CVE 评估；
4. 每个依赖升级或源码 backport；
5. 正式 RELEASE 与 Nexus 发布。

进入 apply 阶段不自动取得源码、构建或发布修改权限。每个 change 开始实质修改前仍需向用户提交原因、方案、影响、风险、测试和回滚计划。

### D9：Gradle 和测试采用精确、分层且可审计的验证

Wrapper 的 `distributionUrl` 是唯一版本依据。本地包必须精确匹配 `gradle-7.5.1-bin.zip`；正式预热脚本和是否补充 `distributionSha256Sum` 由后续 Makefile change 决策。本基线只记录已验证的本地 SHA，不修改 Wrapper。

默认构建 JDK 采用与 CI 一致的 JDK 11；JDK 17 可作为补充验证；Java 8 用于字节码/消费者兼容检查而不是运行 Gradle 7.5.1。测试至少分为：无 Docker 单元测试、需要 Elasticsearch/Testcontainers 的集成测试、构建/POM 验证和隔离消费者测试。

## Risks / Trade-offs

- **正式 POM 的客户端版本 7.17.29 与 Rest Client 7.17.18 不一致** → 基线如实记录，不在文档 change 中偷偷升级；单独 change 验证 7.17.29 对齐。
- **可选 Jackson/JSON-B 未进入默认 POM，可能被漏洞扫描遗漏** → 组件和 CVE 文档分层列出“强制闭包”和“受支持可选集成”，分别统计和说明消费者责任。
- **API 名称与服务端漏洞容易造成误判** → 每个 CVE 强制记录执行 JVM、依赖路径和双层结论。
- **生成代码补丁可能被重新生成覆盖** → 对生成区域增加来源、重放和生成后回归证据门禁。
- **全量 `test` 依赖 Docker 和外部镜像** → 文档提供分层测试入口，未具备环境时不得宣称完整测试通过。
- **GAV 已确认但兄弟仓库尚未发布对应依赖** → 文档明确区分计划 GAV、SNAPSHOT 和已发布 RELEASE，避免消费者提前使用不存在的坐标。
- **总览与独立 CVE 文件可能漂移** → tasks 加入链接、唯一性、状态、统计和日期一致性校验。
- **Wrapper 未声明 SHA-256** → 当前记录本地校验值；后续 Makefile/Wrapper change 决定是否将官方校验和固化并单独审批。
- **Makefile 被当前 `.gitignore` 忽略** → 后续 Makefile change 必须显式评估并修改忽略规则，本基线不越权处理。

## Migration Plan

1. 建立 OpenSpec 长期能力规范和项目需求文档。
2. 生成 Java API Client 的正式闭包、可选集成、测试/构建依赖和跨仓库边界清单。
3. 建立漏洞总览、CVE 模板和首批候选评估规则。
4. 建立 Quick Start、User Manual、Testing 和 Impact Analysis 文档。
5. 静态校验文档链接、状态、统计、范围、版本和坐标描述。
6. 经用户审核后归档该 change，作为后续实施依据。
7. 分别创建 GAV/Rest Client 对齐、Makefile、CVE 修复和发布 change。

本变更只增加 OpenSpec 和文档，回滚方式是撤销本 change 产生的文件；不涉及运行时数据、制品覆盖或外部发布。

## Open Questions

- 首批 CVE 候选以现有 SCA 报告为主，还是主动对正式闭包和可选 mapper 组合执行完整基线扫描；建议两者结合。
- Jackson 和 JSON-B 的可选集成是否由本项目承诺固定安全版本，还是只记录兼容范围并由消费者管理最终版本。
- 后续 Makefile 的默认 `test` 应排除 Docker 集成测试，还是在 Docker 可用时运行完整测试并提供独立 `test-unit`；需要结合现有测试可分离性设计。
- 是否在后续 Wrapper change 中添加 `distributionSha256Sum`；需要核对官方校验值后决定。
