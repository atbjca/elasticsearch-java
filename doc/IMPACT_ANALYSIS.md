# Makefile / 私服 deploy 影响分析

> Change：`add-makefile-build-entrypoints`（含补齐 `make deploy`）  
> 分析日期：2026-08-13

## 1. 变更摘要

新增根 `Makefile`、`scripts/setup-gradle-local.sh`，以及 `java-client` 的 `Nes` publication 仓库与根任务 `nesJavaClientDeploy`。`make deploy` 从 `~/.gradle/gradle.properties` 读取私服 URL/凭据并上传 NES SNAPSHOT。

## 2. 验证摘要

- `make help` / `setup-gradle` / `test-unit` / `install` 已通过。
- `publishMavenPublicationToNesRepository` 在配置了 `nexusSnapshotUrl` 后出现于任务图。
- 全量 `make test` 因 Docker 未作为门禁。
- 真实 `make deploy` 由维护者显式执行（副作用：远端写入）。

## 3. 剩余风险

- SNAPSHOT 可变；私服覆盖策略取决于 Nexus 配置。
- Wrapper 仍未声明 `distributionSha256Sum`。

## 4. 回滚

删除/还原 Makefile、scripts、Nes publication 配置与文档句；必要时从私服删除对应 SNAPSHOT（按仓库策略）。
