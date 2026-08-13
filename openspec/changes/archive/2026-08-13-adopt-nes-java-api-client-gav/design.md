## Context

本仓库已完成：NES Spring JCL、NES Barsson（SNAPSHOT）、NES Rest Client（SNAPSHOT，策略 A）。发布入口仍为官方 `co.elastic.clients:elasticsearch-java`，版本由 `config/version.txt`（`7.17.29`）+ 默认 `-SNAPSHOT` 或 `VERSION` 环境变量决定；publication 的 `artifactId` 硬编码为 `elasticsearch-java`。

用户明确：短期内不发布 RELEASE。本设计只交付开发 SNAPSHOT 线。

## Goals / Non-Goals

**Goals:**
- 默认构建与本地 `build/repository` publication 使用：
  `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`
- Java package / 公共 API 不变；依赖闭包保持已对齐的 NES Rest Client + Barsson + JCL
- 契约测试证明 GAV/metadata；文档改为真实 SNAPSHOT 入口
- 明确禁止宣称 `7.17.29-nes.patch.1` RELEASE 已发布

**Non-Goals:**
- 不发布、不钉死、不验证任何非 SNAPSHOT RELEASE
- 不实施 Makefile / Wrapper 预热
- 不修改兄弟仓库；不改业务/生成源码语义
- 不强制本次 `make deploy` 到远端（本地 publication / 可选私服 deploy 以用户批准为准）
- 不捆绑 Jackson CVE 升级

## Decisions

### 1. 版本源：把 `config/version.txt` 改为 `7.17.29-nes.patch.1`
- **选择**：根构建继续 `version.txt` + 默认追加 `-SNAPSHOT`（无 `VERSION` 时），与官方逻辑兼容。
- **备选**：仅改 Gradle 硬编码 NES 版本 — 拒绝，易与 `version.txt`/CI 脱节。
- **结果**：默认版本即 `7.17.29-nes.patch.1-SNAPSHOT`。若有人设置 `VERSION=7.17.29-nes.patch.1`，视为未来独立 RELEASE 流程入口，**本 change 文档与任务不得把它当已交付事实**。

### 2. group / artifactId 一并切换
- **选择**：`group = cn.bjca.footstone.blasticsearch.client`，publication `artifactId = bjca-footstone-blasticsearch-java`。
- **备选**：只改 group 保留 `elasticsearch-java` — 拒绝，与已确认产品族命名不一致。

### 3. POM 元数据最小 NES 化
- **选择**：更新 publication POM 的 name/description/url 等为 NES 维护说明，保留 Apache-2.0；不伪造 Elastic 官方 SCM 为唯一真相时可改为本维护仓库说明（若路径敏感则用中性描述）。
- **备选**：原样保留官方 Elastic POM 元数据 — 拒绝，易误导为官方 Central 制品。

### 4. 官方 GitHub Packages / Sonatype 发布目标
- **选择**：本 change 不启用向 Sonatype/官方 GitHub Packages 的正式发布；以 `Build` 本地 repository 与（可选）公司私服为准。不删除现有插件以免过大 diff，但文档标明官方远端发布不在本 change 范围。
- **备选**：立刻改 nexusPublishing 指向公司私服 — 可后续独立 change，避免与 GAV 切换绑死。

### 5. 测试策略（TDD）
- 新增测试：publication/GAV 坐标、POM 中 NES Rest Client 依赖、不得再声明官方 `elasticsearch-java` 入口坐标（作为本模块产物）。
- 复跑：`LoggingBridgeTest`、`JsonpProviderBridgeTest`、`RestClientAlignmentTest`。
- Maven 消费者：隔离解析 NES 入口 SNAPSHOT（本地 `build/repository` 或已 install）。
- Gradle 消费者 / Testcontainers：可选；未跑须记录，不得宣称全量通过。

### 6. 与底层 SNAPSHOT 共存
- Rest Client / Barsson 继续 SNAPSHOT；本仓库 SNAPSHOT POM **允许**依赖兄弟 SNAPSHOT（开发线）。用户已接受短期无 RELEASE。

## Risks / Trade-offs

- [SNAPSHOT 可变] → 文档标明边界；checksum 变化需复验；不宣称生产不可变基线。
- [下游坐标 breaking] → Quick Start/手册给迁移片段；强调排除官方 `elasticsearch-java`。
- [VERSION 环境变量误发非 SNAPSHOT] → 任务与文档写明：无独立 RELEASE 批准不得当作交付；本 change 验证以默认 SNAPSHOT 路径为准。
- [官方 publication 仓库残留] → 文档声明不使用；后续私服发布 change 再收口。

## Migration Plan

1. TDD 红：旧官方 GAV publication 下新测试失败。
2. 改 `group` / `version.txt` / publication `artifactId` 与 POM 元数据。
3. 本地 `publish*ToBuildRepository`（或等价）验证路径与 POM。
4. 消费者 smoke + 既有桥接测试。
5. 同步文档；`openspec validate --strict`。
6. 回滚：恢复 `co.elastic.clients` / `elasticsearch-java` / `config/version.txt=7.17.29`。

## Open Questions

- 是否在本 change 内执行私服 `deploy`（默认：先本地 publication；deploy 需用户另批）。
- POM SCM/URL 具体指向哪份内部文档仓库（实施时按现有文档惯例填写，避免写入私服凭据）。
