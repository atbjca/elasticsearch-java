# Elasticsearch Java 客户端跨仓库兼容说明

> 事实日期：2026-08-13  
> 相关 OpenSpec：`adopt-nes-java-api-client-gav`

## 1. 仓库职责

| 层次 | 仓库/责任方 | 维护内容 |
|---|---|---|
| Java API Client | `elasticsearch-java-7.17` | `bjca-footstone-blasticsearch-java`（package `co.elastic.clients.*`）、JSON mapper、transport adapter、生成 API 模型 |
| REST 客户端 | `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` | Low Level REST Client、HLRC、Sniffer 和必要的 Elasticsearch 第一方客户端 JAR |
| 服务端 | Elasticsearch 服务端仓库和部署团队 | 节点执行、服务端插件、发行包、集群配置和运行安全 |

## 2. 当前版本关系

当前开发 SNAPSHOT 基线是：

```text
cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
├── cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
│   └── （已排除 commons-logging:commons-logging）
├── cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
├── jakarta.json:jakarta.json-api:2.0.2
└── cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

本仓库入口与底层 Rest Client 均为 **SNAPSHOT**。官方 `co.elastic.clients:elasticsearch-java:7.17.29` 与 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18` 仅作迁移对照。短期不发布非 SNAPSHOT。

## 2.1 日志桥接与兄弟仓库门禁

本仓库已用 NES Spring JCL fork（`bjca-footstone-bpring-jcl`）替代标准 Commons Logging。未来 NES Rest Client：

1. **不得**在正式 POM 中重新引入 `commons-logging:commons-logging`；
2. 若仍声明 JCL，必须与本仓库 NES Spring JCL 策略兼容，避免官方 Spring JCL / 标准 Commons Logging / NES Spring JCL 三方同包重复类；
3. Spring Framework / Spring JCL fork 的 RELEASE 可用性是本仓库日志桥接与下游 NES Boot 集成的发布前置；
4. 官方 `org.springframework:spring-jcl` 与 NES `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl` 坐标不同但 classes 相同，官方 Spring Boot 消费者必须显式排除或替换官方制品。

本日志策略与 NES Rest Client / 入口 GAV 对齐后的闭包一并生效；Makefile 仅提供本地构建入口，不含远端 deploy。

## 2.2 JSON-P provider 与 Barsson 仓库

默认 JSON-P provider 来源为 `/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5` 发布的 NES Barsson：

```text
cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

官方 `org.eclipse.parsson:parsson` 已退出本仓库强制闭包。不得与 NES Barsson 同时引入。Java package 仍为 `org.eclipse.parsson.*`。计划 RELEASE `1.0.5-nes.patch.1` 可用前须在文档中保持 SNAPSHOT 边界。本仓库不修改该外部仓库。

## 3. 非 SNAPSHOT 计划坐标（未发布）

本仓库与兄弟 Rest Client 的计划非 SNAPSHOT：

```text
…:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1
…:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1
```

**均未发布**；短期不做 RELEASE。当前只使用对应 `-SNAPSHOT`。

## 4. 当前依赖闭环

```text
bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
└── bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
    └── Apache HttpComponents 等保持上游 GAV
```

默认 POM 和 Gradle metadata 不得同时包含：

- `org.elasticsearch.client:elasticsearch-rest-client`
- `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client`

二者提供相同 `org.elasticsearch.client.*` classes，同时存在会导致 classpath 顺序不确定和 jar hell。亦不得同时混用官方 `elasticsearch-java` 与 NES `bjca-footstone-blasticsearch-java`。

## 5. 对齐状态

兄弟仓库 NES Rest Client SNAPSHOT 与本仓库 NES 入口 SNAPSHOT 均已落地（见归档 change `align-nes-rest-client`、`adopt-nes-java-api-client-gav`）。后续若兄弟 POM 或 SNAPSHOT 内容变化，须复验闭包与契约测试。

## 6. Java 兼容性

GAV 改造不得修改：

- `co.elastic.clients.*` package；
- `org.elasticsearch.client.*` Rest Client package；
- 下游 Java import；
- Java API Client 公共方法和 builder 语义；
- Elasticsearch 7.17 HTTP 协议。

依赖坐标变化本身仍属于 breaking distribution change，因为下游必须修改 POM/Gradle，并排除同类官方制品。

## 7. 服务端安全边界

Java API Client 可以构造 snapshot、security、watcher、ingest 等服务端 API 请求，但漏洞是否适用于客户端取决于漏洞代码实际在哪里执行。

```text
客户端序列化/传输/解析漏洞 -> 本仓库或 Rest Client 兄弟仓库
服务端收到请求后执行的漏洞 -> Elasticsearch 服务端
```

每个相关 CVE 必须分别写明：

- Java API Client 是否能够构造输入；
- Low Level REST Client 是否处理漏洞数据；
- 漏洞代码在哪个 JVM/模块执行；
- 客户端、兄弟仓库和服务端各自状态。

客户端 `❌不适用` 或 `⬜免疫` 不得用于豁免 Elasticsearch 服务端扫描结果。

## 8. 发布顺序

正式发布必须遵循：

```text
兄弟仓库 Rest Client RELEASE
   -> 远端 POM/checksum/消费者验证
   -> Java API Client RELEASE
   -> 远端 POM/checksum/消费者验证
```

RELEASE POM 不得引用内部 SNAPSHOT。短期不执行非 SNAPSHOT 发布；需要时须独立 release change。

## 9. 回滚

未来 GAV/依赖对齐失败时，应停止发布并恢复到上一个已验证的依赖和 publication 配置。不得通过同时保留官方与 NES Rest Client 来规避回滚，因为这会引入重复类。

## 10. 当前结论

- 当前入口：NES `bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`（本仓库默认 publication）。
- 当前底层依赖：NES Rest Client `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（排除标准 Commons Logging）。
- 当前日志桥接：NES Spring JCL fork `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`。
- 当前 JSON-P provider：NES Barsson `bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT`。
- 非 SNAPSHOT RELEASE：未发布；短期不做。
- Makefile：本地入口含 `make deploy`（`~/.gradle` 私服属性）；非 SNAPSHOT RELEASE 仍属后续独立 change。
- 不得同时混用官方与 NES 入口 / Rest Client / Parsson；日志策略继续为 exclude commons-logging + NES JCL。
