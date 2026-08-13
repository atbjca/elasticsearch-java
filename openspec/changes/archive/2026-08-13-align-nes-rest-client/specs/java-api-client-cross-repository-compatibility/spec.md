## ADDED Requirements

### Requirement: 文档必须反映 NES Rest Client 对齐后的版本矩阵
当本仓库完成 NES Rest Client 对齐后，跨仓库文档 SHALL 将当前底层依赖记为 NES `bjca-footstone-blasticsearch-rest-client` 精确版本，并 MUST 停止把官方 `elasticsearch-rest-client:7.17.18` 描述为当前交付事实。官方坐标仅可保留为迁移对照。

#### Scenario: 查看组件或 Quick Start
- **WHEN** 用户查阅当前依赖关系
- **THEN** 文档 MUST 显示 NES Rest Client GAV/版本，并 MUST 标明 SNAPSHOT 或 RELEASE 状态

#### Scenario: 规划本仓库 NES GAV
- **WHEN** 后续实施 `bjca-footstone-blasticsearch-java`
- **THEN** 文档 MUST 要求默认只依赖 NES Rest Client，不得混入官方 Rest Client
