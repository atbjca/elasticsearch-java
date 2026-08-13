# 日志桥接替换影响分析

> Change：`replace-commons-logging-with-nes-spring-jcl`  
> 分析日期：2026-08-13  
> 前置基线：`establish-java-api-client-maintenance-baseline`（文档与治理，仍未归档）

## 1. 变更摘要

从 Java API Client 默认生产闭包中移除 `commons-logging:commons-logging:1.1.3`，改为精确依赖 NES Spring JCL fork：

```text
cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
```

**术语：** NES JCL = NES fork 并改了发布坐标的 Spring JCL，不是另一套日志技术。官方制品是 `org.springframework:spring-jcl`；二者包含相同 `org.apache.commons.logging.*` classes，不能同时存在。

不修改业务/生成 Java 源码、公共 API、GAV、Wrapper、Makefile、发布仓库或兄弟仓库。新增 `LoggingBridgeTest` 与根/`java-client` 构建配置。

## 2. 当前架构与责任边界

```text
下游 Maven / Gradle / Spring Boot 应用
            │
            ▼
co.elastic.clients:elasticsearch-java:7.17.29
  ├── BulkIngester 等使用 org.apache.commons.logging.*
  ├── JSON-P / 可选 Jackson、JSON-B mapper
  ├── RestClientTransport
  └── bjca-footstone-bpring-jcl（NES Spring JCL）
            │
            ▼
org.elasticsearch.client:elasticsearch-rest-client:7.17.18
  （已排除标准 Commons Logging；未来由 elasticsearch-7.17 提供 NES 制品）
            │ HTTP/HTTPS
            ▼
Elasticsearch 服务端
```

## 3. 直接影响

| 区域 | 影响 | 本 change 行为 |
|---|---|---|
| `java-client/build.gradle.kts` | Rest Client 局部 exclusion + NES Spring JCL `api` 依赖 | 已修改 |
| 根 `build.gradle.kts` | 从外部 Gradle properties 读取私服，仅开放 `cn.bjca.footstone.bpring` | 已修改 |
| 测试 | 新增 `LoggingBridgeTest` | 已修改 |
| 运行时闭包 | 去掉标准 Commons Logging，增加 NES Spring JCL | 行为面：日志实现身份变化 |
| 正式 POM / Gradle metadata | 传播 exclusion 与 NES JCL 依赖 | 发布候选已验证 |
| Java / 生成源码 | 无 | 不修改 |
| GAV / Wrapper / Makefile | 无 | 不修改 |
| 兄弟仓库 / Spring fork 源码 | 无 | 不修改 |
| 私服地址与凭据 | 仅读用户级 Gradle properties | **不得提交** |

## 4. 上下游影响

### 4.1 上游 / 内部制品

- Elastic 官方 Rest Client 7.17.18 仍声明 Commons Logging；本仓库在消费侧排除。
- NES Spring Framework 5.3 fork 提供 `bjca-footstone-bpring-jcl:5.3.39-nes.patch.1`。
- 同一 RELEASE 曾被覆盖：当前 SHA-256 `2e1ff003…`，历史缓存 `c87ffde3…`，class CRC 相同。用户已批准接受当前制品；checksum 再变必须停用并重审。

### 4.2 兄弟仓库

未来 NES Rest Client 不得重新引入标准 Commons Logging，并需与本仓库 NES Spring JCL 策略兼容。详见 [CROSS_REPOSITORY_COMPATIBILITY.md](CROSS_REPOSITORY_COMPATIBILITY.md)。

### 4.3 下游消费者

| 消费者 | 预期 | 验证状态 |
|---|---|---|
| 普通非 Spring Maven | 唯一 NES Spring JCL；默认 JUL（`LogAdapter$JavaUtilLog`） | 已通过 JDK 11 / JDK 8 |
| 普通非 Spring Gradle | 同上 | **未执行**（用户禁止 Gradle 命令） |
| NES Spring Boot 2.7 | 官方 Spring 坐标映射到 NES fork；唯一 NES JCL；默认 SLF4J/Logback | 已通过 JDK 11 / JDK 8 |
| 官方 Spring Boot 2.7 未治理 | 官方 `spring-jcl` 与 NES fork 双 JAR，`Log.class` = 2 | 已证明风险 |
| 官方 Spring Boot 2.7 显式排除官方 `spring-jcl` | 唯一 NES JCL；SLF4J/Logback 正常 | 已通过 |
| Java 8 运行 | 运行 class major ≤ 52（`module-info` 除外） | 已通过 |

## 5. 接口与行为影响

保持不变：

- `co.elastic.clients.*` package 与公共 API；
- request path、JSON、transport、认证/TLS 默认值；
- Elasticsearch 7.17 HTTP 协议。

