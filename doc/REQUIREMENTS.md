# Elasticsearch Java API Client 长期维护要求

> 官方基线：`co.elastic.clients:elasticsearch-java:7.17.29`  
> 维护分支：`7.17.x-bjca-patch`  
> 文档日期：2026-08-10

## 1. 目标

本项目基于 Elasticsearch Java API Client 7.17.29 建立 NES（Never-Ending Support）长期维护分支。维护工作必须可审计、可复现、可回滚，并覆盖客户端实现、生产运行时依赖、可选 JSON mapper、构建验证、漏洞证据和下游使用文档。

本项目不把“客户端能够构造某个 Elasticsearch API 请求”直接等同于“服务端漏洞存在于客户端”。每个安全结论必须结合依赖路径、受影响代码、实际执行 JVM、攻击者可控输入和触发条件判定。

## 2. 维护范围

### 2.1 核心制品

- `co.elastic.clients:elasticsearch-java:7.17.29`
- 正式 POM 中进入消费者生产运行时的依赖
- `java-client/src/main/java/co/elastic/clients/json`
- `java-client/src/main/java/co/elastic/clients/transport`
- `java-client/src/main/java/co/elastic/clients/util`
- Java API Client helper 和公共 API

### 2.2 有条件维护

- `co.elastic.clients.elasticsearch` 生成代码：允许安全或兼容 backport，但必须满足第 8 节的生成代码门禁。
- Jackson、JSON-B：属于消费者选择的 mapper 集成，不是默认正式 POM 的强制依赖；兼容和漏洞状态必须与默认闭包分开记录。

### 2.3 非目标范围

- Elasticsearch 服务端发行包、Docker、RPM/DEB、节点配置和集群运维
- `org.elasticsearch.client:elasticsearch-rest-high-level-client`
- `org.elasticsearch.client:elasticsearch-rest-client-sniffer`
- Elasticsearch Transport Client 和 X-Pack Transport Client
- 兄弟仓库 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 负责发布的制品
- Testcontainers、JUnit、构建插件等非生产依赖的漏洞主报告；这类问题按需进入独立构建安全清单

## 3. OpenSpec 强制流程

任何需求、文档规则、漏洞评估、依赖升级、源码或生成代码修改、GAV 调整、Makefile、Wrapper、发布配置或 Nexus 操作都必须使用完整 OpenSpec：

```text
需求探索
   │
   ▼
proposal -> design -> specs -> tasks
   │
   ▼
Impact Analysis + 安全设计 + 验证计划
   │
   ▼
用户明确审批
   │
   ▼
apply（TDD）-> 测试证据 -> 文档同步 -> 用户审核 -> archive
```

不同风险主题必须拆分为可独立审批和回滚的 change。维护基线、GAV/依赖闭环、Makefile、单个 CVE 修复和正式发布不得默认合并实施。

## 4. 人工审批门禁

任何 Java 源码、生成代码、Kotlin DSL、依赖版本、Gradle Wrapper、Makefile、`.gitignore`、GAV 或发布配置修改前，必须提交：

1. 问题原因和可复现证据；
2. 推荐方案及备选方案；
3. 上下游模块和接口影响；
4. 兼容性、安全与供应链风险；
5. 测试、发布和回滚计划。

进入 OpenSpec apply 阶段不自动取得其它 change 或其它文件范围的修改授权。执行大范围、破坏性或难以回滚的操作前，必须提示用户检查 Git 分支、工作区和备份状态。

## 5. TDD 与覆盖率

- 客户端业务逻辑和安全修复严格执行：失败测试 -> 最小实现 -> 回归验证。
- 新增核心逻辑和复杂算法测试覆盖率不得低于 60%。
- 纯文档、简单模型、无业务分支配置和发布元数据可以申请豁免，但必须记录原因和替代验证。
- 测试结果必须记录命令、JDK、Gradle、Docker/镜像状态、通过和失败项以及未执行范围。
- 环境缺失导致必需测试未执行时，对应任务保持未完成，不得宣称完整验证通过。

## 6. Impact Analysis

每个实现 change 必须评估：

- Java API Client 公共 API、序列化和 transport 行为；
- `co.elastic.clients.*` package 和 Java 8 二进制兼容；
- Low Level REST Client 兄弟仓库及正式 POM；
- Maven POM、Gradle metadata、JAR、sources、Javadoc 和许可证；
- Maven/Gradle 下游消费者、BOM 和依赖覆盖；
- 重复类、官方/NES 混合坐标和 jar hell；
- Elasticsearch 7.17 HTTP 协议和代表性服务端兼容；
- CVE 总览、独立 CVE 文档、Quick Start、User Manual 和 Testing。

