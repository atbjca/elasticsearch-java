## ADDED Requirements

### Requirement: 构建文档必须记录 Makefile 入口与分层
`doc/TESTING.md`（及受影响的 Quick Start / User Manual）SHALL 记录 `make help` 与主要目标（含 `deploy`），并 MUST 区分 `test-unit`（无 Docker）与可能需要 Docker 的全量 `test`。文档 MUST 说明 deploy 所需 Gradle 属性名，MUST NOT 写入真实私服 URL/凭据，MUST NOT 把非 SNAPSHOT 坐标描述为已发布。

#### Scenario: 开发者查找常用命令
- **WHEN** 打开 TESTING 指南
- **THEN** 文档 MUST 给出 Makefile 入口示例（含 `make deploy`），并说明与直接 `./gradlew` 的关系
