# Elasticsearch Java API Client 7.17.29 用户手册

## 1. 维护范围

本仓库维护强类型 Java API Client、JSON mapper adapter、transport adapter 和生成的 Elasticsearch API 模型。当前发布入口是 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，正式 POM 依赖 NES Low Level REST Client `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（均为 SNAPSHOT）。Java package 仍为 `co.elastic.clients.*`。

```text
elasticsearch-java-7.17
  Java API Client / JSON mapper / generated API
        ↓
elasticsearch-7.17 兄弟仓库
  Low Level REST Client / HLRC / Sniffer
        ↓
Elasticsearch 服务端
```

服务端发行物、节点安全、集群部署、HLRC 和 Sniffer 不由本仓库发布。客户端能够构造某个 endpoint 请求，不代表对应服务端漏洞在客户端 JVM 执行；客户端安全结论不得用于服务端豁免。

## 2. 选择客户端

| 需求 | 建议 |
|---|---|
| 新增 7.17 强类型 API 调用 | 使用本 Java API Client |
| 需要 builder lambda、类型化 response、同步和异步 API | 使用本 Java API Client |
| 现有系统大量依赖 `RestHighLevelClient` API | 迁移期间可继续使用 HLRC，由兄弟仓库维护 |
| 需要完全控制原始 HTTP request/response | 直接使用 Low Level REST Client |

Java API Client 和 HLRC 可以在迁移期共享 Low Level REST Client，但必须确认版本闭包和关闭顺序。不要通过复制内部 transport 或生成类建立长期兼容层。

## 3. 版本与兼容性

- 主制品版本：`7.17.29-nes.patch.1-SNAPSHOT`（Maven GAV）；协议侧 `VersionInfo` 仍报告 `7.17.29`。
- 正式底层 Rest Client：NES `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（官方 7.17.18 已退出强制闭包）。
- 源码和目标字节码：Java 8。
- 标准维护构建：JDK 11；JDK 17 作为补充验证。
- 服务端：优先与 Elasticsearch 7.17.x 配套，跨 minor/major 组合必须进行代表性 API 和错误响应测试。

官方对照 `co.elastic.clients:elasticsearch-java:7.17.29` 仅用于迁移；勿与 NES 入口混用。非 SNAPSHOT `7.17.29-nes.patch.1` **未发布**，短期不做。

## 4. JSON mapper

### Jackson

`JacksonJsonpMapper` 支持 Jackson POJO data binding，Jackson 依赖由消费者显式提供。默认构造器不启用 polymorphic typing；公共构造器允许传入自定义 `ObjectMapper`，其模块、typing、命名策略、`@JsonView` 和忽略属性规则均成为应用安全责任。

生产建议：

- 只注册必要模块，固定经过验证的 Jackson 版本；
- 不对不可信 response 启用不受约束的 default typing；
- 不把 `@JsonIgnore`、`@JsonView` 或命名策略单独作为授权边界；
- 对外部响应使用专用 DTO、字段白名单和反序列化后校验；
- 阅读 [VULNERABILITY_REPORT.md](VULNERABILITY_REPORT.md) 中可选 Jackson 风险。

### JSON-B

使用 `JsonbJsonpMapper` 时，消费者需提供 `jakarta.json.bind-api` 和 JSON-B provider。项目测试基线使用 Yasson 2.0.4。应用必须核对 provider 的最终版本、许可证和安全公告，不能假设切换 mapper 自动消除所有 JSON 风险。

## 5. 生命周期与资源

`RestClient`、`RestClientTransport`、`ElasticsearchClient` 和 `ElasticsearchAsyncClient` 都应围绕一个长期连接池组织：

1. 应用启动时创建受信任 endpoint、认证、TLS 和连接池；
2. 同步与异步 client 可以共享同一个 transport；
3. 业务请求复用 client，避免每次请求创建 TCP/TLS 连接；
4. 停止接收业务流量后等待异步任务和 Bulk 刷新；
5. 关闭 BulkIngester，再关闭 API Client/transport 和底层 RestClient。

关闭后不得继续复用 client。多实例部署应按进程连接数预算设置 pool 上限，避免实例扩容导致集群连接激增。

## 6. 认证与 TLS

