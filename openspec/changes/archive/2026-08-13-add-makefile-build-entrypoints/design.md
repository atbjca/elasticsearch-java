## Context

本仓库构建基线：Gradle Wrapper `7.5.1-bin`、JDK 11 标准构建、目标 Java 8。已有文档描述手写 gradlew 命令，但无 Makefile。兄弟仓库 `elasticsearch-7.17` 有较完整 Makefile（含 deploy）；本仓短期不做 RELEASE/deploy。

## Goals / Non-Goals

**Goals:**
- 提供可发现的 `make help` 与常用本地目标
- `setup-gradle` 可选预热精确 Wrapper ZIP
- 分层：`test-unit` 与全量 `test`
- `install`/`publish-local` 本地安装
- `make deploy` 上传到 `~/.gradle` 配置的 Nexus（SNAPSHOT 开发线）
- 文档同步

**Non-Goals:**
- 不改 Wrapper 版本、不加 `distributionSha256Sum`（可另开 change）
- 不在 apply 验收中强制执行真实 deploy（由维护者显式 `make deploy`）
- 不强制 JaCoCo / 全量 Testcontainers 作为默认 `build`
- 不复制兄弟仓 JDK 17 daemon 矩阵

## Decisions

### 1. Makefile 薄封装，逻辑仍在 Gradle
- 目标只调用 `./gradlew` 已知任务；避免在 Make 中复制业务逻辑。

### 2. 默认 `build` 不含 Docker 集成
- `make build` → setup（可选）+ checkstyle/forbiddenapis 相关 + `test-unit` + 生成 POM/本地 publish 校验。
- `make test` 运行 `:java-client:test`（可能触达 Testcontainers）；文档标明 Docker 前置；失败时不得由 Makefile 静默跳过。

### 3. `test-unit` 使用明确 `--tests` 白名单
- 覆盖：`NesGavAlignmentTest`、`LoggingBridgeTest`、`JsonpProviderBridgeTest`、`RestClientAlignmentTest`、`VersionInfoTest` 等无 Docker 门禁；可后续扩展，但不得把白名单通过写成全量通过。

### 4. `setup-gradle` 发现策略
- 环境变量 `LOCAL_GRADLE_DIR`（默认约定 `$$HOME/dev`）查找 `gradle-7.5.1-bin.zip`，校验已知 SHA-256；拷贝/链接到 Gradle Wrapper dists 缓存。
- 找不到则打印明确错误，不下载任意版本冒充。

### 5. 无 deploy 被普通目标隐式依赖
- `deploy` 是唯一远端写入 Makefile 目标；`build`/`install`/`test-unit` 不得依赖它。

### 6. Nes publication 仓库属性解析
- 与兄弟仓一致：`nesNexusUrl` 优先，否则按版本选 `nexusSnapshotUrl`/`nexusReleaseUrl`；凭据同理。

## Risks / Trade-offs

- [全量 `test` 依赖 Docker] → 文档与 help 标明；默认 `build` 不绑定。
- [预热脚本误用错误 ZIP] → SHA-256 校验 + 精确文件名。
- [白名单漂移] → TESTING 文档列出；变更时同改 Makefile。

## Migration Plan

1. 新增脚本与 Makefile（TDD：先写断言脚本存在/目标输出的轻量检查，或文档驱动验收）。
2. 手动跑 `make help` / `make test-unit` / `make install`。
3. 更新文档；validate。
4. 回滚：删除 Makefile/scripts 并还原文档句。

## Open Questions

- 是否在本 change 固化 Wrapper `distributionSha256Sum`（默认否，保持范围小）。
