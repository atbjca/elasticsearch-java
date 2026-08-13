## 1. 实施前置与供应链证据

- [x] 1.1 记录 apply 开始时的 Git 分支、工作区、维护基线 change 状态和已有未跟踪目录，确认不会覆盖用户修改；如分支或范围异常则停止实施
- [x] 1.2 核对当前 `runtimeClasspath`、Rest Client 7.17.18 正式 POM 和 `BulkIngester` 日志调用，保存 `commons-logging:1.1.3` 的替换前基线
- [x] 1.3 从当前 Maven settings 解析 `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`，校验远端 POM、Gradle metadata、JAR checksum、Apache-2.0 许可证、class major 52 和 `LogFactory` service
- [x] 1.4 记录当前远端/Gradle JAR SHA-256 `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b`、历史 Maven 缓存 SHA-256 `c87ffde323b2d5a0da5bdb015c36a5895d513f84553a317e489756ec52219682`、class CRC 一致和 RELEASE 覆盖事实；经用户明确批准接受当前制品并保留可变 RELEASE 风险
- [x] 1.5 向用户提交问题原因、精确 GAV、依赖修改、NES/官方 Spring Boot 边界、Impact Analysis、breaking 风险、测试、覆盖率豁免和回滚计划；取得明确 apply 批准前不修改 `java-client/build.gradle.kts` 或测试源码
- [x] 1.6 记录 Gradle 不读取 Maven mirror 导致内部制品解析失败的问题，确认用户级 Gradle properties 已提供私服参数，并取得增加受限依赖仓库的补充批准

## 2. 测试先行的日志桥接契约

- [x] 2.1 在现有 JUnit 5 结构中先增加日志兼容测试，验证 Spring `LogAdapter` 身份、`LogFactory#getLog` 初始化、`BulkIngester` class loading 和 `org/apache/commons/logging/Log.class` 资源唯一性
- [x] 2.2 在旧 `commons-logging:1.1.3` 闭包下运行新增测试，确认至少因缺少 Spring `LogAdapter` 而按预期失败，并保存失败命令与原因
- [x] 2.3 复核测试只覆盖本项目依赖的常用 JCL 契约，不依赖私有实现方法、不打印凭据或 payload，也不引入新的日志 backend/provider

## 3. 最小依赖实现

- [x] 3.1 在 `java-client/build.gradle.kts` 的 Rest Client `api` dependency 上仅排除 `commons-logging:commons-logging`，不得增加全局 configuration exclude
- [x] 3.2 增加精确 `api("cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1")`，不添加 Log4j2、Logback、SLF4J provider/binding 或其他 bridge
- [x] 3.3 在根 `build.gradle.kts` 中从 `nexusPublicUrl`、`nexusUsername`、`nexusPassword` Gradle properties 创建仅限 `cn.bjca.footstone.bpring` 的依赖仓库；不得提交属性值或修改发布仓库
- [x] 3.4 运行新增日志兼容测试并确认由红转绿，再运行受影响的 BulkIngester、transport 和 Rest Client 目标测试
- [x] 3.5 审查源码 diff，确认 `BulkIngester`、生成代码、公共 API、JSON/transport、GAV、Wrapper、Makefile、发布仓库和兄弟仓库均未修改

## 4. 运行时闭包与发布元数据验证

- [x] 4.1 解析 `runtimeClasspath` 和 `dependencyInsight`，确认包含精确 NES `spring-jcl`、不含标准 Commons Logging，且默认闭包没有被动引入日志 backend
- [x] 4.2 枚举 runtime JAR 和 `org/apache/commons/logging/Log.class` 资源，确认恰好一个 NES `spring-jcl` 提供者且不存在官方 Spring JCL、标准 Commons Logging 或重复 classes
- [x] 4.3 生成本地发布候选 POM 和 Gradle metadata，确认 Rest Client exclusion 与 NES `spring-jcl` compile/runtime dependency 均正确传播
- [x] 4.4 检查主 JAR、sources、Javadoc、manifest、LICENSE/NOTICE 和依赖许可证报告，确认不把日志 bridge classes 打入 Java API Client 主 JAR
- [x] 4.5 对发布候选和目标远端 `spring-jcl` 执行 SCA；扫描器无法识别内部 GAV 时，按 Spring JCL 5.3.39 源码、差异和公告完成手工映射，禁止用 GAV 变化判定安全

## 5. 隔离消费者与兼容矩阵

