# java-api-client-build-validation Specification

## Purpose
TBD - created by archiving change establish-java-api-client-maintenance-baseline. Update Purpose after archive.
## Requirements
### Requirement: 构建必须使用 Wrapper 声明的精确 Gradle 分发包
项目 SHALL 以 `gradle/wrapper/gradle-wrapper.properties` 的 `distributionUrl` 为 Gradle 版本和分发类型依据。本地缓存预热 MUST 使用相同版本和相同 `bin`/`all` 类型的文件，其他版本不得视为等价满足。

#### Scenario: 本地存在精确分发包
- **WHEN** `~/dev` 或指定目录存在 `gradle-7.5.1-bin.zip` 且 ZIP 完整性和批准的校验规则通过
- **THEN** 后续获批的准备流程 MAY 使用该文件预热 Wrapper 缓存

#### Scenario: 本地只有其他 Gradle 版本
- **WHEN** 目录中只存在 7.6.3、8.x 或其他分发类型
- **THEN** 前置检查 MUST 报告精确缺失文件，并 MUST NOT 将其他版本标记为满足 Wrapper 要求

### Requirement: 可选预热入口必须与 Makefile 对齐
当仓库提供 `setup-gradle` 时，该入口 SHALL 遵守 Wrapper 精确分发包规则，并 MUST 可通过环境变量选择本地 ZIP 搜索目录，不得把用户主目录绝对路径硬编码进仓库文件。

#### Scenario: 通过环境变量指定本地 ZIP 目录
- **WHEN** 调用者设置 `LOCAL_GRADLE_DIR` 指向含精确 `gradle-7.5.1-bin.zip` 的目录
- **THEN** 预热流程 MUST 使用该目录中的文件且仓库跟踪配置保持无个人路径

### Requirement: 构建环境不得固化个人机器路径
仓库脚本和跟踪配置 MUST NOT 写入用户目录、SDKMAN 候选目录或工作站专属的绝对 `JAVA_HOME`、Gradle 路径。构建 SHALL 从调用环境和项目工具配置发现可用 Java；编译和测试中间产物 MAY 使用默认路径。

#### Scenario: 开发者使用 SDKMAN Java
- **WHEN** 调用者通过 SDKMAN 选择 JDK 11 或其他获支持版本
- **THEN** Gradle Wrapper MUST 使用调用环境且无需修改仓库文件

#### Scenario: 使用默认中间目录
- **WHEN** 执行编译、测试和发布候选验证
- **THEN** 任务 MAY 使用 Gradle 默认缓存、`build/` 和测试结果目录

### Requirement: JDK 验证必须覆盖构建与目标兼容边界
项目 MUST 记录构建 JDK 和目标 Java 兼容性。默认维护验证 SHALL 包含与现有 CI 一致的 JDK 11；JDK 17 MAY 作为补充构建；Java 8 SHALL 用于字节码或代表性消费者运行兼容验证，而不得在不支持时强行运行 Gradle 7.5.1。

#### Scenario: 执行标准维护构建
- **WHEN** 运行默认 check 或 build 门禁
- **THEN** 测试证据 MUST 记录实际 JDK，并 MUST 至少覆盖 JDK 11

#### Scenario: 验证 Java 8 兼容
- **WHEN** 变更影响公共 API、字节码、依赖或发布 POM
- **THEN** 验证 MUST 检查 Java 8 目标字节码和代表性 Java 8 消费者，或记录明确批准的阻塞与豁免

### Requirement: 测试必须按外部环境和风险分层
项目 SHALL 区分无 Docker 单元测试、需要 Elasticsearch/Testcontainers 的集成测试、静态检查、发布元数据验证和隔离消费者测试。测试命令和文档 MUST 明确每层的前置条件，且不得把未运行的层声明为通过。

#### Scenario: 运行无 Docker 快速反馈
- **WHEN** 开发者只具备 JDK 和 Gradle 环境
- **THEN** 测试指南 MUST 提供不启动 Testcontainers 的可复现目标或明确当前无法可靠分离的限制

#### Scenario: 运行完整客户端测试
- **WHEN** Docker daemon 和所需 Elasticsearch 镜像可用
- **THEN** 验证 MUST 包含使用 `ElasticsearchTestServer` 的集成测试并记录镜像版本和结果

#### Scenario: Docker 环境不可用
- **WHEN** 必需集成测试因 Docker 或镜像不可用而未执行
- **THEN** 任务 MUST 记录未验证范围，不得宣称完整测试通过

### Requirement: 客户端变更必须执行风险相称的验证
验证计划 MUST 优先覆盖发生变化的代码区域，并根据影响扩展到单元测试、序列化、transport、依赖树、POM、JAR 内容、集成测试和 Maven/Gradle 消费者。高风险安全、生成代码、依赖或发布变更 MUST 包含代表性下游验证。

#### Scenario: 仅修改治理或 CVE 文档
- **WHEN** change 不修改源码、依赖或构建配置
- **THEN** 验证 MUST 至少检查文档链接、模板字段、状态、统计、版本、GAV 描述和 OpenSpec 一致性

#### Scenario: 修改 JSON 解析或 transport 实现
- **WHEN** 变更影响 `json`、`transport` 或不可信响应解析
- **THEN** 验证 MUST 包含对应失败测试、单元测试、异常输入和必要的 Elasticsearch 集成测试

#### Scenario: 修改生成模型或 endpoint
- **WHEN** 变更触及生成的请求、响应或 endpoint 定义
- **THEN** 验证 MUST 包含代表性序列化、反序列化、路径、查询参数和生成补丁重放检查

#### Scenario: 修改依赖或发布 GAV
- **WHEN** 变更影响依赖版本、POM、Gradle metadata 或发布坐标
- **THEN** 验证 MUST 包含依赖树、许可证、重复类、JAR package 和隔离 Maven/Gradle 消费者

### Requirement: 测试证据和覆盖率必须可审计
每个实现 change MUST 记录执行命令、JDK/Gradle 版本、通过和失败结果、Docker/镜像状态、未执行项及原因。新增核心业务逻辑或复杂算法 MUST 达到 60% 及以上测试覆盖率，或者记录获批准的豁免。

#### Scenario: 修复任务准备交付
- **WHEN** 客户端实现 change 准备完成
- **THEN** OpenSpec evidence 或交付记录 MUST 包含测试命令、结果摘要、覆盖率和剩余未验证范围

#### Scenario: 必需测试环境缺失
- **WHEN** 精确 Gradle、JDK、兄弟仓库制品、Docker、私服或镜像不可用
- **THEN** 对应任务 MUST 保持未完成并明确记录阻塞条件

### Requirement: 依赖变更必须维护供应链验证信息
任何新增、升级或替换第三方或 NES 依赖 MUST 验证正式 POM、Gradle metadata、校验信息、许可证、最终解析版本和来源仓库，并 MUST 避免在日志中暴露仓库凭据。

#### Scenario: 切换到 NES Low Level REST Client
- **WHEN** `elasticsearch-java` 依赖从官方 7.17.18 切换到兄弟仓库 NES 7.17.29
- **THEN** 变更 MUST 验证 GAV、POM、Gradle metadata、Java 8 兼容、HttpComponents 闭包、重复类和消费者 smoke test

#### Scenario: 依赖需要从内网私服获取
- **WHEN** 本地缓存不存在但 Maven settings 配置的内部仓库可用
- **THEN** 构建 MAY 使用 Maven/Gradle 获取依赖，但日志 MUST NOT 回显用户名、密码或 token

