# java-api-client-cross-repository-compatibility Specification

## Purpose
TBD - created by archiving change establish-java-api-client-maintenance-baseline. Update Purpose after archive.
## Requirements
### Requirement: 本仓库与 Elasticsearch 兄弟仓库必须具有明确制品责任边界
本仓库 SHALL 维护 `co.elastic.clients:elasticsearch-java` Java API Client；`/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` SHALL 作为 Low Level REST Client、HLRC、Sniffer 和相关 Elasticsearch 第一方客户端 JAR 的维护来源。服务端发行物、集群部署和节点运行安全 MUST NOT 被声明为本仓库交付范围。

#### Scenario: Java API Client 需要底层 HTTP 客户端
- **WHEN** 本项目解析或发布 Low Level REST Client 依赖
- **THEN** 组件和兼容文档 MUST 指明该制品的兄弟仓库来源、版本和发布状态

#### Scenario: 用户查询 HLRC 或 Sniffer
- **WHEN** 用户在本仓库文档中查找相关制品
- **THEN** 文档 MUST 指向兄弟仓库维护范围，不得把它们列成本仓库发布产物

### Requirement: 跨仓库版本关系必须可追溯且经过验证
项目 SHALL 维护 Java API Client 与 Low Level REST Client 的版本矩阵，并 MUST 如实记录当前交付：NES `bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT` 默认依赖 NES `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`。官方 `co.elastic.clients:elasticsearch-java:7.17.29` 与 `elasticsearch-rest-client:7.17.18` 仅可作为迁移对照，不得描述为当前默认事实。

#### Scenario: 查看当前交付基线
- **WHEN** 用户查看组件、Quick Start 或测试文档
- **THEN** 文档 MUST 说明当前默认入口与底层客户端均为 NES SNAPSHOT 精确 GAV

#### Scenario: 对照历史官方基线
- **WHEN** 用户查阅迁移前关系
- **THEN** 文档 MAY 保留官方入口与 `elasticsearch-rest-client:7.17.18` 作为历史对照，但 MUST NOT 将其表述为当前默认依赖

### Requirement: NES GAV 必须与兄弟仓库形成一致产品族
本项目未来发布 GAV MUST 使用 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.N`；开发构建 MUST 使用 `-SNAPSHOT`，正式发布 MUST 经过独立 release change。Java package MUST 保持 `co.elastic.clients.*`。

#### Scenario: 创建开发版发布配置
- **WHEN** 后续 GAV change 获批并处于开发阶段
- **THEN** 当前版本 MUST 为 `7.17.29-nes.patch.1-SNAPSHOT`，不得宣称对应 RELEASE 已发布

#### Scenario: 下游迁移依赖坐标
- **WHEN** 代表性消费者从官方 GAV 切换到 NES GAV
- **THEN** Java import MUST 无需修改，并 MUST 通过 Maven 和 Gradle 隔离消费者验证

### Requirement: NES Java API Client 依赖闭环不得混入同类官方 Rest Client
当本项目完成 NES GAV 实施后，默认 POM 和 Gradle metadata SHALL 依赖兄弟仓库对应的 NES Low Level REST Client，不得同时解析提供相同 `org.elasticsearch.client.*` 类的官方和 NES 制品。

#### Scenario: 解析 NES Java API Client 默认运行时树
- **WHEN** 消费者只声明 NES `bjca-footstone-blasticsearch-java`
- **THEN** runtime tree MUST 包含 NES Low Level REST Client，并 MUST NOT 同时包含官方 `org.elasticsearch.client:elasticsearch-rest-client`

#### Scenario: 检测重复类
- **WHEN** 对消费者 classpath 执行重复类或 jar hell 检查
- **THEN** 官方和 NES Rest Client MUST NOT 同时提供相同 Java classes

### Requirement: 客户端与服务端安全结论必须分层记录
项目 MUST 区分客户端本地漏洞、底层 Rest Client 漏洞和 Elasticsearch 服务端漏洞。Java API Client 能构造某个 API 请求不得单独证明服务端漏洞适用于客户端；客户端免疫或不适用也不得证明服务端安全。

#### Scenario: 服务端 CVE 涉及 Java API Client 可用的 endpoint
- **WHEN** 漏洞实际在 Elasticsearch 节点处理请求时触发
- **THEN** CVE 文档 MUST 明确本仓库、兄弟客户端仓库和服务端三层结论及责任

#### Scenario: 底层 Rest Client CVE 适用
- **WHEN** 漏洞代码在 Low Level REST Client JVM 路径执行且进入 Java API Client runtime closure
- **THEN** 本仓库和兄弟仓库 MUST 交叉引用同一修复版本和验证证据，并同步下游影响

### Requirement: 跨仓库变更必须协调发布顺序
任何依赖兄弟仓库新 GAV 或新版本的本项目变更 MUST 在依赖制品可解析并通过验证后才能完成；本项目不得在正式 POM 中引用不存在、未验证或错误标记为 RELEASE 的兄弟仓库制品。

#### Scenario: 兄弟仓库制品尚未发布
- **WHEN** NES Low Level REST Client 仅存在 proposal 或尚未安装到本地/私服
- **THEN** 本项目 MUST 保持当前依赖并将对齐任务标记为等待外部前置条件

#### Scenario: 准备正式发布 Java API Client
- **WHEN** Java API Client RELEASE 候选依赖 NES Rest Client
- **THEN** 依赖的 Rest Client RELEASE MUST 已存在并通过远端 POM、checksum 和消费者验证，且 RELEASE POM 不得引用内部 SNAPSHOT

### Requirement: 必须记录与 Parsson/Barsson 仓库的坐标边界
本仓库 SHALL 将 `/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5` 视为 NES Barsson 制品来源，并 MUST 在跨仓库文档中记录官方 `org.eclipse.parsson:parsson` 与 NES `cn.bjca.footstone.barsson:bjca-footstone-barsson` 的映射、当前 SNAPSHOT/RELEASE 状态，以及不得同时混用两套 provider JAR。本 change MUST NOT 修改该外部仓库。

#### Scenario: 查阅跨仓库兼容说明
- **WHEN** 用户查看 JSON-P provider 来源
- **THEN** 文档 MUST 指向 Barsson 仓库/坐标，并 MUST 标明所用版本是否仍为 SNAPSHOT

#### Scenario: 查阅 Rest Client 对齐状态
- **WHEN** 用户查看 Low Level REST Client 来源
- **THEN** 文档 MUST 指向 NES Rest Client 坐标与兄弟仓库，并 MUST 标明所用版本是否仍为 SNAPSHOT

### Requirement: 跨仓库文档必须将本仓库入口记为 NES SNAPSHOT
当本仓库完成 NES GAV 切换后，跨仓库兼容文档 SHALL 将当前 Java API Client 入口记为 `bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，并 MUST 说明其依赖 NES Rest Client SNAPSHOT 闭环。官方 `co.elastic.clients:elasticsearch-java:7.17.29` 仅可保留为迁移对照。短期无 RELEASE 时 MUST NOT 宣称本仓库或 Rest Client 的非 SNAPSHOT 坐标已发布。

#### Scenario: 查阅版本矩阵
- **WHEN** 用户查看跨仓库版本关系
- **THEN** 文档 MUST 显示 NES 入口 SNAPSHOT → NES Rest Client SNAPSHOT，并标明双方均为开发制品

#### Scenario: 规划正式发布
- **WHEN** 未来需要非 SNAPSHOT 发布
- **THEN** 文档 MUST 要求独立 RELEASE change，且 RELEASE POM 不得引用内部 SNAPSHOT