- 生产 endpoint 使用 HTTPS，不连接未受信任或由用户任意指定的地址。
- 使用企业 CA 或集群 CA 构造 trust store，保持 hostname verification。
- 禁止 trust-all 证书、关闭 hostname verification 或回退到明文 HTTP。
- 凭据从 secret manager、受控环境变量或挂载文件读取，不提交到 Git。
- 优先使用权限最小化的 API key 或服务账号；Basic Auth 账号同样遵循最小权限。
- 日志不得输出 `Authorization` header、API key、密码、完整敏感 request/response。
- endpoint 配置必须限制协议和目标，防范 SSRF 与内网探测。

凭据轮换时应重新创建连接配置并有序替换 client；不要通过反射修改已运行 transport 的内部状态。

## 7. 超时、重试与连接池

需要分别设置：

- connect timeout：建立 TCP/TLS 连接的最长时间；
- connection request timeout：从连接池获取连接的最长时间；
- socket timeout：单次响应读取等待时间；
- max connections：进程总连接数和单 route 连接数。

数值应来自接口 SLO、请求大小和集群负载测试。超时不是取消服务端任务的保证；对昂贵查询还要使用 Elasticsearch API 自身的 timeout、分页和结果大小限制。

底层 Rest Client 可能重试部分幂等请求。写操作重试前必须确认业务幂等性，使用稳定 document ID、外部版本或应用级去重，避免网络超时后重复写入。

## 8. 同步与异步调用

同步 client 适合简单调用链，但不要在持有全局锁或事件循环线程时阻塞。异步 client 返回 `CompletableFuture`；应用必须：

- 设置并发上限和 backpressure；
- 同时处理 HTTP、反序列化、业务拒绝和回调异常；
- 不在回调中记录敏感 payload；
- 在应用停止前等待必要任务完成；
- 对取消、超时与服务端实际执行状态分别处理。

共享 transport 不代表无限并发，最终吞吐仍受连接池、线程、内存和 Elasticsearch 节点容量约束。

## 9. Bulk 操作

`BulkIngester` 可以按操作数量、字节数或时间刷新，并提供 listener 处理整批和单 item 结果。生产使用至少需要：

- 根据文档大小和节点能力设置 `maxOperations`、`maxSize`、`flushInterval` 和并发请求数；
- 对每个 `BulkResponseItem#error` 单独处理，HTTP 请求成功不等于全部 item 成功；
- 保留不含敏感内容的业务 context，支持失败重放和审计；
- 对 429、临时故障和永久映射错误采用不同策略；
- 关闭 ingester 并确认待发送数据已处理后再关闭 client。

重试队列必须有容量、次数和保留时间上限，避免集群故障转化为客户端内存耗尽。

## 10. 安全边界

客户端设计和使用应主动防范：

- 不可信 JSON：限制响应大小、嵌套深度、数字长度和可绑定类型；
- 注入：索引名、script、query string 和 painless 内容使用结构化 API 与 allowlist，不拼接不可信片段；
- 越权：服务端账号权限必须与业务租户和索引范围匹配，客户端类型安全不等于授权；
- SSRF：endpoint 由受控配置提供，不接受请求参数直接覆盖；
- 资源消耗：限制搜索窗口、聚合桶、Bulk 队列、并发和超时；
- 供应链：核对最终 POM、Gradle metadata、依赖树、校验值、许可证和仓库来源。

## 11. 升级策略

任何依赖、GAV、生成代码或行为升级都必须建立独立完整 OpenSpec，并在 apply 前完成 Impact Analysis 和批准。建议顺序：

1. 固定升级目标、上游修复证据和 Java 8 兼容边界；
2. 先增加会失败的回归测试，再实施最小变更；
3. 验证序列化、transport、依赖树、POM、JAR 和许可证；
4. 在隔离 Maven/Gradle 消费者中运行连接与请求 smoke test；
5. 同步组件、兼容、Quick Start、Testing 和 CVE 文档；
6. RELEASE 只依赖已发布且验证通过的 RELEASE，不引用 SNAPSHOT。

## 12. 排障

