## Context

当前 `java-client/build.gradle.kts` 以 `api` 方式依赖 `org.elasticsearch.client:elasticsearch-rest-client:7.17.18`。该制品的正式 POM 直接声明 `commons-logging:commons-logging:1.1.3`，因此 Java API Client 的默认 runtime closure 包含标准 Commons Logging。主源码中仅 `BulkIngester` 直接导入 `org.apache.commons.logging.Log` 和 `LogFactory`；Rest Client 与 Apache HttpClient 也在运行时使用 JCL API。

NES Spring Framework 5.3 fork 已发布：

```text
cn.bjca.footstone.bpring:
bjca-footstone-bpring-jcl:
5.3.39-nes.patch.1
```

该 RELEASE 已通过当前 Maven settings 从私服解析。POM 和 Gradle metadata 不声明强制日志 backend，JAR 提供常用 `org.apache.commons.logging.*` API、Java 8 字节码和 `LogFactory` service。其选择顺序是：存在不形成 `log4j-to-slf4j` 回路的 Log4j2 API 时直连 Log4j2；否则选择 SLF4J；两者均不存在时回退 `java.util.logging`。

供应链复核发现同一 RELEASE 曾被覆盖：本地 Maven 缓存保留的历史 JAR SHA-256 为 `c87ffde323b2d5a0da5bdb015c36a5895d513f84553a317e489756ec52219682`，当前私服/Gradle 解析 JAR SHA-256 为 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`。两份 JAR 的 class 长度和 CRC 一致，整包差异来自 ZIP entry 时间戳，但覆盖 RELEASE 仍破坏制品不可变性。用户已于 2026-08-11 明确选择接受当前 `2e1ff003...` 制品作为本变更基线；历史 checksum 只作为审计证据，不得继续描述为当前远端事实。

apply 的首次绿灯构建发现，Maven `settings.xml` 能解析目标 RELEASE，但 Gradle 不读取 Maven mirror/profile，且项目原有 dependency repositories 只有 Elastic snapshots 和 Maven Central。用户级 `~/.gradle/gradle.properties` 已提供 `nexusPublicUrl`、`nexusUsername` 和 `nexusPassword`，因此经用户补充批准后，根构建需要显式读取这些属性并为内部 group 创建受限依赖仓库。地址和认证值不得写入仓库文件或日志。

已确认的消费者边界是：NES Spring Boot 2.7 和普通非 Spring Java 为主要支持范围。官方 Spring Boot 消费者如需使用本客户端，必须显式排除或替换官方 `org.springframework:spring-jcl`，因为它与 NES `spring-jcl` GAV 不同但包含相同 classes。

本变更受已完成维护基线的完整 OpenSpec、人工审批、Impact Analysis、依赖供应链、Java 8、TDD、覆盖率和文档同步门禁约束。维护基线尚未归档，因此本 change 创建独立日志集成能力，不伪装成对已归档 spec 的修改。

## Goals / Non-Goals

**Goals:**

- 从 Java API Client 默认生产闭包中移除 `commons-logging:commons-logging:1.1.3`。
- 使用精确 NES `spring-jcl:5.3.39-nes.patch.1` 为 `BulkIngester`、Rest Client 和 HttpClient 提供 JCL 兼容 API。
- 保持当前 Java API Client GAV、Rest Client 7.17.18、Java package、公共 API 和网络协议不变。
- 保持日志 backend 由消费者选择，避免库强制携带 Logback、Log4j Core 或 SLF4J provider。
- 防止标准 Commons Logging、官方 Spring JCL 和 NES Spring JCL 同包重复类。
- 以测试先行、发布元数据和隔离消费者验证证明替换真正进入下游运行时。
- 让源码构建和 CI 通过外部 Gradle properties 安全解析内部 RELEASE，不在项目中固化私服地址或凭据。

**Non-Goals:**

- 不修改 `BulkIngester` 或其他 Java/生成源码。
- 不在本变更中将源码日志 API 改写为 SLF4J 或 Log4j2 API。
- 不引入或选择 Logback、Log4j Core、SLF4J binding/provider 或额外 bridge。
- 不修改 Java API Client GAV、版本、Wrapper、Makefile、发布仓库或 Low Level REST Client 版本/GAV。
- 不把私服地址、用户名、密码或 Token 提交到仓库，也不让内部私服参与其他 group 的解析。
- 不修改 NES Spring Framework、NES Spring Boot 或兄弟 Elasticsearch 仓库。
- 不承诺无配置兼容官方 Spring Boot；该组合需要消费者显式解决官方/NES `spring-jcl` 冲突。
- 不保证下游应用的其他依赖不会自行重新引入 `commons-logging`，但本制品的默认闭包和验证消费者不得包含它。

## Decisions

### D1：在 Rest Client 依赖上做作用域限定 exclusion

对现有 `api("org.elasticsearch.client", "elasticsearch-rest-client", elasticsearchVersion)` 增加 `commons-logging:commons-logging` exclusion，而不是在所有 configuration 上全局排除。

作用域限定可让生成的 Maven POM 明确携带排除规则，也不会静默屏蔽未来由其他模块引入且可能需要单独分析的 Commons Logging。替代方案“全局 exclude”虽然简短，但会掩盖新依赖路径并削弱依赖证据。

### D2：NES spring-jcl 作为正式 API/runtime 依赖

新增精确依赖：

```text
cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
```

该依赖使用 `api`，以便仓库编译 `BulkIngester` 的 JCL import，并让 Maven/Gradle 下游运行时获得实现。使用 `compileOnly + runtimeOnly` 会制造 POM 语义分裂，普通 Maven 消费者可能缺少运行依赖；仅依靠 NES Boot BOM 则会破坏普通非 Spring Java 支持。

### D3：保留源码 JCL 调用，不做无收益 API 重写

`BulkIngester` 只调用 `LogFactory.getLog` 和 `Log#error`，均在 NES `spring-jcl` 常用兼容范围内。保持源码不变可以缩小行为面并避免无必要的生成/公共 API风险。

