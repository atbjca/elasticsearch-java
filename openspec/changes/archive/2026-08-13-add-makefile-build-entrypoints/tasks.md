## 1. 实施前置

- [x] 1.1 记录分支与活动 OpenSpec；确认无远端 deploy / RELEASE 目标
- [x] 1.2 核对 Wrapper 为 `gradle-7.5.1-bin.zip` 与文档中的 SHA-256
- [x] 1.3 取得 apply 批准前不新增 Makefile/scripts

## 2. 脚本与 Makefile

- [x] 2.1 新增 `scripts/setup-gradle-local.sh`（精确 ZIP + SHA-256；支持 `LOCAL_GRADLE_DIR`；中文注释）
- [x] 2.2 新增根 `Makefile`：`help`/`setup-gradle`/`clean`/`check`/`test-unit`/`test`/`build`/`install`/`publish-local`/`deploy`/`tree`/`stop`
- [x] 2.3 `test-unit` 白名单覆盖 NES GAV / JCL / Barsson / Rest Client / VersionInfo 等无 Docker 门禁
- [x] 2.4 验证 `make help`、`make test-unit`；记录 `make test` 是否因 Docker 未跑/失败
- [x] 2.5 验证 `make install` 或 `publish-local` 产出 NES SNAPSHOT 且无凭据写入仓库
- [x] 2.6 增加 `Nes` publication 仓库与 `nesJavaClientDeploy`；验证 `make deploy` 任务图（维护者可显式执行真实上传）

## 3. 文档与终检

- [x] 3.1 更新 `TESTING` / `QUICK_START` / `USER_MANUAL` / `IMPACT_ANALYSIS`
- [x] 3.2 明确 deploy 属性名；未改 GAV/依赖/业务源码；未宣称非 SNAPSHOT 已发布
- [x] 3.3 `openspec validate add-makefile-build-entrypoints --strict`
- [x] 3.4 提交用户审核；未获确认前不归档

