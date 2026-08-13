## ADDED Requirements

### Requirement: Rest Client 对齐不得破坏 NES JCL 替换门禁
在切换到 NES Rest Client 后，日志集成能力 SHALL 继续要求：标准 Commons Logging 被排除、NES Spring JCL 为唯一 `org.apache.commons.logging.*` 提供者。即使兄弟仓库 POM 仍声明 HttpComponents 所需的 `commons-logging`，本仓库 MUST 在消费侧保持 exclusion + NES JCL，除非经独立批准变更策略。

#### Scenario: 对齐后复验 LoggingBridgeTest
- **WHEN** 完成 NES Rest Client 依赖切换
- **THEN** 既有 JCL 契约测试 MUST 仍然通过，且 runtime MUST 不含标准 Commons Logging