可观察变化：

- 默认 classpath 上 JCL 实现从 Apache Commons Logging 变为 NES Spring JCL；
- 无日志 backend 时走 JUL；存在 SLF4J/Log4j2 API 时按 Spring JCL 选择顺序接入，但仍保持库本身 backend-neutral；
- 官方 Boot 未排除官方 `spring-jcl` 时可能出现重复类（breaking 配置风险，需文档治理）。

## 6. 安全影响

### 正向

- 强制闭包去掉过时 Commons Logging 1.1.3；
- 统一到可维护的 NES Spring JCL fork；
- 发布候选与 NES JCL 经 Grype 扫描零自动匹配，并完成内部 GAV 手工映射说明。

### 剩余风险

- 可变 RELEASE 覆盖破坏制品不可变性；
- 扫描器可能不识别内部 GAV；零匹配不能写成天然安全；
- GAV 重命名不是漏洞修复证据；
- 下游仍可能自行引入标准 Commons Logging 或官方 Spring JCL；
- Docker/Podman 不可用导致 Testcontainers 集成测试未执行；
- Gradle 消费者与 JDK 11/17 Wrapper 门禁因用户禁令未重跑。

## 7. 兼容性风险

| 风险 | 触发条件 | 门禁 |
|---|---|---|
| 官方/NES Spring JCL 重复类 | 官方 Boot 未排除 `org.springframework:spring-jcl` | 文档 + 消费者 fixture |
| 标准 Commons Logging 回流 | 下游或未来 Rest Client 重新引入 | 依赖树 / `Log.class` 唯一性 |
| 日志 bridge 回路 | `log4j-to-slf4j` 与反向 bridge 共存 | 消费者检查；库不打包 backend |
| 多个 SLF4J provider | 应用自行引入冲突 binding | 应用责任；文档说明 |
| 私服凭据泄漏 | 写入仓库或日志 | exclusiveContent + 外部 properties |

## 8. 测试与覆盖率豁免

本变更 **没有新增业务逻辑、算法或 Java 实现**（仅依赖配置 + 契约测试），申请核心业务 60% 覆盖率豁免。

替代证据：

1. TDD：旧 Commons Logging 下 `LoggingBridgeTest` 因缺少 `LogAdapter` 失败；替换后转绿；
2. 目标单元测试（BulkIngester / transport / Rest Client 相关，不含 Docker）；
3. runtime tree、`dependencyInsight`、唯一 `Log.class`、POM/Gradle metadata、主 JAR 未内嵌 JCL；
4. Maven / NES Boot / 官方 Boot 隔离消费者与 Java 8 smoke；
5. Grype + 手工映射记录。

### 明确未执行 / 已取消范围（不得宣称全量通过）

- 5.2 普通 Gradle 消费者：**已取消**（2026-08-13 用户批准）。与 Maven 消费者（5.1）同质，不要求重复；
- 5.6 中 **Gradle 消费者**部分（Maven / NES Boot / 官方 Boot 修正后路径已核对；见 [TESTING.md](TESTING.md) §9.2）；
- 6.1 JDK 11 Wrapper 全量编译/check 门禁：**已取消**（2026-08-13 用户批准）。验收以 Java 8 运行可用（5.5）及替换期已有目标测试证据为准；
- 6.2 JDK 17 补充构建：**已取消**（2026-08-13 用户批准）。本 change 以 Java 8 运行可用（5.5）为验收目标，不要求 JDK 17 构建回归；
- 6.3 Testcontainers：本机无独立 Docker；Podman 5.5.0 存在但 machine/socket 未启动（`connection refused`）。

## 9. 回滚

1. 撤销 Rest Client exclusion 与 NES Spring JCL `api` 依赖；
2. 视需要撤销根构建 `exclusiveContent` 私服配置；
3. 移除或保留 `LoggingBridgeTest`（回滚后预期再次失败）；
4. 恢复文档中的 Commons Logging 闭包描述；
5. 不涉及 Nexus 已发布制品回滚（本 change 未执行正式发布）。

## 10. 后续独立 Change

1. 本 change 已取消 5.2 / 6.1 / 6.2；后续若需 Gradle 消费者或 JDK 11 门禁，须另开 OpenSpec 并重新批准；
2. NES Java API Client GAV 与 Rest Client 7.17.29 对齐；
3. Makefile / `.gitignore` / Gradle 预热；
4. 单个适用 CVE 的升级或 backport；
5. 正式 RELEASE 与 Nexus 发布。

以上工作必须重新提交 Impact Analysis 并取得明确批准。未获本 change 最终确认前不归档，也不启动 GAV/Makefile/兄弟 Rest Client 变更。
