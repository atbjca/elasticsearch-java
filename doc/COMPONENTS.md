# Elasticsearch Java API Client 组件清单

> 当前入口：`cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT`  
> 事实日期：2026-08-13  
> 相关 OpenSpec：`adopt-nes-java-api-client-gav`

## 1. 发布入口

| 分类 | GAV / 区域 | 用途 | 许可证 | Java 兼容 | 维护状态 |
|---|---|---|---|---|---|
| 核心 | `cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT` | NES Java API Client | Apache-2.0 | main 目标 Java 8；构建至少 JDK 11 | 当前开发 SNAPSHOT |
| 对照 | `co.elastic.clients:elasticsearch-java:7.17.29` | 官方入口（迁移对照） | Apache-2.0 | 同上 | 已退出本仓库默认 publication |
| 计划 | `…:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1` | NES 非 SNAPSHOT | Apache-2.0 | 同上 | **未发布**；短期不做 |
| 生成 | `co.elastic.clients.elasticsearch.*` | 请求、响应、endpoint、DSL | Apache-2.0 | Java 8 目标 | 有条件维护 |
| 手写 | `co.elastic.clients.json.*` | JSON-P 和 mapper 适配 | Apache-2.0 | Java 8 目标 | 核心维护 |
| 手写 | `co.elastic.clients.transport.*` | transport、HTTP 适配、options | Apache-2.0 | Java 8 目标 | 核心维护 |
| 手写 | `co.elastic.clients.util.*` | builder、集合、日期等基础设施 | Apache-2.0 | Java 8 目标 | 核心维护 |

当前主源码共 2635 个 Java 文件，其中 `co.elastic.clients.elasticsearch` 生成区域为 2533 个。生成器不在本仓库，修改该区域必须满足 [REQUIREMENTS.md](REQUIREMENTS.md) 的生成代码门禁。

## 2. 当前依赖关系

```text
cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-java:7.17.29-nes.patch.1-SNAPSHOT
├── cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT
│   ├── org.apache.httpcomponents:httpclient:4.5.14
│   ├── org.apache.httpcomponents:httpcore:4.4.12
│   ├── org.apache.httpcomponents:httpasyncclient:4.1.4
│   ├── org.apache.httpcomponents:httpcore-nio:4.4.12
│   ├── commons-codec:commons-codec:1.15
│   └── org.slf4j:slf4j-api:1.7.36
│       （本仓库排除 commons-logging:commons-logging）
├── cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1
├── com.google.code.findbugs:jsr305:3.0.2
├── jakarta.json:jakarta.json-api:2.0.2
└── cn.bjca.footstone.barsson:bjca-footstone-barsson:1.0.5-nes.patch.1-SNAPSHOT

消费者可选 mapper
├── com.fasterxml.jackson.core:jackson-core:2.17.0
├── com.fasterxml.jackson.core:jackson-databind:2.17.0
├── jakarta.json.bind:jakarta.json.bind-api:2.0.0
└── org.eclipse:yasson:2.0.4（测试中的 JSON-B 实现）
```

Low Level REST Client POM 对六个 HttpComponents/Commons 依赖显式排除了传递依赖；本仓库再对 Rest Client 依赖局部排除 `commons-logging:commons-logging`，并以精确 NES Spring JCL fork 制品替代。以上版本是当前源码构建与发布候选闭包，不应根据普通 HttpClient POM 自动添加额外组件。

**术语：** `bjca-footstone-bpring-jcl` 就是 NES fork 并改了发布坐标的 Spring JCL（以下简称 NES Spring JCL / NES JCL），不是另一套日志技术。它与官方 `org.springframework:spring-jcl` 包含相同的 `org.apache.commons.logging.*` classes，二者不能同时出现在 classpath。

详细坐标映射见 [GAV_MAPPING.md](GAV_MAPPING.md)。

## 3. 强制生产运行时组件

| 组件 | 版本 | 角色 | 许可证 | 维护判定 |
|---|---:|---|---|---|
| Elasticsearch Java API Client（NES） | 7.17.29-nes.patch.1-SNAPSHOT | 类型化 API、JSON、transport | Apache-2.0 | 本仓库核心；**SNAPSHOT** |
| Elasticsearch Low Level REST Client（NES） | 7.17.29-nes.patch.1-SNAPSHOT | Apache async HTTP 传输 | Apache-2.0 | 兄弟仓库制品；**SNAPSHOT**；Java package 仍为 `org.elasticsearch.client.*` |
| Apache HttpClient | 4.5.14 | HTTP client API/认证/TLS | Apache-2.0 | 传递评估 |
| Apache HttpCore | 4.4.12 | HTTP 协议基础 | Apache-2.0 | 传递评估 |
| Apache HttpAsyncClient | 4.1.4 | NIO 异步 HTTP | Apache-2.0 | 传递评估 |
| Apache HttpCore NIO | 4.4.12 | NIO reactor | Apache-2.0 | 传递评估 |
| Commons Codec | 1.15 | 编码、摘要、认证辅助 | Apache-2.0 | 传递评估 |
| SLF4J API | 1.7.36 | NES Rest Client 自有日志 API | MIT | 仅 API；不携带 provider |
| NES Spring JCL（NES JCL） | 5.3.39-nes.patch.1 | JCL API / Spring `LogAdapter`；backend-neutral | Apache-2.0 | NES fork 制品；替代标准 Commons Logging |
| JSON-P API | 2.0.2 | JSON 标准 API | EPL-2.0 / GPL-2.0 Classpath Exception | 公共 API；与 Barsson 对齐 |
| NES Barsson（Parsson 衍生） | 1.0.5-nes.patch.1-SNAPSHOT | 默认 JSON-P provider（`org.eclipse.parsson.*`） | EPL-2.0 OR GPL-2.0 + Classpath Exception | 来自 parsson-1.0.5 仓库；**SNAPSHOT** |
| jsr305 | 3.0.2 | Nullable 等注解 | Apache-2.0 | 公共 API/运行时可见 |

