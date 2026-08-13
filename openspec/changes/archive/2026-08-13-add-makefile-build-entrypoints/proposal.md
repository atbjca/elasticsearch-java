## Why

本仓库已完成 NES 依赖对齐与入口 GAV，但日常构建仍依赖手写长 `./gradlew` 命令。现在补齐稳定本地入口（含可选 Gradle 预热），并提供与兄弟仓一致的 `make deploy`，将 SNAPSHOT 发布到 `~/.gradle/gradle.properties` 配置的公司私服。

## What Changes

- 新增根目录 `Makefile`：`help` / `setup-gradle` / `clean` / `check` / `test-unit` / `test` / `build` / `install` / `publish-local` / `deploy` / `tree` / `stop`。
- 新增 `scripts/setup-gradle-local.sh`：预热精确 `gradle-7.5.1-bin.zip`。
- `java-client` publication 增加 `Nes` 仓库：优先 `nesNexusUrl`，否则按版本使用 `nexusSnapshotUrl` / `nexusReleaseUrl`；凭据 `nesNexus*` 或 `nexusUsername`/`nexusPassword`。
- 根任务 `nesJavaClientDeploy`；`make deploy` 为其唯一 Makefile 入口，不被 `build`/`install` 隐式依赖。
- 更新文档。
- **不**修改业务源码、Wrapper 版本、GAV；**不**把非 SNAPSHOT 写成已发布。

## Capabilities

### New Capabilities
- `java-api-client-makefile`: Makefile 稳定入口、Gradle 预热、分层测试与私服 deploy 边界。

### Modified Capabilities
- `java-api-client-build-validation`: 可选 `setup-gradle`；不固化个人路径。
- `java-api-client-user-documentation`: 记录 Makefile 与 deploy 属性名（不含真实 URL/凭据）。

## Impact

- 新增/修改：`Makefile`、`scripts/setup-gradle-local.sh`、`.gitignore`、`java-client`/`root` publishing。
- 副作用：`make deploy` 会向私服写入 SNAPSHOT（或未来经批准的非 SNAPSHOT）。
- 不影响：Java package、依赖闭包坐标语义、兄弟仓库。
