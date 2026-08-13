## 1. 实施前置与事实基线

- [x] 1.1 记录 apply 开始时的 Git 分支、工作区状态、官方标签、浅克隆状态和已有未跟踪目录，确认不会覆盖用户现有修改
- [x] 1.2 向用户提交本 change 的问题原因、文档范围、跨仓库影响、风险、验证和回滚计划，并在获得明确 apply 批准前不创建 `doc/` 交付文件
- [x] 1.3 核对 `config/version.txt`、正式 7.17.29 POM、Gradle metadata 和 `java-client/build.gradle.kts`，确认当前入口 GAV 与 Low Level REST Client 7.17.18 事实
- [x] 1.4 枚举正式 compile/runtime 依赖、compileOnly mapper、测试依赖和构建插件，形成强制闭包、可选集成和非生产依赖的分层输入
- [x] 1.5 核对 `gradle-7.5.1-bin.zip` 的文件名、ZIP 完整性和 SHA-256，记录 JDK 11/17/8 可用性、Wrapper 配置和当前未声明 `distributionSha256Sum` 的事实
- [x] 1.6 盘点生成代码与手写代码边界，记录外部 generator/specification 缺失、重新生成覆盖和补丁重放风险

## 2. 维护治理与影响分析文档

- [x] 2.1 创建 `doc/REQUIREMENTS.md`，固化完整 OpenSpec、人工审批、Impact Analysis、TDD、60% 覆盖率、中文注释、安全设计、第三方依赖和文档同步要求
- [x] 2.2 创建 `doc/IMPACT_ANALYSIS.md`，列出 Java API Client、Low Level REST Client 兄弟仓库、Elasticsearch 服务端、下游 Maven/Gradle 消费者和发布流程的影响边界
- [x] 2.3 在需求和影响文档中明确不同风险主题必须拆分 change，进入 apply 不等于取得源码、依赖、构建、GAV、Makefile 或发布修改授权
- [x] 2.4 在治理文档中增加生成代码专用门禁，包括来源、不可在生成器修复的原因、补丁重放、重新生成验证和序列化回归要求
- [x] 2.5 确认本基线变更不修改 Java/Kotlin DSL、生成代码、依赖版本、Wrapper、`.gitignore`、Makefile、发布 GAV 或外部仓库

## 3. 组件清单与跨仓库兼容基线

- [x] 3.1 创建 `doc/COMPONENTS.md`，记录核心制品、强制运行时依赖、Jackson/JSON-B 可选集成、测试/构建依赖、许可证、Java 兼容和维护状态
- [x] 3.2 在组件文档中绘制 `elasticsearch-java -> Low Level REST Client -> Elasticsearch 服务端` 关系，并明确 HLRC、Sniffer 和服务端发行物不由本仓库发布
- [x] 3.3 创建跨仓库兼容说明，记录当前 `elasticsearch-java:7.17.29 -> elasticsearch-rest-client:7.17.18` 关系和兄弟仓库 7.17.29 维护状态
- [x] 3.4 记录已确认的目标 GAV `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1`，明确当前尚未实施或发布
- [x] 3.5 记录后续 NES 依赖闭环、重复类、Maven/Gradle 消费者、发布顺序和 RELEASE 不得引用 SNAPSHOT 的验证要求

## 4. 漏洞治理与首批证据文档

- [x] 4.1 创建 `doc/VULNERABILITY_REPORT.md`，包含基线、入口 GAV、范围、六态模型、强制闭包与可选集成分层、统计、剩余风险和下一步行动
- [x] 4.2 创建 `doc/CVE/TEMPLATE.md`，覆盖 CVE/CWE/CVSS、依赖路径、启用条件、执行 JVM、客户端暴露面、服务端边界、判定、措施、证据、来源和检索日期
- [x] 4.3 使用正式 POM/runtime tree、可选 mapper 组合、现有 SCA 输入和权威公告生成首批候选清单，并将测试、Testcontainers、构建插件和纯服务端候选分开
- [x] 4.4 对每个纳入范围的候选完成当前代码、依赖版本、触发条件和执行角色核验，并创建独立 `doc/CVE/CVE-*.md` 文件
- [x] 4.5 将每个正式结论归一化为 `✅已修复`、`⬜免疫`、`❌不适用`、`🔧修复中`、`⚠️已缓解` 或 `⏸️暂缓`，禁止使用“待评估”作为最终状态
- [x] 4.6 对客户端可构造但仅在服务端执行的漏洞记录双层结论，并交叉引用兄弟仓库或服务端风险，禁止客户端结论被用于服务端豁免
- [x] 4.7 将独立 CVE 和无 CVE 编号的安全公告同步到总览，分别统计强制闭包、可选集成和非 CVE 公告
- [x] 4.8 明确 GAV 重命名不是漏洞修复证据，所有状态继续以代码、版本、可达路径和测试为准

## 5. 用户与开发者文档

- [x] 5.1 创建 `doc/QUICK_START.md`，提供当前官方 GAV 的 Maven/Gradle 示例、mapper 选择、客户端初始化关闭、依赖树检查和最小安全配置
- [x] 5.2 在 Quick Start 中单独记录已确认但尚未可用的 NES GAV，禁止把计划 `7.17.29-nes.patch.1` 描述为已发布 RELEASE
- [x] 5.3 创建 `doc/USER_MANUAL.md`，说明客户端选择、兼容性、生命周期、认证、TLS、超时、连接池、异步和 Bulk、安全注意事项、升级策略与排障
- [x] 5.4 创建 `doc/TESTING.md`，说明 Gradle 7.5.1、JDK 11 基线、Java 8 兼容、JDK 17 补充验证、无 Docker/有 Docker 测试分层和 Testcontainers 镜像要求
- [x] 5.5 在测试文档中记录依赖树、POM、Gradle metadata、JAR、许可证、生成代码、覆盖率和隔离 Maven/Gradle 消费者的后续验证方法
- [x] 5.6 在用户文档中明确本基线不提供 Makefile，Makefile 与本地 Gradle 预热脚本必须由后续独立 OpenSpec change 实施

## 6. 一致性验证与用户审核

- [x] 6.1 校验 `VULNERABILITY_REPORT.md` 中每个 CVE 链接存在、每个独立文档恰好被索引一次、状态和依赖类别一致
- [x] 6.2 校验六态统计、强制闭包/可选集成分组和非 CVE 公告计数与独立文件一致
- [x] 6.3 校验 REQUIREMENTS、COMPONENTS、IMPACT_ANALYSIS、QUICK_START、USER_MANUAL、TESTING 和 CVE 文档对版本、GAV、跨仓库边界和发布状态的描述一致
- [x] 6.4 校验当前事实始终为官方 `co.elastic.clients:elasticsearch-java:7.17.29` 和 Rest Client 7.17.18，计划 NES GAV 不得被描述为已安装或已发布
- [x] 6.5 运行 Markdown 本地链接、模板字段、OpenSpec status 和 strict validation，修正所有 Requirement、Scenario 和结构问题
- [x] 6.6 审查 Git diff，确认本变更只包含获批的 OpenSpec 与 `doc/` 文档，不含源码、依赖、Wrapper、Makefile、`.gitignore`、GAV 或发布配置修改
- [x] 6.7 向用户提交维护范围、Impact Analysis、Gradle 前置条件、首批 CVE 结论、跨仓库风险和验证结果供审核；未获明确确认前不归档且不启动 GAV、Makefile 或代码修复 change