即使把 `BulkIngester` 改成 SLF4J，Rest Client 和 Apache HttpClient 仍使用 JCL，因此仍需要 bridge；源码迁移不能消除运行时兼容层。

### D4：库保持 backend-neutral

正式 POM 不新增 Log4j2、SLF4J provider 或 Logback。普通 Java 且无 backend 时使用 JUL；NES Spring Boot 的日志 starter 决定 SLF4J/Logback 或 Log4j2；应用若自行选择 backend，必须避免 `log4j-to-slf4j` 与反向 bridge 构成循环。

将 backend 打包进客户端会污染应用的日志策略、增加 CVE/许可证维护面并容易造成多 binding 冲突，因此不采用。

### D5：以运行时资源唯一性定义“无重复 JCL”

验证不只检查 GAV 名称，还必须枚举 `org/apache/commons/logging/Log.class` 资源和 JAR 内容。默认客户端、NES Boot 消费者和显式修正的官方 Boot 消费者都只能解析一个提供者，且必须来自 NES `spring-jcl`。

Gradle/Maven 不会因不同 GAV 内包含相同 classes 而自动冲突，因此只看 dependency conflict resolution 不足以证明安全。

### D6：测试先行验证实现身份和兼容入口

在修改依赖前先增加失败测试：验证 `org.apache.commons.logging.LogAdapter` 存在、`LogFactory#getLog` 可初始化、当前测试运行时只有一个 `Log.class` 资源。旧 `commons-logging:1.1.3` 不包含 Spring `LogAdapter`，因此测试应在实现前失败，在替换后通过。

测试只验证本项目所依赖的兼容入口，不重新测试 NES Spring JCL 内部所有 backend 分支。JUL、NES Boot 默认日志和官方 Boot 显式排除场景由隔离消费者 smoke test 覆盖。

### D7：配置变更使用覆盖率豁免和替代证据

本变更不新增业务分支或算法，代码覆盖率 60% 门禁申请纯依赖配置豁免。替代证据包括：失败测试先行、目标测试、JDK 11 构建、Java 8 字节码、runtime tree、dependencyInsight、重复类、POM、Gradle metadata、许可证、JAR 和 Maven/Gradle 消费者。

### D8：官方 Spring Boot 兼容必须显式治理

本项目不尝试通过 dependency constraint 假装官方 `org.springframework:spring-jcl` 与 NES GAV 是同一模块。文档和消费者 fixture 必须展示排除/替换官方 `spring-jcl` 后只保留 NES JAR；未做该处理的官方 Boot classpath 属于不受支持的冲突配置。

NES Boot 已映射 `org.springframework:spring-jcl` 到 fork GAV并全局排除标准 Commons Logging，因此作为主要 Spring 集成目标。

### D9：接受当前远端 RELEASE，同时显式登记其可变风险

