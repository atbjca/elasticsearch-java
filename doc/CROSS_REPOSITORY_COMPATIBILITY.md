# Elasticsearch Java 客户端跨仓库兼容说明

> 事实日期：2026-08-13  
> 相关 OpenSpec：`replace-commons-logging-with-nes-spring-jcl`（日志桥接，未归档）；维护基线 change 仍独立存在

## 1. 仓库职责

| 层次 | 仓库/责任方 | 维护内容 |
|---|---|---|
| Java API Client | `elasticsearch-java-7.17` | `co.elastic.clients:elasticsearch-java`、JSON mapper、transport adapter、生成 API 模型 |
| REST 客户端 | `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` | Low Level REST Client、HLRC、Sniffer 和必要的 Elasticsearch 第一方客户端 JAR |
| 服务端 | Elasticsearch 服务端仓库和部署团队 | 节点执行、服务端插件、发行包、集群配置和运行安全 |

## 2. 当前版本关系

当前官方基线是：

```text
co.elastic.clients:elasticsearch-java:7.17.29
├── cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
│   └── （已排除 commons-logging:commons-logging）
├── cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
├── jakarta.json:jakarta.json-api:2.0.2
└── cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

底层 Rest Client 已对齐到兄弟仓库 NES 制品（**SNAPSHOT**）。官方 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18` 已退出强制闭包，仅作迁移对照。

`elasticsearch-java` 的项目版本和 Rest Client 版本并不相同。这是正式 POM 和构建脚本的当前事实，文档不得擅自写成 7.17.29 对齐状态。

兄弟仓库当前以 Elasticsearch 7.17.29 为维护基线，并计划提供 NES Low Level REST Client 7.17.29。该计划尚不能替代本项目现有依赖，必须等待真实制品和兼容验证。

## 2.1 日志桥接与兄弟仓库门禁

本仓库已用 NES Spring JCL fork（`bjca-footstone-bpring-jcl`）替代标准 Commons Logging。未来 NES Rest Client：

1. **不得**在正式 POM 中重新引入 `commons-logging:commons-logging`；
2. 若仍声明 JCL，必须与本仓库 NES Spring JCL 策略兼容，避免官方 Spring JCL / 标准 Commons Logging / NES Spring JCL 三方同包重复类；
3. Spring Framework / Spring JCL fork 的 RELEASE 可用性是本仓库日志桥接与下游 NES Boot 集成的发布前置；
4. 官方 `org.springframework:spring-jcl` 与 NES `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl` 坐标不同但 classes 相同，官方 Spring Boot 消费者必须显式排除或替换官方制品。

本日志 change **不**实施 Java API Client NES GAV、Makefile 或 Rest Client 版本对齐。

## 2.2 JSON-P provider 与 Barsson 仓库

默认 JSON-P provider 来源为 `/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5` 发布的 NES Barsson：

```text
cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

官方 `org.eclipse.parsson:parsson` 已退出本仓库强制闭包。不得与 NES Barsson 同时引入。Java package 仍为 `org.eclipse.parsson.*`。计划 RELEASE `1.0.5-nes.patch.1` 可用前须在文档中保持 SNAPSHOT 边界。本仓库不修改该外部仓库。

## 3. 已确认的未来坐标

Java API Client 目标：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-java:
7.17.29-nes.patch.1
```

兄弟仓库 Low Level REST Client 目标：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-rest-client:
7.17.29-nes.patch.1
```

上述均为计划 RELEASE，不是当前已安装或已发布坐标。开发阶段必须使用对应 `-SNAPSHOT` 版本。

## 4. 目标依赖闭环

后续 GAV change 完成后，目标关系为：

```text
bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
└── bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
    └── Apache HttpComponents 等保持上游 GAV
```

默认 POM 和 Gradle metadata 不得同时包含：

- `org.elasticsearch.client:elasticsearch-rest-client`
- `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client`

二者提供相同 `org.elasticsearch.client.*` classes，同时存在会导致 classpath 顺序不确定和 jar hell。

## 5. 对齐前置条件

兄弟仓库必须先完成：

1. NES Rest Client SNAPSHOT 本地安装或私服发布；
2. 主 JAR、sources、POM、Gradle metadata 和 checksum 生成；
3. POM 内部第一方依赖映射；
4. Java 8 字节码、HttpComponents 闭包和许可证验证；
5. Maven/Gradle 消费者和重复类检查。

本仓库随后使用独立 OpenSpec change 完成：

1. 先建立对 Rest Client 7.18/7.29 差异敏感的回归测试；
2. 切换依赖和 Java API Client 自身 GAV；
3. 验证 sync/async、认证、TLS、header、request options 和 response consumer；
4. 验证 POM、metadata、JAR、Java 8、Maven/Gradle 消费者；
5. 同步全部文档和 CVE 状态。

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

RELEASE POM 不得引用内部 SNAPSHOT。依赖制品不存在、尚未验证或只停留在 OpenSpec proposal 时，本仓库必须保持当前官方依赖。

## 9. 回滚

未来 GAV/依赖对齐失败时，应停止发布并恢复到上一个已验证的依赖和 publication 配置。不得通过同时保留官方与 NES Rest Client 来规避回滚，因为这会引入重复类。

## 10. 当前结论

- 当前可用：官方入口 `co.elastic.clients:elasticsearch-java:7.17.29`（本仓库 NES GAV 尚未实施）。
- 当前底层依赖：NES Rest Client `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（排除标准 Commons Logging）。
- 当前日志桥接：NES Spring JCL fork `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`。
- 当前 JSON-P provider：NES Barsson `bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT`。
- NES Java API Client RELEASE / 本仓库 GAV 切换：尚未实施。
- Makefile：必须使用后续独立 OpenSpec change。
- 不得同时混用官方与 NES Rest Client；日志策略继续为 exclude commons-logging + NES JCL。