本基线的具体影响见 [IMPACT_ANALYSIS.md](IMPACT_ANALYSIS.md)。

## 7. 安全设计前置

设计阶段至少分析：

- 不可信 Elasticsearch response 的深度、大小和解析资源消耗；
- endpoint、proxy、header 和 URI 参数产生的 SSRF 或注入风险；
- API Key、Basic 凭据、Bearer token、TLS 私钥和敏感 header 泄露；
- TLS 证书链和 hostname verification；
- 异步、Bulk、重试和连接池造成的线程、内存或连接耗尽；
- 客户端可调用 API 与服务端权限/越权边界；
- 新依赖、校验和、来源仓库、许可证和构建插件供应链。

未经批准不得引入项目未使用的第三方库或设计模式。

## 8. 生成代码门禁

`co.elastic.clients.elasticsearch` 及其子 package 共包含大量生成类，生成器不在本仓库。修改这些文件必须额外记录：

1. 上游 API specification 和 generator 来源；
2. 为什么不能在生成器或 specification 中实施；
3. 补丁如何确定性重放；
4. 下次重新生成时被覆盖或重复应用的风险；
5. 生成后的 request path、query parameter、JSON 序列化和反序列化测试；
6. 上游同步或版本升级时的补丁存在性检查。

禁止把直接修改生成文件当作无需额外说明的普通源码修改。

## 9. 代码与注释规范

- 遵循现有 builder、endpoint、JSON-P、transport、异常处理和命名模式。
- 新增注释优先使用中文；API、协议、字段、类名、CVE/CWE 等专业术语保留原文。
- 注释解释安全边界、兼容原因和非显然约束，不为直观代码添加空泛说明。
- 不随意重排或格式化无关生成文件，减少无法审计的差异。

## 10. 漏洞治理

- 生产漏洞范围从正式 POM/runtime tree 导出。
- Jackson、JSON-B 等可选集成单独分层。
- 每个纳入 CVE 必须有独立 `doc/CVE/CVE-*.md`。
- 正式状态只能为：`✅已修复`、`⬜免疫`、`❌不适用`、`🔧修复中`、`⚠️已缓解`、`⏸️暂缓`。
- GAV 重命名不是漏洞修复证据。
- 客户端不适用结论不得用于豁免 Elasticsearch 服务端风险。

详细规则见 [VULNERABILITY_REPORT.md](VULNERABILITY_REPORT.md)。

## 11. 构建与环境

- Wrapper 当前精确要求 `gradle-7.5.1-bin.zip`。
- 默认构建 JDK 为与 CI 一致的 JDK 11；JDK 17用于补充验证。
- 主代码目标 Java 8；依赖/GAV/API 变更必须验证 Java 8 字节码或代表性消费者。
- 测试和编译允许使用 Gradle 默认目录。
- 本地 Gradle 包、SDKMAN 路径和私服凭据不得以个人绝对路径或明文写入仓库。
- Testcontainers 测试需要 Docker 和 Elasticsearch 镜像，必须与无 Docker 快速反馈分层记录。

具体命令和限制见 [TESTING.md](TESTING.md)。

## 12. GAV 与发布状态

当前真实可用开发坐标为：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-java:
7.17.29-nes.patch.1-SNAPSHOT
```

官方 `co.elastic.clients:elasticsearch-java:7.17.29` 仅作迁移对照。计划非 SNAPSHOT `7.17.29-nes.patch.1` **未发布**；短期不做 RELEASE。只有独立 release change 完成远端制品和消费者验证后，文档才能把非 SNAPSHOT 版本描述为已发布。

## 13. 文档同步

行为、版本、依赖、GAV、安全状态或构建方式变化时，必须在同一 change 中同步：

- `REQUIREMENTS.md`
- `COMPONENTS.md`
- `IMPACT_ANALYSIS.md`
- `VULNERABILITY_REPORT.md` 和相关 CVE 文件
- `QUICK_START.md`
- `USER_MANUAL.md`
- `TESTING.md`
- GAV mapping 和 Release Notes（建立后）

## 14. 维护边界说明

任何 GAV、依赖、Makefile、Wrapper、发布配置或源码修改仍须走完整 OpenSpec 与人工审批。当前已归档的维护线包括：维护基线文档、NES JCL、Barsson、Rest Client 对齐、本仓库 NES SNAPSHOT GAV、以及 Makefile/`make deploy`。Jackson 升级与非 SNAPSHOT RELEASE 不属于已交付范围。