- [x] 5.1 建立普通非 Spring Maven 消费者，只声明 Java API Client，验证解析唯一 NES `spring-jcl`、JUL 回退、编译和最小客户端初始化
- [x] 5.2 ~~建立普通非 Spring Gradle 消费者，重复验证 runtime tree、唯一 `Log.class`、JUL 回退和客户端初始化~~ **已取消（2026-08-13 用户批准）**：与已完成的普通 Maven 消费者（5.1）同质；本 change 以 Java 8 运行可用为准，不要求重复 Gradle 消费者。不得将本项勾选解读为已执行 Gradle 消费者验证
- [x] 5.3 建立 NES Spring Boot 2.7 消费者，验证官方 Spring 坐标已映射到 NES fork、标准 Commons Logging 被排除、仅保留一个 NES `spring-jcl` 并接入默认 SLF4J/Logback
- [x] 5.4 建立官方 Spring Boot 2.7 消费者，先证明未治理时官方/NES `spring-jcl` 双 JAR 风险，再按文档显式排除或替换官方 `spring-jcl` 并验证唯一 NES provider
- [x] 5.5 在 Java 8 代表性消费者中验证入口制品、NES `spring-jcl` 和最小初始化，确认全部运行 class major 不高于 52
- [x] 5.6 检查 Maven/Gradle/NES Boot/官方 Boot 消费者均未形成 `log4j-to-slf4j` 与反向 bridge 回路或多个 SLF4J provider，并记录未覆盖的可选 backend 范围。**本轮范围**：已核对普通 Maven、NES Boot、官方 Boot（修正后）；**Gradle 消费者未执行且 5.2 已取消**。未覆盖：应用自选 Log4j2-only、多 SLF4J binding 冲突等可选 backend 组合（库本身不打包 backend，属应用责任，已写入 TESTING/USER_MANUAL）

## 6. 构建回归与覆盖率豁免

- [x] 6.1 ~~使用 Gradle Wrapper 7.5.1 和 JDK 11 运行编译、目标测试、Checkstyle、Forbidden APIs 与相关 `check` 门禁，记录命令和结果~~ **已取消（2026-08-13 用户批准）**：本 change 验收以 Java 8 运行可用（任务 5.5）及既有替换期目标测试证据为准，不要求本轮重跑 JDK 11 Wrapper 全量门禁。不得将本项勾选解读为已执行 6.1
- [x] 6.2 ~~使用 JDK 17 执行补充构建验证，并以 Java 8 字节码/消费者结果证明目标兼容；不得用 JDK 17 替代 JDK 11 基线~~ **已取消（2026-08-13 用户批准）**：本 change 验收以 Java 8 运行可用（任务 5.5）为准，不要求 JDK 17 补充构建；不得将本项勾选解读为已执行 JDK 17 验证
- [x] 6.3 Docker 和 Elasticsearch 7.17.10 镜像可用时运行受影响 Rest Client/Bulk 集成测试；不可用时记录未执行范围且不得宣称全量测试通过
- [x] 6.4 记录本变更没有新增业务逻辑、算法或 Java 实现，申请 60% 覆盖率豁免，并以失败测试先行、目标测试、闭包、元数据、重复类和消费者验证作为替代证据

## 7. 文档与跨仓库同步

- [x] 7.1 更新 `doc/COMPONENTS.md`，将强制闭包中的 Commons Logging 替换为 NES `spring-jcl`，记录精确 GAV、来源、许可证、Java 8、backend-neutral 和维护状态
- [x] 7.2 更新 `doc/VULNERABILITY_REPORT.md`，重扫强制闭包并记录内部 GAV 手工映射、SCA 局限和 GAV 重命名不是漏洞修复证据
- [x] 7.3 更新 `doc/CROSS_REPOSITORY_COMPATIBILITY.md` 和 `doc/IMPACT_ANALYSIS.md`，记录未来 NES Rest Client 不得重新引入 Commons Logging、Spring fork 发布前置和官方/NES Boot 重复类风险
- [x] 7.4 更新 `doc/QUICK_START.md` 和 `doc/USER_MANUAL.md`，说明普通 Java JUL、NES Boot 默认日志、Log4j2/SLF4J 选择及官方 Boot 必需的排除/替换步骤
- [x] 7.5 更新 `doc/TESTING.md`，增加日志依赖树、class resource 唯一性、backend 回路、三类消费者和回滚验证命令
- [x] 7.6 在全部文档中保持当前 Java API Client GAV `co.elastic.clients:elasticsearch-java:7.17.29`、Rest Client 7.17.18 和计划 NES GAV 尚未实施/发布的事实，不得把本日志 change 扩展为 GAV、Makefile 或 Rest Client 对齐

## 8. 最终一致性与用户审核

- [x] 8.1 校验 OpenSpec proposal、design、spec、tasks 与实际 dependency tree、测试和文档一致，运行 strict validation 并修正全部结构问题
- [x] 8.2 校验所有 Markdown 本地链接、GAV、版本、checksum、依赖类别和日志 backend 表述，确认不再把 `commons-logging:1.1.3` 描述为当前交付闭包
- [x] 8.3 审查 Git diff 和未跟踪文件，确认变更仅包含获批测试、根与 `java-client` 构建配置、OpenSpec 和相关 `doc/` 文档，不含 Java/生成源码、GAV、Wrapper、Makefile、发布仓库、外部仓库或任何私服属性值
- [x] 8.4 向用户提交依赖替换、TDD 证据、消费者矩阵、供应链校验、覆盖率豁免、剩余风险和回滚结果供审核；未获明确确认前不归档，也不启动 GAV、Makefile 或兄弟 Rest Client 变更。**已确认（2026-08-13）**：用户批准归档；5.2/6.1/6.2 已按批准取消；不启动 GAV、Makefile 或兄弟 Rest Client 变更