## 4. 可选集成

| 集成 | 构建声明 | 消费者条件 | 安全责任 |
|---|---|---|---|
| Jackson Core / Databind 2.17.0 | `compileOnly` + test | 使用 `JacksonJsonpMapper` 时显式引入或由 BOM 提供 | 本项目评估兼容路径；消费者确认最终解析版本 |
| JSON-B API 2.0.0 | `compileOnly` + test | 使用 `JsonbJsonpMapper` 时需要 API 和实现 | 本项目评估适配路径；消费者确认 provider |
| Yasson 2.0.4 | test | 当前用于测试 JSON-B mapper | 不属于默认生产 POM，除非消费者自行引入 |

漏洞总览分别统计默认强制闭包和可选集成，避免把“官方支持”误写为“默认随制品交付”。

## 5. 测试与构建依赖边界

以下组件不进入生产漏洞主报告，除非同时进入正式 POM：

- JUnit Jupiter 5.8.2；
- Testcontainers 1.17.3 和 Elasticsearch module；
- Commons Compress 1.26.1；
- Commons IO 2.17.0；
- ClassGraph 4.8.147；
- Gradle、grgit、checkstyle、forbidden-apis 和 license report 插件；
- Docker 镜像 `docker.elastic.co/elasticsearch/elasticsearch:7.17.10`。

构建安全问题按需单独记录，不与下游生产运行时 CVE 合并统计。

## 6. 非目标组件

| 组件 | 维护位置/原因 |
|---|---|
| HLRC | `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` |
| Low Level REST Client 源码 | 同上；本仓库仅消费其制品 |
| Sniffer | 同上 |
| Transport Client | 已废弃，不在本仓库 |
| Elasticsearch 服务端 | 服务端仓库和部署团队负责 |
| `org.elasticsearch:*` 服务端共享 JAR | 不进入当前 Java API Client 正式 POM |

## 7. 跨仓库关系

```text
elasticsearch-java-7.17
  bjca-footstone-blasticsearch-java（package 仍 co.elastic.clients.*）
                 │
                 ▼
elasticsearch-7.17
  Low Level REST Client / HLRC / Sniffer
                 │
                 ▼
Elasticsearch 服务端
```

详细版本和发布门禁见 [CROSS_REPOSITORY_COMPATIBILITY.md](CROSS_REPOSITORY_COMPATIBILITY.md)。

## 8. 事实来源

- `config/version.txt`
- `java-client/build.gradle.kts`
- 私服/本地 Maven 中 NES `bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT`
- 兄弟仓库 `/Volumes/LIBIAO_HY/dev/GitHub/nes/elasticsearch-7.17` 文档（只读对照）
- `CONTRIBUTING.md` 的生成代码和 JDK 说明
- `.github/workflows/checkstyle.yml` 的 JDK 11 CI 配置

## 9. NES Spring JCL 维护事实

| 项 | 当前事实 |
|---|---|
| 精确 GAV | `cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1` |
| 实现身份 | NES fork 的 Spring JCL；提供 `org.apache.commons.logging.*` 与 `LogAdapter` |
| 许可证 | Apache-2.0 |
| Java | class major 52（Java 8） |
| Backend | 不强制 Log4j2 / Logback / SLF4J provider；无 backend 时 JUL |
| 当前 JAR SHA-256 | `2e1ff003c76d9cf618b2e5eef4df800b972a5d0d92ba6fa4347171b0b4e2321b` |
| 历史同版本缓存 SHA-256 | `c87ffde323b2d5a0da5bdb015c36a5895d513f84553a317e489756ec52219682`（class CRC 相同，ZIP 时间戳不同） |
| 维护状态 | 用户已批准接受当前远端制品；可变 RELEASE 覆盖仍是供应链剩余风险 |

默认闭包不得再出现 `commons-logging:commons-logging` 与官方 `elasticsearch-rest-client`。官方 `org.springframework:spring-jcl` 也不属于本仓库强制闭包。默认 JSON-P provider 不得再出现官方 `org.eclipse.parsson:parsson`。本仓库入口、NES Rest Client 与 Barsson 当前均为 SNAPSHOT；短期不发布非 SNAPSHOT。

## 10. 变更边界

本清单反映 NES 入口 GAV、日志桥接、Barsson JSON-P、NES Rest Client 对齐、本地 Makefile 与私服 `make deploy`。**不**把非 SNAPSHOT RELEASE 描述为已发布。
