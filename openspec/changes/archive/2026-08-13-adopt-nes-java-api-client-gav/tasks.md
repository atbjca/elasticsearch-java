## 1. 实施前置

- [x] 1.1 记录 Git 分支、工作区与活动 OpenSpec；确认无 RELEASE 交付目标（仅 SNAPSHOT）
- [x] 1.2 保存当前官方入口基线：`co.elastic.clients:elasticsearch-java`、`config/version.txt=7.17.29`、publication `artifactId`
- [x] 1.3 确认底层 NES Rest Client / Barsson / JCL 仍可解析；不修改兄弟仓库
- [x] 1.4 取得用户明确 apply 批准前不修改构建脚本、版本文件或测试源码

## 2. 测试先行

- [x] 2.1 新增 NES GAV 契约测试：默认 `group`/`version`、publication 坐标、POM 含 NES Rest Client 且无官方 Rest Client/Parsson
- [x] 2.2 在旧官方 GAV 配置下运行该测试，确认按预期失败并记录原因
- [x] 2.3 确认 `LoggingBridgeTest` / `JsonpProviderBridgeTest` / `RestClientAlignmentTest` 仍为必跑门禁；测试不打印凭据

## 3. GAV 与 publication

- [x] 3.1 将根 `group` 改为 `cn.bjca.footstone.blasticsearch.client`；`config/version.txt` 改为 `7.17.29-nes.patch.1`（默认得 `-SNAPSHOT`）
- [x] 3.2 将 `java-client` Maven publication 的 `artifactId` 改为 `bjca-footstone-blasticsearch-java`，并更新 POM 名称/描述等元数据（不写入私服凭据）
- [x] 3.3 运行新测试由红转绿；复跑既有桥接/对齐测试
- [x] 3.4 生成本地 `build/repository` 产物并核对路径、POM、`.module`、JAR
- [x] 3.5 审查 diff：未改业务/生成源码语义、未实施 Makefile、未宣称非 SNAPSHOT RELEASE、未改外部仓库

## 4. 消费者与兼容

- [x] 4.1 普通 Maven 消费者（本地仓库）解析 NES 入口 SNAPSHOT，确认底层闭环与 JCL 唯一
- [x] 4.2 Java 8 代表性验证（字节码/smoke）
- [x] 4.3 记录未执行项（Gradle 消费者、Testcontainers/Docker、远端 deploy、任何 RELEASE）且不得宣称全量/正式发布通过

## 5. 文档与终检

- [x] 5.1 更新 `REQUIREMENTS` / `COMPONENTS` / `CROSS_REPOSITORY` / `VULNERABILITY_REPORT` / `IMPACT_ANALYSIS`
- [x] 5.2 更新 `QUICK_START` / `USER_MANUAL` / `TESTING`；新增或更新 GAV mapping；官方坐标仅作迁移对照
- [x] 5.3 全文禁止把 `7.17.29-nes.patch.1` 写成已发布；明确短期仅 SNAPSHOT
- [x] 5.4 `openspec validate adopt-nes-java-api-client-gav --strict`，链接/GAV/术语检查，Git 范围无密钥
- [x] 5.5 提交用户审核；未获确认前不归档
