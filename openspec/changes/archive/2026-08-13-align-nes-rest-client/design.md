## Context

当前 `java-client/build.gradle.kts` 固定：

```text
api("org.elasticsearch.client", "elasticsearch-rest-client", "7.17.18") {
    exclude(group = "commons-logging", module = "commons-logging")
}
api("cn.bjca.footstone.bpring:bjca-footstone-bpring-jcl:5.3.39-nes.patch.1")
```

本仓库通过 `RestClientTransport` / `RestClientHttpClient` 消费 `org.elasticsearch.client.*`，不维护 Rest Client 源码。

兄弟仓库已提供：

```text
cn.bjca.footstone.blasticsearch.client:
bjca-footstone-blasticsearch-rest-client:
7.17.29-nes.patch.1-SNAPSHOT
```

其文档说明：自有日志迁移到 `slf4j-api:1.7.36`；HttpComponents 仍声明 `commons-logging:1.1.3`，并要求不要随意 exclusion。这与本仓库已落地的「exclude + NES JCL」策略存在张力，必须在设计中明确取舍并以测试裁决。

根构建已对 `cn.bjca.footstone.bpring` 与 `cn.bjca.footstone.barsson` 做 `exclusiveContent` 过滤；对齐需增加 `cn.bjca.footstone.blasticsearch.client`。

## Goals / Non-Goals

**Goals:**

- 默认闭包切换到 NES Rest Client 7.17.29 线。
- 保持 Java package 与公共 API 兼容。
- 保持 NES JCL 日志门禁（策略 A），并用测试证明可行。
- 同步跨仓库/漏洞/用户文档；标明 SNAPSHOT 边界。

**Non-Goals:**

- 不修改 `elasticsearch-7.17` 仓库。
- 不默认引入 HLRC/Sniffer。
- 不实施本仓库 NES GAV 或 Makefile。
- 不把 SNAPSHOT 伪装成 RELEASE。
- 不回退到标准 Commons Logging，除非策略 A 实测失败并获改批。

## Decisions

### D1：精确替换 Rest Client GAV 与版本

用 `api("cn.bjca.footstone.blasticsearch.client:bjca-footstone-blasticsearch-rest-client:7.17.29-nes.patch.1-SNAPSHOT")` 替换官方 7.17.18。版本与兄弟仓库维护线对齐到 7.17.29。

### D2：日志策略 A（exclude + NES JCL）

继续 exclusion `commons-logging`，保留 NES JCL。理由：本仓库刚完成 JCL 统一；HttpClient 只需要 JCL API classes，可由 NES JCL 提供。兄弟仓库“不得 exclusion”是其制品自身文档约束，本仓库作为消费者可用经过验证的替代闭包。

若 TDD/回归证明 HttpClient 在 exclusion 下失败，则暂停并向用户提出策略 B（保留 commons-logging）或推动兄弟仓库后续改 POM（本仓只读）。

### D3：扩展 exclusiveContent

`includeGroup("cn.bjca.footstone.blasticsearch.client")`（或等价），不提交凭据。

### D4：TDD 覆盖身份、唯一性与 JCL 门禁

先增加失败测试：断言 RestClient 来自 NES JAR、官方 Rest Client 不在闭包、`LoggingBridgeTest` 相关断言在对齐后仍成立。再改依赖。

### D5：范围不含本仓库 NES GAV

对齐 Rest Client 可独立交付；本仓库仍发布 `co.elastic.clients:elasticsearch-java`，直到单独 GAV change。

### D6：覆盖率豁免

纯依赖/配置 + 契约测试，申请 60% 覆盖率豁免。

## Risks / Trade-offs

- [与兄弟仓库 commons-logging 要求冲突] → 策略 A + 实测；失败则改批。
- [7.17.18→7.17.29 行为差异] → transport/定向回归；记录未跑的 Testcontainers。
- [传递 slf4j-api] → 允许 API、不引入 provider；文档说明。
- [SNAPSHOT 可变] → 文档标边界；checksum 变化停用重批。
- [官方/NES 重复类] → 默认闭包禁止官方 Rest Client。

## Migration Plan

1. 记录官方 7.17.18 基线与 NES Rest Client 元数据/checksum。  
2. 先写失败测试，再改依赖与仓库过滤。  
3. 复验 JCL、transport、POM/metadata、Java 8、文档。  
4. 回滚：恢复官方 7.17.18 + 原 exclusion/JCL 配置。

## Open Questions

- apply 时是否已有 Rest Client RELEASE？默认 SNAPSHOT。  
- 若策略 A 失败，用户更倾向保留 commons-logging，还是回头改兄弟仓库 POM？
