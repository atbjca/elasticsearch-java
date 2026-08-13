## 1. 实施前置与供应链核对

- [x] 1.1 记录 Git 分支、工作区与活动 OpenSpec；只读核对 `elasticsearch-7.17` 文档与制品，不修改外部仓库
- [x] 1.2 保存当前官方 `elasticsearch-rest-client:7.17.18` 基线（声明、exclusion、与 NES JCL 关系）
- [x] 1.3 解析 `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`（若有 RELEASE 则请示改钉），校验 POM、JAR、checksum、许可证、传递依赖（含 slf4j-api / commons-logging 声明）与 class major
- [x] 1.4 向用户确认策略 A（exclude + NES JCL）与 SNAPSHOT 边界；取得明确 apply 批准前不修改构建脚本或测试源码

## 2. 测试先行

- [x] 2.1 新增 Rest Client 对齐契约测试：NES JAR 身份、官方 Rest Client 不在 runtime、`RestClient` 类资源唯一
- [x] 2.2 在旧官方 7.17.18 闭包下运行该测试，确认按预期失败并记录原因
- [x] 2.3 确认既有 `LoggingBridgeTest` 仍作为对齐后必跑门禁；测试不打印凭据/payload

## 3. 依赖与仓库配置

- [x] 3.1 将官方 Rest Client 依赖替换为精确 NES Rest Client，并保留 `commons-logging` exclusion
- [x] 3.2 确认 NES JCL 依赖仍存在且版本不变
- [x] 3.3 根构建 `exclusiveContent` 增加 `cn.bjca.footstone.blasticsearch.client`
- [x] 3.4 运行新增测试由红转绿；复跑 `LoggingBridgeTest` 与受影响 transport/Rest Client 定向测试
- [x] 3.5 审查 diff：未改业务/生成源码、Barsson、本仓库 GAV、Makefile、外部仓库

## 4. 闭包、元数据与安全

- [x] 4.1 确认 runtime 含 NES Rest Client + NES JCL，不含官方 Rest Client 与标准 Commons Logging
- [x] 4.2 记录传递 `slf4j-api` 等新增依赖，确认未引入 SLF4J provider/Log4j backend
- [x] 4.3 检查发布候选 POM/Gradle metadata 正确传播 NES Rest Client、exclusion 与 JCL
- [x] 4.4 SCA/手工映射；禁止用 GAV/版本变化判定安全；申请覆盖率豁免

## 5. 消费者与兼容

- [x] 5.1 普通 Maven 消费者验证解析 NES Rest Client、JCL 唯一、最小客户端/transport 初始化
- [x] 5.2 Java 8 代表性验证（字节码/smoke）
- [x] 5.3 记录未执行项（Gradle 消费者、Testcontainers/Docker）且不得宣称全量通过

## 6. 文档与终检

- [x] 6.1 更新 `COMPONENTS` / `CROSS_REPOSITORY` / `VULNERABILITY_REPORT` / `IMPACT_ANALYSIS`
- [x] 6.2 更新 `QUICK_START` / `USER_MANUAL` / `TESTING`，说明 SNAPSHOT、策略 A 与禁止官方/NES 混用
- [x] 6.3 保持不扩展为本仓库 NES GAV 或 Makefile
- [x] 6.4 `openspec validate align-nes-rest-client --strict`，链接/GAV/术语检查，Git 范围无密钥
- [x] 6.5 提交用户审核；未获确认前不归档
