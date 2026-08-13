## ADDED Requirements

### Requirement: 跨仓库文档必须将本仓库入口记为 NES SNAPSHOT
当本仓库完成 NES GAV 切换后，跨仓库兼容文档 SHALL 将当前 Java API Client 入口记为 `bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`，并 MUST 说明其依赖 NES Rest Client SNAPSHOT 闭环。官方 `co.elastic.clients:elasticsearch-java:7.17.29` 仅可保留为迁移对照。短期无 RELEASE 时 MUST NOT 宣称本仓库或 Rest Client 的非 SNAPSHOT 坐标已发布。

#### Scenario: 查阅版本矩阵
- **WHEN** 用户查看跨仓库版本关系
- **THEN** 文档 MUST 显示 NES 入口 SNAPSHOT → NES Rest Client SNAPSHOT，并标明双方均为开发制品

#### Scenario: 规划正式发布
- **WHEN** 未来需要非 SNAPSHOT 发布
- **THEN** 文档 MUST 要求独立 RELEASE change，且 RELEASE POM 不得引用内部 SNAPSHOT