| 现象 | 优先检查 |
|---|---|
| `SSLHandshakeException` | CA、证书链、SAN/hostname、系统时间和 TLS 协议 |
| 401/403 | 凭据是否轮换、API key 权限、目标 index/action、代理是否删除 header |
| 连接池超时 | connection request timeout、池大小、未消费响应、并发和节点延迟 |
| socket timeout | 查询复杂度、服务端负载、网络、响应大小和 API timeout |
| JSON mapping error | 实际 response、目标类型、mapper 版本、模块和自定义注解 |
| `NoSuchMethodError` / `ClassNotFoundException` | 最终依赖树、BOM 覆盖、重复 Jackson/Rest Client/JCL JAR |
| Bulk 部分失败 | 逐项检查 status/error，区分 429、权限、mapping 和数据错误 |
| 版本兼容异常 | 当前应为 Java API Client 7.17.29 与 NES Rest Client 7.17.29-nes.patch.1-SNAPSHOT，核对服务端版本 |
| JCL / 日志实现混乱 | 是否同时存在官方 `spring-jcl`、NES JCL、标准 Commons Logging；`Log.class` 是否唯一 |

问题报告应包含脱敏后的错误栈、客户端/服务端版本、JDK、mapper、最终依赖树和最小复现，不包含 endpoint 凭据、Authorization header 或业务敏感数据。

## 13. 日志桥接（NES Spring JCL）

本仓库在 Rest Client 依赖上排除标准 `commons-logging:commons-logging`，并声明：

```text
cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
```

该制品是 NES fork 的 Spring JCL（NES JCL），提供 `org.apache.commons.logging.*` API 与 `LogAdapter`。它与官方 `org.springframework:spring-jcl` **不是**两套不同技术，只是发布坐标不同；二者 classes 同名，**禁止同时上 classpath**。

### 13.1 普通非 Spring Java

- 默认不引入 Logback / Log4j Core / SLF4J binding；
- 无 backend 时回退 JUL；
- 应用若自选 Log4j2 或 SLF4J，必须避免 `log4j-to-slf4j` 与反向 bridge 形成回路，也避免多个 SLF4J provider。

### 13.2 NES Spring Boot 2.7

- NES Boot 应将官方 Spring 坐标映射到 NES fork，并排除标准 Commons Logging；
- 验证结果：唯一 NES JCL，接入默认 SLF4J/Logback（`LogAdapter$Slf4jLocationAwareLog`）。

### 13.3 官方 Spring Boot 2.7（必须显式治理）

未治理时，官方 `org.springframework:spring-jcl` 与 NES JCL 会同时出现，`org/apache/commons/logging/Log.class` 资源数可为 2。

Maven 修正示例：对引入官方 `spring-jcl` 的依赖做 exclusion，或在 dependencyManagement 中强制只保留 NES 坐标：

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter</artifactId>
  <exclusions>
    <exclusion>
      <groupId>org.springframework</groupId>
      <artifactId>spring-jcl</artifactId>
    </exclusion>
  </exclusions>
</dependency>
```

修正后应再次确认 runtime 只有一个 `Log.class`，且来自 `bjca-footstone-bpring-jcl-*.jar`。

### 13.4 供应链注意

当前批准的 JAR SHA-256 为 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`。该 RELEASE 曾被覆盖；checksum 变化时停止使用并重新审批。细节见 [COMPONENTS.md](COMPONENTS.md) 与 [IMPACT_ANALYSIS.md](IMPACT_ANALYSIS.md)。

### 13.5 JSON-P provider（NES Barsson）

默认 provider 坐标：

```text
cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT
```

来源仓库：`/Volumes/LIBIAO_HY/dev/GitHub/nes/parsson-1.0.5`。Java package 仍为 `org.eclipse.parsson.*`；`jakarta.json-api` 为 `2.0.2`。不要与官方 `org.eclipse.parsson:parsson` 混用。当前为 SNAPSHOT，生产切换到 RELEASE 前须复核私服制品与 checksum。

## 14. 相关文档

- [快速入门](QUICK_START.md)
- [构建与测试](TESTING.md)
- [组件清单](COMPONENTS.md)
- [跨仓库兼容说明](CROSS_REPOSITORY_COMPATIBILITY.md)
- [漏洞报告](VULNERABILITY_REPORT.md)
- [影响分析](IMPACT_ANALYSIS.md)
- [项目要求](REQUIREMENTS.md)

本仓库提供根目录 `Makefile`（`make help` / `make deploy`）与 `scripts/setup-gradle-local.sh` 本地预热。`deploy` 凭据只来自 `~/.gradle/gradle.properties`。坐标映射见 [GAV_MAPPING.md](GAV_MAPPING.md)。

