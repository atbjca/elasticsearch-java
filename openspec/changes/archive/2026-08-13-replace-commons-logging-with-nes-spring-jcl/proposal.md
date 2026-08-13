## Why

当前 `co.elastic.clients:elasticsearch-java:7.17.29` 通过 `elasticsearch-rest-client:7.17.18` 将已停止活跃维护的 `commons-logging:commons-logging:1.1.3` 带入正式运行时，同时 `BulkIngester` 直接使用 `org.apache.commons.logging.LogFactory`。NES Spring Framework 5.3 已发布 Java 8 兼容的 `spring-jcl` fork，可在保持常用 JCL 二进制调用兼容的同时统一接入 Log4j2、SLF4J 或 JUL，因此应由 NES 日志桥接替换标准 Commons Logging 实现。

## What Changes

- 在 Java API Client 对 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18` 的依赖上排除 `commons-logging:commons-logging`。
- 将 `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1` 加入正式 API/runtime 依赖，确保 `BulkIngester`、Rest Client 和 Apache HttpClient 的常用 `org.apache.commons.logging.*` 调用由 NES `spring-jcl` 提供。
- 在根构建中读取用户级 Gradle properties `nexusPublicUrl`、`nexusUsername` 和 `nexusPassword`，为 `cn.bjca.footstone.bpring` group 配置受限依赖仓库；项目不得提交私服地址或认证值，也不修改任何发布仓库。
- 保持 `BulkIngester` Java 源码、公共 API、生成代码、当前官方 Java API Client GAV 和 Low Level REST Client 7.17.18 不变；GAV 与 NES Rest Client 对齐继续由其他独立 change 实施。
- 不在本变更中强制引入 Log4j2、SLF4J provider 或 Logback：运行时存在 Log4j2 时由 `spring-jcl` 直接适配，存在 SLF4J 时适配 SLF4J，两者都不存在时回退 JUL。
- 增加依赖契约、日志初始化、重复类、Java 8、POM/Gradle metadata 和隔离消费者验证，确保正式闭包不再包含标准 `commons-logging`。
- 更新组件、漏洞、跨仓库、Quick Start、User Manual 和 Testing 文档，说明 NES Spring Boot、普通非 Spring Java 与官方 Spring Boot 消费者的不同集成要求。
- **BREAKING（依赖语义）**：依赖标准 Commons Logging provider discovery、自定义 `LogFactory` 属性或非常用 JCL 实现类的消费者不再获得原实现行为；官方 Spring Boot 消费者还必须排除官方 `org.springframework:spring-jcl`，避免与 NES `spring-jcl` 的同包重复类。

## Capabilities

### New Capabilities

- `java-api-client-logging-integration`: 定义标准 Commons Logging 到 NES `spring-jcl` 的替换契约、backend 选择、依赖闭包、重复类防护、消费者兼容和验证要求。

### Modified Capabilities

无。维护基线 change 已完成但尚未归档，当前没有可声明 delta 的已归档全局能力规范；本变更仍遵守并引用其治理、构建、文档和跨仓库约束。

## Impact

- **构建配置**：修改 `java-client/build.gradle.kts` 的 Rest Client dependency exclusion，新增一个已获用户明确选择的 NES `spring-jcl` 依赖，并在根 `build.gradle.kts` 中以用户级 Gradle properties 配置仅限内部 Spring fork group 的依赖仓库；不提交地址或认证值，不引入新日志 backend，也不修改发布仓库。
- **正式元数据**：生成的 Maven POM、Gradle metadata、runtime dependency tree 和许可证清单从 `commons-logging:1.1.3` 变为 `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`。
- **源码与 API**：`BulkIngester` 继续使用 `org.apache.commons.logging.Log/LogFactory`，不修改 Java package、公共签名、序列化、transport 协议或生成代码。
- **运行行为**：日志路由由标准 JCL discovery 改为 NES `spring-jcl` 的 Log4j2 → SLF4J → JUL 自动选择；日志级别、格式和实际输出仍由下游 backend 配置决定。
- **NES Spring Boot**：与 `/Users/anan/Documents/GitHub/nes/spring-boot-2.7` 的官方 Spring → NES Spring 映射和全局 Commons Logging 排除一致，应验证最终只保留 NES `spring-jcl`。
- **普通非 Spring Java**：默认可使用 JUL；需要 SLF4J 或 Log4j2 的消费者自行提供且只能提供一条无循环的 backend/bridge 路径。
- **官方 Spring Boot**：官方 `org.springframework:spring-jcl` 与 NES `spring-jcl` 使用不同 GAV 但包含相同 classes，消费者必须显式排除或替换官方制品；本项目不能通过 Maven 坐标冲突自动消除该风险。
- **兄弟仓库**：后续切换 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 的 NES Rest Client 时，必须确认其 POM 不重新引入标准 `commons-logging`，并复用同一 NES `spring-jcl` RELEASE。
- **供应链**：目标 RELEASE 已通过当前 Maven settings 解析，Java class major version 为 52；当前私服/Gradle 解析 JAR SHA-256 为 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`。本地 Maven 缓存保留了同一 GAV 的历史 JAR `c87ffde323b2d5a0da5bdb015c36a5895d513f84553a317e489756ec52219682`，证明该 RELEASE 曾被覆盖。用户已明确接受当前制品作为本次交付基线，但可变 RELEASE 仍是剩余供应链风险；后续 checksum 再次变化时必须停止交付并重新审批。
- **构建环境**：源码构建和 CI 必须通过用户级 `gradle.properties` 或 `-P` 提供 `nexusPublicUrl` 及需要的认证属性；仓库内容过滤必须阻止该私服参与其他 group 的依赖解析。
- **测试与覆盖率**：本变更不新增核心业务逻辑，申请 60% 代码覆盖率豁免；以测试先行的日志初始化契约、依赖树、重复类、POM/metadata、Java 8 和隔离消费者结果作为替代证据。
