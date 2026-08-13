# java-api-client-maintenance-governance Specification

## Purpose
TBD - created by archiving change establish-java-api-client-maintenance-baseline. Update Purpose after archive.
## Requirements
### Requirement: Java API Client 维护范围必须以正式发布制品定义
项目 SHALL 将 `co.elastic.clients:elasticsearch-java`、其正式生产运行时依赖以及明确支持的可选 JSON mapper 集成纳入维护分析，并 MUST 将测试、构建插件和外部 Elasticsearch 服务端与生产客户端范围分开记录。

#### Scenario: 识别核心发布制品
- **WHEN** 创建组件清单或变更影响分析
- **THEN** 清单 MUST 以正式 `elasticsearch-java` POM 和 Gradle metadata 为入口，列出强制运行时依赖及其角色

#### Scenario: 识别可选 mapper 集成
- **WHEN** Jackson 或 JSON-B 只在消费者选择对应 mapper 时进入运行时
- **THEN** 项目 MUST 将其列为受支持可选集成，并 MUST NOT 与默认强制闭包混为同一依赖类别

### Requirement: 所有需求和变更必须使用完整 OpenSpec 流程
任何文档规则、依赖升级、漏洞评估、补丁 backport、GAV 调整、Makefile、Wrapper 或发布改造 MUST 具备 proposal、design、specs 和 tasks，并 MUST 在实施完成后更新证据和归档状态。

#### Scenario: 提出新的维护变更
- **WHEN** 发现需要修改文档、源码、生成代码、依赖、构建或发布配置
- **THEN** 实施开始前 MUST 创建对应 OpenSpec change 并完成 apply 所需工件

#### Scenario: 一个需求包含多个风险主题
- **WHEN** 同一目标同时涉及维护基线、GAV 重命名、依赖升级和 Makefile
- **THEN** 不同主题 MUST 拆分为可独立审批、测试和回滚的 change

### Requirement: 实质修改前必须完成解释、影响分析和明确审批
任何 Java 源码、生成代码、Kotlin DSL、依赖版本、Gradle Wrapper、Makefile、发布坐标或 Nexus 配置修改 MUST 先说明问题原因、推荐与备选方案、预期影响、上下游模块、潜在风险、测试和回滚计划，并 MUST 获得用户明确同意。

#### Scenario: 调查确认客户端安全缺陷
- **WHEN** CVE 分析确认漏洞适用于客户端代码或运行时闭包
- **THEN** 项目 MUST 先提交原因、方案、Impact Analysis 和验证计划，且在明确批准前 MUST NOT 修改实现

#### Scenario: 准备大范围或破坏性变更
- **WHEN** 变更可能影响大量生成文件、发布制品、历史兼容性或外部仓库
- **THEN** 项目 MUST 提示用户检查 Git 分支、工作区状态和备份，并在确认后继续

### Requirement: 客户端实现必须遵循 TDD 和覆盖率门禁
新增或修改客户端核心逻辑 MUST 先增加可失败的测试，再编写最小实现，并 MUST 为新增核心业务逻辑和复杂算法提供不低于 60% 的测试覆盖率；纯配置、文档和简单数据模型可以在 Impact Analysis 中申请豁免。

#### Scenario: Backport 客户端安全补丁
- **WHEN** 获批实施一个客户端 CVE 修复
- **THEN** tasks MUST 先包含复现或回归测试，再包含实现修改和完整回归验证

#### Scenario: 申请覆盖率豁免
- **WHEN** 变更仅涉及无业务分支的配置、发布元数据或简单模型
- **THEN** 交付证据 MUST 记录豁免范围、理由和替代验证方式

### Requirement: 代码和安全设计必须遵循现有项目规范
新增代码 MUST 遵循现有命名、异常处理、日志、builder、JSON 映射和依赖管理模式；新增注释 MUST 优先使用中文；未经明确批准 MUST NOT 引入项目未使用的第三方库或设计模式。设计阶段 MUST 分析不可信 JSON、资源消耗、注入、SSRF、凭据泄露、越权 API 调用和依赖供应链风险。

#### Scenario: 新增安全边界注释
- **WHEN** 新逻辑需要解释输入限制、兼容原因或生成代码例外
- **THEN** 注释 MUST 优先使用中文，同时保留 API、协议、字段、CVE/CWE 和类名等专业术语原文

#### Scenario: 建议新增第三方库
- **WHEN** 修复方案依赖仓库当前未使用的第三方库
- **THEN** design MUST 对比无新增依赖方案，并在获得明确批准前不得引入

### Requirement: 生成代码修改必须具备可重放证据
任何对 `co.elastic.clients.elasticsearch` 生成区域的修改 MUST 记录生成来源、无法在生成器实施的原因、补丁重放方式、重新生成覆盖风险和生成后验证，不得把直接修改生成文件视为无需额外治理的普通源码变更。

#### Scenario: 需要修改生成 endpoint 或模型
- **WHEN** 安全或兼容修复触及生成类
- **THEN** OpenSpec design 和 tasks MUST 包含 generator/specification 来源分析、补丁重放方案和代表性序列化回归测试

#### Scenario: 上游重新生成代码
- **WHEN** 后续同步上游生成结果
- **THEN** 验证 MUST 检查 NES 补丁是否被覆盖或重复应用，并在缺失时阻止交付