交付使用私服当前正式 POM、Gradle module metadata 和 JAR checksum。当前远端/Gradle 解析 JAR SHA-256 为 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`，class major version 为 52。历史 Maven 缓存中的同 GAV JAR SHA-256 为 `c87ffde323b2d5a0da5bdb015c36a5895d513f84553a317e489756ec52219682`；两者 class 长度和 CRC 完全一致，整包差异来自 ZIP entry 时间戳。

用户选择不增加新版本，并接受当前 `2e1ff003...` 制品作为本次交付基线。该选择不消除 RELEASE 被覆盖的事实：构建和文档必须保留两个 checksum 及审批记录，不能宣称该版本不可变；后续解析结果只要不再等于当前 checksum，就必须阻断验证并重新取得用户批准。

### D10：从用户级 Gradle properties 配置受限依赖仓库

根 `build.gradle.kts` 从 Gradle properties 读取 `nexusPublicUrl`，并在提供 `nexusUsername`、`nexusPassword` 时用于认证。仓库必须通过 `exclusiveContent` 或等价 content filter 仅接受 `cn.bjca.footstone.bpring` group；URL 使用 HTTP 时仅对该仓库显式允许不安全协议。

项目文件不得包含属性值。开发机可在 `~/.gradle/gradle.properties` 提供这些属性，CI 可通过受保护的 Gradle properties/secret 注入。Maven `settings.xml`、`mavenLocal()` 和本地 flat-file JAR 均不能替代该配置，因为 Gradle 不自动读取 Maven mirror，而本地缓存方案不可复现。该仓库只负责依赖解析，不修改 `publishing.repositories`。

## Risks / Trade-offs

- **标准 JCL 与 NES spring-jcl 同时存在会产生重复类** → 在 Rest Client dependency 上显式排除，运行时枚举 class resource 并检查隔离消费者。
- **官方 Spring JCL 与 NES spring-jcl 不同 GAV、同 package** → 官方 Boot 示例强制排除/替换并明确不是零配置支持；NES Boot 作为主要 Spring 目标。
- **消费者依赖原 Commons Logging provider discovery 或自定义属性** → 标记依赖语义 breaking，迁移文档说明 `spring-jcl` 只支持常用 API 和自己的自动适配。
- **只修改 Gradle 解析结果但 Maven POM 仍引入旧依赖** → 生成并解析 POM、Gradle metadata，再用隔离 Maven/Gradle 消费者验证。
- **SLF4J/Log4j bridge 回路或多 provider** → 客户端不携带 backend；文档列出互斥规则，消费者测试检查实际绑定和重复类。
- **私服 RELEASE 已被覆盖且未来可能再次变化** → 保留历史/current 两个 checksum 和用户接受记录；每次交付校验当前 checksum，发生任何新变化时 apply 保持阻塞，不回退本地缓存或静默接受。
- **用户级 Gradle properties 缺失或认证失效** → 源码构建无法解析内部依赖；Quick Start 和 Testing 明确所需属性名，CI 使用受保护 secret 注入，禁止将值提交到仓库。
- **HTTP 私服扩大供应链或凭据暴露面** → 仅对受限仓库显式允许 HTTP，仅解析内部 Spring fork group，不打印认证值，并保留 checksum 校验；条件允许时应迁移 HTTPS。
- **未来 NES Rest Client 重新引入 commons-logging** → 跨仓库文档和后续 Rest Client 对齐 change 加入相同闭包断言。
- **SCA 因内部 GAV 无法识别上游漏洞** → 组件和漏洞文档保留其 Spring JCL 5.3.39 来源、代码证据和人工映射，不把坐标变化视为安全修复。
- **当前 Java API Client 仍使用官方 GAV却依赖内部 NES 制品** → 文档明确该中间状态和私服前置条件；GAV 迁移保持独立审批和回滚。

## Migration Plan

1. apply 前重新记录 Git 分支、工作区和已有未跟踪文件，确认维护基线未归档状态且不覆盖用户内容。
2. 固化当前远端 NES `spring-jcl` POM、module、checksum、许可证、Java 8 和 class 内容证据，同时保留历史 checksum 与 RELEASE 覆盖风险。
3. 先增加会在旧 Commons Logging 闭包下失败的日志桥接身份、初始化和资源唯一性测试，记录预期失败。
4. 修改根 `build.gradle.kts`，从用户级 Gradle properties 创建仅限 `cn.bjca.footstone.bpring` 的依赖仓库；不得写入属性值或修改发布仓库。
5. 修改 `java-client/build.gradle.kts`：在 Rest Client 上排除标准 Commons Logging，并添加精确 NES `spring-jcl` API dependency。
6. 运行目标测试、编译、静态检查和风险相称的 Rest Client/Bulk 集成测试；Docker 不可用时明确记录未验证范围。
7. 生成 POM、Gradle metadata、JAR 和许可证报告，验证旧 GAV 缺失、新 GAV 存在、排除规则可传递且无重复类。
8. 建立普通 Java Maven/Gradle、NES Spring Boot 2.7 和官方 Spring Boot 显式排除三类隔离消费者；验证 JUL/SLF4J 路径和唯一 JCL provider。
9. 更新 `COMPONENTS`、`VULNERABILITY_REPORT`、`CROSS_REPOSITORY_COMPATIBILITY`、`QUICK_START`、`USER_MANUAL`、`TESTING` 和 Impact Analysis。
10. 运行 OpenSpec strict validation 和 Git scope review，确认没有 GAV、Wrapper、Makefile、发布仓库、Java/生成源码或兄弟仓库改动，也没有提交任何私服属性值。

回滚时移除 NES `spring-jcl` 依赖并撤销 Rest Client 上的 Commons Logging exclusion，然后重新生成元数据和消费者验证。该回滚恢复原 `commons-logging:1.1.3` 行为，不涉及数据迁移或服务端变更。

## Open Questions

无阻塞设计问题。支持边界、目标 GAV、精确版本、backend-neutral 策略、官方 Spring Boot 的显式排除要求、从用户级 Gradle properties 配置受限依赖仓库的补充方案，以及接受当前 `2e1ff003...` 制品并登记可变 RELEASE 风险，均已由用户明确批准。
