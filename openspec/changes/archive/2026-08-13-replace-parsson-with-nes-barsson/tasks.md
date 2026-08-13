## 1. 实施前置与供应链核对

- [x] 1.1 记录 Git 分支、工作区与活动 OpenSpec，确认不会覆盖无关修改；只读核对 Barsson 仓库文档，不修改外部仓库
- [x] 1.2 保存当前官方 `org.eclipse.parsson:parsson:1.0.5` 基线（依赖声明、用途、与 `jakarta.json-api` 关系）
- [x] 1.3 从私服/本地 Maven 解析 `cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT`（若存在 RELEASE 则记录并请示是否改钉），校验 POM、JAR、checksum、许可证与 class major
- [x] 1.4 向用户提交精确 GAV、SNAPSHOT/RELEASE 边界、Impact Analysis 摘要、测试计划、覆盖率豁免与回滚计划；取得明确 apply 批准前不修改构建脚本或测试源码

## 2. 测试先行

- [x] 2.1 新增 JSON-P provider 契约测试：验证默认 `JsonProvider` 来自 Barsson、官方 Parsson 不在 runtime、SPI/初始化可用
- [x] 2.2 在旧官方 Parsson 闭包下运行该测试，确认按预期失败并记录原因
- [x] 2.3 确认测试不引入额外 JSON provider、不打印凭据/payload，并符合现有 JUnit 结构

## 3. 依赖与仓库配置

- [x] 3.1 将 `api("org.eclipse.parsson:parsson:1.0.5")` 替换为精确 NES Barsson `api` 依赖
- [x] 3.2 根构建 `exclusiveContent` 增加 `cn.bjca.footstone.barsson` group；不提交私服 URL/用户名/密码
- [x] 3.3 运行新增测试由红转绿，并运行受影响的 JSON/mapper 定向测试（若用户禁止 Gradle，则改用已批准的替代验证并记录）
- [x] 3.4 审查 diff：确认未修改业务/生成源码、Rest Client、JCL、GAV、Makefile、外部仓库

## 4. 闭包、元数据与安全

- [x] 4.1 确认 runtime 含精确 Barsson、不含官方 Parsson，且未意外引入 media/聚合制品
- [x] 4.2 检查发布候选 POM/Gradle metadata 正确传播 Barsson 与 `jakarta.json-api`
- [x] 4.3 对 Barsson JAR 做 SCA；无法识别内部 GAV 时完成手工映射，禁止用改名判定安全
- [x] 4.4 申请并记录 60% 覆盖率豁免与替代证据

## 5. 消费者与 Java 8

- [x] 5.1 普通 Maven 消费者验证解析 Barsson、JSON-P 初始化与最小客户端路径
- [x] 5.2 Java 8 代表性验证：运行 class major 与最小初始化（或记录已有等价证据）
- [x] 5.3 记录未执行项（例如 Gradle 消费者/容器集成）且不得宣称全量通过

## 6. 文档与终检

- [x] 6.1 更新 `doc/COMPONENTS.md`：官方 Parsson → NES Barsson，记录 GAV、许可证、Java 8、SNAPSHOT/RELEASE
- [x] 6.2 更新 `doc/VULNERABILITY_REPORT.md` 与相关 CVE 表述，反映强制闭包与手工映射
- [x] 6.3 更新 `doc/CROSS_REPOSITORY_COMPATIBILITY.md`、`IMPACT_ANALYSIS.md`、`QUICK_START.md`、`USER_MANUAL.md`、`TESTING.md`
- [x] 6.4 保持本 change 不扩展为 Rest Client 对齐、本仓库 NES GAV 或 Makefile
- [x] 6.5 运行 `openspec validate replace-parsson-with-nes-barsson --strict`，检查链接/GAV/术语，审查 Git 范围无密钥
- [x] 6.6 提交用户审核；未获确认前不归档，也不启动 Rest Client 对齐。**已确认（2026-08-13）**：接受 SNAPSHOT 交付；批准归档；随后开 Rest Client 对齐 propose
