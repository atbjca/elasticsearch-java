# java-api-client-logging-integration Specification

## Purpose
TBD - created by archiving change replace-commons-logging-with-nes-spring-jcl. Update Purpose after archive.
## Requirements
### Requirement: 默认生产闭包必须使用 NES spring-jcl 替换标准 Commons Logging
Java API Client SHALL 在默认 Low Level REST Client（当前为 NES `bjca-footstone-blasticsearch-rest-client`）依赖上排除 `commons-logging:commons-logging`，并 MUST 以正式依赖引入 `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`。默认 Maven 和 Gradle runtime closure MUST NOT 包含标准 Commons Logging JAR。

#### Scenario: 解析仓库运行时依赖
- **WHEN** 解析 `java-client` 的 `runtimeClasspath`
- **THEN** 依赖树 MUST 包含精确 NES `spring-jcl` RELEASE，并 MUST NOT 包含 `commons-logging:commons-logging`

#### Scenario: 解析已发布客户端
- **WHEN** 隔离 Maven 或 Gradle 消费者只声明 Java API Client 入口 GAV
- **THEN** 生成 POM 和 Gradle metadata MUST 使其获得 NES `spring-jcl`，且 Rest Client 的标准 Commons Logging 传递依赖 MUST 被排除

### Requirement: 常用 JCL 调用必须保持兼容且不得修改客户端公共 API
项目 MUST 保持 `BulkIngester`、Rest Client 和 Apache HttpClient 所需的常用 `org.apache.commons.logging.Log/LogFactory` 调用可初始化和执行，并 MUST NOT 因日志桥接替换而修改 Java package、公共 API、生成代码、JSON、transport 或 HTTP 协议行为。

#### Scenario: 初始化 BulkIngester 日志器
- **WHEN** JVM 加载 `BulkIngester` 并通过 `LogFactory.getLog` 创建日志器
- **THEN** 初始化 MUST NOT 抛出 `ClassNotFoundException`、`NoClassDefFoundError` 或 linkage error，且日志实现 MUST 由 NES `spring-jcl` 提供

#### Scenario: 执行 Rest Client 请求
- **WHEN** Java API Client 通过 Rest Client 和 Apache HttpClient 发起代表性请求
- **THEN** JCL 日志调用 MUST 正常工作，且请求、响应和异常行为 MUST 与替换前保持兼容

### Requirement: 日志 backend 必须由消费者选择
Java API Client MUST NOT 强制引入 Log4j Core、Logback、SLF4J provider/binding 或额外日志 bridge。NES `spring-jcl` SHALL 根据消费者 classpath 选择有效 backend；没有 Log4j2 或 SLF4J 时 MUST 可回退到 `java.util.logging`。

#### Scenario: 普通 Java 消费者不声明日志 backend
- **WHEN** 隔离消费者只有 Java API Client 及其默认依赖
- **THEN** 日志初始化 MUST 使用 JUL 回退且客户端 MUST 可正常发起请求

#### Scenario: NES Spring Boot 使用默认日志 starter
- **WHEN** NES Spring Boot 2.7 消费者引入本客户端和其默认日志 starter
- **THEN** NES `spring-jcl` MUST 适配该应用的 SLF4J/Logback 路径，并 MUST NOT 额外解析标准 Commons Logging

#### Scenario: 消费者选择 Log4j2
- **WHEN** 消费者提供有效且无 bridge 回路的 Log4j2 API/实现
- **THEN** `spring-jcl` MAY 直接适配 Log4j2，客户端 MUST NOT 另行携带竞争 backend

### Requirement: 每个支持的运行时必须只有一个 JCL API 提供者
默认客户端、NES Spring Boot 和按文档修正的官方 Spring Boot classpath MUST 只有一个 `org/apache/commons/logging/Log.class` 资源，且 MUST 由 NES `spring-jcl` 提供。标准 Commons Logging、官方 Spring JCL 和 NES Spring JCL MUST NOT 同时存在。

#### Scenario: 验证默认客户端重复类
- **WHEN** 枚举默认 runtime closure 的 JAR 和 `Log.class` 资源
- **THEN** 必须恰好找到一个 NES `spring-jcl` 提供者，并 MUST NOT 找到标准或官方 JCL JAR

#### Scenario: 验证 NES Spring Boot 消费者
- **WHEN** NES Boot 的依赖映射和全局 Commons Logging 排除生效
- **THEN** 最终运行时 MUST 只保留 `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`

#### Scenario: 验证官方 Spring Boot 消费者
- **WHEN** 官方 Boot 消费者按照文档显式排除或替换 `org.springframework:spring-jcl`
- **THEN** 最终运行时 MUST 只保留 NES `spring-jcl`；未执行该治理的双 JAR 组合 MUST 标记为不受支持

### Requirement: NES spring-jcl 供应链证据必须精确且可审计
项目 MUST 验证目标 RELEASE 的远端 POM、Gradle metadata、checksum、许可证、Java 8 字节码、JAR 内容和来源仓库，并 MUST 将内部 GAV 映射回 Spring JCL 5.3.39 代码来源进行安全分析。坐标变化 MUST NOT 单独作为漏洞修复或免疫证据。已发生的同版本覆盖 MUST 保留历史与当前 checksum、审批和剩余风险；后续 checksum 再次变化时 MUST 阻断交付并重新审批。

#### Scenario: 从私服解析目标 RELEASE
- **WHEN** 构建或消费者解析 `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`
- **THEN** 制品 MUST 可从批准的仓库获得，metadata checksum MUST 匹配，主 class major version MUST 为 52

#### Scenario: SCA 无法识别内部坐标
- **WHEN** 扫描器没有将 NES GAV 映射到 Spring JCL
- **THEN** 漏洞报告 MUST 使用源码、上游版本、代码差异和公告完成手工分析，不得因零匹配自动判定安全

#### Scenario: 检测到 RELEASE checksum 再次变化
- **WHEN** 同一 `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1` 的解析结果不等于当前批准的 SHA-256 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`
- **THEN** 构建验证 MUST 停止，且 MUST 在更新基线前重新取得用户明确批准

### Requirement: Gradle 必须通过外部属性安全解析内部制品
源码构建 SHALL 从用户级或 CI 注入的 Gradle properties 读取 `nexusPublicUrl`、`nexusUsername` 和 `nexusPassword`，并 MUST 将该依赖仓库限制为 `cn.bjca.footstone.bpring` group。项目文件和构建日志 MUST NOT 包含私服地址、用户名、密码或 Token 的实际值，且该变更 MUST NOT 修改任何发布仓库。

#### Scenario: 开发机提供用户级 Gradle properties
- **WHEN** `~/.gradle/gradle.properties` 提供所需私服属性且目标 RELEASE 存在
- **THEN** Gradle MUST 从受限依赖仓库解析 NES `spring-jcl`，并 MUST NOT 使用该仓库解析其他 group

#### Scenario: CI 注入私服属性
- **WHEN** CI 通过受保护 Gradle properties 或 secret 提供相同属性
- **THEN** 构建 MUST 可复现解析目标 RELEASE，且日志和发布元数据 MUST NOT 泄露认证值

#### Scenario: 审查仓库配置范围
- **WHEN** 审查 dependency repositories 和 publishing repositories
- **THEN** 新增配置 MUST 只影响依赖解析，内部仓库 MUST 只接受指定 group，现有发布目标 MUST 保持不变

### Requirement: 日志依赖替换必须测试先行并同步交付文档
实现 MUST 先增加在旧 Commons Logging 闭包下失败的桥接身份、初始化和资源唯一性测试，再修改依赖。交付 MUST 验证依赖树、POM、Gradle metadata、许可证、重复类、Java 8 和隔离消费者，并 MUST 同步组件、漏洞、兼容、Quick Start、User Manual、Testing 和 Impact Analysis 文档。

#### Scenario: 实施依赖替换
- **WHEN** apply 开始修改 `java-client/build.gradle.kts`
- **THEN** 必须先记录目标测试在旧依赖下的预期失败，再实施最小 dependency exclusion 和 NES `spring-jcl` 增加

#### Scenario: 申请覆盖率豁免
- **WHEN** change 没有新增或修改业务逻辑、算法或 Java 源码
- **THEN** 交付证据 MUST 记录纯依赖配置豁免，并以测试、元数据、闭包和消费者验证替代 60% 代码覆盖率报告

#### Scenario: 准备交付变更
- **WHEN** 日志依赖替换准备完成
- **THEN** 所有受影响文档 MUST 描述实际 GAV、backend 选择、官方/NES Spring Boot 边界、跨仓库风险和回滚方法，OpenSpec strict validation MUST 通过

### Requirement: Rest Client 对齐不得破坏 NES JCL 替换门禁
在切换到 NES Rest Client 后，日志集成能力 SHALL 继续要求：标准 Commons Logging 被排除、NES Spring JCL 为唯一 `org.apache.commons.logging.*` 提供者。即使兄弟仓库 POM 仍声明 HttpComponents 所需的 `commons-logging`，本仓库 MUST 在消费侧保持 exclusion + NES JCL，除非经独立批准变更策略。

#### Scenario: 对齐后复验 LoggingBridgeTest
- **WHEN** 完成 NES Rest Client 依赖切换
- **THEN** 既有 JCL 契约测试 MUST 仍然通过，且 runtime MUST 不含标准 Commons Logging

